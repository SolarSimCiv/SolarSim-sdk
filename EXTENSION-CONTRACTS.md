# SolarSim Modding SDK extension contracts

Status: **v0.2.0 foundation; reference helpers published in SDK 0.1.1.** This document
defines the contract for new extension points. It does not imply every
runtime system already implements these contracts. From snapshot4
every game loader calls `ApiCompatibility.refusal` before a mod
starts, and a mod that fails to start is cleaned up like one that is switched off.

## 1. Identity, ownership and extension lifecycle

- The exported SDK Java API (`net.notaglitch.solarsim.api`), documented
  manifest/data schemas and documented wire/state formats are the extension
  surface. Game implementation classes, private internals, reflection hooks,
  indexes and ordinal values are not stable APIs.
- Each extension point must document its stable namespaced ID, contract
  revision, input/output type, platform support, side/authority, registration
  window, dependencies, cancellation/replacement behavior and cleanup.
  Content IDs use validated `namespace:path` strings; never persist
  a list index, ordinal, display name or object address as identity.
- A mod owns its manifest namespace; `solarsim` is reserved for the base
  game. A normal registration may neither overwrite another namespace
  nor duplicate an existing ID, even in its own namespace. The host
  exposes an owner-scoped registry (reference facade: `OwnedRegistry`).
  Values must match the registered ID and be validated before publication.
  Lookups may read other namespaces; returned collections are snapshots.
- Replacing/patching an existing entry is a separate explicit operation,
  declared by the mod and granted by the host. It must identify the
  target, expected contract revision, operation and conflict policy.
  The SDK supplies a platform-neutral `ExtensionPoint` descriptor for exact revision, schema IDs, scope, phase, supported operations and capability checks. No automatic replacement through ordinary registration, and no implicit
  privilege from a signed archive. The first replacement API, `SimulationHandle.replace`, is available from snapshot3.
- Resolve dependencies first, reject duplicate mod IDs, incompatible
  required dependencies and cycles before any entrypoint runs.
  Order independent extensions by stable namespaced ID, never
  filesystem order. Missing optional dependencies may disable only
  integrations that require them. Validate declared ranges rather than
  silently interpreting malformed versions.
- Lifecycle: verify archive and preflight compatibility, stage validated
  registration during load, activate only after successful initialization,
  run within the documented thread/context, disable before unload, and
  release listeners, scheduled jobs, UI, assets, network handlers and
  other owned state. If activation fails, rollback staged registrations
  and report a reason; do not partially enable the mod.
- Client extensions own UI, presentation and input; gameplay mutations are
  authoritative on the singleplayer simulation, host or dedicated server.
  Shared contracts are deterministic. The host checks capability grants
  and limits on each privileged operation; unsupported capabilities fail
  explicitly. These are required host invariants, not claims of existing
  cross-platform implementation.

## 2. Version and compatibility policy

- SDK artifact version: `<API version>-<game version>`, such as `0.3.0-0.9.0` (release tag may have a
  leading v). API runtime version: plain `MAJOR.MINOR.PATCH`, independent
  of game version and artifact version. The game has its own numeric
  revision and multiplayer protocol. A mod version and save schema
  version are likewise independent.
- Before 1.0, a minor increment is a new compatibility line; a patch
  within the line is backward-compatible. A 0.2 runtime does not
  automatically support 0.1. Game 0.9.0 runs 0.1, 0.2 and 0.3: 0.1.2 and 0.2.0 stay in
  `ApiCompatibility.IMPLEMENTED` as long as the baseline tests pass. Starting at 1.0, a major increment is the
  breaking boundary; minor/patch upgrades preserve the contract.
- An implemented API version accepts requests on its compatible line
  no newer than itself. Older lines are usable only if the host explicitly
  declares and tests an adapter. No implicit forward compatibility,
  no parsing an artifact suffix as an API version. Game minima compare
  numeric revisions, e.g. c8.10 follows c8.9; a minimum game version is
  not a guarantee of protocol, platform or capability compatibility.
- Existing manifests that omit API/minimum game fields are permanently
  interpreted as 0.1.0 and 0.8.8c8.6, not the latest runtime. Preserve
  the released constructor and method signatures. New manifests
  should explicitly declare API version, minimum game, platform IDs,
  side and required capabilities.
- `ApiCompatibility.check` is a pure shared preflight for API versions,
  minimum game, platform, side and granted capabilities. The game uses its
  `refusal` form, which gives the reason in words. It does not grant privileges,
  verify a signature, resolve dependencies or authorize executable code.
- Keep documented compatible signatures and behaviors. Add new default
  interface methods or separate extension interfaces rather than adding
  abstract methods to an existing interface. Do not remove/rename
  members, narrow visibility, change return/parameter types, repurpose
  stable IDs or change enum/record meaning within a compatible release.
  Deprecate and document replacements before removal in a breaking line.
  An additive change still needs behavioral and compatibility tests.
- The ABI regression test checks released public/protected class, member,
  constructor and abstract-method descriptors against the published SDKs
  for c8.6 and snapshots 1 to 3. It catches signature
  changes, not all behavioral or binary-compatibility edge cases.
  Add behavioral fixtures for each supported old mod/API and
  platform; keep any intentional breaking baseline separate and
  explain the migration in release notes. Never regenerate a baseline
  from code under test simply to make CI pass.

Baseline provenance: official published
`solarsim-api-0.1.0-0.8.8c8.6.jar`, SHA-256
`9c4038fc21fa647e96699bfb9d79957ee7a66bc90fbb71a134047582e41cb840`,
verified against the CDN SHA256SUMS-SDK before generating
`solarsim-api/src/test/resources/api-baseline-0.1.0.txt`.


## 3. State and migration contract

- Persist stable namespaced IDs and mod-owned payloads. Separate mod
  configuration, per-world state and authoritative shared state, with
  independent schema numbers starting at 0 for explicitly imported
  unversioned legacy data. Do not infer a schema from a mod version.
- State envelopes contain an integer schema and a JSON object payload.
  Upgrade one revision at a time through named, tested migration steps
  (source schema -> source + 1); preserve fields not intentionally
  removed. A migration works on detached data, not live game state;
  no network calls, global mutation or cross-mod writes.
- Validate a complete migration path before applying steps, validate
  each result, and commit the final payload only after success. Back
  up original save data and use host-controlled atomic persistence;
  on failure keep the original, report the failed migration, and
  prevent the incompatible extension from activating on that save.
- Reject newer schemas and missing steps. A reinstall or downgrade
  never silently erases, reinterprets or rewrites newer data. Retain
  inactive/missing mod state until explicit user removal; unresolved
  registry IDs must not silently become vanilla content.
- Migration is server-authoritative for multiplayer world state. Client
  visual/config migrations remain client-scoped; never accept arbitrary
  client migrations as gameplay state.
- Reference helper `StateMigration` provides a pure envelope and
  sequential migration pipeline. It does not write files, mutate
  existing world saves, automatically migrate legacy blobs or handle
  multi-mod atomic commits. Host wiring and game-level migrations
  remain implementation milestones.

## 4. Acceptance and enforcement

- Contract definition and SDK reference helpers: version preflight,
  owner-scoped registration, save envelopes/migration, legacy default
  handling and released API baseline tests.
- Runtime implementation gates: wire preflight and registry facades into
  every loader (including native targets as capabilities permit);
  implement lifecycle rollback, dependency ordering, explicit patch
  authorization and durable save migration/backup; test in actual
  gameplay. Do not mark those separate milestones complete merely
  because definitions exist.
- Build and test with development versions; no released Maven or CDN
  artifacts are replaced until owner-approved release with game CI,
  compatibility validation, and updated release notes.

