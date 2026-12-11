# Phase 3 workflow observations around original replay

Status: read-only entry implemented; final-source execution and Phase 3 closure
remain OPEN. Development tests use synthetic API responses, not hosted results.

The [workflow observer](../../../scripts/v53/phase3_workflow_cohort.py) fills the
execution-observation prerequisite left separate by the
[offline history cohort](PHASE_3_HISTORY_COHORT.md). It reads the same complete
twelve-subset seed index. Its selected source, workflow, branch/event, run and
attempt must match each original context; no search chooses a convenient green
run. A selected attempt must be the latest attempt of that explicitly selected
run. An earlier successful attempt cannot hide a newer failed or active rerun.

## Source and execution binding

Run from a clean checkout of the index's exact SHA. The entry checks full Git
source through the existing seed gate and reads the actual workflow bytes. A
closed parser recognizes the existing four-job graph: prepare, whole-history
execute matrix, downloaded verify matrix and aggregate. Matrix IDs come from
the owning artifact naming functions and complete source catalogues. Development
tests compare these with every actual hosted `plan` command.

The current twelve subsets expand to **544 selected Jobs** for **260 execution
groups**, representing **566 histories / 500 raw archives**. A group
remains indivisible; no lease, source, crash segment or measurement is split.
The five [supplemental resource originals](PHASE_3_RESOURCE_COHORT.md) are outside
these counts. The enclosing v4 entry also requires their independent replay and
[four supplemental workflows / 15 jobs](PHASE_3_RESOURCE_ATTESTATION.md).
The two maximum workflows add six jobs. The [offline execution handoff](PHASE_3_EXECUTION_HANDOFF.md)
derives the complete eighteen-workflow, 565-job plan without dispatching it.

For every selected job, the observer requires exact run/attempt/source/branch,
unique identity and name, completed success, and successful ordered shell and
artifact-upload steps from the source workflow. A green aggregate cannot hide
an omitted, duplicated, skipped or failed member. Composite setup internals and
platform post steps need not have fixed names. The source `needs` graph defines
dependencies; timestamps from different runners are retained telemetry, not a
new runtime deadline or cross-runner clock gate.

## Complete attempt collection

The collector uses only GitHub GET requests, through `gh api --hostname
github.com`. It reads the run, every attempt from 1 through the selected attempt,
and all job pages for each attempt. The 242-job joining-process attempt requires
three pages; the 106-job REMOVE attempt requires two. Page totals, page lengths,
job IDs and attempt identity must agree. Missing historical attempts, partial
reruns that reuse old jobs, truncated pages or changing run state reject.

All raw JSON responses are written exclusively to a new output directory before
semantic interpretation. An API inventory binds endpoint, hash and size. Each
collector reads the stored response pages back against that inventory before
returning. At the end of attested replay the entry repeats the check for both
history observations and both supplemental observations. It also checks each
saved receipt against the result returned by that collector. This catches a
missing or changed local response even if the later GitHub query succeeds.
Failed or cancelled selected attempts are retained and then rejected. A missing API
permission or network failure leaves a FAIL receipt and all fetched observations;
it never becomes a workflow success. Earlier failures and cancellations remain
listed even when the selected complete attempt succeeds. `priorAttemptsRequireReview`
stays true when earlier attempts exist; their original failed histories still
need review and are not replayed by this API observer.

The REST interfaces are GitHub's
[specific workflow run attempt](https://docs.github.com/en/rest/actions/workflow-runs#get-a-workflow-run-attempt)
and [attempt job listing](https://docs.github.com/en/rest/actions/workflow-jobs#list-jobs-for-a-workflow-run-attempt),
using 100 jobs per page. This implementation bounds collection to 100 attempts,
1,024 jobs per attempt, 16 MiB per response and 512 MiB of raw observations.
Exceeding a collection bound fails with retained evidence; it does not truncate
or change any protocol/resource limit. Nothing dispatches, cancels or retries
a workflow, changes repository settings or starts a cloud experiment.

```bash
python3 -B -u -m scripts.v53.phase3_workflow_cohort \
  --index target/v53-phase3-cohort/seed-set.json \
  --output target/v53-phase3-cohort/workflow-observation-01
```

A complete observation returns PARTIAL with `workflowExecutionAttested=true`,
`originalHistoriesReplayed=false`, `runtimeQualified=false` and
`phase3Complete=false`. This is an observation of the specified workflow stages,
not proof that a downloaded PASS receipt or arbitrary local archive is authentic.
Retain the original downloaded seed/raw artifacts for their owning replay gates.

## Observe, replay originals, observe again

The v4 [attested cohort entry](../../../scripts/v53/phase3_attested_cohort.py)
requires the twelve history subsets, all five supplemental resource originals
and both [maximum component originals](PHASE_3_MAXIMUM_ATTESTED_REPLAY.md).
The maximum pair cannot be omitted or substituted for the five supplemental slots.
All owning workflows, exact attempts and original bundles retain their existing
contracts; the twelve-subset catalogue and its counts are unchanged.

After host admission, the entry checks the four local indexes for one source
and the eighteen selected workflows for distinct run IDs. For each seed it
checks the manifest against the selected workflow, ref, event, run and attempt,
and compares the listed source and build hashes with the five supplemental
members' declarations. These checks need only file metadata and small JSON
files. A mismatch stops before the first GitHub request or archive scan.

The entry then observes the history and supplemental workflows, prechecks the supplemental
producers and binds their nine seed/raw bundles. It then observes and binds both
maximum components and validates their preparation. All source, build, toolchain
and dependency pins must match across the sets before any physical replay.
Each owning reader manifest must belong to the exact checkout; the two maximum
readers also require their existing identical reader pin.

Inside the maximum observer's before/after interval, the entry replays the twelve
history subsets, the five supplemental originals, then the two maximum originals.
This order prunes only successful temporary extractions of the earlier readers
before retaining the large maximum outputs. Failures keep their original files
and stop subsequent readers. All workflow observations and reader diagnostics remain.
It compares normalized execution identities, statuses, times and steps for every
attempt; harmless JSON formatting or unrelated actor metadata is not execution
drift. A new attempt or changed execution during the long replay rejects. It
rechecks raw inventories, resource producers and seed bytes after the final API
observation as well. Missing resource or maximum inputs reject; v1–v3 receipts
remain historical and cannot satisfy v4.

The v4 entry uses the read-only GitHub client for run attempts, job pages and
artifact listings. After the last observation it reads `histories/coverage.json`
again and compares the file's SHA-256 with the value recorded by the history
reader. The `candidateWitnesses.path` field is relative to `histories/`.

```bash
python3 -B -u -m scripts.v53.phase3_attested_cohort \
  --index target/v53-phase3-cohort/seed-set.json \
  --seeds target/v53-phase3-cohort/seeds \
  --inputs target/v53-phase3-cohort/raw \
  --resource-index target/v53-phase3-cohort/resource-set.json \
  --resources target/v53-phase3-cohort/resources \
  --resource-workflows target/v53-phase3-cohort/resource-workflows.json \
  --resource-artifacts target/v53-phase3-cohort/resource-artifacts \
  --maximum-workflows /evidence/maximum-workflows.json \
  --maximum-zips /evidence/zips \
  --maximum-bundles /evidence/bundles \
  --output target/v53-phase3-cohort/attested-replay-01
```

The output must be new and outside all inputs. Progress appears at each collected
cohort and every minute during the enclosing entry. No producer or Maven build
is invoked. The enclosing workspace requires native Linux, 448 GiB free disk
after all inputs are present, and 8 GiB available memory, as described in the
maximum composition contract. Each existing reader still checks its own capacity;
the initial reserve does not guarantee space if other work consumes the disk.

A successful result remains PARTIAL: the current workflow and history set,
five supplemental originals and two maximum originals with their observations
have been checked, while exact coverage, combined physical resource maxima,
historical failure review and final Phase 3 closure stay separate.
Neither command authorizes hosted execution or supplies missing originals.

The [development receipt](phase3-evidence/workflow-cohort.json) records the
initial source-contract inspection and synthetic collection/orchestration tests.
The [v4 development index](phase3-evidence/cohort-maximum-development.json)
records synthetic integration checks only. No complete hosted cohort or maximum
JVM history was executed for this change.

### December 10 historical API check

The observer checked 559 selected jobs from 16 completed workflows. The sample
covered the twelve ordinary and four supplemental workflows across eight source
commits. It retained both attempts of the maximum-image run, including the
failed first attempt. The 242-job joining-process and 106-job REMOVE runs exercised
multi-page collection. A later readback matched all 85 retained API responses
to the inventories from those 16 observations. Each run was checked individually against its committed
workflow and the exact selected job and step contract. Those contracts also
matched the frozen `072b6286` definitions. Run IDs, commits, response inventory
hashes and initial failures are in the [historical observation index](phase3-evidence/historical-workflow-observations-20261210.json).

On the transfer and carried-DATA runs, GitHub reported an `updated_at` one
second later on the attempt endpoint than on the latest-run endpoint. The
observer now compares execution identity, status and conclusion across those
endpoints and records each endpoint's timestamp separately. Repeated reads of
the same latest-run endpoint must still match exactly. The normalized
observations bind both timestamps across independent physical replay. The
historical check inspected API records only. Final-source collection and
physical replay of every original remain outstanding.

### December 11 historical attempts

Across the 18 workflows declared at `7bcd1141`, GitHub listed 71 runs
created through 11:39 UTC on December 11. Their 74 attempts included 21
successes across 12 commits, 52 failures and one active maximum-native
execution. Sixteen workflows had at least one successful attempt. Maximum
native had eleven earlier failures and maximum queue had no listed run.
[Counts and failed run/attempt IDs by workflow](phase3-evidence/hosted-attempt-census-20261211.json)

The 52 failed attempts contained 1,672 jobs, including 321 failed jobs and
35 cancellations. Each failed attempt's run ID has a reference in the
existing Phase 3 documentation. The one failed job with no reported steps
was joining-process group 047. GitHub recorded loss of communication with
its runner. [Original job](https://github.com/patricklfdm/GeneralSearchEngine/actions/runs/42716178947/job/129498753408)

The archive retains the paginated run listings, individual attempt records,
job and step records for the failures, and the runner-loss annotation. It
preserves the first attempts of the two runs that succeeded on attempt two.
The disposition of each failure still requires its original diagnostics and
the applicable correction or acceptance evidence.

Review of all 321 failed jobs found 52 original-execution failures, 232
verification failures, 35 aggregate failures and two preparation failures.
Thirty-four aggregates and thirteen verifiers explicitly rejected an
unsuccessful upstream stage. Seven other verifiers could not download the
named archive from their failed producer. In another 32 cases the raw
download succeeded, but the verifier rejected the original member binding.
These counts identify where the checks stopped. [Job counts and archived diagnostics](phase3-evidence/historical-job-boundaries-20261211.json)

Independent verification raised an exception in 176 jobs after their matching
original-execution job succeeded. The largest group comprised 66 joining
verifiers whose outer error reported failed group members. Diagnosing those
members requires the inner receipts. The review read 320 complete job logs
and archived their digests and selected error lines. GitHub returned HTTP 404
for the remaining log and recorded runner communication loss in its check
annotation. [Joining group 047](https://github.com/patricklfdm/GeneralSearchEngine/actions/runs/42716178947/job/129498753408)

The 66 failed joining verifiers contained 198 member results. Of these,
181 failed and 17 reached the expected member status of PARTIAL. The failures
covered 180 distinct case names across four commits. Missing caller terminal
events accounted for 157 failures. The archive maps each occurrence to its
original job, group and error. [Member review and archive digest](phase3-evidence/historical-joining-member-review-20261211.json)

At `a2606899`, all 180 previously affected case names appeared in the
successful 360-case joining run. A separate offline check used that commit's
seed, reader and 120 verifier receipts to rebuild the aggregate. All 360
member records and their archive digests matched the published aggregate.
The 54,000 negative checks comprised 53,084 rejections and 916 recorded
as inapplicable. Physical replay of the histories on the final source
remains open. [Successful joining run](https://github.com/patricklfdm/GeneralSearchEngine/actions/runs/43582470815)

The [joint-floor review](PHASE_3_PROCESS_JOINT_HOSTED.md#historical-reader-failures)
accounts for another 72 verifier failures after successful original jobs. Its
per-job correspondence identifies the later verifier for each case and preserves
the original failures under their own run and source.

The remaining 38 verifier failures span 17 runs. Each published failure
receipt matches its job log's exception and its original case and attempt.
They correspond to 24 distinct later verifiers in six families. The review
matched each later verifier to the original artifact bytes and producer
receipt, then checked its qualification fields with the reader from its
own commit. Five families also published aggregates containing those member
receipts. Required-four published its result directly from the verify job.
[Cases, run IDs, sources and archive digest](phase3-evidence/historical-verifier-dispositions-20261211.json)

Four failures carried the same `competition` label. The later successful
hosted verifier observed a single campaign. To check the other schedules,
the review replayed all four failed originals with both their historical
readers and reader `7fa401ab`. Each historical reader reproduced its logged
exception. The corrected reader admitted the local-grant, discovery-only,
interleaved and single-campaign histories with 161 rejected mutations and
27 inapplicable mutations in total. The D-drive archive retains those four
original ZIPs. The other 34 failures have later same-case evidence in this
review. Their earlier originals retain their historical outcomes.

Of the 41 original jobs that reported a Maven failure, 30 ran ordinary
history or required-four tests and 11 ran maximum native. Across the 30
ordinary jobs, 13 JUnit logs reported a membership exchange deadline and
three reported an existing observation path. The other logs included slot
and source-pull deadlines, a count mismatch, fencing and journal failures.
On later commits, 16 distinct original jobs ran those same JUnit methods
with zero skips and zero retries. Each downloaded replay recorded the SHA-256
of the corresponding producer receipt. This comparison covers seven families
and preserves all earlier failures at their original commit and attempt.
[Run pairs, observed exceptions and offline archive](phase3-evidence/historical-producer-junit-20261211.json)
