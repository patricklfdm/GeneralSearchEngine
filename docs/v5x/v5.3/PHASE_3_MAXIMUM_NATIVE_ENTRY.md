# Maximum-image native required-four entry

The explicit `maximum-application-required-four-backup-segmented` profile now
connects a calibrated maximum verified backup to the complete native five-voter
replacement history. This is an execution and independent replay entry, **not a
record of a completed maximum native run**. Capture and independent replay run on the dedicated native Linux host after
capacity admission. A failed capture retains its diagnostics.

## Execution and evidence boundary

`V53MaximumNativeQualification` is excluded from ordinary `*Test` discovery. It
uses the existing maximum application generator and the unchanged complete
required-four joining history, with all twelve resource observations enabled.
The normalized source image is 67,108,832 bytes (64 MiB minus the core backup
writer's 32-byte request administration), with 1,024 typed documents and
application sequence 41. It uses explicit segmented-backup wire evidence and
the frozen 16 GiB staging default.

The maximum-native capture fixes the transport request timeout at 300,000 ms.
The resource result applies at that setting. Ordinary and small-backup histories
use 30,000 ms. The producer binds the maximum setting to the Maven command and
the test JVM checks it before bootstrap. Independent replay checks the command,
the Surefire XML property, and the receipt. The transport still uses the
earlier of the individual request deadline and the remaining owner lifetime.
The maximum-native required-four run has one 72,000-second (20-hour) JUnit deadline including seed
preparation and final binding. Its active joining history passes the remaining window
to subsequent round, learner and maintenance work. The transport caps each request at
300 seconds. Capture and replay bind both time settings and check the duration of the
individual JUnit test. Ordinary required-four histories keep their 40-minute round
and the existing child budgets; the original retry counts and storage limits apply.

In run 44203209993, both remote voters prepared valid installation replies.
From the first SELECTED request to the first reply ready for writing took
140.012 s on node 2 and 137.570 s on node 3. By then, all three attempts using
the 30 s request timeout had expired. The caller observed zero replies for
either request digest. The run failed initial activation before it could
qualify the replacement history. [Failed run and original artifacts](https://github.com/patricklfdm/GeneralSearchEngine/actions/runs/44203209993)

With the 300-second RPC setting and the earlier 40-minute round, both SELECTED replies
arrived about 195 s after the first PREPARE. The initial BARRIER completed. During
maintenance before the first RESERVE, the caller still received a CHUNK reply at
2,389 s. The stack then reported an ended activation scope. The retained exception
did not record which caller first closed it; its timing is consistent with the
2,400-second owner expiry. Subsequent runs retain that guard and first-end reason
when available. [Failed run 44487786088](https://github.com/patricklfdm/GeneralSearchEngine/actions/runs/44487786088)

Run 44531213031 completed SEAL and fetched its original record. On the following
INTENT, node 2 read the first remote ACCEPT 0.132 s after node 1 sent it and was
still fetching records when the caller's 180 s fixture wait expired. The handler
recorded endpoint closure at 179.683 s from the send. The JUnit test had run for
8 h 15 min. An earlier ACCEPT in the same run succeeded after an identical
retry at 300.8 s, with the reply received 497.9 s after its first send.
Direct slot delivery, vote observation and future publication now
use the time left until the original round deadline, including retries. The
fixture logs the remaining window when each of these operations starts.
[Failed run 44531213031](https://github.com/patricklfdm/GeneralSearchEngine/actions/runs/44531213031)

Run 44624736872 passed INTENT and placed the new voter. Its minute samples first
showed PREPARE at minute 205, SEAL at minute 457 and the original JOINT source
at minute 622. The previous 12-hour JUnit deadline interrupted the check before
the third of 46 predecessor deletions. The first two files were absent from the
retained workspace and the third still matched the original digest. The current
20-hour bound leaves three hours in the execution job for setup and artifact
collection. The minute heartbeat includes the latest stage or retirement event
and the elapsed time it was reached. [Failed run 44624736872](https://github.com/patricklfdm/GeneralSearchEngine/actions/runs/44624736872)

In run 44725829368 all 46 predecessor deletions finished. The joined voter
cold-reopened at 44,743 s. In the first continuation ballot it read three
identical PREPARE requests and prepared the same PROMISE for all three after
their individual deadlines. The second ballot also exhausted its three attempts.
The test stopped at 50,537 s, before FINAL. An interrupted transport observer
also left the shared event array unsealed. [Failed run and artifacts](https://github.com/patricklfdm/GeneralSearchEngine/actions/runs/44725829368)

During pre-grant maintenance, the published generation and any deferred promise
now validate their common physical journal once per maintenance check under the
writer lock. Each check still validates the endpoint fence and both permits.
Live floor writes and deletes update only the original member they own. All
other recorded identities and digests remain pinned through the force and
observer boundaries. In a local probe with four near-64 MiB floor images and
three 256-byte member writes, the calling thread read 5.25 GiB before the
change and 2.25 GiB after it. These counts include page-cache reads and cover
only the three writes. Maximum-run progress now reports incoming PREPAREs,
reply preparation and floor milestones with elapsed seconds. An interrupted
evidence writer waits for its one submitted I/O to finish and preserves its
interrupt flag. The original and its downloaded replay determine qualification.

Run 44854501978 installed joint cut 9 on all four selected voters. Node 1
received node 6's ACCEPT_ACK for FINAL at index 10 about 870 seconds after
the first send. Nodes 2 and 3 each pinned their selected local generation,
forced three remote copies and reached `FLOOR_BEFORE_RETURN`. Neither had
returned its ACK when the third 300-second request expired. The last recorded
storage milestone identifies the part of maintenance reached. The original
does not contain per-file read, write or force durations.
[Failed maximum original](https://github.com/patricklfdm/GeneralSearchEngine/actions/runs/44854501978/job/136693708297)

Installed-slot maintenance uses the installed vote's physical journal check
alongside the endpoint fence and the caller's progress check. While the journal
holds its writer monitor, a floor that pins the exact current generation shares its freshly completed
physical check. Every subsequent callback starts a new check. Floor release
checks its remaining files and the rest of the journal at each boundary.
Copy validation binds one hash of each image to the manifest, file name and
packet extent. Maximum-run progress includes the old voters' storage
milestones and incoming ACCEPT request/response boundaries.

Local Java Flight Recorder measurements used the production storage paths
and a fixed synthetic joint history. The 8 MiB case installed two selected
generations and exercised the three remote handoffs and local pin seen on the
old voters. The 67,108,832-byte case exercised four copied images. Each
before/after pair wrote the same number of bytes and issued the same number
of file forces. JFR read counts include page-cache hits.

| Image and operation | Baseline read GiB | Patched read GiB | File forces |
| --- | ---: | ---: | ---: |
| 8 MiB, establish pinned floor | 3.76 | 3.21 | 34 |
| 8 MiB, retire inactive generation and old source, release pinned floor | 12.15 | 10.14 | 95 |
| 67,108,832 bytes, establish copied floor | 15.51 | 15.26 | 24 |
| 67,108,832 bytes, release copied floor | 20.51 | 15.01 | 25 |

The local required-four replacement under ordinary RPC bounds installed cut 9,
published FINAL at index 10 and the stable barrier at index 11, and cold-reopened
the stable voter. The maximum native qualification still requires the complete
verified-backup history and its independent replay under the 300-second RPC
and 20-hour round budgets.

On December 10 a local diagnostic restored the failed run's after-close
directories for nodes 1, 2 and 3 from the off-host archive. Every restored
chunk matched its SHA-256. A private mount namespace preserved the original
bootstrap paths. At cut 9 the two old voters each held the complete governing
floor and lacked the FINAL vote. Each ran installed-generation maintenance
and pulled the original acceptance, entry, payload and voter observation from
the restored leader over an in-process link. The diagnostic addressed the
recorded node-6 request to each old voter. Both returned ACCEPT_ACK and
acknowledged the same durable vote after another cold open. The acceptance
digest was `21acfc3a6b2f0eedf1b94c2e96603fad6f9b53d17d9b6dc5c85ffb62627ae0e3`.

| Old voter and operation | Elapsed seconds | File reads (GiB) | File writes (bytes) | Forces | Time in force (seconds) |
| --- | ---: | ---: | ---: | ---: | ---: |
| Node 2 maintenance | 159.0 | 211.39 | 106,327 | 199 | 0.70 |
| Node 3 maintenance | 162.0 | 211.39 | 106,327 | 199 | 1.33 |
| Node 2 ACCEPT | 21.1 | 22.17 | 2,751 | 3 | 0.012 |
| Node 3 ACCEPT | 22.2 | 22.17 | 2,751 | 3 | 0.014 |

JFR counted calls under the restored voter directories, including cached reads
and the leader's reverse transfers. The voters ran sequentially on WSL with
the runtime at `de097721`. The elapsed times apply to the retained-floor
suffix. The native original also includes floor acquisition, network traffic,
concurrent voters, proof and publication. Its complete execution and replay
remain the acceptance criteria.

Grouping those four JFR recordings by file path shows where the repeated reads
occurred. For each old voter's maintenance, SOURCE images accounted for
79.75 GiB, floor copies for 74.06 GiB and generation images for 57.12 GiB.
During ACCEPT, SOURCE images accounted for 11.19 GiB and generation images
for 10.94 GiB, including the restored leader's reads. Images represented
99.79% of the bytes read in each recording. The path totals reproduce the
original read event counts, bytes and durations. These figures describe
application reads on WSL and include cached data. The recordings contain
no call stacks. [Path breakdown](phase3-evidence/final-voter-read-paths-44854501978.json)

Placement, retirement and joined-owner checks compare freshly read file bytes
and identities with the bound inventory. Each verification now hashes each file once.
Initial custody capture still takes two readings. Checks on both sides of callbacks,
ordered deletion, directory forces and cold recovery use the same evidence as before.
A local probe reproduced the 46 deletion steps using the failed run's file names
and sizes, synthetic contents, and the seven inventory checks per step. With image
sizes capped at 1 MiB it measured 1.61 GiB read before the change and 0.86 GiB
after. With the original near-64 MiB images it measured 91.31 GiB and 45.71 GiB.
These are per-thread read counts, including page-cache hits, for the inventory
checks. The full-history duration is measured by the native run.

For this path, a local whole-image borrow formerly read the selected file in 4 MiB
pieces and hashed the entire file before and after each piece. The reader now checks
the live export, reads its exact selected inode and size once, verifies the bytes
and path identity, and rechecks the export before returning. Network chunk readers
continue to validate each transfer. A Linux regression compares per-thread read
bytes with the cost of the two live-owner checks.

Private Java bootstrap and replica files now live beneath the copied module's
`target/v53-maximum-native-work/`, on the capacity-admitted workspace volume.
JUnit removes only that invocation's private directory after success and retains
it on failure. The independent original observations are outside this temporary
directory. After the whole native history succeeds, the new calibrated seed
observation directory is atomically attached as `maximum-native-seed/` inside
the same original. A failure before that point leaves its seed observation in
`target/v53-maximum-native-seed/` beside the failed native observations; those
fragments cannot qualify as a completed original.

The producer preserves immutable source, reader, compiled classes, toolchain,
exact command, single unretried JUnit result, and before/after inventories. Its
capacity record is hash-bound to its receipt. Collection returns only PARTIAL.
It requires every seed member but does not claim semantic acceptance from file
presence or producer receipts.

Independent replay first checks the real calibration, source backup, typed
maximum image and the new bootstrap history in `original-plan.gsbp`. Bootstrap
allocates a fresh history; the imported and bootstrapped images therefore have
different hashes, while their document bytes, indexes, sequence and exact maximum
length remain equal. The v2 seed binding records both histories and both hashes.
The reader derives the new identity from the original plan, independently checks
the complete typed image under that identity, and matches the plan's source
inventory to every retained imported-backup member. A producer-declared new
history alone cannot authorize different content or a different source. The seed bytes
are included in the same 128 GiB whole-original inventory. Replay then requires
the complete [default-staging resource gate](PHASE_3_NATIVE_STAGING.md), including
all 150 exact negative outcomes, followed by the mandatory
[same-callback image/storage projection](PHASE_3_NATIVE_IMAGE_STORAGE.md).
The v2 wrapper requires seven distinct physical copies of the calibrated
bootstrapped image, each covered by its own original APPLICATION lease, and
rechecks the seed and original inventories. Old v1 receipts lack this requirement.
Its successful scope is one maximum-image native history's observed ownership;
combined maximum pressure, whole-reader memory and final-source qualification
remain explicitly false.

## Historical failure evidence

At 20:58 UTC on 2026-12-10, GitHub listed nine runs of the maximum-native
workflow. Each had one attempt. All nine passed preparation and failed both
execution and verification. The audit checked all 27 jobs against their run,
attempt and commit, and matched each execution diagnostics ZIP to GitHub's
SHA-256 digest. For runs `48536120085` and `48611461841`, both the execution
and verification receipts matched the copies recovered from the guest disk.
Their verification jobs stopped at the prerequisite for a successful execution.
The failure count therefore represents nine failed native executions.
[Job, receipt and archive digests](phase3-evidence/maximum-native-failure-provenance-20261210.json)

The subsequent December 10 execution on `072b6286` stopped at the first
BARRIER (index 1). The leader's original pending vote contains that entry. Both
old voters received three ACCEPT requests and forced their floor copies. Neither
offered an ACCEPT_ACK. Node 2's first request arrived 3.526 seconds after the
first send and node 3's arrived at 5.249 seconds. The leader recorded three
outbound deadlines for node 2 and two deadlines and one I/O failure for node 3.
The exception surfaced in the socket response read. JUnit ended after 5,423
seconds of its 72,000-second allowance. The measurements locate the wait at
incoming voter maintenance. They do not separate hash CPU, physical disk latency
and scheduling. The complete guest evidence and the original GitHub ZIPs were
verified off-host before the runner, VM and both disks were retired.
[Execution job](https://github.com/patricklfdm/GeneralSearchEngine/actions/runs/48536120085/job/149116450547)
and [trace and archive digests](phase3-evidence/maximum-native-barrier-48536120085.json).

### Restored initial BARRIER

Each local replay restored the leader's original pending vote and the two old
voters' journals immediately after installation. Starting at cut 0 with no
governing floor, each receiver acquired its floor, retired the inactive
generation, released the floor and returned an ACCEPT_ACK for the original
BARRIER. A cold open read back the same vote digest on each receiver.

| Receiver | Maintenance | ACCEPT |
| --- | ---: | ---: |
| node-2 | 173.368 s | 17.940 s |
| node-3 | 159.453 s | 17.251 s |

These timings cover sequential WSL runs with in-process transfers. The cloud
qualification requires concurrent voters, TCP and a complete history. The
first node-2 diagnostic failed to serialize its report. Its log and recording
are retained alongside the fresh restore that produced the node-2 result.
[Replay receipts, source identities and archive digest](phase3-evidence/initial-barrier-voter-recovery-48536120085.json)

The default transfer service now performs one live-owner check after its
handler when there is no reply observer. An installed observer still has checks
on both sides. A granted transfer checks its scope fence and physically
validates the original grant under the journal lock. For one exact duplicate
prefix offer the local calling thread read 45,311,364 bytes before the change
and 36,249,137 after it. The archive retains the identical-reply check,
the guard regression and all 56 passing lifetime, dispatch and transfer tests.
The original cloud JVM's SHA settings were unavailable. A local digest probe
was sensitive to SHA acceleration, so the runner runbook now records the JVM
flags with the CPU platform for comparisons across machines.

Maximum-native storage milestone lines in the Maven log include cumulative
Linux I/O counters and, when available, CPU nanoseconds for the emitting
platform thread. Subtract two samples with the same Java thread ID in the
same JVM. `rchar` and `wchar` count bytes passed through read and write calls,
including cached data. `read_bytes` and `write_bytes` report kernel storage
accounting. Work on other threads is outside that interval. These diagnostics
add context to floor acquisition, retirement and durable ACCEPT timing.

### Concurrent replay of the two archived ACCEPT requests

A local WSL diagnostic restored the same 77 files from run 48536120085.
It decoded each original ACCEPT directly from the leader's recorded wire bytes,
checked the digest against all three sends to that voter, then started the two
receivers together. Both used the same restored leader and each other's
transfer services during maintenance. Replies were correlated to the original
ballot, trace, endpoints, entry and voter receipt. After all three owners
closed, both old voters reopened with the original durable vote and all resource
leases drained.

| Receiver | Maintenance | ACCEPT handling | Start to checked ACK |
| --- | ---: | ---: | ---: |
| node-2 | 192.785 s | 17.481 s | 210.466 s |
| node-3 | 202.619 s | 17.250 s | 220.065 s |

The first local execution also produced both ACKs. Its diagnostic serializer
failed while writing the summary. A new restore produced the timings above and
the complete receipt. Both executions are archived. This exercise covers the
initial BARRIER with concurrent owners and in-process transfers. Cloud TCP
delivery, later slots including FINAL, and the maximum-size end-to-end history
still require native qualification. [Requests, timings and archive digest](phase3-evidence/concurrent-barrier-and-slot-replay-48536120085.json)

## Future execution

Run only on a qualifying native Linux host, after the remaining reader-memory
and physical-composition work. The existing environment admission requires at
least 272 GiB free disk and 8 GiB available memory for capture, and 144 GiB free
disk plus 8 GiB available memory for verification. It rejects WSL before copying
source or starting Maven. Insufficient disk or memory cannot select a smaller
history. Each output directory must be new; failed evidence must be retained.

```bash
python3 -m scripts.v53.required_four_resource_run capture \
  /qualified-volume/max-native-producer \
  --profile maximum-application-required-four-backup-segmented --maven /opt/maven/bin/mvn

python3 -m scripts.v53.required_four_resource_run verify \
  /qualified-volume/max-native-verification \
  --profile maximum-application-required-four-backup-segmented \
  --producer /qualified-volume/max-native-producer \
  --pins /qualified-volume/max-native-producer/pins.json
```

Use the final immutable source and populated offline Maven dependencies. The
existing child-process runner prints minute progress and retains Maven and
collection logs. Independent replay reports stage progress. These commands do
not dispatch Actions or provision a machine. The [dedicated maximum-native
hosted transport](PHASE_3_MAXIMUM_NATIVE_HOSTED.md) now has separate archive and
download/extraction capacity checks. Independent verification still requires a successful capture.
The existing small-backup workflow's archive budget is unchanged. Neither the EMPTY supplemental slot,
the small-backup profile nor the synchronous maximum-storage component is
replaced by this development entry.

## Development validation and remaining work

The [seed-rebinding correction](phase3-evidence/maximum-seed-rebinding-development.json)
retains a concrete failure of the earlier byte-equality assumption. The already
retained maximum-storage original has two 67,108,832-byte images with different
histories/hashes and identical documents at sequence 41. The old reader rejects
this legitimate pair; the corrected seed reader accepts it with its original
plan/source binding. The historical producer files remain unchanged. A real
small-bootstrap Java regression also checks fresh-history allocation and rejects
wrong source history, documents, sequence and original-plan/image association.
These results qualify the binding correction only. They do not execute the full
maximum native replacement or provide final-source cohort credit.

The [development receipt](phase3-evidence/maximum-native-entry-development.json)
distinguishes configuration/orchestration tests from physical qualification.
Tests reject missing observations, source faults, capacity failures before work,
receipt relabeling, incomplete seed collection, changed producer capacity,
missing negative families and late original mutation. They also check JUnit's
workspace-local private storage. Synthetic producer fixtures are not maximum
native histories.

A separate reader check uses the retained real 67,108,832-byte maximum source,
including calibration and original backup files. It passes independent source
decoding and rejects image/binding mutations without changing the retained
original. Its native-image copy and binding are synthetic: this is a source
reader component check, not a replay of a completed maximum joining history.

Complete native maximum execution, whole-reader memory measurement, simultaneous
same-owner metadata/image/queue pressure with refusal and recovery, hosted
execution, and final-source cohort evidence remain pending. All five
Phase 3 closure gaps remain open. Rollback removes this explicit entry and its
new wrapper; existing profile commands and frozen cohorts remain unchanged.

## Second-group run 48611461841

At source `ea9ba406`, the maximum-image test ran for 5,191.42 seconds. The
leader persisted its vote for the first `BARRIER`. Both old voters read all
three requests within 5.404 seconds of their respective sends. Neither
returned an `ACCEPT_ACK`. The transport reported `membership exchange deadline`
before the first barrier completed. Independent replay required a successful
original and stopped at that check. [Run and jobs](https://github.com/patricklfdm/GeneralSearchEngine/actions/runs/48611461841)

| Time from first request read | node-2 | node-3 |
| --- | ---: | ---: |
| Floor reservation | 817 s | 827 s |
| Floor copies forced | 934 s | 943 s |
| Floor return marker | 949 s | 957 s |

During one 32-second interval the JVM used 64.1 CPU seconds and read 13.14 GiB
through read calls. Linux attributed zero storage-read bytes to that process
in the interval. A separate descriptor sample found the same image name open
in 39 of 40 observations across the two receivers. Measuring the cost of
individual checks requires a receiver profile. The backup inventory and both
request digests are retained with the [run evidence](phase3-evidence/maximum-native-barrier-48611461841.json).

The local two-receiver diagnostic used copies of 77 files from that run,
the original requests and classes from its frozen seed. A three-minute JFR
sample on two local cores recorded 31,792 execution samples with a membership
frame. In 31,670 of them the leaf was the JDK SHA-256 compression routine.
The image reads appeared under checks of retained sources, the selected
generation and the inactive generation. The local diagnostic disabled the JVM
SHA-256 intrinsic for comparison with measured guest hash throughput. The
cloud JVM had the intrinsic enabled. A separate ordinary EMPTY control using
the same compiled classes completed FINAL, the stable BARRIER and cold reopen
in one Maven execution. [Diagnostic profile and control receipt](phase3-evidence/local-receiver-profile-48611461841.json)

Independent replay of that EMPTY history verified the original first, rejected
all 147 evidence mutations across nine families, and verified that the original
was preserved. Capture and replay took 45 minutes 27 seconds in total.
The scope is observed resource ownership for the ordinary profile at
`ea9ba406`. [Verification and off-host archive](phase3-evidence/empty-control-frozen-seed-48611461841.json)

Installed-voter maintenance now borrows the selector, ballot, identity and
resource pool from its original voting permit when it pulls a prefix. The
permit rereads the physical local files after checking the enclosing scope
on each send and reply. Pre-grant maintenance and general read-only discovery
continue through their existing read-only checks.

On the restored node-2, opening a pull and reaching its first source offer
took 5.27–5.33 CPU seconds with both guards and 2.61–2.71 with the installed
permit. Thread reads fell from 1.21 GB to 0.61 GB. The probe stopped at the
outgoing offer on each trial, using both guards on the first and fourth trials
and the installed permit on the two middle trials. The complete
receiver still needs to acquire its floor, persist the vote and return the ACK
within the sender's retry window. [First-offer comparison and guard regression](phase3-evidence/installed-prefix-comparison-48611461841.json)

Both local receivers subsequently returned the exact same ACK on the original
and corrected classes, issued the same reverse operations, drained their leases
and reopened the same durable vote. The time starts when both restored
receivers enter maintenance and ends when each ACK has been checked.

| Voter | Frozen source | Installed-prefix change | Time over 900 s after change |
| --- | ---: | ---: | ---: |
| node-2 | 1,197.566 s | 959.563 s | 59.563 s |
| node-3 | 1,195.996 s | 961.273 s | 61.273 s |

These local runs used in-process reverse transfers. Nineteen targeted tests
passed at the corrected source. In a separate three-minute sample starting at
floor reservation, the most frequent physical inspection caller was
`MembershipFloorFiles.checkAfterCurrent`. The corrected receivers still
exceeded three 300-second intervals before allowing for TCP delivery.
[Comparison, profile and original archive](phase3-evidence/installed-prefix-receiver-replay-48611461841.json)

### Paired physical image checks

Commit `87ce971d` compares two copies with the same expected application
digest in 64 KiB blocks. It reads both descriptors to EOF, hashes the common
bytes, and checks both original inode bindings. An unpaired image receives
an independent digest check. Each inventory walk starts fresh. The selected
and inactive generations can share this walk when the journal checks both.

| Restored initial BARRIER | Before paired checks | After paired checks | Margin to 900 s |
| --- | ---: | ---: | ---: |
| node-2 | 959.563 s | 782.530 s | 117.470 s |
| node-3 | 961.273 s | 780.860 s | 119.140 s |

Both receivers returned the original ACK, used the same reverse calls and
reopened the original durable vote. The timer covers receiver maintenance
through the checked ACK on two local cores with in-process transfers.
The 900-second reference is the sum of three 300-second RPC intervals.
Actual TCP retries and end-to-end capture still require native qualification.

In a separate diagnostic, each old voter resumed from the archived joint cut
at index 9 in run `44854501978`. Sequential maintenance and voting used a
request readdressed from node-6 and returned the same ACK bytes before and
after cold reopen. The diagnostic used the JDK's default SHA settings.
[Source bindings, timings, regressions and archive digest](phase3-evidence/paired-image-receiver-replay-48611461841.json)

### FINAL delivery with the two original caller frames

The guest's sender log contains three byte-identical sends to each of the two
old voters at index 10. Each voter received its own trace on all three attempts.
Neither returned an ACK to the cloud leader. An independent local restore used
148 original files and both original request frames. After the two voters
finished their outstanding floor maintenance concurrently, node-1 delivered
the requests concurrently on loopback TCP.

| Voter | Local TCP attempts | First send to received ACK |
| --- | ---: | ---: |
| node-2 | 1 | 21.741 s |
| node-3 | 1 | 22.713 s |

The local leader validated both replies. After close and reopen, each voter
reproduced its exact ACK. An independent reader verified the FINAL entry,
durable vote, voter receipt, trace and both socket endpoints. Substituting
the node-6 trace, the other voter's receipt or a different entry failed for
both recipients. These timings begin after maintenance. The original cloud
RPC also included the wait for maintenance.

The earlier sequential JFR recordings locate much of the work before the vote.
For each voter's maintenance, Java recorded 226,973,693,495 bytes read under
the restored group directory, 106,327 bytes written, and 199 file forces.
Read events totalled 27.142 s and 26.498 s for nodes 2 and 3 respectively.
Force events totalled 0.665 s and 4.669 s. These figures include cached reads.

The corrected-source local preparation passed all ten allocator cases and
seven worker-entry tests. An independent offline build matched all 2,133
compiled files in the transported seed. The paid maximum-image history and its
independent replay remain open. [Original frames, TCP observations, file I/O and seed bindings](phase3-evidence/exact-final-tcp-44854501978.json)

### TCP deadline on the original first BARRIER

Restoring the five nodes' 90 pre-network files and keeping the real reverse
transfers changed the result of the local BARRIER check. Both voters installed
the selected basis on the second TCP attempt. Each received all three original
ACCEPT requests. Neither returned an ACK to the leader by its last deadline.

| Voter | First send to last deadline | Vote parent forced after last deadline |
| --- | ---: | ---: |
| node-2 | 903.926 s | 5.280 s |
| node-3 | 904.083 s | 0.490 s |

Independent decoding after shutdown found the expected vote in all three
journals. In the first three minutes of ACCEPT handling, 28,402 of 28,504
membership execution samples included the JDK SHA-256 implementation. The
WSL process used two cores and disabled the SHA-256 intrinsic for the existing
guest-throughput comparison. The read-only replay matched each caller's three
socket endpoint pairs, failures and stored original vote after extracting the
archive. [Socket observations, runtime binding and archive digest](phase3-evidence/before-network-tcp-48611461841.json)

### Shared source and generation verification

At `218bda39`, a journal check holding the writer monitor can compare a
retained source image with the current or inactive generation during the
same physical inventory walk. Each file is still read and bound to its
original inode. Each new journal check walks the files again. A regression
altered each tree separately and inserted an extra source entry. Omitting
the source walk caused that regression to fail. All 98 focused tests passed.

Restoring the same 90 input files on the same two local cores produced the
same ballot, cut, selected voters and two original BARRIER requests. Each
fresh PREPARE allocated a new basis ID. The reader checked each selection
against its own three durable grants and source packets.

| Voter | First send to leader receiving ACK | Attempt received | Time left on that socket |
| --- | ---: | ---: | ---: |
| node-2 | 773.149 s | 3 | 128.618 s |
| node-3 | 774.431 s | 3 | 131.038 s |

The diagnostic process exited with an error writing its summary: its JSON
encoder rejected voter names as object keys. The archived raw log preserves
both authenticated ACKs and the process error. A separate JVM reopened copies
of all three stores, recovered their identical vote and closed each owner
with zero leases. The original process's final lease count is unavailable.
The corrected local summary writer passed empty, single-voter and two-voter
encoding checks.

On this build the cut-9 FINAL replay also returned both original ACKs on the
first connection after maintenance, in 16.576 s and 16.225 s. Independent
replay after archive extraction checked both histories. Formal maximum-image
qualification still requires a successful native run and its replay.
[Measurements, test counts, frozen build and archive digest](phase3-evidence/shared-source-tcp-48611461841.json)

A subsequent local run on `218bda39` restored the same 90 files and verified
the corrected receipt writer through process exit. With hardware SHA-256
enabled on the two WSL cores, node-2 and node-3 returned the original BARRIER
ACK on their first connections in 156.461 s and 155.879 s, respectively.
The same JVM then reopened all three voting stores, read the same durable
vote from each and reported zero leases for each of the five owners. It wrote
the receipt and exited successfully after 409.2 s. Replay from the D-drive
archive checked the socket events, durable records and terminal observations.
The earlier third-attempt timings above used software SHA-256. The full
maximum-image round still needs its native measurement and replay.
[Original process receipt and archive checksum](phase3-evidence/original-close-tcp-48611461841.json)

At frozen source `218bda39`, the leader received both original voters'
`ACCEPT_ACK` responses for the first `BARRIER` at index 1. The same voters
subsequently returned `PROOF_ACK` and `APPLY_ACK`. Each voter had read three
attempts by its first response write, 701 seconds after the first request read
on node 2 and 700 seconds on node 3. The [retained event prefix](phase3-evidence/maximum-native-barrier-acks-48672911572.json)
binds each acknowledgment to the requesting leader socket, the opposite peer
socket and the response digest. This resolves the missing-reply observation
from run 48611461841 for this BARRIER. Maximum qualification requires the
complete original and its independent replay. [Run 48672911572](https://github.com/patricklfdm/GeneralSearchEngine/actions/runs/48672911572)

### First BARRIER publication

Run 48672911572 ended after 1 h 54 min 52 s in the native test. Node 2 read
all three requests for the same `PUBLISH`. It forced the new selector, then
finished clearing the covered vote just as node 1 exhausted its third RPC
attempt. The leader received no `PUBLISH_ACK`. The failed original, guest
database and resource retirement receipt were verified off-host.

During native publication the journal now validates coverage once, then pins
the exact published generation, predecessor inventory and durable grants for
the lifetime of that cleanup. Every deletion boundary still checks the writer,
selector, inode identities and file contents. Reopening the journal reconstructs
the proof from storage. Regression tests exercise an altered image, an identical
image on a replacement inode, an altered selector, and interrupted cleanup with
a damaged predecessor on cold open.

Two sequential local TCP replays started from fresh copies of the same hosted
`applied-1` snapshot and the same four recorded retention requests. The interval
from validated coverage to completed retirement fell from 80.116 s to 7.265 s.
Time from sending `PUBLISH` to receiving its ACK fell from 194.390 s to 125.411 s.
In both replays the receiver reproduced the same wire ACK on cold reopen and
all owners released their leases. The timings cover one observation per version. A complete
corrected-source Group 2 capture and independent replay are still pending.
[Physical inputs, timings and backup receipts](phase3-evidence/covered-publication-48672911572.json)

A third local replay used the frozen `be533699` build and disabled the JVM's
SHA-256 intrinsic. Hashing 512 MiB took 2.431 CPU seconds in this mode,
compared with 0.277 locally with the intrinsic and 1.977 on the previous
paid VM under its default settings. These measurements compare digest throughput.
The replay restored the same three voters, checked all four recorded retention
responses, then sent the original node-2 `PUBLISH`. The first two attempts
reached their 300-second deadlines. The leader received the exact ACK on
attempt three, 735.723 seconds after its first send. Validated coverage through
retirement took 38.343 seconds. A cold reopen reproduced the ACK and all
owners released their leases. This exercises the first BARRIER publication
in isolation. Full-group timing still requires the native round.

The same frozen build also completed the ordinary-size five-member replacement
from a verified segmented backup, with 30-second RPCs. The original published
`FINAL` at index 10 and the stable `BARRIER` at index 11, then cold-reopened
the stable voter. Independent replay verified the original and rejected all
149 evidence mutations. The archived build kit was restored with only loopback
available. All 2,133 compiled files matched and seven maximum-entry tests passed.
[Timing, physical evidence and offline recovery](phase3-evidence/group2-local-readiness-be533699.json)

### First BARRIER on the replacement host

In run 48704558444, attempt 1 at `be533699`, node 1 received a
`PUBLISH_ACK` from both node 2 and node 3 for the BARRIER at index 1.
Each acknowledgement arrived on the third send to that voter. The leader
then recorded `ROUND_SLOT_COMPLETE` at event 2442. The harness marked
the start and completion at elapsed seconds 2222 and 7966, an interval
of 1 h 35 min 44 s including activation. [GitHub job](https://github.com/patricklfdm/GeneralSearchEngine/actions/runs/48704558444/job/149712762600)

Offline replay of the archived prefix matched each request, peer receive,
peer response and leader receive on the corresponding TCP connection across
ACCEPT, PROOF, APPLY and PUBLISH. It also checked the completed cut against the
original entry and certificate. Five alterations to the paid trace were rejected.
The complete required-four history and its downloaded resource replay were
still pending at this observation. [Publication receipt](phase3-evidence/maximum-native-barrier-publication-48704558444.json)

### FINAL receiver maintenance inside the RPC window

Two local TCP replays used 148 files restored from run 44854501978 and its
original index-10 `FINAL` requests. Both old voters started at the installed
joint cut 9. Each receiver read its request, ran physical generation
maintenance, forced its vote and sent the ACK. Both voters ran concurrently
on two WSL cores with the `be533699` build and a 300-second per-attempt limit.

| JVM SHA-256 mode | Old voter | First send to ACK | Inside maintenance | Successful attempt |
| --- | --- | ---: | ---: | ---: |
| Default | node-2 | 172.636 s | 153.911 s | 1 |
| Default | node-3 | 170.139 s | 151.776 s | 1 |
| Intrinsic disabled | node-2 | 901.179 s | 799.753 s | 3 |
| Intrinsic disabled | node-3 | 900.375 s | 797.885 s | 3 |

With the intrinsic disabled, the first two attempts expired at each voter.
The measured interval from the second deadline to the third socket write was
217.155 s for node-2 and 220.439 s for node-3. The successful third socket
exchanges took 82.417 s and 78.671 s respectively. The trace records those
intervals without identifying what occupied the caller between attempts.

Cold reopen reproduced both ACKs in each profile, and both processes drained
their transports and released their leases. Independent verification of each
D-drive archive rejected six altered ACK cases and two altered timings.
These local measurements cover the retained old-voter receiver paths. The
full activation queue, node-6 and end-to-end publication of this maximum-size
FINAL still require the native group. [Source, timings and archive hashes](phase3-evidence/final-receiver-maintenance-be533699.json)

### Group two stopped during RESERVE publication

Run `48704558444/1` completed the first BARRIER. For the second entry,
`RESERVE`, node-1 sent the same PUBLISH to node-2 on three connections.
Node-2 read all three. During the pending publication it received four
original checkpoint acknowledgements from node-1 and node-3 for two
statements ending at cut 2. All twelve reverse transfer exchanges completed.
The leader recorded its third RPC deadline at event 4305. Node-2 reached
`PUBLICATION_VALIDATED` at event 4306, with no PUBLISH_ACK observed at the
leader. The original test failed after 12,501 seconds under its 20-hour
allowance. [Original GitHub job](https://github.com/patricklfdm/GeneralSearchEngine/actions/runs/48704558444/job/149712762600)

The archived GitHub raw bundle and the separately backed-up guest files
matched for the event stream, wire segment, calls and failures. The
retirement receipt records a verified backup and successful cleanup. The
required-four original and its acceptance replay remain open.
[Original frame hashes, event ordinals and retirement receipt](phase3-evidence/maximum-native-reserve-48704558444.json)

Two local executions restored the same 135 original files on three nodes,
verified the four prerequisite retention ACKs, and sent the recorded RESERVE
PUBLISH over TCP. On the original build the first send to ACK took 201.572 s.
After removing repeated inventory walks within one serialized vote check and
binding the immutable application completion once per pending publication,
the same exchange took 126.639 s. Both received the same ACK on attempt one
and reproduced it after a cold reopen. Each observation used two local CPU
cores and the original 300-second RPC limit. The endpoint still verifies the
live files at each protocol boundary. A same-inode change to the final image
byte was rejected after the completion had been bound. [Local replay and verified backup](phase3-evidence/maximum-reserve-publication-replay.json)

With the SHA-256 intrinsic disabled locally, the corrected receiver reached
publication validation after 479.762 s and the leader received the same ACK
after 612.110 s, on attempt three. Cold reopen reproduced the ACK. The local
seed built from clean commit `7bcd1141` passed extraction and input checks.
All 28 class files produced by the four changed runtime sources and the
changed test had matching method disassemblies in the replay and the seed.
The final runtime passed 33 Java tests across six suites, including publication
capacity, checkpoint exports, crash/reopen and mutation of a bound image.
The maximum-native workflow, run and execution-plan contracts passed 45 tests.
The complete maximum-size cloud history on that commit remains outstanding.

On the same frozen commit, a local five-voter replacement starting with an
empty application completed on its first execution. Four voters installed
the joint configuration at cut 9. The run published FINAL at cut 10 and
reopened the stable configuration at cut 11 after the barrier. An independent
reader checked the 7,020 original files and rejected all 147 prescribed
mutations across nine families. The producer and verifier archives were read
back from the D drive. Two additional suites covering retained ancestry and
promised sources passed 21 tests against the same compiled classes.
[Run, quorum selections and archive hashes](phase3-evidence/maximum-reserve-publication-replay.json)

### Maximum-size rerun passed the previous RESERVE failure point

On frozen source `7bcd1141`, leader node-1 received the RESERVE PUBLISH_ACK
from node-2 at event 4289 and from node-3 at event 4426. The slot completed
at event 4563. For each voter the original trace links the leader's send,
the peer's request and response, and the leader's read on the same TCP
exchange. The guest reported RESERVE complete at 2,799 s and PREPARE
complete at 6,198 s on its elapsed clock.
[GitHub execution 48751825853, attempt 1](https://github.com/patricklfdm/GeneralSearchEngine/actions/runs/48751825853/job/149869786135)

The first 4 MiB of the live trace were copied to the D drive and verified
by reading the archive back. The trace check rejected five altered records
and the unchanged original of the failed run `48704558444/1`. At the
11:32 UTC observation on December 11, the full replacement history and its
independent replay were still pending.
[Frame hashes, event ordinals and archive digest](phase3-evidence/maximum-native-reserve-48751825853.json)

The same original reported SEAL at 13,837 seconds. During a 60.002-second
interval after that marker, Linux counted 57.70 GiB of reads through the
JVM's system calls. The guest work device completed zero block reads and
44.78 MiB of writes. JVM CPU time increased by 53.62 user seconds and
13.41 system seconds across its threads. These counters distinguish logical
reads from storage traffic for this interval. Attribution to an image, voter,
or individual force operation requires a separate observation.

At 13:16 UTC on December 11 the guest event stream contained 24,152 complete
records and had yet to reach the joined FINAL. The diagnostic for that point
reconstructs the index-10 ACCEPT, voter-specific ACK and PROOF from the
original entry and voter identities. It also checks the certificate and
published cut on completion. On the failed maximum original it found only
node-6's ACK. On the completed empty-application control it found all three
peer ACKs and the published cut. The dated counters, control identities and
backup hash are in the [observation record](phase3-evidence/maximum-native-sealed-io-48751825853.json).

### Which voters retained the failed FINAL

For run `44854501978/1`, 57 files from the retired work disk matched the
GitHub raw artifact's inventory. After shutdown, the selected generations on
nodes 1, 2, 3 and 6 were at the same joint cut 9. Nodes 1 and 6 retained the
original index-10 FINAL entry and ACCEPT in their pending vote files. Nodes
2 and 3 had canonical empty vote files despite each reading three matching
requests. Nodes 4 and 5 remained at cut 0. Under the joint configuration
the retained votes accounted for one of five old voters and two of five new
voters. Each side required three. Only node 6 replied on a connection where
the leader read its ACK. The trace ends before the first FINAL PROOF send.
The shutdown files establish what survived, without timing individual writes.

A local replay extracted the exact GitHub seed from `48751825853/1`,
restored 148 original files from the failed run, and sent its two original
FINAL frames concurrently. Node 2 returned its first ACK in 170.394 seconds
and node 3 in 161.758 seconds. Generation maintenance occupied 152.953 and
145.796 seconds respectively inside those requests. Both votes survived cold
reopen and reproduced their ACK bytes. A reader run against the D-drive
archive rejected six altered ACKs and two altered maintenance windows. These
measurements cover the two receivers on WSL. Group acceptance still requires
the native original through the stable barrier and cold reopen, followed by
independent replay. [Original votes, seed identity, timings and archive](phase3-evidence/final-votes-and-cloud-seed-replay-7bcd1141.json)

A WSL control used the same seed from `48751825853/1` with a 1,762-byte
application image and a verified, nonempty backup. At FINAL cut 10 the leader
received ACCEPT, PROOF, APPLY and PUBLISH acknowledgements from nodes 2, 3
and 6. Nodes 2 and 3 each replied to the first ACCEPT. Node 6 required a
second send. At BARRIER cut 11 both selected peers (2 and 6) acknowledged
all four steps, and the stable configuration survived cold reopen. The
original ran once in 19 min 44 s. Independent replay took 38 min 19 s and
rejected all 149 prescribed evidence mutations. The D-drive archive passed
readback of all 17,053 entries. Maximum-image qualification still requires
the native run and its own independent replay.
[Slot receipts, seed pins and archive digest](phase3-evidence/small-backup-control-7bcd1141.json)

At 18:04 UTC on December 11, the maximum-image original in
`48751825853/1` crossed the failure point from `44854501978/1`. Each of
nodes 2, 3 and 6 read two FINAL ACCEPT requests. The leader received one
matching ACK from each and sent the resulting PROOF to all three. From
the first receiver read to the first response write, the JVM reported 527 s
on node 2, 531 s on node 3 and 481 s on node 6. The archived prefix ends
during PROOF. FINAL publication, the stable barrier, cold reopen and
independent replay require later evidence.
[Original frame hashes, timings and archive](phase3-evidence/maximum-final-accept-48751825853.json)

### Published FINAL and stable cold reopen on December 11

In the same original, node 1 published FINAL at cut 10 after receiving
ACCEPT, PROOF, APPLY and PUBLISH acknowledgements from nodes 2, 3 and 6.
The next selection used that exact published entry as its predecessor.
Nodes 1, 2 and 6 formed the new stable majority and published BARRIER at
cut 11. Node 6 then closed and reopened its owner. Its on-disk selector
identified a generation with the same cut, catalog and application as the
leader's publication. Reading the selected image and the original bootstrap
image produced the same SHA-256 over 67,108,832 bytes each.

The native JUnit test passed in 35,405 seconds. A separate offline recovery
restored all 5,715 tracked source files from this attempt's GitHub seed and
read the 39,352 recorded events from D. It reproduced both published cuts.
Removing any one of the three remote FINAL votes, omitting the cold open,
or substituting a different cut in a consistently rehashed cold generation
caused rejection. The hosted workflow still requires the complete original
artifact and its independent 150-case negative verification.
[Original test, selectors, image hashes and offline recovery receipts](phase3-evidence/maximum-native-stable-cold-48751825853.json)

### Complete original available for independent replay

The original job succeeded on attempt 1 of [run 48751825853](https://github.com/patricklfdm/GeneralSearchEngine/actions/runs/48751825853).
Its raw artifact contains 7,044 history files in 1,234 directories, totalling
31,824,826,057 bytes. The D-drive backup occupies 83,976,300 bytes as a ZIP,
including the producer workspace and receipts. An offline restore checked the
GitHub ZIP digest, the inner archive digest, every transported file and directory,
and the separately recorded collection inventory. The frozen reader restored
the 1,024 documents at sequence 41 from the source backup and verified the
new bootstrap history against the image recovered after cold reopen. Substituting
the source image digest for the bootstrap image digest was rejected.

The archive directory `v53-maximum-native-48751825853-1` contains the seed ZIP,
raw ZIP, GitHub metadata (`artifact-api.json`), the restore driver
(`restore_raw.py`) and its output (`offline-intake.json`). The hosted verifier
separately checks physical ownership, the 150 evidence mutations and reader
memory. [Offline transport and image receipt](phase3-evidence/maximum-native-raw-48751825853.json)

The [downloaded-original replay job](https://github.com/patricklfdm/GeneralSearchEngine/actions/runs/48751825853/job/150234507970)
failed before the first physical assertion. The child received the pins filename
as a string and its strict file reader called `is_file()` on that string.
The child exited after 1.07 seconds. The verified artifact contains the traceback
in `measurement/reader.log`. Both the native and queue reader CLIs now parse
their filesystem arguments as paths. Their subprocess regressions exercise the
actual module commands, including duplicate-key rejection and failure receipts.
The archived native child reproduced the exception with the original pins;
the corrected child reached the native-host capacity check on WSL.

The complete guest backup was verified on D before the VM, 32 GiB boot disk
and 1 TiB work disk were retired. The archive directory contains the GitHub
artifacts, `guest-evidence.sqlite` and `retired.json`. The cloud workflow
conclusion remains failure for this attempt.

### Publication image retention during local replay

On WSL, replay of the archived original with a 9 GiB address-space limit
reached physical validation and raised `MemoryError` after 950.6 seconds.
The publication reader was retaining fresh copies of equal image bytes in
the before/after maps for successive voters and indices. The corrected
reader shares byte-equal immutable payloads within one derivation. Each
owner, path and publication boundary still contributes its own storage charge.

A focused comparison restored the image paths for all 34 certificate-selected
publications from the D-drive backup and verified them against the producer's
original file inventory. Under the same 1.25 GiB process limit, the archived
reader exhausted memory after 18 image reads. The corrected reader retained
and rechecked all 204 paths, covering 13,690,201,728 logical bytes, with a
peak resident set of 567,956 KiB. This measurement covers the publication
maps only. The formal native gate measures a separate child across the
whole physical replay and its 150 evidence mutations.
[Scoped measurements and original artifact identity](phase3-evidence/maximum-publication-memory-48751825853.json)

The slot and activation rejection tests also use these publication captures.
One mutation copies the mutable events, journal, boundaries and transactions.
For segmented captures, every file view references the same immutable object
pool. The copy now verifies each participating pool before and after cloning
the mutable inputs. Verification includes every object's identity and bytes.
The original file views retain their per-read checks.

On the 374 file views in the archived 34 publications, one such copy used
12,160 object hashes over 25,169,016,788 bytes in the original reader.
The two complete passes over all 601 objects used 1,202 hashes over
144,046,040 bytes. On WSL, the copy took 29.702 s and 1.080 s respectively.
These timings cover preparation of a single mutation. They exclude loading
the captures, running a rejection check and the rest of physical replay.
On the smaller segmented-backup original, both positive control receipts
and all 42 individual rejection reasons matched the previous full replay.
The original file inventory matched before and after the checks. The
measurement drivers and results are in `publication-control-copy.zip` in
the same D-drive archive as the maximum original.

The corrected reader also replayed both controls on the maximum original.
All 11 semantic entries yielded 34 certificate-selected publications. Slot
replay checked 69 delivery reservations across 78 attempts. Activation
replay checked 154 calls and 77 durability boundaries. Both positive
receipts passed and all 22 slot and 20 activation mutations produced their
expected refusal reasons. The full file inventory matched before and after
this 1,152.9-second WSL check. The complete native qualification covers
additional readers and negative families.
[Maximum original control receipts and replay archive](phase3-evidence/maximum-native-controls-48751825853.json)

The next offline replay completed the original byte inventory, then hit
`MemoryError` while loading several complete voter directories for a
maintenance floor. The verifier now hashes every file in each segmented owner
tree and reads the selected generation on demand. It derives the same FLOOR
record for the maintenance check. Installation still constructs the complete
set of copies. Peer and future ledger replay use checked views when retaining
multiple observations.

At joint cut 9, the original directories of nodes 1, 2, 3 and 6 contain
134 files totaling 1,008,174,066 bytes. Under the same 768 MiB address-space
limit, the eager reader raised `MemoryError` and the corrected reader passed
with peak RSS of 226,564 KiB. Substituting node 3's directory for node 2's
failed the identity check. Removing two voters failed the majority check.
This experiment covers the cut-9 floor only. The D-drive archive contains
the earlier full-replay traceback, both readers' measurements, the input
directory list and the replay scripts in `maximum-maintenance-floor.zip` (SHA-256
`9eb98d3a3f23c085941ff62605d1cb7224cbe2e601c21a0ace2bf5ed9b7297f3`).

The complete maintenance reader at `9cba0266` then replayed all six owners
in 393.24 seconds. It bound 53 network floors and three direct floors to 182
complete copies, checked 49 retired generations and associated 3,017
retirement events with their floor lifetimes. The 31,824,826,057-byte original
inventory matched before and after replay. The offline receipt and the
4,792-test verifier log are in `maximum-maintenance-replay.zip` (SHA-256
`c751a6b2a6ef8c3cbd4b15f56db09233730236d173b5e2cae98c1d0aa8a6d468`).
The encompassing resource qualification still requires its complete physical
replay and all 150 evidence negatives.

### Seven simultaneous image copies in the retained original

Offline replay with the archived reader checked all 633 inputs to the
retirement projection against the producer's file inventory. Of the 330
retirement callbacks, 70 bound seven distinct physical paths to seven distinct
application lease owners at the same callback. The first was node 1 at event
28,452 (`SOURCE_RETIREMENT_CREATED`), with 469,761,824 application bytes.
Replacing one owner with a duplicate failed. Substituting the pre-bootstrap
source digest matched zero callbacks and failed the seven-copy check.
These observations cover the retirement projection. The formal gate also requires
the original physical and resource replay, its negatives and reader measurement.
[Projection, original collection identity and reproducible archive](phase3-evidence/maximum-native-retirement-48751825853.json)
