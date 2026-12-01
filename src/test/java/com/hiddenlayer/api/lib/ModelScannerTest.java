package com.hiddenlayer.api.lib;

import static com.hiddenlayer.api.lib.ScanFixtures.FILES_PATH;
import static com.hiddenlayer.api.lib.ScanFixtures.SCAN_ID;
import static com.hiddenlayer.api.lib.ScanFixtures.SUMMARY_PATH;
import static com.hiddenlayer.api.lib.ScanFixtures.filesPage;
import static com.hiddenlayer.api.lib.ScanFixtures.summary;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import com.hiddenlayer.api.AsyncHiddenLayerClient;
import com.hiddenlayer.api.AsyncHiddenLayerClientBuilder;
import com.hiddenlayer.api.HiddenLayerClient;
import com.hiddenlayer.api.HiddenLayerClientBuilder;
import com.hiddenlayer.api.core.HiddenLayerApiException;
import com.hiddenlayer.api.core.HiddenLayerException;
import com.hiddenlayer.api.types.ScanReportOfRecordV3;
import com.hiddenlayer.api.types.Status;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystemException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

final class ModelScannerTest {
    private static final String UPLOAD_PATH = "/scan/v3/upload";

    private static final String SCAN_UPLOAD_PATH = UPLOAD_PATH + "/" + SCAN_ID;

    private static final String ADD_FILE_PATH = SCAN_UPLOAD_PATH + "/file";

    private static final String SIGNATURE = "X-Amz-Signature=3f9c1e7ab2d4";

    @TempDir
    Path folder;

    private FakeApi api;

    private HiddenLayerClient client;

    private AsyncHiddenLayerClient asyncClient;

    @BeforeEach
    void start() throws IOException {
        api = new FakeApi();
        client = new HiddenLayerClientBuilder()
                .token("test-token")
                .url(api.url())
                .maxRetries(0)
                .build();
        asyncClient = new AsyncHiddenLayerClientBuilder()
                .token("test-token")
                .url(api.url())
                .maxRetries(0)
                .build();
    }

    @AfterEach
    void stop() {
        asyncClient.close();
        client.close();
        api.close();
    }

    private Path write(String name, String content) throws IOException {
        Path file = folder.resolve(name);
        Files.createDirectories(file.getParent());
        Files.write(file, content.getBytes(StandardCharsets.UTF_8));
        return file;
    }

    private void scriptScan(int fileSize) {
        scriptScan(fileSize, "done");
    }

    /**
     * Scripts a whole scan of files whose uploads are each split into two parts, at byte 4, and whose summary
     * reports each status in turn.
     */
    private void scriptScan(int fileSize, String... statuses) {
        api.reply("POST", UPLOAD_PATH, 200, "{\"scan_id\":\"" + SCAN_ID + "\"}");
        api.reply(
                "POST",
                ADD_FILE_PATH,
                200,
                "{\"upload_id\":\"upload-1\",\"parts\":["
                        + "{\"part_number\":1,\"start_offset\":0,\"end_offset\":4,\"upload_url\":\"" + api.url()
                        + "/presigned/part-1?" + SIGNATURE + "\"},"
                        + "{\"part_number\":2,\"start_offset\":4,\"end_offset\":" + fileSize
                        + ",\"upload_url\":\"" + api.url() + "/presigned/part-2?" + SIGNATURE + "\"}]}");
        api.reply("PUT", "/presigned/part-1", 200, "");
        api.reply("PUT", "/presigned/part-2", 200, "");
        api.reply("PATCH", ADD_FILE_PATH + "/upload-1", 200, "{\"scan_id\":\"" + SCAN_ID + "\"}");
        api.reply("PATCH", SCAN_UPLOAD_PATH, 200, "{\"scan_id\":\"" + SCAN_ID + "\"}");
        for (String status : statuses) {
            api.reply("GET", SUMMARY_PATH, 200, summary(status));
        }
        api.reply("GET", FILES_PATH, 200, filesPage("", "weights.bin"));
    }

    private List<String> uploadedFileNames() {
        List<String> names = new ArrayList<>();
        for (FakeApi.Received request : api.received("POST", ADD_FILE_PATH)) {
            names.add(request.header("file-name"));
        }
        Collections.sort(names);
        return names;
    }

    @Test
    void scanFileUploadsTheFileInItsPartsAndReturnsTheReport() throws IOException {
        Path model = write("weights.bin", "0123456789");
        scriptScan(10);

        ScanReportOfRecordV3 report = client.modelScanner().scanFile("fraud-detector", model.toString(), "7");

        assertEquals(Status.DONE, report.getStatus());
        assertEquals(1, report.getFileResults().get().size());
        String started = api.received("POST", UPLOAD_PATH).get(0).bodyText();
        assertTrue(started.contains("\"model_name\":\"fraud-detector\""), started);
        assertTrue(started.contains("\"model_version\":\"7\""), started);
        assertTrue(started.contains("\"requesting_entity\":\"hiddenlayer-java-sdk\""), started);
        assertTrue(started.contains("\"request_source\":\"API Upload\""), started);
        FakeApi.Received added = api.received("POST", ADD_FILE_PATH).get(0);
        assertEquals("10", added.header("file-content-length"));
        assertEquals("weights.bin", added.header("file-name"));
        assertEquals("0123", api.received("PUT", "/presigned/part-1").get(0).bodyText());
        assertEquals("456789", api.received("PUT", "/presigned/part-2").get(0).bodyText());
        assertEquals(1, api.received("PATCH", ADD_FILE_PATH + "/upload-1").size());
        assertEquals(1, api.received("PATCH", SCAN_UPLOAD_PATH).size());
    }

    @Test
    void partUploadsCarryNoHiddenLayerCredentials() throws IOException {
        Path model = write("weights.bin", "0123456789");
        scriptScan(10);

        client.modelScanner().scanFile("fraud-detector", model.toString());

        assertNull(api.received("PUT", "/presigned/part-1").get(0).header("Authorization"));
    }

    @Test
    void scanFileRejectsAPathThatDoesNotExistBeforeCallingTheApi() {
        IllegalArgumentException failure = assertThrows(IllegalArgumentException.class, () -> client.modelScanner()
                .scanFile("fraud-detector", folder.resolve("missing.bin").toString()));

        assertTrue(failure.getMessage().startsWith("File does not exist: "), failure.getMessage());
        assertTrue(api.received().isEmpty());
    }

    @Test
    void scanFileRejectsAFolder() {
        IllegalArgumentException failure = assertThrows(IllegalArgumentException.class, () -> client.modelScanner()
                .scanFile("fraud-detector", folder.toString()));

        assertTrue(failure.getMessage().startsWith("Path is not a file: "), failure.getMessage());
    }

    @Test
    void failedPartUploadFailsTheScanWithoutLeakingThePresignedUrl() throws IOException {
        Path model = write("weights.bin", "0123456789");
        api.reply("POST", UPLOAD_PATH, 200, "{\"scan_id\":\"" + SCAN_ID + "\"}");
        api.reply(
                "POST",
                ADD_FILE_PATH,
                200,
                "{\"upload_id\":\"upload-1\",\"parts\":[{\"part_number\":1,\"start_offset\":0,"
                        + "\"end_offset\":10,\"upload_url\":\"" + api.url() + "/presigned/part-1?" + SIGNATURE
                        + "\"}]}");
        api.reply("PUT", "/presigned/part-1", 403, "");

        HiddenLayerException failure = assertThrows(
                HiddenLayerException.class, () -> client.modelScanner().scanFile("fraud-detector", model.toString()));

        assertTrue(failure.getMessage().startsWith("File scan failed: Failed to upload part to "));
        assertTrue(failure.getMessage().endsWith("/presigned/part-1"), failure.getMessage());
        assertFalse(String.valueOf(failure.getCause()).contains(SIGNATURE));
        assertEquals(
                "Failed to upload part: HTTP 403", failure.getCause().getCause().getMessage());
        assertTrue(api.received("PATCH", SCAN_UPLOAD_PATH).isEmpty());
    }

    @Test
    void apiErrorWhenStartingTheUploadReachesTheCallerAsItself() throws IOException {
        Path model = write("weights.bin", "0123456789");
        api.reply("POST", UPLOAD_PATH, 422, "{\"detail\":\"model_name is too long\"}");

        HiddenLayerApiException failure = assertThrows(HiddenLayerApiException.class, () -> client.modelScanner()
                .scanFile("fraud-detector", model.toString()));

        assertEquals(422, failure.statusCode());
    }

    @Test
    void apiErrorAfterTheUploadStartedIsWrappedWithItsCause() throws IOException {
        Path model = write("weights.bin", "0123456789");
        api.reply("POST", UPLOAD_PATH, 200, "{\"scan_id\":\"" + SCAN_ID + "\"}");
        api.reply("POST", ADD_FILE_PATH, 400, "{\"detail\":\"file-name is required\"}");

        HiddenLayerException failure = assertThrows(
                HiddenLayerException.class, () -> client.modelScanner().scanFile("fraud-detector", model.toString()));

        assertTrue(failure.getMessage().startsWith("File scan failed: "), failure.getMessage());
        assertEquals(400, ((HiddenLayerApiException) failure.getCause()).statusCode());
    }

    @Test
    void scanFolderUploadsEveryFileThePatternsSelect() throws IOException {
        write("weights.bin", "0123456789");
        write("nested/tokenizer.bin", "abcdefghij");
        write("nested/notes.log", "0123456789");
        scriptScan(10);

        ScanReportOfRecordV3 report = client.modelScanner()
                .scanFolder(
                        "fraud-detector",
                        folder.toString(),
                        "7",
                        Collections.singletonList("**/*.bin"),
                        Collections.singletonList("**/nested/**"));

        assertEquals(Status.DONE, report.getStatus());
        assertEquals(Collections.singletonList("weights.bin"), uploadedFileNames());
        assertEquals(1, api.received("PATCH", SCAN_UPLOAD_PATH).size());
    }

    @Test
    void scanFolderLeavesOutTheDefaultsEvenWithAnEmptyIgnoreList() throws IOException {
        write("weights.bin", "0123456789");
        write("nested/tokenizer.bin", "abcdefghij");
        write("nested/README.md", "0123456789");
        scriptScan(10);

        client.modelScanner()
                .scanFolder(new ScanFolderOptions(
                        "fraud-detector",
                        folder.toString(),
                        "7",
                        Collections.<String>emptyList(),
                        Collections.<String>emptyList(),
                        true,
                        "API Upload",
                        ""));

        assertEquals(Arrays.asList("tokenizer.bin", "weights.bin"), uploadedFileNames());
    }

    @Test
    void scanFolderRejectsAFolderWithNothingLeftToScan() throws IOException {
        write("weights.bin", "0123456789");

        IllegalArgumentException failure = assertThrows(IllegalArgumentException.class, () -> client.modelScanner()
                .scanFolder("fraud-detector", folder.toString(), "7", Collections.singletonList("**/*.pt")));

        assertTrue(failure.getMessage().startsWith("No files found to scan in directory: "), failure.getMessage());
        assertTrue(api.received().isEmpty());
    }

    @Test
    void scanFolderRejectsAPathThatIsNotAFolder() throws IOException {
        Path model = write("weights.bin", "0123456789");

        assertTrue(assertThrows(IllegalArgumentException.class, () -> client.modelScanner()
                        .scanFolder("fraud-detector", model.toString()))
                .getMessage()
                .startsWith("Path is not a directory: "));
        assertTrue(assertThrows(IllegalArgumentException.class, () -> client.modelScanner()
                        .scanFolder("fraud-detector", folder.resolve("missing").toString()))
                .getMessage()
                .startsWith("Directory does not exist: "));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("folderPatterns")
    void scanFolderUploadsTheFilesItsPatternsSelect(
            String scenario, UnaryOperator<ScanFolderOptions.Builder> patterns, List<String> uploaded)
            throws IOException {
        writeModelFolder();
        scriptScan(10);

        client.modelScanner().scanFolder(patterns.apply(folderOptions()).build());

        assertEquals(uploaded, uploadedFileNames());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("folderPatterns")
    void asyncScanFolderUploadsTheFilesItsPatternsSelect(
            String scenario, UnaryOperator<ScanFolderOptions.Builder> patterns, List<String> uploaded)
            throws Exception {
        writeModelFolder();
        scriptScan(10);

        asyncClient
                .modelScanner()
                .scanFolder(patterns.apply(folderOptions()).build())
                .get(10, TimeUnit.SECONDS);

        assertEquals(uploaded, uploadedFileNames());
    }

    // Uploads carry only the file's name, so sub/config.json uploads as config.json.
    static Stream<Arguments> folderPatterns() {
        return Stream.of(
                folderPatterns("default ignores", options -> options, "config.json", "model.safetensors"),
                folderPatterns(
                        "plain allow pattern",
                        options -> options.allowFilePatterns(Collections.singletonList("*.safetensors")),
                        "model.safetensors"),
                folderPatterns(
                        "plain ignore pattern, added to the defaults",
                        options -> options.ignoreFilePatterns(Collections.singletonList("*.json")),
                        "model.safetensors"),
                folderPatterns(
                        "path allow pattern",
                        options -> options.allowFilePatterns(Collections.singletonList("sub/*.json")),
                        "config.json"),
                folderPatterns(
                        "path ignore pattern",
                        options -> options.ignoreFilePatterns(Collections.singletonList("sub/*")),
                        "model.safetensors"),
                folderPatterns(
                        "double-star allow pattern",
                        options -> options.allowFilePatterns(Collections.singletonList("**/*.safetensors")),
                        "model.safetensors"),
                folderPatterns(
                        "double-star ignore pattern",
                        options -> options.ignoreFilePatterns(Collections.singletonList("**/*.json")),
                        "model.safetensors"),
                folderPatterns(
                        "double star between folders matching no folder",
                        options -> options.allowFilePatterns(Collections.singletonList("sub/**/*.json")),
                        "config.json"));
    }

    @Test
    void scanFolderStillMatchesPatternsThatStartWithTheFolder() throws IOException {
        writeModelFolder();
        scriptScan(10);

        client.modelScanner()
                .scanFolder(folderOptions()
                        .ignoreFilePatterns(Collections.singletonList(folder + "/sub/*"))
                        .build());

        assertEquals(Collections.singletonList("model.safetensors"), uploadedFileNames());
    }

    @Test
    void scanFolderScansTheFolderALinkPointsToButNotLinkedFoldersInside() throws IOException {
        write("v7/model.safetensors", "0123456789");
        write("elsewhere/weights.bin", "0123456789");
        Path current = link(folder.resolve("current"), folder.resolve("v7"));
        link(folder.resolve("v7/linked"), folder.resolve("elsewhere"));
        scriptScan(10);

        client.modelScanner().scanFolder("fraud-detector", current.toString());

        assertEquals(Collections.singletonList("model.safetensors"), uploadedFileNames());
    }

    private static Path link(Path link, Path target) throws IOException {
        try {
            return Files.createSymbolicLink(link, target);
        } catch (UnsupportedOperationException | FileSystemException e) {
            assumeTrue(false, "This file system can't create symbolic links: " + e);
            throw e;
        }
    }

    private static Arguments folderPatterns(
            String scenario, UnaryOperator<ScanFolderOptions.Builder> patterns, String... uploaded) {
        return Arguments.of(scenario, patterns, Arrays.asList(uploaded));
    }

    /** A model, a file of each kind the default ignore patterns leave out, and a subfolder. */
    private void writeModelFolder() throws IOException {
        for (String name : Arrays.asList(
                "model.safetensors",
                "README.md",
                "notes.txt",
                "poetry.lock",
                ".gitattributes",
                "sub/config.json",
                "sub/readme.md")) {
            write(name, "0123456789");
        }
    }

    private ScanFolderOptions.Builder folderOptions() {
        return ScanFolderOptions.builder().modelName("fraud-detector").path(folder.toString());
    }

    @Test
    void patternWithoutASlashMatchesTheFileNameAnywhereInTheFolder() {
        assertTrue(matches("*.md", "README.md"));
        assertTrue(matches("*.md", "docs/guides/readme.md"));
        assertTrue(matches(".gitattributes", "sub/.gitattributes"));
        assertTrue(matches("weights.b?n", "models/weights.b1n"));
        assertFalse(matches("*.md", "README.md.orig"));
    }

    @Test
    void patternWithASlashMatchesThePathInsideTheFolderWithStarsStoppingAtSeparators() {
        assertTrue(matches("models/*.bin", "models/weights.bin"));
        assertTrue(matches("models/**", "models/nested/weights.bin"));
        assertFalse(matches("models/*.bin", "models/nested/weights.bin"));
        assertFalse(matches("models/*.bin", "models/weightsxbin"));
        assertFalse(matches("models/*.bin", "weights.bin"));
    }

    @Test
    void doubleStarFolderMatchesAnyFoldersOrNone() {
        assertTrue(matches("**/*.json", "config.json"));
        assertTrue(matches("**/*.json", "sub/nested/config.json"));
        assertTrue(matches("**/.git/**", ".git/config"));
        assertTrue(matches("**/.git/**", "models/.git/objects/ab/cdef"));
        assertFalse(matches("**/.git/**", "models/.github/workflows/ci.yml"));
        assertTrue(matches("weights/**/*.bin", "weights/model.bin"));
        assertTrue(matches("weights/**/*.bin", "weights/a/b/model.bin"));
        assertTrue(matches("a/**/**/b", "a/b"));
        assertFalse(matches("weights/**/*.bin", "other/model.bin"));
        assertFalse(matches("weights/**/*.bin", "weightsmodel.bin"));
    }

    private static boolean matches(String pattern, String pathInFolder) {
        return ScanUploads.filePattern(pattern).test(Paths.get(pathInFolder));
    }

    @Test
    void fileLargerThanTwoGibibytesIsAddedWithItsLength() {
        long fileSize = Integer.MAX_VALUE + 1L;

        assertEquals(
                fileSize,
                ScanUploads.addRequest(folder.resolve("weights.bin"), fileSize).getFileContentLength());
    }

    @Test
    void asyncScanFileUploadsTheFileInItsPartsAndCompletesWithTheReport() throws Exception {
        Path model = write("weights.bin", "0123456789");
        scriptScan(10);

        ScanReportOfRecordV3 report = asyncClient
                .modelScanner()
                .scanFile("fraud-detector", model.toString(), "7")
                .get(10, TimeUnit.SECONDS);

        assertEquals(Status.DONE, report.getStatus());
        assertEquals("0123", api.received("PUT", "/presigned/part-1").get(0).bodyText());
        assertEquals("456789", api.received("PUT", "/presigned/part-2").get(0).bodyText());
        assertEquals(1, api.received("PATCH", ADD_FILE_PATH + "/upload-1").size());
        assertEquals(1, api.received("PATCH", SCAN_UPLOAD_PATH).size());
    }

    @Test
    void asyncScanFolderUploadsEveryFile() throws Exception {
        write("weights.bin", "0123456789");
        write("nested/tokenizer.bin", "abcdefghij");
        scriptScan(10);

        asyncClient
                .modelScanner()
                .scanFolder(
                        "fraud-detector",
                        folder.toString(),
                        "7",
                        Collections.<String>emptyList(),
                        Collections.<String>emptyList())
                .get(10, TimeUnit.SECONDS);

        assertEquals(Arrays.asList("tokenizer.bin", "weights.bin"), uploadedFileNames());
        assertEquals(2, api.received("PATCH", ADD_FILE_PATH + "/upload-1").size());
        assertEquals(1, api.received("PATCH", SCAN_UPLOAD_PATH).size());
    }

    @Test
    void asyncScanFileFailsItsFutureForAPathThatDoesNotExist() {
        ExecutionException failure = assertThrows(ExecutionException.class, () -> asyncClient
                .modelScanner()
                .scanFile("fraud-detector", folder.resolve("missing.bin").toString())
                .get(10, TimeUnit.SECONDS));

        assertTrue(failure.getCause() instanceof IllegalArgumentException, String.valueOf(failure.getCause()));
        assertTrue(failure.getCause().getMessage().startsWith("File does not exist: "));
    }

    @Test
    void asyncApiErrorCompletesTheFutureWithTheErrorItself() throws IOException {
        Path model = write("weights.bin", "0123456789");
        api.reply("POST", UPLOAD_PATH, 200, "{\"scan_id\":\"" + SCAN_ID + "\"}");
        api.reply("POST", ADD_FILE_PATH, 400, "{\"detail\":\"file-name is required\"}");

        ExecutionException failure = assertThrows(ExecutionException.class, () -> asyncClient
                .modelScanner()
                .scanFile("fraud-detector", model.toString())
                .get(10, TimeUnit.SECONDS));

        assertEquals(400, ((HiddenLayerApiException) failure.getCause()).statusCode());
    }

    @Test
    void scanFileReturnsTheReportAsItStandsWhenToldNotToWait() throws IOException {
        Path model = write("weights.bin", "0123456789");
        scriptScan(10, "running", "done");

        ScanReportOfRecordV3 report = client.modelScanner().scanFile("fraud-detector", model.toString(), "7", false);

        assertEquals(Status.RUNNING, report.getStatus());
        assertEquals(1, api.received("GET", SUMMARY_PATH).size());
    }

    @Test
    void asyncScanFileWaitsForTheScanToFinishByDefault() throws Exception {
        Path model = write("weights.bin", "0123456789");
        scriptScan(10, "running", "done");

        ScanReportOfRecordV3 report = asyncClient
                .modelScanner()
                .scanFile("fraud-detector", model.toString(), "7")
                .get(30, TimeUnit.SECONDS);

        assertEquals(Status.DONE, report.getStatus());
        assertEquals(2, api.received("GET", SUMMARY_PATH).size());
    }

    @Test
    void partThatReachesPastTheFileIsRefusedBeforeItIsRead() throws IOException {
        Path model = write("weights.bin", "0123456789");
        scriptScan(Integer.MAX_VALUE);

        HiddenLayerException failure = assertThrows(
                HiddenLayerException.class, () -> client.modelScanner().scanFile("fraud-detector", model.toString()));

        assertTrue(failure.getMessage().contains("is not a part of"), failure.getMessage());
        assertTrue(api.received("PUT", "/presigned/part-2").isEmpty());
    }

    @Test
    void uploadUrlThatIsNotAUrlFailsWithoutRepeatingItsSignature() {
        HiddenLayerException failure = assertThrows(
                HiddenLayerException.class, () -> ScanUploads.putPart("/presigned/part-1?" + SIGNATURE, new byte[0]));

        assertFalse(failure.getMessage().contains(SIGNATURE), failure.getMessage());
        assertNull(failure.getCause());
    }

    @Test
    void folderThatCannotBeListedFailsAsAHiddenLayerException() {
        HiddenLayerException failure = assertThrows(
                HiddenLayerException.class,
                () -> ScanUploads.filteredFiles(
                        folder.resolve("missing"), Collections.<String>emptyList(), Collections.<String>emptyList()));

        assertTrue(failure.getCause() instanceof IOException, String.valueOf(failure.getCause()));
    }
}
