# Phase 3 execution handoff

The [remaining-family review](PHASE_3_REMAINING_FAMILIES_REVIEW.md) records
original rename/learner failures, the explicit qualification timing changes,
the passing rename rerun and the subsequent learner refusal-reader correction.
The learner follow-up now passes all six jobs at `571c3d69`, including its
exact-attempt aggregate. The [prelaunch review](PHASE_3_PRELAUNCH_REVIEW.md)
records the registration and SSD-quota checks.

On December 11 the maximum-native Group 2 original at `7bcd1141` completed
FINAL, BARRIER and cold reopen. Its [hosted replay](https://github.com/patricklfdm/GeneralSearchEngine/actions/runs/48751825853/job/150234507970)
failed while opening the pins file, before the first physical check.
The full original and guest backup are retained on D and the dedicated VM
and disks were retired. The native and queue workflows now exercise their
own reader entry point on the hosted preparation runner before building the
seed or scheduling the large original. See the [original and replay record](PHASE_3_MAXIMUM_NATIVE_ENTRY.md#complete-original-available-for-independent-replay).

Status: tooling implemented; final-source execution and Phase 3 remain OPEN.

The [2026-11-15 acceptance inventory](PHASE_3_ACCEPTANCE_STATUS.md) reconciles all
18 families. Its latest November 16 follow-up records fourteen successes and
four unexecuted manual entries, across seven distinct successful source commits.
The historical inventory and cost sample remain dated separately. The
[large-runner preparation](PHASE_3_LARGE_RUNNER_PREPARATION.md) records current
hardware gates, registration prerequisites and provider cost estimates; it
does not authorize provisioning or dispatch.

The [276dcdf5 hosted review](PHASE_3_HOSTED_REVIEW_276DCDF5.md) records two complete
successful families and the remaining infrastructure, native capture and replay
failures. Native capture changes require new-source executions; earlier green
receipts do not qualify the correction.

The [373da301 hosted review](PHASE_3_HOSTED_REVIEW_373DA301.md) separates the
five latest failed aggregates into original failures, dependent failures and
replay defects. It records retained-original corrections and keeps native
deadline investigations and final-source qualification open.

The [2026-11-10 expansion failure review](PHASE_3_EXPANSION_FAILURE_REVIEW.md)
records the first twelve expanded hosted runs at `5217a556`, their retained
failures and the subsequent local corrections. That review does not admit the
cohort or replace the remaining original executions and independent replays.
The [2026-11-12 rerun review](PHASE_3_RERUN_FAILURE_REVIEW.md) records all nine
follow-up runs at `defd80d2`, confirmed replay fixes and still-open original
failures. Successful families do not admit the remaining failed families.

The [a2606899 hosted review](PHASE_3_HOSTED_REVIEW_A2606899.md) records all
183 passing originals, two replay failures, and the original-bound reader
corrections. Only Automatic and Carried transition are selected for follow-up;
the three green families retain their earlier source identity.

The [b23242fa hosted review](PHASE_3_HOSTED_REVIEW_B23242FA.md) records the now
complete Carried transition family and two Automatic original failures. It
separates the durable-allocation race from restart transport/profile and
reconciliation handling. Only Automatic is selected for the next new-source run;
prior green sources remain distinct and Phase 3 remains OPEN.

The [9444e4d2 hosted review](PHASE_3_HOSTED_REVIEW_9444E4D2.md) records all three
Automatic originals passing, with only competition's unclassified single-campaign
replay and its dependent aggregate failing. The correction preserves the raw
history and adds explicit classification and negatives; only Automatic needs a
new-source run. A single winner with two idle automatic sessions is not credited
as a competing-ballot loss history.

## Generate from the final checkout

The [offline planner](../../../scripts/v53/phase3_execution_plan.py) reads the
existing catalogue and all three workflow-contract readers. It requires a clean
checkout, the exact local source/ref pair, unchanged Git source before and after
inspection, and unchanged actual workflow bytes. Its output must be new, outside
source paths or under ignored `target/`.

```bash
python3 -B -m scripts.v53.phase3_execution_plan \
  --source "$(git rev-parse HEAD)" \
  --ref "$(git branch --show-current)" \
  --output "target/v53-execution-handoff/plan-$(date -u +%Y%m%dT%H%M%SZ)"
```

`plan.json` retains exact job names, dependency roles, matrix group counts,
runner selections, explicit per-job parallel limits and workflow/source hashes.
`EXECUTION.md` contains conditional manual-dispatch commands, creation-only push
commands for existing experimental triggers, and the acceptance order.
The planner only prints those commands. It performs no API request, Maven build,
Git write, dispatch or original replay. Both outputs remain PLANNED and cannot
satisfy a seed or evidence gate.

The current actual contracts expand as follows:

| Set | Workflows | Selected jobs | Scope |
| --- | ---: | ---: | --- |
| History subsets | 12 | 544 | 566 whole histories, 260 execution groups |
| Supplemental resources | 4 | 15 | Five original components |
| Maximum native and queue | 2 | 6 | Two additional original components |
| Total | 18 | 565 | All sets remain necessary |

The three large workflows are maximum-transition (inside the supplemental set),
maximum-native and maximum-queue. The other fifteen use GitHub-hosted runners.
These are scheduling counts, not executed outcomes or a measured duration.
Continuous histories remain indivisible. The Joining process execute/verify
matrices now omit their former eight-job cap; other in-workflow parallel limits
remain unchanged. An unspecified limit is recorded as null, not an invented
concurrency or runner-availability estimate.

## Large runner queue and capacity

All three large workflows share `v53-maximum-transition-large-runner`, now with
`queue: max` and `cancel-in-progress: false`. GitHub's default queue permits only
one pending run and replaces that pending run when another arrives, even when
the active run is protected. The explicit max queue retains up to 100 pending
runs while executing one at a time. Overflow can reject new runs, and dispatch
order does not guarantee execution order. See the
[GitHub concurrency contract](https://docs.github.com/en/actions/how-tos/write-workflows/choose-when-workflows-run/control-workflow-concurrency).

The two existing workflow readers now require this shared queue policy for all
three entries. This prevents a later workflow edit from silently dropping the
queue protection while passing source-contract validation. Failed or cancelled
attempts still remain failures in the observer; queue policy provides no evidence
credit and cannot erase them.

The planner imports capacity values from the existing admission implementations:

| Stage | Free disk required at that point |
| --- | ---: |
| Direct large capture | 272 GiB |
| Direct large verification | 144 GiB |
| Maximum-native/queue hosted execution | 280 GiB |
| Maximum-native/queue before verification download | 416 GiB |
| Maximum-native/queue verification | 288 GiB |
| Complete attested replay, after all inputs are present | 448 GiB |

Each large stage also requires native Linux and at least 8 GiB available memory.
WSL remains rejected. These values are **free space, not disk capacity**; original
downloads, retained failed runs and other workspace contents need additional
space. They are per-stage admission requirements, not measured peak usage or a
promise that concurrent unrelated work cannot fill the disk. No limit changes.

On December 11, GitHub still listed all 16 seed ZIPs and 265 original ZIPs
for the 16 historical runs selected in the December 10 review. They totalled
20,022,852,692 bytes (18.65 GiB) across eight source commits. Joining process
accounted for 12.57 GiB, including its seed. Its 120 original ZIPs each carry
three separate bundles. The earliest selected expiry was February 7, 2027 at
21:06:36 UTC. Only the group 047 ZIP and its seed were downloaded for this
check. The two maximum workflows, extracted files and replay scratch require
separate space. Measure the selected final-source inputs at staging time and
check the 448 GiB reserve after staging. The historical selectors, byte counts
and sampled transport hashes are in the [artifact intake record](phase3-evidence/historical-artifact-intake-20261211.json).

Plan the final replay separately from a single maximum-native producer job.
Across the 260 historical history groups, the independent verification steps
on GitHub used 1,002,590 seconds (278.50 cumulative runner-hours). Joining
process accounted for 939,978 seconds (261.11 hours) across 120 groups. These
intervals exclude checkout, downloads, original execution, aggregate jobs and
the supplemental and maximum readers. On GitHub, independent groups ran
concurrently. The frozen offline history entry visits one group at a time.
Use timings on the proposed replay host to size that stage. The hosted sum
does not measure wall time on that host.

One timed WSL replay of Joining group 047 at its original commit `a2606899`
took 2 h 05 min 57 s. The corresponding GitHub verification step took
3 h 55 min 25 s. Both used the same seed and three original histories. The
local verifier reproduced the published receipt byte for byte, including 441
rejections and nine inapplicable cases. This comparison covers one group.
[Original inputs, step and replay receipt](phase3-evidence/historical-group-047-original-replay.json)

## Execution and remaining closure work

After explicit authorization, push a frozen ref and verify that its remote SHA
matches the plan and that the workflows are dispatchable. The offline planner
does not verify remote existence, runner availability or GitHub permissions.
GitHub requires the workflow definition on the default branch before
`workflow_dispatch` can trigger it; merely publishing a new development branch
does not establish that condition. See
[manual workflow prerequisites](https://docs.github.com/en/actions/how-tos/manage-workflow-runs/manually-run-a-workflow).
After registration, manual dispatch may use the same branch for all eighteen workflows: the existing
adapters bind the workflow to that branch and exact SHA. The named
`experiment/v53-*` branches additionally enable the corresponding push triggers;
creating eighteen moving refs is unnecessary for registered manual dispatch.

### Before default-branch registration

The [2026-11-07 read-only startup review](phase3-evidence/remote-startup-review.json)
found zero V5.3 workflow definitions on `master` and zero V5.3 registrations among
all 21 API workflow records. The remote development branch was still at the
Phase 2 source `f0d4dcaf0eaab7bc8a7ca5d86facc052260e5b1a`. No matching V5.3
experimental refs existed. These are dated observations, not assumptions to
reuse after another push or repository change.

Fourteen existing workflows have exact experimental push triggers: the twelve
history subsets, required-four resources and capacity completion. Their 550
selected jobs can start from the same frozen commit without first enabling
manual dispatch on master. The planner derives the trigger from each actual
workflow and checks it against the owning adapter; it does not invent a branch
name or broaden a trigger. The generated Git command has an empty expected lease,
so it can create an absent remote ref but cannot overwrite an existing one.
An already identical ref returns success as an up-to-date no-op; that does not
start another run. The commands request porcelain output: require `*` / new
branch, then inspect the actual Actions run. Publishing each new ref starts its
corresponding experiment and still requires explicit authorization. Do not follow
that push with a duplicate manual run.

Queue resources and the three large workflows account for four manual workflows
and 15 selected jobs. Each requires a registered default-branch entry. The
three large workflows also require the dedicated native Linux host.

On December 11, 2026 UTC, master `09468a31` had the four manual entries
for queue resources, maximum native, maximum transition and maximum queue.
The other fourteen workflows each had an existing experimental trigger branch
whose observed tip was an ancestor of candidate `be533699`. The candidate's
dedicated dispatch ref was absent. For this layout, recheck the refs before
launch. For an authorized push-triggered member, verify the observed tip is
an ancestor of the frozen source and use an ordinary fast-forward push.
The creation-only commands above apply to absent refs. Confirm the run SHA
and attempt before recording a member. [Dated ref and workflow audit](phase3-evidence/group2-local-readiness-be533699.json)

Keep the selected ref fixed throughout the cohort. Provision the large runner
before dispatching its three workflows. Retain explicit run/attempt IDs, original
artifact ZIPs and all earlier failed or cancelled attempts. Independent groups
may run in parallel; no measurement is retried by this planner.

Reconcile matching source, classes, toolchain and dependency pins, then invoke
[the complete v4 attested replay](PHASE_3_WORKFLOW_COHORT.md) with all twelve history
subsets, all five supplemental originals and both maximum originals. Even a
successful replay remains PARTIAL until the separate actual coverage,
combined-resource and prior-failure review is complete. The five original gaps
remain OPEN; a generated plan or an additional passing component cannot close them.

Local validation covers the actual eighteen workflow contracts and synthetic
source/ref drift, missing dispatch inputs, preservation of prior outputs,
unacceptable branch strings and removal/change of any large queue policy. It
does not demonstrate a live hosted run or maximum-history execution.
The initial handoff suites passed 115 distinct Python tests, including the existing
workflow observers and hosted adapters. All three changed YAML files and their
14 shell blocks passed local syntax checks. Runtime Java, frozen protocol
parameters and existing Required workflows are unchanged.
The startup correction adds checks of all actual push adapters, exact trigger
branches and creation-only commands. An isolated local bare Git repository checks
new-ref creation, identical-ref no-op and rejection of an existing-ref update.
Remote observation and command generation
are not a live test of workflow execution.
