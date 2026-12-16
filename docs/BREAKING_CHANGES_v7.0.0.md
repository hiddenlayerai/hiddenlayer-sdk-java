# Breaking API Changes: v6.x → v7.0.0

v7.0.0 follows changes to the API specification. The client, the scanners and every method keep their names and their places on the client. What changes: the two enum types of a Runtime evaluation's outcome are replaced, triage uses the same threat level type, the compliance project, rule set and rule set settings methods take and return other types, a policy pack's settings have another type, and the scan upload request's builder starts with another field. `BLOCK` handling changes too: see [Runtime evaluation](#runtime-evaluation). v7.0.0 also adds new APIs.

## Contents

1. [Runtime evaluation](#runtime-evaluation)
2. [Triage](#triage)
3. [Compliance projects](#compliance-projects)
4. [Compliance rule sets](#compliance-rule-sets)
5. [Rule set settings](#rule-set-settings)
6. [Policy packs](#policy-packs)
7. [Scan uploads](#scan-uploads)
8. [Building response types](#building-response-types)
9. [Errors](#errors)
10. [Removed types](#removed-types)
11. [Deprecated and no longer beta](#deprecated-and-no-longer-beta)
12. [New APIs](#new-apis)
13. [Migration checklist](#migration-checklist)

## Runtime evaluation

Two types of the `client.runtime().evaluateInteraction(...)` response are replaced. Both new types are in `com.hiddenlayer.api.types`, like the ones they replace, and their members and wire values are unchanged:

| Getter | v6.x | v7.0.0 | Members |
|---|---|---|---|
| `InteractionEvaluationOutcome.getAction()` | `InteractionEvaluationOutcomeAction` | `RuntimeAction` | `NONE`, `DETECT`, `BLOCK`, `REDACT` |
| `InteractionEvaluationDetection.getRiskLevel()` | `TriageSeverity` | `ThreatLevel` | `LOW`, `MEDIUM`, `HIGH`, `CRITICAL` |

Their `Value` enums and `Visitor` interfaces move with them, such as `InteractionEvaluationOutcomeAction.Value.BLOCK` to `RuntimeAction.Value.BLOCK`. `InteractionEvaluationOutcome.getThreatLevel()` still returns a `HighestSeverity`.

```java
// v6.x
import com.hiddenlayer.api.types.InteractionEvaluationOutcomeAction;
import com.hiddenlayer.api.types.TriageSeverity;

InteractionEvaluationOutcome outcome = client.runtime().evaluateInteraction(request).getOutcome();
if (InteractionEvaluationOutcomeAction.BLOCK.equals(outcome.getAction())) { ... }
for (InteractionEvaluationDetection detection : outcome.getDetections()) {
    if (TriageSeverity.CRITICAL.equals(detection.getRiskLevel())) { ... }
}

// v7.0.0
import com.hiddenlayer.api.types.RuntimeAction;
import com.hiddenlayer.api.types.ThreatLevel;

InteractionEvaluationOutcome outcome = client.runtime().evaluateInteraction(request).getOutcome();
if (RuntimeAction.BLOCK.equals(outcome.getAction())) { ... }
for (InteractionEvaluationDetection detection : outcome.getDetections()) {
    if (ThreatLevel.CRITICAL.equals(detection.getRiskLevel())) { ... }
}
```

The v7.0.0 API documentation describes `BLOCK` differently from v6.x: `getEffectiveInteraction()` is the interaction unchanged, not a replacement response, so stop the interaction instead of forwarding it.

## Triage

Triage is in beta. `TriageSeverity` is removed, and `ThreatLevel`, with the same members and wire values, takes its place:

- `getSeverity()` on `TriageIssue`, `TriageIssueDetail` and `TriageSeverityCount` returns a `ThreatLevel`.
- `ListIssuesRequest.builder().severity(...)` takes a `ThreatLevel` or a list of them.
- `TriageIssuePatchSeverity.builder().severity(...)` takes an `Object`, as in v6.x: pass a `ThreatLevel` where you passed a `TriageSeverity`.

```java
// v6.x
ListIssuesRequest request = ListIssuesRequest.builder().severity(TriageSeverity.CRITICAL).build();

// v7.0.0
ListIssuesRequest request = ListIssuesRequest.builder().severity(ThreatLevel.CRITICAL).build();
```

## Compliance projects

`client.compliance().projects().get(...)` returns a `GetProjectItem` where it returned a `GetProjectsResponse`, which is removed. `projects().list()` already returned `GetProjectItem`s, so the changes to `GetProjectItem` reach it too:

| Getter | v6.x | v7.0.0 |
|---|---|---|
| `getProjectAlias()` | `Optional<String>` | `String` |
| `getEscalationDetails()` | `Optional<ProjectDetailsEscalationDetails>` | `ProjectDetailsEscalationDetails` |
| `getRiskLevel()` | `Optional<ProjectDetailsRiskLevel>` | `Optional<ProjectRiskLevel>` |
| `getIsDefault()` | on `GetProjectsResponse` only | `boolean` |
| `getTags()`, `getAssets()` | `Optional<...>` | removed |

```java
// v6.x
GetProjectsResponse project = client.compliance().projects().get(projectId);
String alias = project.getProjectAlias().orElse(null);

// v7.0.0
GetProjectItem project = client.compliance().projects().get(projectId);
String alias = project.getProjectAlias();
```

`projects().delete(...)` returns a `Map<String, Object>` where it returned nothing, and on the asynchronous client a `CompletableFuture<Map<String, Object>>` where it returned a `CompletableFuture<Void>`. The rule set and settings methods below that returned nothing now return the types in their tables, and on the asynchronous client a `CompletableFuture` of them.

`CreateProjectsRequest` and `UpdateProjectsRequest` no longer take `tags` or `assets`, and `riskLevel` takes a `ProjectRiskLevel`, with the members `LOW`, `MEDIUM` and `HIGH`, where it took the union `ProjectDetailsRiskLevel`. Their builders gain `isDefault`, and `createdBy` and `modifiedBy` no longer take a `Nullable`. The builders are not staged, so no field has to come first.

```java
// v6.x
CreateProjectsRequest request = CreateProjectsRequest.builder()
    .name("Production")
    .projectAlias("production")
    .riskLevel(ProjectDetailsRiskLevel.of(ProjectDetailsRiskLevelZero.HIGH))
    .build();

// v7.0.0
CreateProjectsRequest request = CreateProjectsRequest.builder()
    .name("Production")
    .projectAlias("production")
    .riskLevel(ProjectRiskLevel.HIGH)
    .build();
```

`ListProjectsRequest` no longer takes `q`. It gains the filters `alias` (`ListProjectsRequestAlias`, with `eq` and `contains`) and `riskLevel` (`ListProjectsRequestRiskLevel`, with `eq` and `in`). Its `limit` is an `Integer`, as in v6.x.

## Compliance rule sets

`client.compliance().ruleSets()`:

| Method | v6.x | v7.0.0 |
|---|---|---|
| `create` | `(RuleSetDetails)` → `GetRuleSetItem` | `(RuleSetRequest)` → `RuleSetId` |
| `update` | `(String, RuleSetDetails)` → nothing | `(String, RuleSetRequest)` → `RuleSetId` |
| `delete` | `(String)` → nothing | `(String)` → `Map<String, Object>` |

`RuleSetRequest` holds what a client sets: `name`, and the optional `description`, `tags` and `establishAsBaseline`. The fields the server sets, `createdAt`, `createdBy`, `modifiedAt`, `modifiedBy`, `isEditable` and `isEstablished`, are not in it. `description` is no longer required, so the builder goes from `name` to the optional fields. `UpdateRuleSetsRequest.builder().body(...)` takes a `RuleSetRequest` too.

`RuleSetId` has only `getRuleSetId()`, an `Optional<String>` as on `GetRuleSetItem`. To read the rule set `create` made, call `ruleSets().get(...)`.

```java
// v6.x
GetRuleSetItem ruleSet = client.compliance().ruleSets().create(RuleSetDetails.builder()
    .name("Production")
    .description("Rules for production models")
    .build());
String ruleSetId = ruleSet.getRuleSetId().get();

// v7.0.0
RuleSetId ruleSet = client.compliance().ruleSets().create(RuleSetRequest.builder()
    .name("Production")
    .description("Rules for production models")
    .build());
String ruleSetId = ruleSet.getRuleSetId().get();
```

On `GetRuleSetItem`, which `get` and `list` return, `getTags()` returns a `Map<String, String>` and `getSettings()` a `List<RuleSetSettingsIdCollectionSettingsItem>`, where both returned an `Optional`. `RuleSetDetails.getTags()` changes the same way. `ListRuleSetsRequest` no longer takes `q`.

## Rule set settings

`client.compliance().ruleSets().settings()`:

| Method | v6.x returns | v7.0.0 returns |
|---|---|---|
| `create` | `SettingsId` | `UpsertRuleSetSettingsResult`, with `getRuleSetId()` and `getSettingsId()` |
| `update` | nothing | `UpsertRuleSetSettingsResult` |
| `delete` | nothing | `Map<String, Object>` |

`UpdateSettingsRequest` sends `If-Unmodified-Since` in place of `If-Match`: `ifMatch(...)`, which took an entity tag, is replaced by `ifUnmodifiedSince(...)`, which takes an HTTP date. `GetSettingsRequest` gains `ifNoneMatch(...)`.

`settings().update(...)` throws a `ConflictError` on a 409, which the 7.0.0 documentation returns when `If-Unmodified-Since` isn't the settings' last modification time, where it threw a `PreconditionFailedError` on a 412: a `catch (PreconditionFailedError e)` still compiles but no longer catches anything. `ruleSets().delete(...)` throws a `ConflictError` on a 409, when a project uses the rule set, and no longer a `NotFoundError` on a 404: the documentation says a rule set ID that doesn't exist returns 200. `ruleSets().create(...)` no longer throws an `UnprocessableEntityError`: a 422 comes as a `HiddenLayerApiException`.

```java
// v6.x
client.compliance().ruleSets().settings().update(ruleSetId, settingsId, UpdateSettingsRequest.builder()
    .body(settings)
    .ifMatch(entityTag)
    .build());

// v7.0.0
client.compliance().ruleSets().settings().update(ruleSetId, settingsId, UpdateSettingsRequest.builder()
    .body(settings)
    .ifUnmodifiedSince(lastModified)
    .build());
```

`overlay(...)` on `ListSettingsRequest` and `GetSettingsRequest` takes a `SettingsOverlay`, with the members `DEFAULTS` and `CONSTRAINTS`, where it took a `String`:

```java
// v6.x
GetSettingsRequest request = GetSettingsRequest.builder().overlay("defaults").build();

// v7.0.0
GetSettingsRequest request = GetSettingsRequest.builder().overlay(SettingsOverlay.DEFAULTS).build();
```

## Policy packs

Policy packs were in beta in v6.x. `governance().policyPacks()` `create`, `get` and `update` return a `PolicyPack` whose `getSettings()` is a `List<SettingsDetails>` where it was a `List<SettingsDetailsWithSchema>`. `SettingsDetails` has `getSettingsId()`, `getCategory()` and `getSettings()`, and no `getJsonSchema()`.

## Scan uploads

`model_name` and `model_version` of `client.scans().upload().start(...)` are optional. `MultiFileUploadRequestV3.getModelName()` and `getModelVersion()` return an `Optional<String>`, and the builder starts with `requestingEntity`, the one field still required. Code that set the model version and name first no longer compiles: set them after `requestingEntity`.

```java
// v6.x
MultiFileUploadRequestV3 request = MultiFileUploadRequestV3.builder()
    .modelVersion("1")
    .modelName("resnet50")
    .requestingEntity("ci-pipeline")
    .build();

// v7.0.0
MultiFileUploadRequestV3 request = MultiFileUploadRequestV3.builder()
    .requestingEntity("ci-pipeline")
    .modelVersion("1")
    .modelName("resnet50")
    .build();
```

The model scanners build this request themselves, so `modelScanner()` and `AsyncModelScanner` need no change.

## Building response types

Code that builds response types, such as tests, changes with the fields above, and with fields that became required:

- `InteractionEvaluationOutcome.builder().action(...)` takes a `RuntimeAction`, and `riskLevel(...)` on the `InteractionEvaluationDetection` builder a `ThreatLevel`.
- `InteractionEvaluationProjectContext` gains the field `policyPackId`, a `String`, required right after `projectId`.
- `GetProjectItem.builder()` starts with `projectAlias`, then `escalationDetails`, `monitorMode` and `isDefault`.
- `SsoIntegrationSamlV2` gains the field `requestSigning`, an `SsoIntegrationRequestSigning`, required right after `serviceProvider`.
- On `GetRuleSetItem` and `RuleSetDetails`, set tags with `tags(key, value)` or `putAllTags(map)`, and on `GetRuleSetItem` and `RuleSetSettingsIdCollection`, settings with `addSettings(...)` or `addAllSettings(...)`, in place of the `Optional` setters.
- `TriageIssue`, `TriageIssueDetail` and `TriageSeverityCount` take a `ThreatLevel` severity, and `PolicyPack` takes `SettingsDetails` settings.

## Errors

`ContentTooLargeError.body()` returns an `Object`, where it returned a `ProblemDetailsV2`. `evaluations().redTeamV2().create(...)` and `simulated(...)`, in beta, throw it.

## Removed types

Except `GetProjectsResponse`, these types were in `com.hiddenlayer.api.types`.

| Removed | Use |
|---|---|
| `InteractionEvaluationOutcomeAction` | `RuntimeAction` |
| `TriageSeverity` | `ThreatLevel` |
| `ProjectDetailsRiskLevel`, `ProjectDetailsRiskLevelZero` | `ProjectRiskLevel` |
| `com.hiddenlayer.api.resources.compliance.projects.types.GetProjectsResponse` | `GetProjectItem` |
| `AssetId`, `IsDefaultProject`, `IGetProjectItem`, `IIsDefaultProject`, `ITags`, `PreconditionFailedErrorBody` | none |

## Deprecated and no longer beta

The specification deprecates `interactions().analyze(...)` (`POST /detection/v1/interactions`) and `promptAnalyzer().create(...)` (`POST /api/v1/submit/prompt-analyzer`). The Java SDK doesn't mark them: they have no `@Deprecated` annotation and no Javadoc note, and calling them logs no warning. They work as before; avoid them in new code.

The governance policy pack methods, `governance().policyPacks()` `list`, `create`, `recommendations`, `get`, `update` and `delete`, and `governance().rulePacks().list()` are no longer beta, and calling them logs no beta warning.

## New APIs

v7.0.0 adds `client.detection()` (interactions, saved queries, interaction and session searches, and sessions), `client.reporting().runtimeSecurity()`, `compliance().projectSearches()` and `governance().detectionRules()`. [reference.md](../reference.md) lists each method.

## Migration checklist

- [ ] Replace `InteractionEvaluationOutcomeAction` with `RuntimeAction`, and `TriageSeverity` with `ThreatLevel`, in imports, comparisons, `Value` enums and `Visitor`s.
- [ ] Stop the interaction, rather than forwarding `getEffectiveInteraction()`, when the action is `BLOCK`.
- [ ] Read `projects().get(...)` as a `GetProjectItem`, and read `getProjectAlias()` and `getEscalationDetails()` without an `Optional`.
- [ ] Remove `tags`, `assets` and `q` from compliance project requests, and pass a `ProjectRiskLevel` to `riskLevel`.
- [ ] Pass a `RuleSetRequest` to `ruleSets().create(...)` and `update(...)`, and read a `RuleSetId` from them.
- [ ] Read `getTags()` and `getSettings()` on `GetRuleSetItem` without an `Optional`, and remove `q` from `ListRuleSetsRequest`.
- [ ] Read an `UpsertRuleSetSettingsResult` from `settings().create(...)`, replace `ifMatch` with `ifUnmodifiedSince`, and pass a `SettingsOverlay` to `overlay`.
- [ ] Catch `ConflictError` from `settings().update(...)` in place of `PreconditionFailedError`, and from `ruleSets().delete(...)` in place of `NotFoundError`. Catch a 422 from `ruleSets().create(...)` as a `HiddenLayerApiException`.
- [ ] Replace `SettingsDetailsWithSchema` with `SettingsDetails` where you read a policy pack's settings.
- [ ] Set `requestingEntity` first on `MultiFileUploadRequestV3.builder()`.
- [ ] On the asynchronous client, replace `CompletableFuture<Void>` with the new result types for the project, rule set and settings `delete` methods and the rule set and settings `update` methods.
- [ ] In code that builds response types, add the newly required builder stages.
