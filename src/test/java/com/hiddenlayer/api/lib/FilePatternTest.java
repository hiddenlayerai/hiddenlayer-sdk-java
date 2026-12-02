package com.hiddenlayer.api.lib;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.regex.PatternSyntaxException;
import org.junit.jupiter.api.Test;

final class FilePatternTest {
    @Test
    void patternWithoutASlashMatchesTheFileNameAnywhereInTheFolder() {
        assertTrue(matches("*.md", "README.md"));
        assertTrue(matches("*.md", "docs/guides/readme.md"));
        assertTrue(matches(".gitattributes", "sub/.gitattributes"));
        assertTrue(matches("weights.b?n", "models/weights.b1n"));
        assertFalse(matches("*.md", "README.md.orig"));
        assertFalse(matches("*.md", "README.MD"));
    }

    @Test
    void patternWithASlashMatchesThePathInsideTheFolderWithStarsStoppingAtSeparators() {
        assertTrue(matches("models/*.bin", "models/weights.bin"));
        assertTrue(matches("models/**", "models/nested/weights.bin"));
        assertFalse(matches("models/*.bin", "models/nested/weights.bin"));
        assertFalse(matches("models/*.bin", "models/weightsxbin"));
        assertFalse(matches("models/*.bin", "weights.bin"));
        assertFalse(matches("models/?eights.bin", "models//eights.bin"));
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
        assertTrue(matches("weights**/*.bin", "weights/model.bin"));
        assertFalse(matches("weights**/*.bin", "model.bin"));
    }

    @Test
    void doubleStarFolderInsideBracesMatchesNoFolderToo() {
        assertTrue(matches("{**/*.json,*.bin}", "config.json"));
        assertTrue(matches("{**/*.json,*.bin}", "sub/config.json"));
        assertTrue(matches("weights/{**/*.bin,*.onnx}", "weights/model.bin"));
        assertTrue(matches("weights/{*.onnx,**/*.bin}", "weights/a/model.bin"));
        assertTrue(matches("{a,b/{**/c,d}}", "b/c"));
        assertFalse(matches("weights/{**/*.bin,*.onnx}", "model.bin"));
    }

    @Test
    void patternWithManyDoubleStarFoldersCompilesAndMatchesQuickly() {
        StringBuilder glob = new StringBuilder();
        StringBuilder nested = new StringBuilder();
        StringBuilder flat = new StringBuilder();
        for (int i = 0; i < 32; i++) {
            glob.append("d").append(i).append("/**/");
            nested.append("d").append(i).append("/x/");
            flat.append("d").append(i).append("/");
        }
        String pattern = glob + "*.bin";

        assertTimeoutPreemptively(Duration.ofSeconds(10), () -> {
            assertTrue(matches(pattern, nested + "model.bin"));
            assertTrue(matches(pattern, flat + "model.bin"));
            assertFalse(matches(pattern, flat + "model.txt"));
        });
    }

    @Test
    void classesGroupsAndEscapesFollowTheJdkGlobSyntax() {
        assertTrue(matches("model-[0-9].bin", "model-7.bin"));
        assertFalse(matches("model-[!0-9].bin", "model-7.bin"));
        assertTrue(matches("model-[!0-9].bin", "model-x.bin"));
        assertTrue(matches("model-[-x].bin", "model--.bin"));
        assertTrue(matches("model.{bin,pt}", "model.pt"));
        assertTrue(matches("model\\*.bin", "model*.bin"));
        assertFalse(matches("model\\*.bin", "model1.bin"));
        assertTrue(matches("model+v2(final)$.bin", "model+v2(final)$.bin"));
        assertTrue(matches("a,b}.bin", "a,b}.bin"));
        assertFalse(matches("[!a]/b", "//b"));
    }

    @Test
    void invalidPatternIsRejected() {
        assertThrows(PatternSyntaxException.class, () -> FilePattern.compile("model.{bin,pt", '/'));
        assertThrows(PatternSyntaxException.class, () -> FilePattern.compile("model[0-9.bin", '/'));
        assertThrows(PatternSyntaxException.class, () -> FilePattern.compile("weights[/]*.bin", '/'));
        assertThrows(PatternSyntaxException.class, () -> FilePattern.compile("model\\", '/'));
    }

    @Test
    void onWindowsABackslashSeparatesFoldersAndCaseIsIgnored() {
        assertTrue(matchesOnWindows("C:\\models\\private\\*", "C:\\models\\private\\key.bin"));
        assertTrue(matchesOnWindows("models\\private\\*", "models\\private\\key.bin"));
        assertTrue(matchesOnWindows("C:/models/private/*", "C:\\models\\private\\key.bin"));
        assertTrue(matchesOnWindows("weights\\**\\*.bin", "weights\\model.bin"));
        assertTrue(matchesOnWindows("*.MD", "C:\\models\\docs\\readme.md"));
        assertFalse(matchesOnWindows("models\\*.bin", "models\\nested\\weights.bin"));
        assertFalse(matchesOnWindows("C:\\models\\private\\*", "C:\\models\\public\\key.bin"));
    }

    private static boolean matches(String pattern, String path) {
        return FilePattern.compile(pattern, '/').matches(path);
    }

    private static boolean matchesOnWindows(String pattern, String path) {
        return FilePattern.compile(pattern, '\\').matches(path);
    }
}
