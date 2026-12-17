# Breaking API Changes: v3.x → v4.0.0

v4.0.0 changes the scan result types to match what the API returns. The client, the requests, the scanners and every method stay as in v3.x. What changes: `scans().results().sarif(...)` returns a map, the detection fields and the file result end time that the API can leave out are optional, and the model card's scan severity is renamed.

## Contents

1. [SARIF export](#sarif-export)
2. [Detections](#detections)
3. [File result end time](#file-result-end-time)
4. [Model card scan severity](#model-card-scan-severity)
5. [Migration checklist](#migration-checklist)

## SARIF export

`client.scans().results().sarif(...)` returns the SARIF 2.1.0 log as a `Map<String, Object>`, where v3.x declared a `String`. In v3.x the call threw a `HiddenLayerException`, because the response is a JSON object. The asynchronous client returns a `CompletableFuture<Map<String, Object>>`, and `withRawResponse()` a `BaseHiddenLayerClientHttpResponse<Map<String, Object>>`.

```java
// v3.x
String sarif = client.scans().results().sarif(scanId);

// v4.0.0
Map<String, Object> sarif = client.scans().results().sarif(scanId);
new ObjectMapper().writeValue(new File("scan.sarif"), sarif);
```

## Detections

Seven `ScanDetectionV3` getters return an `Optional`, because the API can leave their fields out:

| Getter | v3.x | v4.0.0 |
|---|---|---|
| `getRisk()` | `ScanDetectionV3Risk` | `Optional<ScanDetectionV3Risk>` |
| `getLikelihood()` | `String` | `Optional<String>` |
| `getImpact()` | `String` | `Optional<String>` |
| `getOwasp()` | `List<String>` | `Optional<List<String>>` |
| `getCve()` | `List<String>` | `Optional<List<String>>` |
| `getCwe()` | `String` | `Optional<String>` |
| `getCweHref()` | `String` | `Optional<String>` |

In v3.x, when the API left one of these fields out, its getter returned `null`, or an empty list for `getOwasp()` and `getCve()`.

```java
// v3.x
for (ScanDetectionV3 detection : file.getDetections()) {
    String cwe = detection.getCwe();
    List<String> cves = detection.getCve();
}

// v4.0.0
for (ScanDetectionV3 detection : file.getDetections()) {
    Optional<String> cwe = detection.getCwe();
    List<String> cves = detection.getCve().orElse(Collections.emptyList());
}
```

`ScanDetectionV3.builder()` no longer requires `risk`, `likelihood`, `impact`, `cwe` and `cweHref`: after `detectionId`, `ruleId`, `category`, `description` and `severity`, they are optional. It no longer has `addOwasp(...)`, `addAllOwasp(...)`, `addCve(...)` or `addAllCve(...)`: pass the whole list to `owasp(...)` or `cve(...)`.

## File result end time

`getEndTime()` on `ScanFileResultV3`, `ScanFileResultWithComplianceV3` and their interface `IScanFileResultV3` returns an `Optional<OffsetDateTime>`. It is empty while the file's scan is pending or running. The file results of a `ScanReportOfRecordV3`, which the model scanners return, are `ScanFileResultV3`s.

```java
// v3.x
for (ScanFileResultWithComplianceV3 file : client.scans().results().listFiles(scanId)) {
    OffsetDateTime endTime = file.getEndTime();
}

// v4.0.0
for (ScanFileResultWithComplianceV3 file : client.scans().results().listFiles(scanId)) {
    Optional<OffsetDateTime> endTime = file.getEndTime();
}
```

The builders of both types no longer require `endTime`: it moves from between `startTime` and `details` to the optional fields.

## Model card scan severity

`ModelCardV4.getModelScanSeverity()` is renamed `getModelScannerSeverity()`, after the `model_scanner_severity` field the API returns, and its type `ModelCardV4ModelScanSeverity` is renamed `ModelCardV4ModelScannerSeverity`. In v3.x the getter read `model_scan_severity`, which the API doesn't return, so it returned `null`.

The new type has no `NOT_AVAILABLE` (`"not available"`) member, and adds `NO_SEVERITY` (`""`), for a model that has no scan, for which model scanning is off, or whose scan has no severity on this scale. Its other members are unchanged.

```java
// v3.x
for (ModelCardV4 card : client.models().cards().list()) {
    ModelCardV4ModelScanSeverity severity = card.getModelScanSeverity();
}

// v4.0.0
for (ModelCardV4 card : client.models().cards().list()) {
    ModelCardV4ModelScannerSeverity severity = card.getModelScannerSeverity();
}
```

The builder stage is renamed too: `modelScanSeverity(...)` is `modelScannerSeverity(...)`.

## Migration checklist

- [ ] Read `scans().results().sarif(...)` as a `Map<String, Object>`, and serialize it to write a `.sarif` file.
- [ ] Unwrap the `Optional` from `getRisk()`, `getLikelihood()`, `getImpact()`, `getOwasp()`, `getCve()`, `getCwe()` and `getCweHref()` on `ScanDetectionV3`.
- [ ] Unwrap the `Optional` from `getEndTime()` on file results.
- [ ] Rename `getModelScanSeverity()` to `getModelScannerSeverity()` and `ModelCardV4ModelScanSeverity` to `ModelCardV4ModelScannerSeverity`, and replace `NOT_AVAILABLE` with `NO_SEVERITY`.
- [ ] In code that builds these types, such as tests, set the fields that are now optional after the required ones, replace `addOwasp(...)` and `addCve(...)` with `owasp(...)` and `cve(...)`, and rename `modelScanSeverity(...)`.
