# Changelog

## 7.0.0

### Major Changes

- [#175](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/pull/175) [`a14c92a`](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/a14c92ab92101d4a77ea593740a978eb75bcb8db) Thanks [@hiddenlayer-opensource-exporter](https://github.com/apps/hiddenlayer-opensource-exporter)! - Generated from the API specification
  
  - added: client.compliance.projects.list query parameter alias
  - added: client.compliance.projects.list query parameter risk_level
  - added: client.compliance.projects.create body field is_default
  - added: client.compliance.projects.update body field is_default
  - added: client.compliance.rule_sets.create body field establish_as_baseline
  - added: client.compliance.rule_sets.update body field establish_as_baseline
  - added: client.compliance.rule_sets.settings.get header parameter If-None-Match
  - added: client.compliance.rule_sets.settings.update header parameter If-Unmodified-Since
  - added: response type GetProjectItem field is_default (`boolean`), returned by client.compliance.projects.get and 1 more
  - removed: client.compliance.projects.list query parameter q
  - removed: client.compliance.projects.create body field assets
  - removed: client.compliance.projects.create body field tags
  - removed: client.compliance.projects.update body field assets
  - removed: client.compliance.projects.update body field tags
  - removed: client.compliance.rule_sets.list query parameter q
  - removed: client.compliance.rule_sets.create body field created_at
  - removed: client.compliance.rule_sets.create body field created_by
  - removed: client.compliance.rule_sets.create body field is_editable
  - removed: client.compliance.rule_sets.create body field is_established
  - removed: client.compliance.rule_sets.create body field modified_at
  - removed: client.compliance.rule_sets.create body field modified_by
  - removed: client.compliance.rule_sets.update body field created_at
  - removed: client.compliance.rule_sets.update body field created_by
  - removed: client.compliance.rule_sets.update body field is_editable
  - removed: client.compliance.rule_sets.update body field is_established
  - removed: client.compliance.rule_sets.update body field modified_at
  - removed: client.compliance.rule_sets.update body field modified_by
  - removed: client.compliance.rule_sets.settings.update header parameter If-Match
  - removed: enum type TriageSeverity
  - removed: response type GetProjectItem field assets, returned by client.compliance.projects.get and 1 more
  - removed: response type GetProjectItem field tags, returned by client.compliance.projects.get and 1 more
  - changed: client.compliance.projects.list query parameter limit type `Limit` → `integer`
  - changed: client.compliance.projects.create body field risk_level type `union` → `ProjectRiskLevel`
  - changed: client.compliance.projects.update body field risk_level type `union` → `ProjectRiskLevel`
  - changed: client.compliance.projects.delete path parameter id type `string(uuid)` → `union`
  - changed: client.compliance.rule_sets.create body field description no longer required
  - changed: client.compliance.rule_sets.create request body type `RuleSetDetails` → `RuleSetRequest`
  - changed: client.compliance.rule_sets.update body field description no longer required
  - changed: client.compliance.rule_sets.update request body type `RuleSetDetails` → `RuleSetRequest`
  - changed: client.compliance.rule_sets.settings.list query parameter overlay type `string` → `SettingsOverlay`
  - changed: client.compliance.rule_sets.settings.get query parameter overlay type `string` → `SettingsOverlay`
  - changed: client.triage.issues.list query parameter severity type `array<TriageSeverity>` → `array<ThreatLevel>` (beta)
  - changed: client.triage.issues.update body field severity type `TriageSeverity` → `ThreatLevel` (beta)
  - changed: client.compliance.projects.get returns `compliance/projects:GetProjectsResponse` → `GetProjectItem`
  - changed: client.compliance.projects.delete returns `none` → `map<string, any>`
  - changed: client.compliance.rule_sets.create returns `GetRuleSetItem` → `RuleSetId`
  - changed: client.compliance.rule_sets.update returns `none` → `RuleSetId`
  - changed: client.compliance.rule_sets.delete returns `none` → `map<string, any>`
  - changed: client.compliance.rule_sets.settings.create returns `SettingsId` → `UpsertRuleSetSettingsResult`
  - changed: client.compliance.rule_sets.settings.update returns `none` → `UpsertRuleSetSettingsResult`
  - changed: client.compliance.rule_sets.settings.delete returns `none` → `map<string, any>`
  - changed: response type GetProjectItem extended types ProjectAlias, ProjectId → ProjectId, returned by client.compliance.projects.get and 1 more
  - changed: response type GetProjectItem field created_by type `optional<nullable<string>>` → `optional<string>`, returned by client.compliance.projects.get and 1 more
  - changed: response type GetProjectItem field escalation_details type `optional<ProjectDetailsEscalationDetails>` → `ProjectDetailsEscalationDetails`, returned by client.compliance.projects.get and 1 more
  - changed: response type GetProjectItem field modified_by type `optional<nullable<string>>` → `optional<string>`, returned by client.compliance.projects.get and 1 more
  - changed: response type GetProjectItem field risk_level type `optional<ProjectDetailsRiskLevel>` → `optional<ProjectRiskLevel>`, returned by client.compliance.projects.get and 1 more
  - changed: response type GetProjectItem field project_alias type `optional<string>` → `string`, returned by client.compliance.projects.get and 1 more
  - changed: response type InteractionEvaluationDetection field risk_level type `TriageSeverity` → `ThreatLevel`, returned by client.runtime.evaluate_interaction
  - changed: response type InteractionEvaluationOutcome field action type `InteractionEvaluationOutcomeAction` → `RuntimeAction`, returned by client.runtime.evaluate_interaction
  - changed: response type PolicyPack field settings type `list<SettingsDetailsWithSchema>` → `list<SettingsDetails>`, returned by client.governance.policy_packs.create and 2 more (beta)
  - changed: response type RuleSetDetails extended types Tags → none, returned by client.compliance.rule_sets.create and 2 more
  - changed: response type RuleSetDetails field created_by type `optional<nullable<string>>` → `optional<string>`, returned by client.compliance.rule_sets.create and 2 more
  - changed: response type RuleSetDetails field modified_by type `optional<nullable<string>>` → `optional<string>`, returned by client.compliance.rule_sets.create and 2 more
  - changed: response type RuleSetDetails field tags type `optional<map<string, string>>` → `map<string, string>`, returned by client.compliance.rule_sets.create and 2 more
  - changed: response type RuleSetSettingsIdCollection field settings type `optional<list<RuleSetSettingsIdCollectionSettingsItem>>` → `list<RuleSetSettingsIdCollectionSettingsItem>`, returned by client.compliance.rule_sets.create and 2 more
  - changed: response type TriageIssue field severity type `TriageSeverity` → `ThreatLevel`, returned by client.triage.issues.get and 3 more (beta)
  - changed: response type TriageSeverityCount field severity type `TriageSeverity` → `ThreatLevel`, returned by client.triage.reports.list (beta)

### Minor Changes

- [#173](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/pull/173) [`037a952`](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/037a9525e3f3be32de14a4ee4d4af7305863f85c) Thanks [@hiddenlayer-opensource-exporter](https://github.com/apps/hiddenlayer-opensource-exporter)! - Generated from the API specification
  
  - changed: client.scans.upload.start body field model_name no longer required
  - changed: client.scans.upload.start body field model_version no longer required

- [#176](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/pull/176) [`e9ab440`](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/e9ab44038dfc1630c677db640188e23d05916995) Thanks [@hiddenlayer-opensource-exporter](https://github.com/apps/hiddenlayer-opensource-exporter)! - Generated from the API specification
  
  - added: response type SsoIntegrationSamlV2 field request_signing (`SsoIntegrationRequestSigning`), returned by client.sso_integrations.create and 3 more

- [#177](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/pull/177) [`6fa1520`](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/6fa1520327d7c833d21c3bbeca7176167a377a9b) Thanks [@hiddenlayer-opensource-exporter](https://github.com/apps/hiddenlayer-opensource-exporter)! - Generated from the API specification
  
  - added: GET /supply-chain/v3/scans/{scan_id} parameter Accept member APPLICATION_JSON

- [#179](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/pull/179) [`0c7f195`](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/0c7f1956898d57c2e57d20f9586e4a13a79a860f) Thanks [@hiddenlayer-opensource-exporter](https://github.com/apps/hiddenlayer-opensource-exporter)! - Generated from the API specification
  
  - added: client.reporting.runtime_security.interactions.traffic.timeseries
  - added: client.reporting.runtime_security.detections.by_rule
  - added: client.reporting.runtime_security.detections.threat_levels.timeseries
  - added: client.reporting.runtime_security.interactions.top_tools
  - added: client.reporting.runtime_security.interactions.traffic.control_actions.timeseries
  - added: client.reporting.runtime_security.interactions.top_requesters_by_detection
  - added: client.reporting.runtime_security.interactions.top_models
  - added: client.reporting.runtime_security.projects
  - added: client.compliance.project_searches.create
  - added: client.governance.detection_rules.list
  - added: client.governance.detection_rules.create
  - added: client.governance.detection_rules.get
  - added: client.governance.detection_rules.update
  - added: client.governance.detection_rules.delete
  - added: client.detection.interactions.create
  - added: client.detection.saved_queries.list
  - added: client.detection.saved_queries.create
  - added: client.detection.saved_queries.get
  - added: client.detection.saved_queries.update
  - added: client.detection.saved_queries.delete
  - added: client.detection.interaction_searches.create
  - added: client.detection.session_searches.create
  - added: client.detection.sessions.get
  - changed: client.compliance.rule_sets.settings.list no longer deprecated
  - changed: client.governance.policy_packs.list no longer beta
  - changed: client.governance.policy_packs.create no longer beta
  - changed: client.governance.policy_packs.recommendations no longer beta
  - changed: client.governance.policy_packs.get no longer beta
  - changed: client.governance.policy_packs.update no longer beta
  - changed: client.governance.policy_packs.delete no longer beta
  - changed: client.governance.rule_packs.list no longer beta
  - changed: client.interactions.analyze now deprecated
  - changed: client.prompt_analyzer.create now deprecated

- [#183](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/pull/183) [`318c4e8`](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/318c4e8384afb0cabe1f82de82745fbfbb540a96) Thanks [@hiddenlayer-opensource-exporter](https://github.com/apps/hiddenlayer-opensource-exporter)! - Generated from the API specification
  
  - added: response type InteractionEvaluationProjectContext field policy_pack_id (`string`), returned by client.runtime.evaluate_interaction

### Patch Changes

- [#171](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/pull/171) [`c6ffaf1`](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/c6ffaf11021924ce8359cebd4bd54976dab0fe73) Thanks [@hiddenlayer-opensource-exporter](https://github.com/apps/hiddenlayer-opensource-exporter)! - Generated from the API specification

- [#172](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/pull/172) [`6abb04c`](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/6abb04cd42fbd3024f927e2b443f678c20306a0d) Thanks [@hiddenlayer-opensource-exporter](https://github.com/apps/hiddenlayer-opensource-exporter)! - Generated from the API specification

- [#178](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/pull/178) [`f31fc93`](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/f31fc93319e949dc69739cf29538883b877af966) Thanks [@hiddenlayer-opensource-exporter](https://github.com/apps/hiddenlayer-opensource-exporter)! - Generated from the API specification

- [#180](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/pull/180) [`041d304`](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/041d3044d493791f9d92969ee50e2845f462b7de) Thanks [@hiddenlayer-opensource-exporter](https://github.com/apps/hiddenlayer-opensource-exporter)! - Generated from the API specification

- [#182](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/pull/182) [`ce44fb9`](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/ce44fb91838253e58bc6e29edf5e5a1d5c7a5530) Thanks [@hiddenlayer-opensource-exporter](https://github.com/apps/hiddenlayer-opensource-exporter)! - Generated from the API specification

## 6.0.0

### Major Changes

- [#170](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/pull/170) [`7872ada`](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/7872ada16085fe726ba4081243a9d729bc5a2bc4) Thanks [@hiddenlayer-opensource-exporter](https://github.com/apps/hiddenlayer-opensource-exporter)! - Generated from the API specification
  
  - changed: response type ScanModelInventoryDetailsV3 field requested_scan_location type `string` → `optional<string>`, returned by client.scans.jobs.list and 2 more

## 5.0.0

### Major Changes

- [#161](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/pull/161) [`cc82988`](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/cc82988a4b3f108a14e6889cf6a245a08497be6a) Thanks [@hl-dbohling](https://github.com/hl-dbohling)! - Folder scans match file patterns the way the Python and TypeScript SDKs do, so the default ignore patterns and plain allowlists work.
  
  - A pattern without a `/`, such as `*.md` or `*.safetensors`, matches a file's name wherever the file is in the folder. Such patterns used to match nothing, so every folder scan uploaded `.txt`, `.md` and `.lock` files and `.gitattributes`, and an allowlist such as `*.safetensors` left nothing to scan.
  - A pattern with a `/`, such as `weights/*.bin`, matches the file's path inside the folder. A pattern that starts with the folder's path as given, as 3.0.0 required, still matches, as if that prefix weren't there.
  - A `**/` that starts a folder also matches no folder, inside braces too: `**/*.json` matches `config.json`, and `weights/**/*.bin` and `weights/{**/*.bin,*.onnx}` match `weights/model.bin`.
  - A folder that is a symbolic link is scanned. It used to fail with no files to scan. If the link is retargeted during the scan, files are still read from the folder it pointed to when they were listed. Links to folders inside the scanned folder are still not followed, and links to files are still read as those files.
  
  Breaking changes:
  
  - Custom ignore patterns add to `ScanFolderOptions.DEFAULT_IGNORE_FILE_PATTERNS` instead of replacing them, as in the Python and TypeScript SDKs. An empty or custom ignore list no longer brings back `.txt`, `.md` and `.lock` files, `.gitattributes` or `.git` contents, and neither does an allow pattern such as `*.txt`.
  - Patterns match only inside the folder. Except for a pattern that starts with the folder's path as given, a pattern no longer matches the folder's own path or the folders above it, so `*/private/*` for the folder `models` now means a `private` folder one level inside `models`.
  - Patterns are globs, as the `ScanFolderOptions` Javadoc describes: `?` no longer matches a `/`, `{a,b}` matches either alternative instead of throwing, `[!a-z]` negates a set, and regular-expression characters such as `+` and `$` match themselves. A set that names `/`, such as `[a/b]`, and a trailing `\` throw a `PatternSyntaxException`. On Windows, matching ignores case, and `\` still separates folders, so patterns such as `C:\models\private\*` keep matching.

## 4.0.0

### Major Changes

- [#162](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/pull/162) [`40952e6`](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/40952e67528a373b4b5561635290eadd5c6f5b36) Thanks [@hiddenlayer-opensource-exporter](https://github.com/apps/hiddenlayer-opensource-exporter)! - Scan result types match what the API returns: the SARIF export is a map, and detection and file result fields the API can leave out are optional
  
  - changed: `client.scans().results().sarif(...)` returns the SARIF 2.1.0 log as `Map<String, Object>` instead of `String`, on the sync, async and raw clients. It used to throw, because the response is a JSON object.
  - changed: the `ScanDetectionV3` getters `getRisk`, `getLikelihood`, `getImpact`, `getOwasp`, `getCve`, `getCwe` and `getCweHref` return `Optional`, and the builder no longer requires those fields.
  - changed: `getEndTime()` on `ScanFileResultV3`, `ScanFileResultWithComplianceV3` and `IScanFileResultV3` returns `Optional<OffsetDateTime>`. It is empty while a file's scan is pending or running.

### Minor Changes

- [#157](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/pull/157) [`d37491a`](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/d37491ab00c33150962e5e4cbc2a92add8d11e8d) Thanks [@hiddenlayer-opensource-exporter](https://github.com/apps/hiddenlayer-opensource-exporter)! - Generated from the API specification
  
  - added: client.compliance.projects.list query parameter detection_count_start_at

- [#160](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/pull/160) [`1a94865`](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/1a9486578f9fbb71d9fafc9a63a38f23de4270c8) Thanks [@hiddenlayer-opensource-exporter](https://github.com/apps/hiddenlayer-opensource-exporter)! - Generated from the API specification
  
  - added: enum type RedTeamSessionNotMeasuredReason member CLIENT_TIMEOUT (beta)

### Patch Changes

- [#154](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/pull/154) [`8234422`](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/8234422c2dab616ede86864f274d7b22d59cd3f2) Thanks [@hiddenlayer-opensource-exporter](https://github.com/apps/hiddenlayer-opensource-exporter)! - Generated from the API specification

- [#156](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/pull/156) [`152fa81`](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/152fa818b0214d11cb5ce23df9c230e99ec33423) Thanks [@hiddenlayer-opensource-exporter](https://github.com/apps/hiddenlayer-opensource-exporter)! - Generated from the API specification

- [#158](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/pull/158) [`5b60a8c`](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/5b60a8c34dafb4d0d720f027d6ae02caf8bcbf66) Thanks [@hiddenlayer-opensource-exporter](https://github.com/apps/hiddenlayer-opensource-exporter)! - Generator updates
  
  - generator: fernapi/fern-java-sdk 4.38.1 → 4.38.9

- [#159](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/pull/159) [`a2bf6b4`](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/a2bf6b4a49e8f72b381d201679249fc4055c784b) Thanks [@hiddenlayer-opensource-exporter](https://github.com/apps/hiddenlayer-opensource-exporter)! - Generated from the API specification

- [#164](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/pull/164) [`5bbe2d8`](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/5bbe2d8ddd1393aa1e8dbcb8c7ffdf577ba059ee) Thanks [@hiddenlayer-opensource-exporter](https://github.com/apps/hiddenlayer-opensource-exporter)! - Generator updates
  
  - generator: fernapi/fern-java-sdk 4.38.9 → 4.38.11

- [#166](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/pull/166) [`cadebf6`](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/cadebf6637b785acb7ec4c3e77fa72ce20c381c6) Thanks [@hiddenlayer-opensource-exporter](https://github.com/apps/hiddenlayer-opensource-exporter)! - Generated from the API specification

- [#165](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/pull/165) [`5b74e95`](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/5b74e95d76fefc033a6a74f2168440e0b0abf9a0) Thanks [@hl-dbohling](https://github.com/hl-dbohling)! - `client.oauth2().token(...)` returns an access token whatever credentials the client was built with
  
  - fixed: `client.oauth2().token(...)` no longer sends the client's own token. On a client built with a client ID and secret, or with a token, it used to fail with 401 `invalid_client`, the README's example included.

## 3.0.0

### Major Changes

- [#152](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/pull/152) [`8a924e8`](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/8a924e8055a67a0569644820287be90d6ae275cd) Thanks [@hl-dbohling](https://github.com/hl-dbohling)! - Generate the SDK with Fern. The Maven coordinate `com.hiddenlayer.api:hiddenlayer-java`, Java 8 support, the environment variables and the model and community scanners stay; the `hiddenlayer-java-core` and `hiddenlayer-java-client-okhttp` artifacts are folded into `hiddenlayer-java`, a client is built with `new HiddenLayerClientBuilder()` in place of `HiddenLayerOkHttpClient`, request and response types move to new packages and are named after the API's schemas, path parameters become method arguments, errors are renamed, `scans.jobs.list` and `sensors.query` return pages, and every public API in the specification is now covered. [docs/BREAKING_CHANGES_v3.0.0.md](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/blob/main/docs/BREAKING_CHANGES_v3.0.0.md) lists every change.

## 2.5.0 (2026-09-11)

[Full diff](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/compare/v2.4.0...v2.5.0)

> 2.5.0 was tagged but never published to Maven Central: its publish was cancelled. These changes first reach Maven Central in 3.0.0.


### Features

* **governance:** add replace_active_policy param to rule set create ([#142](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/issues/142)) ([8ee1805](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/8ee1805c108063786bbb66a24a957ac138d65328))


### Bug Fixes

* **scans:** restore paginated scan helpers ([#144](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/issues/144)) ([b982194](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/b982194425df54210036772d1dec126e18140a32))
* **scans:** stop paginating file results on a blank next cursor ([#145](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/issues/145)) ([23a0f6e](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/23a0f6e51e3023214f3e74e77863e8d8f337028b))

## 2.4.0 (2026-09-08)

[Full diff](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/compare/v2.3.0...v2.4.0)


### Features

* **api:** api update ([d262d29](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/d262d29ddb5d5d5b082ade4ef2844377e18330c8))
* **assets:** add POST endpoint for v2 asset relationships ([9b7903a](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/9b7903a94413fda67d90c77d16fff99b7a84bd8a))
* **scans:** add scan summary and paginated file results endpoints ([#140](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/issues/140)) ([14a6ac2](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/14a6ac2c8d7c4adf660313c519121474640148c6))
* **runtime:** remove beta label from v2 endpoints ([3e4c0eb](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/3e4c0eb4bdb27a3366c76496efaeb9faae30e183))


### Bug Fixes

* **ci:** build release-please fork from source with forced emit ([#111](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/issues/111)) ([23a1efe](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/23a1efe951516e95c948320a2058886eb0f3625f))
* **ci:** run CI on all PRs, remove dead Stainless code ([#115](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/issues/115)) ([927039e](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/927039e21731dc91bc932014513dff9da744bd94))
* **ci:** use RELEASE_PLEASE_TOKEN for auto-approve ([#138](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/issues/138)) ([b570fa1](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/b570fa1ad2ead40aa55da2dc3de1b059fc462249))
* replace @BetaApi annotation patching with runtime beta warnings ([#108](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/issues/108)) ([71b9936](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/71b99364fb3e6d935453bb24975b37d0b8567d8e))
* **scans:** fetch scan results via summary polling and paginated file reads ([#141](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/issues/141)) ([f623072](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/f623072fc7ab4373040d4a85fabc6a980a077311))
* update US region API base URL to https://api.us.hiddenlayer.ai ([#139](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/issues/139)) ([3c9de8b](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/3c9de8b7a0b5c11ef457c5477cddcb57d59d084b))

## 2.3.0 (2026-06-24)

Full Changelog: [v2.2.0...v2.3.0](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/compare/v2.2.0...v2.3.0)

### Features

* **api:** api update ([817618c](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/817618c513dd189f661ea273f096f82ad42d0962))
* **api:** api update ([3770a9e](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/3770a9eb01db8a431721ec1d472976aabb672139))
* **api:** api update ([56b06c7](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/56b06c7067618f5da7543575155efe37b4599448))
* **api:** api update ([758d765](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/758d765d38a4b5c48a17c02a806be1924f1c8c0b))
* **api:** api update ([c084452](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/c084452c9744d98039f25df3c60889e0d5d4d332))


### Chores

* **internal:** codegen related update ([a48045e](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/a48045ec5cea83682219cc81704d9fd6c701143a))
* patch beta warnings [skip ci] ([4507ae5](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/4507ae5f5944a9fd2e4ab927d6332679e73cef5d))

## 2.2.0 (2026-05-07)

Full Changelog: [v2.1.0...v2.2.0](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/compare/v2.1.0...v2.2.0)

### Features

* **api:** Add Runtime Security evaluation endpoints for real-time request and response analysis ([3e7fb40](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/3e7fb40410b621fdb079a5bc4ed7be10c539ecca))
* **client:** Add streaming, configurable logging that works with any HTTP client ([1f5d136](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/1f5d136794d8495cf42fbb34b444c4e9fbdc29a4))
* **client:** Support proxy authentication ([094f035](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/094f035a8407581802b05aaa615a041179483085))
* **client:** Improve error response parsing for more informative error messages ([aac3509](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/aac35090ccbe4cc23d5640d5aae17a0c4819a413))
* **client:** Support setting custom request headers via environment variables ([31a6362](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/31a63624129bf5455a1b360aa0c17324552bc1af))


### Performance Improvements

* **client:** Reuse a single JSON object mapper instead of creating one per request ([dff07e2](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/dff07e2ff3e01a93e36535dc3d38fd05527d4428))


### Security

* **client:** Redact API key headers in debug logs ([4cf579f](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/4cf579f0e3366b31277ffce2bae155255dddd23c))

## 2.1.0 (2026-04-13)

Full Changelog: [v2.0.0...v2.1.0](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/compare/v2.0.0...v2.1.0)

### Features

* **api:** add runtime security evaluations endpoints ([0e22999](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/0e22999d92f3d32ff57750871d7af461e2e969ce))
* **api:** api update ([0a1385f](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/0a1385f633af3e2d1cc349b40e444b4caccfa977))
* **api:** api update ([c7b4e82](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/c7b4e827692405efa8e0cdc255bfb22468471894))
* **api:** api update ([f70e16c](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/f70e16c33ebda2037ae2f774aeca28dce8e58f36))
* **api:** api update ([266c32c](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/266c32cb791c4eeb57d6f9c2ba2fbbd6b1a85034))
* **api:** api update ([c6f3745](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/c6f3745981fdafbabdeb5185e92e20780b677822))
* **api:** api update ([0dd8865](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/0dd8865b12e88b8f1cb5bf3293e683cc45c9de22))
* **api:** api update ([49d14ed](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/49d14ed5207c03f6d1bdf8cf3350a25042dad382))
* **api:** api update ([4c56077](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/4c56077f07033ff3c3bd0ff82a7ab9c794207f30))
* **api:** api update ([b7cd998](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/b7cd9984fe1caaec3d029839585a2b9b37d3bcc0))
* **api:** api update ([1f8a527](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/1f8a527b7b292c87b1dd54bed58829d8a888ef70))
* **api:** api update ([2d27e54](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/2d27e548f8210efbfae78f41a94942e6bea7e2ed))
* **api:** api update ([1bd7499](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/1bd7499b277337b5e4392fd0611367051be04da1))
* **api:** api update ([065d3fb](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/065d3fb235663858d60574f0f4edef671d85312c))
* **api:** api update ([9e3182d](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/9e3182d7560e1398eec0535b0923b1426cb27694))
* **api:** api update ([976e9de](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/976e9dece5ccb56317afb6c1a4c1ffd9ecaa6125))
* **api:** api update ([bf72dee](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/bf72dee8007cb25565b56e0bfade36fca3ea159f))
* **api:** api update ([676fbfc](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/676fbfc0bf867f4db1c19e498679044129f60d18))
* **api:** api update ([52ac40c](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/52ac40c60c0a83256edcd5f254609947ed324471))
* **api:** api update ([efc2a71](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/efc2a716c2dc6fae2f173efaf1ace3ff4580ca4a))
* **api:** finalize runtime security endpoints ([00ee91f](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/00ee91f0f7bbcae20097a60ae8f9153ba1b77226))
* **client:** add `HttpRequest#url()` method ([442bd9e](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/442bd9ec7c4c8d33edd39d843cb3783589c5c2ec))
* **client:** add connection pooling option ([57d5630](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/57d5630ff90f51b5605ffbc13768fbb976b62ee4))
* **client:** allow configuring dispatcher executor service ([339eaaa](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/339eaaa99f63252631ce390f6e9052f3ea780a99))
* **client:** send `X-Stainless-Kotlin-Version` header ([361a911](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/361a9119a057d4295745c59dc4838cf94672cad8))


### Bug Fixes

* add missing fields ([1e8e249](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/1e8e249d7079c515d5f586bb6416636634d38cea))
* **client/oauth:** send grant_type in the right location ([09151c4](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/09151c4fd8483fd0b126ff0858a7b6024d761bf1))
* **client:** allow updating header/query affecting fields in `toBuilder()` ([61bf203](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/61bf203a2935441205a5337a84195b48da563fc0))
* **client:** disallow coercion from float to int ([fce63d4](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/fce63d4ed544bf3e2da402e14a2fcf8e73e1dbd1))
* **client:** fully respect max retries ([0ac63fd](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/0ac63fd18431de3215e022887be382d895537e44))
* **client:** incorrect `Retry-After` parsing ([57da4b1](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/57da4b1a747e7b02c70aa183f4d97422ec2b427a))
* **client:** preserve time zone in lenient date-time parsing ([61a1f23](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/61a1f232cf61f59ea1430268bdaf83929fb59042))
* **client:** send retry count header for max retries 0 ([0ac63fd](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/0ac63fd18431de3215e022887be382d895537e44))
* date time deserialization leniency ([5c824bb](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/5c824bb17d35cea072ef9ba8cdc734442248fb6b))
* fix request delays for retrying to be more respectful of high requested delays ([b2233ab](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/b2233ab98e320e14b1900e00e269483ddcb127d8))
* set Accept header in more places ([3e9a969](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/3e9a969f2cee2583eb968da79f057d21f4f79bbf))


### Chores

* **ci:** skip lint on metadata-only changes ([3b91daf](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/3b91dafa0a5d7c4613fc1e2494b3dea0251e803e))
* **ci:** skip uploading artifacts on stainless-internal branches ([c8402b7](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/c8402b702e1c43870d29b967d1c6be52d7ee7417))
* **ci:** upgrade `actions/github-script` ([1781837](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/1781837302eea52a6cd93c1fd22368788cd4f0bc))
* **ci:** upgrade `actions/setup-java` ([0d79db0](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/0d79db0f35e87971795c1541ffbc19173d53bfd2))
* drop apache dependency ([5931039](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/593103991f2a109323ed5295362ee149c6c34401))
* **internal:** allow passing args to `./scripts/test` ([6918eca](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/6918eca3e7ace0091f37675e405d6e55a53af8f1))
* **internal:** bump palantir-java-format ([4b57e6f](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/4b57e6fa107dac73eadc0172a497542535289a85))
* **internal:** clean up maven repo artifact script and add html documentation to repo root ([4f2296b](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/4f2296b64a8a5d023549076ff29f154527977213))
* **internal:** codegen related update ([f8fbcb6](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/f8fbcb6071fc09c9345ad463e23804f6c79459fb))
* **internal:** correct cache invalidation for `SKIP_MOCK_TESTS` ([4b7bda9](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/4b7bda9decf9074d6c8503b214054b7badcc809e))
* **internal:** depend on packages directly in example ([0ac63fd](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/0ac63fd18431de3215e022887be382d895537e44))
* **internal:** expand imports ([c66df94](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/c66df941eb0a70f127a4978051467443626d584c))
* **internal:** improve maven repo docs ([d94232c](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/d94232c8975ccd4580e1dc21ea586ce90814e9fe))
* **internal:** make `OkHttp` constructor internal ([4120b94](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/4120b940fb41e20cff25844371b7980be632945d))
* **internal:** remove mock server code ([be51bfa](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/be51bfa43c95d7a201bb83e793a078fc8a3df86c))
* **internal:** support uploading Maven repo artifacts to stainless package server ([3fe3d40](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/3fe3d40f57b5e590ab189dbb9ca6f8126fed7dd9))
* **internal:** tweak CI branches ([5357a21](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/5357a21381afcfc8b5569ecc340905af8139db24))
* **internal:** update `actions/checkout` version ([e32309b](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/e32309b5fdf2f9ccc26a487c239a55599ae7348b))
* **internal:** update `TestServerExtension` comment ([e6debee](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/e6debeeceb1fec3df2142af2fc2bfb7afafe3f42))
* **internal:** update gitignore ([542786c](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/542786c2dbc5f41d9f33d6ec091f91272d1d8749))
* **internal:** update maven repo doc to include authentication ([767f85f](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/767f85f1ae99b3cbb3bd0274b2572c2c5656c543))
* **internal:** update retry delay tests ([71c894b](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/71c894b5191c97b048320e38318a0f0089098a1c))
* **internal:** upgrade AssertJ ([4be50f0](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/4be50f087525b9095e23104352febf89ab6642ea))
* make `Properties` more resilient to `null` ([64c230d](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/64c230dd92ab493fadebb5d7e1c818a48bcf087a))
* patch beta warnings [skip ci] ([9c447b5](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/9c447b529e060824c2c7fc68dfd53486438598a2))
* patch beta warnings [skip ci] ([4ab55f7](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/4ab55f7e5cfc2532e1cae1ad4d703cfb668bcd3f))
* patch beta warnings [skip ci] ([c772ac2](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/c772ac2634991f0dfe0de2395e5ef13fdea0d4e4))
* patch beta warnings [skip ci] ([d97a6a4](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/d97a6a4a9e1b20090fa9a907000373c6ffd524e7))
* run formatter after beta warning patching ([5769301](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/57693018d1e9c42cfa27725977dd3339fbef1190))
* test on Jackson 2.14.0 to avoid encountering FasterXML/jackson-databind[#3240](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/issues/3240) in tests ([5c824bb](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/5c824bb17d35cea072ef9ba8cdc734442248fb6b))
* **tests:** bump steady to v0.19.4 ([bced42f](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/bced42fd9190d420e5c163f630ab0ac874daadb4))
* update mock server docs ([6d5f36b](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/6d5f36b14403233ab7e0965d9b1b462ee4e1501f))


### Documentation

* add more examples ([03294ab](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/03294ab6f0d85ff9fa45819e843b9598c63f4fcb))
* **readme:** add Beta APIs section ([21613dd](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/21613dda68dfb5d8b6c207286b96031933363ee5))


### Refactors

* **client:** handling of absent pagination total ([6768f4b](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/6768f4b65a78f7550493204a018ace0db0257f84))
* simplify beta patcher to interface annotations only ([#105](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/issues/105)) ([0def4e7](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/0def4e7c053dd53a97ec1117ad7b71b5eab48b54))

## 2.0.0 (2025-12-05)

Full Changelog: [v1.1.0...v2.0.0](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/compare/v1.1.0...v2.0.0)

### Features

* **api:** api update ([1dab531](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/1dab53161c9a7a27dbc8f6bf9ab96f4dc956c916))
* **api:** api update ([0a0f80f](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/0a0f80f7238639557a5fb586e65371a753f03c32))
* **api:** api update ([c2dfd94](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/c2dfd94ac20854b063eb22eafc0fc1d7e56d78a0))
* **api:** api update ([8475858](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/847585894a13fff1ef9f174de084e368773431f5))
* **api:** api update ([9fc8083](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/9fc808388bc4f2a4859f7d71fa01e55a3c868e59))


### Bug Fixes

* **client:** cancel okhttp call when future cancelled ([ecc144a](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/ecc144aa232ef6889979a42ad0e5565124f0e7b2))
* **client:** multi-value header serialization ([3acc753](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/3acc75329168576f87aa128758dc30246ee91ba8))


### Documentation

* remove `$` for better copy-pasteabality ([9eacae5](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/9eacae5c7383354a535e27c5c1c78a1270ac154f))

## 1.1.0 (2025-11-03)

Full Changelog: [v1.0.0...v1.1.0](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/compare/v1.0.0...v1.1.0)

### Features

* **api:** api update ([32a8ff1](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/32a8ff1834548c53033f2278d62f66cf5597eeec))
* **api:** api update ([781155c](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/781155c1b3697f7348921e114925b589fb8c8dd9))
* **api:** api update ([95f3619](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/95f3619fd35a9e72e4639fcc1622559ca3e8545a))
* **api:** api update ([6654d38](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/6654d38018691c4b7f12ee978be54e41810e88b2))
* **api:** api update ([64914cb](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/64914cb426417f1465987f6de4b4e50eea8d2f91))
* **api:** api update ([6af3320](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/6af3320bff4af54e72c57ba98bcd300e09d46984))
* **api:** api update ([d8ca8cb](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/d8ca8cb6db4252b8ddbee6e8a92e80593ff1cc9f))
* **api:** api update ([bacd1de](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/bacd1de3bee5148867f8309232d35490b5c76dfa))
* **api:** api update ([9b6590e](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/9b6590eb3cbf941e4e0ac3a12715d4c240c88ced))
* **api:** manual updates ([fc05f3f](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/fc05f3f4ee9a4bbe74e9df2e7c9ca017da4d3d69))
* **api:** restore ScanReport ([0271b7b](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/0271b7b216500c72da0fdfcd0b3d7a30a055eb28))


### Bug Fixes

* fixes build errors due to OpenAPI elements that define the same enum wi… ([#8](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/issues/8)) ([1d21622](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/1d216226ea41e988eb4f9b2071f225a22e322172))
* fixes build errors due to OpenAPI elements that define the same enum wi… ([#99](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/issues/99)) ([6629692](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/662969271720d2ce34cac18bc7f107bcce4baede))

## 1.0.0 (2025-10-01)

Full Changelog: [v1.0.0-alpha.1...v1.0.0](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/compare/v1.0.0-alpha.1...v1.0.0)

### Features

* **api:** manual updates ([f26bbb9](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/f26bbb9a1f1b94a055e75ae90189c1041c88e3f2))
* **api:** manual updates ([03be4d2](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/03be4d2171ff33c895ebae6a161d1c1cac2a6cee))

## 1.0.0-alpha.1 (2025-10-01)

Full Changelog: [v0.1.0-alpha.4...v1.0.0-alpha.1](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/compare/v0.1.0-alpha.4...v1.0.0-alpha.1)

### Features

* **api:** add Interactions endpoint ([82d229d](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/82d229d32ac491ef937284a14b68da6d74305836))
* **api:** add models for Interactions ([c997dc6](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/c997dc6776537f58b851cc05b1538e8c4e9f4335))
* **api:** additional Interactions models ([edac97a](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/edac97a4e8216da5e6d053fbf87994377df02cd6))
* **api:** api update ([18bef78](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/18bef785d958705f28490660187a8a2882100037))
* **api:** api update ([b72f50c](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/b72f50ccda1e5a519c2aeed4ec70c83bd28a535e))
* **api:** api update ([46fffb2](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/46fffb206ca3e25fab5583fc520c33a4d1729e83))
* **api:** api update ([e52b108](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/e52b10875eb3164d41025b09e4bbdecfb28cc58d))
* **api:** api update ([5e4b265](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/5e4b26532009f62f44ec8c4eb7803e3918dac8ef))
* **api:** api update ([09e744d](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/09e744d844a58703ab79bcfd7d1725b2fff74eb5))
* **api:** api update ([004352b](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/004352b2d1c002a892584151a9e7396f71b03e21))
* **api:** api update ([6bc0f3f](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/6bc0f3f48604f091f41bd9f56ad592e9c221e85d))
* **api:** api update ([ab0f186](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/ab0f186d57ad87971ec4c205598c84cf42a940a0))
* **api:** manual updates ([5077a3f](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/5077a3fae25bba32e4dba581ea2e05ff1deafa30))
* **api:** manual updates ([7e8363e](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/7e8363ec17785999d39f6535d7a232ff1a2ea808))
* **client:** expose sleeper option ([731da07](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/731da0797ef20f15369bb244b48d7be3016c62ab))


### Bug Fixes

* **api:** drop Interactions Project model ([c126780](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/c12678005cdb0187a2ce2277aafb1f581d522cef))
* **api:** ensure correct HiddenLayer branding ([430fc1b](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/430fc1b311a64c32d94201161d9f04826f1581a7))
* **api:** properly namespace Interactions models ([399f844](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/399f844d39d3365402bad0556e19986d760e042a))
* **api:** remove all Interactions models ([a01d80e](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/a01d80e06078a770fc5b5220d3e34a9166e10d4f))
* **api:** rename Interactions project model ([3fa85ef](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/3fa85ef9636627fdca044c445ffaca80a54fd46c))
* **api:** rename java reverse name to `com.hiddenlayer.api` ([bfe2e78](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/bfe2e786c6795dae6b7c575722d33fed78436ff4))
* **api:** set `default_env_prefix` to `HIDDENLAYER` in `client_settings` ([30d6495](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/30d64958e329025f17e1049a18b169177d451a82))
* **client:** deserialization of empty objects ([1139edb](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/1139edb13a26f1756082fb4395387a18fa3c049f))
* **client:** ensure single timer is created per client ([731da07](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/731da0797ef20f15369bb244b48d7be3016c62ab))
* **client:** incorrect `getPackageVersion` impl ([cafef84](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/cafef84b1a40942e0bf7acda5c74d16d23cff320))
* **docs:** update docs url ([0072852](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/007285265edd2e4f4d4afa54005e3da2d052a400))
* Fix OAuth2 authentication ([#96](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/issues/96)) ([eefc2b0](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/eefc2b0024702d8a83bd911208a2d6f0e611628f))


### Chores

* improve formatter performance ([79e9a93](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/79e9a93f98b58e0501bdd1e9d1cc5b30f647ee80))
* update SDK settings ([d2c189a](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/d2c189a08e4e421b751dfca2651f23fdf255aaa7))
* update SDK settings ([64fdcae](https://github.com/hiddenlayerai/hiddenlayer-sdk-java/commit/64fdcae618602e8a1d2e5fcb877ba155dd8a8e5a))

## 0.1.0-alpha.4 (2025-09-15)

Full Changelog: [v0.1.0-alpha.3...v0.1.0-alpha.4](https://github.com/hiddenlayer-engineering/hiddenlayer-sdk-java/compare/v0.1.0-alpha.3...v0.1.0-alpha.4)

### Features

* **api:** add sarif route ([ae9aab0](https://github.com/hiddenlayer-engineering/hiddenlayer-sdk-java/commit/ae9aab0d77eac97ec3b1efc20f0b04077409330a))
* **api:** update tokenUrl ([d7052d2](https://github.com/hiddenlayer-engineering/hiddenlayer-sdk-java/commit/d7052d2d4f885f8976c4ccd60879bb656c826559))


### Chores

* improve formatter performance ([3df6211](https://github.com/hiddenlayer-engineering/hiddenlayer-sdk-java/commit/3df6211645a81a088afc5f3162d9f87047601ace))
* **internal:** codegen related update ([bd9f5ea](https://github.com/hiddenlayer-engineering/hiddenlayer-sdk-java/commit/bd9f5eaa148f865331f3cf6c627036e218c934d9))
* **internal:** codegen related update ([ecafc5b](https://github.com/hiddenlayer-engineering/hiddenlayer-sdk-java/commit/ecafc5b590a6f5e51eaa479fe8ed7488c96ac3e8))

## 0.1.0-alpha.3 (2025-09-03)

Full Changelog: [v0.1.0-alpha.2...v0.1.0-alpha.3](https://github.com/hiddenlayer-engineering/hiddenlayer-sdk-java/compare/v0.1.0-alpha.2...v0.1.0-alpha.3)

### Bug Fixes

* **ci:** use java-version 21 for publish step ([9a96b5c](https://github.com/hiddenlayer-engineering/hiddenlayer-sdk-java/commit/9a96b5c5c7029c6a0a5bada976c7b9f6dbef43ac))

## 0.1.0-alpha.2 (2025-09-02)

Full Changelog: [v0.1.0-alpha.1...v0.1.0-alpha.2](https://github.com/hiddenlayer-engineering/hiddenlayer-sdk-java/compare/v0.1.0-alpha.1...v0.1.0-alpha.2)

### Features

* **api:** api update ([23d93db](https://github.com/hiddenlayer-engineering/hiddenlayer-sdk-java/commit/23d93db2d8d3c3db8fffb93af5e846be9609367e))

## 0.1.0-alpha.1 (2025-08-26)

Full Changelog: [v0.0.1-alpha.1...v0.1.0-alpha.1](https://github.com/hiddenlayer-engineering/hiddenlayer-sdk-java/compare/v0.0.1-alpha.1...v0.1.0-alpha.1)

### Features

* **api:** api update ([1d54e47](https://github.com/hiddenlayer-engineering/hiddenlayer-sdk-java/commit/1d54e474bd58500cadbbb5ddedc33e3caf60e029))

## 0.0.1-alpha.1 (2025-08-26)

Full Changelog: [v0.0.1-alpha.0...v0.0.1-alpha.1](https://github.com/hiddenlayer-engineering/hiddenlayer-sdk-java/compare/v0.0.1-alpha.0...v0.0.1-alpha.1)

### Chores

* sync repo ([b7db297](https://github.com/hiddenlayer-engineering/hiddenlayer-sdk-java/commit/b7db2974b45d8b6989755220d6bc67b0f6fb31fc))
* update SDK settings ([9d9842c](https://github.com/hiddenlayer-engineering/hiddenlayer-sdk-java/commit/9d9842c5ebc0c3d3ced91a959cf0fcebb7bae6c8))
