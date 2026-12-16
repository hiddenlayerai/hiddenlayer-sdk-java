# Breaking API Changes: v5.x → v6.0.0

v6.0.0 makes one change: a scan's requested scan location is optional. The API leaves it out when a scan has no files, as for a model hosted by a provider, which `getProviderDetails()` identifies instead. Everything else stays as in v5.x.

## Requested scan location

`getRequestedScanLocation()` returns an `Optional<String>` on `ScanModelInventoryComboV3`, `ScanModelInventoryDetailsV3` and their interface `IScanModelInventoryDetailsV3`. `ScanModelInventoryComboV3` is the `getInventory()` of `ScanReportOfRecordV3`, `ScanReportOfRecordV3Summary` and `ScanReportSummaryResponseV3`, so the change reaches `scans().jobs().retrieve(...)`, `scans().jobs().list(...)`, `scans().results().retrieveSummary(...)` and the reports the model scanners return. In v5.x the getter returned `null` when the API left the field out.

```java
// v5.x
String location = report.getInventory().getRequestedScanLocation();

// v6.0.0
Optional<String> location = report.getInventory().getRequestedScanLocation();
```

The builders of `ScanModelInventoryComboV3` and `ScanModelInventoryDetailsV3` no longer require `requestedScanLocation`: it moves from after `modelName` to the optional fields.

## Migration checklist

- [ ] Unwrap the `Optional` from `getRequestedScanLocation()`, and handle a scan without one.
- [ ] In code that builds these types, such as tests, set `requestedScanLocation` after the required fields.
