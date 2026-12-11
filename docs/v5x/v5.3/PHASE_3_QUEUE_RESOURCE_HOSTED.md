# Queue resource histories: opt-in parallel execution

Status: **both ordinary histories passed on GitHub at `60ad5a3a`. Final-source admission is open.**

[Run 43867140745, attempt 1](https://github.com/patricklfdm/GeneralSearchEngine/actions/runs/43867140745/attempts/1)
completed all six jobs successfully on `60ad5a3a776ac58b7d6ae69a33ed5dac9f34babd`,
including both downloaded replays and the aggregate. That run predates the
storage-owner and held-buffer validation changes.

The [manual workflow](../../../.github/workflows/v53-queue-resources.yml) exposes
the two existing source-bound queue qualifications as separate whole histories.
It is outside Required CI, has no push/PR/schedule trigger, uses no GCP identity
or cloud runner, and cannot close Phase 3. Adding this file does not authorize or
dispatch a run.

| Member | Exact producer | Independent scope |
| --- | --- | --- |
| `source-queue` | `source_queue_run`, profile `source-queue-64mib` | Six SOURCE caches, actual queue refusal and identical retry; eight exact negatives |
| `queue-completion` | `queue_completion_run`, profile `joint-queue-final-64mib` | Four additional SOURCE traces and seven held sends in the original joint activation, real refusal/retry, same-owner FINAL and stable BARRIER; fifteen exact negatives |

The [orchestrator](../../../scripts/v53/queue_resource_hosted.py) freezes one
source/classes/toolchain/dependency seed. Each member independently rebuilds and
must reproduce that seed's exact compiled bytes. Each complete history remains
indivisible; its authority, owner lifetimes and crash/control boundaries are not
split into jobs. There are six expanded jobs: one prepare, two execute, two
downloaded verify, and one aggregate. Independent members may run concurrently;
`fail-fast: false` preserves the other member if one fails. There is no retry or
small-profile fallback.

## Artifacts and admission

Every artifact name and archive manifest binds the exact workflow, full source
SHA, run ID, attempt and member. The planner always returns both members. Seeds
and originals use the existing bounded archive transport with streaming
inventories; symlinks, hardlinks, traversal, duplicate entries, substituted
contexts and changed original bytes reject.

The seed archive retains its 1 GiB bound. Raw transport permits each producer's
existing observation limit plus 1 GiB for immutable source/build metadata:
1.25 GiB for isolated SOURCE and 9 GiB for joint completion. These limits cover
copied evidence, not runtime resources. The per-file 256 MiB transport bound,
64 MiB runtime queue, 4 MiB chunks and all other protocol limits are unchanged.

Execution produces PARTIAL and retains the complete original even on failure.
A separate job downloads the exact attempt's seed/raw artifacts, checks original
provenance, invokes the owning physical reader on the unmodified original, and
then requires every exact negative reason. Its result also remains PARTIAL.
Collection success, an empty failure list, or a previous green attempt cannot
replace this replay.

The aggregate requires successful execute/verify job results and exactly both
verifier artifacts. It checks source/build/tools/reader pins, full profiles,
original/seed digests, distinct originals, exact results and all 23 negatives.
It rechecks earlier verifier bytes after the last member. Its successful result
is deliberately PARTIAL: `declaredQueueOriginalsReplayed=true` and
`workflowStagesReportedSuccessful=true` are separate from
`workflowExecutionAttested=false`, `combinedPeakResourcesQualified=false` and
`phase3Complete=false`.

All uploads retain evidence for 90 days, including failed-execution diagnostics.
Job summaries show source, run/attempt, member, pins and result. The existing
minute heartbeat remains active during prepare, execute and verify. Hosted jobs
use the platform's 360-minute maximum; it is not an experiment duration, new
runtime deadline or failover SLA.

## Relationship to final acceptance

The [supplemental resource set](PHASE_3_RESOURCE_COHORT.md) still requires both
original producers separately, alongside required-four, maximum-image and
capacity completion. The new workflow does not change the twelve-subset count
of 566 histories / 260 groups / 500 raw archives / 544 jobs.

An authorized final-source run and independent downloaded replay are still
required. Exact-attempt API observation and binding these supplemental workflow
artifacts into the final attested set remain open. Do not turn environment job
result strings or local synthetic transport contexts into GitHub execution
attestation. Independent component peaks must not be added together to claim a
combined byte maximum.

The [original development index](phase3-evidence/queue-hosted-development.json)
records the transport checks and the first local isolated SOURCE execution.

The local development transport check completed in 92.295 seconds: preparation
29.696 seconds, original execution 46.811 seconds, and downloaded original-first
replay 10.851 seconds. It used actual compiled classes, captured local JDK/Maven
binaries, frozen dependencies, a six-session original with 49 attempts, one real
capacity refusal and one successful identical retry. The original and all eight
exact negatives passed. Peak charged queue bytes were 61,771,102 within the
unchanged 67,108,864-byte bound. The aggregate then rejected the deliberately
incomplete set because joint completion was absent.

This was an explicitly local development context and source snapshot; it is not
a GitHub workflow result, a final-source cohort or execution of the full joint
experiment. The raw producer, seed, archives, downloaded replay and rejected
aggregate remain under `target/v53-queue-hosted/local-original/`.

## Local replay with the corrected reader

On December 11, both native JUnit histories ran once from a clean checkout of
`01ea0be3ff3445d82ef1a509cb0551ca8aee2ef4`. They shared a frozen build and
used separate workspaces. The isolated SOURCE history recorded 49 attempts
across six sessions, including one capacity refusal and a successful identical
retry. In the joint REMOVE history, seven sends occupied the queue and the eighth
was refused. Both storage observations belonged to `node-1`, with 62,141,613
queue bytes charged at each event. The history subsequently completed FINAL
and the stable BARRIER.

Separate verifier processes replayed the original bundles and rejected all
eight SOURCE and fifteen joint mutations for their expected reasons. Restoring
the seed and both originals from the D-drive backup reproduced both verifier
receipts byte for byte. The [local evidence index](phase3-evidence/local-queue-pair-01ea0be3.json)
records the build, archive and receipt hashes. The maximum-image run and
final-source hosted cohort have separate acceptance requirements.
