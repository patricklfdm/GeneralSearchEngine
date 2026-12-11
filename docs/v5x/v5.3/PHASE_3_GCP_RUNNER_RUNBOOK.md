# Dedicated GCP runner for Phase 3

The operator selected the GCP self-hosted option on 2026-11-15. No VM, disk,
firewall, registration token, runner service or large original was created by
this preparation. Pricing and capacity rationale are in the
[comparison](PHASE_3_LARGE_RUNNER_PREPARATION.md). GCP is cheaper in that fixed
compute/disk comparison; transfer charges and runtime can change the total.

## December 11 maximum-native Group 2

The December 11 dispatch used commit `7bcd1141` on
`experiment/v53-maximum-native-7bcd1141` in project `gse-research-517101`,
zone `us-central1-a`. Run `48751825853`, attempt 1, has a 20-hour original
history budget, 300-second RPCs and a 23-hour execution job. The VM's recorded
deletion deadline was December 13 at 17:07:45 UTC. Recheck its lifetime receipt
if the VM is restarted. [GitHub run](https://github.com/patricklfdm/GeneralSearchEngine/actions/runs/48751825853)

The WSL service for this attempt is `gse-v53-native-retire-7bcd1141.service`.
Its backup directory is
`/mnt/d/GSE-research-archives/v53-maximum-native-48751825853-1`.
Use `launch.json` and `lifetime.json` there to identify this attempt's VM and
disks. After completion, check `off-host-verified.json` for the guest backup
and `retired.json` for cleanup. If the VM expires while WSL is offline and
the backup is incomplete, retain the sole work disk until recovery and
readback are complete. Storage charges continue during that interval.

## Review before creation

Use one on-demand `e2-standard-8` VM (8 vCPU / 32 GiB), Ubuntu 24.04 x86-64,
32 GiB boot disk and 1,024 GiB `pd-balanced` workspace. Proposed region is
`us-central1`, consistent with the estimate. A `us-west4` subnet
cannot be attached in this region. Before authorization, select
an existing approved regional subnet or review a new dedicated subnet; do not
silently alter the V5.2 network. Zone/quota, image identity, network access and
the final price remain deployment prerequisites. Collect project, quota,
image and network inventory in `gse-research-517101`
(project number `702475729168`) before creating the runner. The
[November 16 prelaunch review](PHASE_3_PRELAUNCH_REVIEW.md) measured the retired
project. This topology needs 1056 GiB of available regional SSD quota and a
dedicated network with IAP-only SSH.

On December 10 the regional catalogue reported 2,048 GiB of unused SSD quota
and 24 available E2 vCPUs. The project-wide CPU quota had 12 vCPUs available.
Queries for the planned VM, disks, network, subnet and firewall returned zero
matches. GitHub listed only the V5.2 runner. Recheck these observations before
creating the V5.3 host.

The dated launch scripts and receipts under `target/v53-*` belong to their
original campaign and contain its project and physical resource IDs. Start a
fresh inventory for this project before using the deployment templates below.

No application service account, WIF credential or production secret belongs on
this runner. It executes local multi-process qualification and uploads evidence
to GitHub. Use a dedicated runner user and data volume, with no unrelated builds.
The label is a routing selector, not an authorization boundary: review the public
repository's self-hosted workflow access before bringing it online, and remove
the runner registration when this campaign finishes. Do not give arbitrary PR
jobs this host.

The following are **future deployment templates, not executed commands**. Do
not execute before the operator says to start, the SSD quota is sufficient and
fresh read-only checks confirm all proposed names are unused. If any name is
already present, inspect its ID/ownership rather than reusing or deleting it.
Existing networks and firewall rules are not edited.

```bash
export V53_PROJECT=gse-research-517101
export V53_SUBNET=gse-v53-large-us-central1
export V53_IMAGE=ubuntu-2404-noble-amd64-v20261210

# Recheck image numeric ID 6947620443443865323 and READY/X86_64 before creation.
gcloud compute images describe "$V53_IMAGE" --project=ubuntu-os-cloud \
  --format='json(name,id,status,architecture,deprecated)'

# Future isolated network: no shared application ports or public SSH/RDP.
gcloud compute networks create gse-v53-large-net \
  --project="$V53_PROJECT" --subnet-mode=custom
gcloud compute networks subnets create "$V53_SUBNET" \
  --project="$V53_PROJECT" --network=gse-v53-large-net \
  --region=us-central1 --range=10.253.0.0/24
gcloud compute firewall-rules create gse-v53-large-iap \
  --project="$V53_PROJECT" --network=gse-v53-large-net \
  --direction=INGRESS --action=ALLOW --rules=tcp:22 \
  --source-ranges=35.235.240.0/20 --target-tags=gse-v53-large-evidence
```

During the December 10 Group 2 preflight, Ubuntu marked the December 5 image
(ID `6594558923233974588`) deprecated and identified the December 10 image above
as its replacement. Both carry the Ubuntu 24.04 LTS license. The replacement
was READY on x86-64. The offline preflight checks its exact name, numeric ID,
publisher URL, status and deprecation field. Record a fresh observation before
launch. The deployment pin is separate from the experimental source `218bda39`.

Keep the exact image name/ID in the deployment receipt. If its observation
changes, refresh and review the plan; do not silently select a moving family.

```bash
: "${V53_PROJECT:?review project}"
: "${V53_SUBNET:?review us-central1 subnet}"
: "${V53_IMAGE:?pin exact Ubuntu 24.04 amd64 image}"
gcloud compute instances create gse-v53-large-runner \
  --project="$V53_PROJECT" --zone=us-central1-a \
  --max-run-duration=56h --instance-termination-action=DELETE \
  --machine-type=e2-standard-8 --provisioning-model=STANDARD \
  --subnet="$V53_SUBNET" --network-tier=PREMIUM \
  --image-project=ubuntu-os-cloud --image="$V53_IMAGE" \
  --boot-disk-size=32GB --boot-disk-type=pd-balanced --boot-disk-auto-delete \
  --create-disk=name=gse-v53-large-work,type=pd-balanced,size=1024GB,device-name=v53-work,auto-delete=no \
  --no-service-account --no-scopes \
  --tags=gse-v53-large-evidence \
  --metadata=block-project-ssh-keys=TRUE \
  --labels=purpose=v53-large-evidence
```

The 56-hour provider timer covers the second group's VM lifetime. Compute
Engine sets the termination timestamp when the VM enters `RUNNING`. Stopping
and starting a VM with a duration sets a new timestamp, so record the value
again if it is restarted. The workload's own round limit is 20 hours.
[Compute Engine runtime limits](https://docs.cloud.google.com/compute/docs/instances/limit-vm-runtime)

Once the VM is running, read the deployed settings before registering the runner.
In WSL, set `V53_ATTEMPT_BACKUP` to this attempt's existing backup directory on
the mounted D drive. The following block saves the observations there so the
disk IDs are available even after the VM disappears.

```bash
(
  set -eu
  backup=$(realpath -e -- "${V53_ATTEMPT_BACKUP:?set the off-host attempt directory}")
  if [[ $(findmnt -n -o TARGET --target "$backup") != /mnt/d ]]; then
    echo "Backup directory must be on the mounted D drive" >&2
    exit 1
  fi
  receipt=$(mktemp -d -- "$backup/runner-lifetime.XXXXXX")
  echo "Runner lifetime observations in $receipt"
  vm=gse-v53-large-runner
  work=gse-v53-large-work
  zone=us-central1-a
  gcloud compute instances describe "$vm" --project="$V53_PROJECT" --zone="$zone" --format=json > "$receipt/vm.json"
  for disk in "$vm" "$work"; do
    gcloud compute disks describe "$disk" --project="$V53_PROJECT" --zone="$zone" --format=json > "$receipt/$disk.json"
  done
  jq -e -s --arg project "$V53_PROJECT" --arg zone "$zone" --arg vm "$vm" --arg work "$work" '
    . as [$v, $boot, $data] |
    ("https://www.googleapis.com/compute/v1/projects/" + $project + "/zones/" + $zone) as $base |
    select(length == 3 and $v.selfLink == ($base + "/instances/" + $vm) and $v.status == "RUNNING"
      and $v.deletionProtection == false and $v.scheduling.instanceTerminationAction == "DELETE"
      and $v.scheduling.maxRunDuration.seconds == "201600"
      and ($v.resourceStatus.scheduling.terminationTimestamp | type == "string" and length > 0)
      and $boot.selfLink == ($base + "/disks/" + $vm) and $data.selfLink == ($base + "/disks/" + $work)
      and $boot.sizeGb == "32" and $data.sizeGb == "1024"
      and $boot.users == [$v.selfLink] and $data.users == [$v.selfLink]
      and ([$v.id, $boot.id, $data.id] | all(type == "string" and test("^[1-9][0-9]*$")))
      and ($v.disks | length == 2)
      and any($v.disks[]; .source == $boot.selfLink and .boot == true and .autoDelete == true)
      and any($v.disks[]; .source == $data.selfLink and .deviceName == "v53-work" and .boot == false and .autoDelete == false)) |
    {vmId: $v.id, bootDiskId: $boot.id, retainedWorkDiskId: $data.id,
     terminationTimestamp: $v.resourceStatus.scheduling.terminationTimestamp}
  ' "$receipt/vm.json" "$receipt/$vm.json" "$receipt/$work.json" > "$receipt/lifetime.json"
  cat "$receipt/lifetime.json"
)
```

An empty result or nonzero exit calls for inspecting the observed settings
before dispatch. At the provider deadline the VM and boot disk can be deleted
while WSL is offline. The retained work disk continues to incur storage fees
until the backup is verified and that disk is deleted.

The template uses an ephemeral external IPv4 for outbound Actions traffic;
ingress must use the reviewed SSH/IAP route, with no public replication ports.
No firewall change is implicit here. See the official
[create flags](https://docs.cloud.google.com/sdk/gcloud/reference/compute/instances/create)
and [disk procedure](https://docs.cloud.google.com/compute/docs/disks/add-persistent-disk).

## Offline recovery of the Group 2 launch inputs

The D-drive recovery ZIP for `218bda39759c86f78a04938e28d88c1bf3d3eb9c`
contains a standalone Git bundle, the local preparation seed, Temurin
21.0.12+8 and the wrapper-pinned Maven 3.9.11 distribution. Restore it
on x86-64 Linux with Git and Python 3.11 (including tarfile data filters).
Use a Linux filesystem with execute permission for the restored tools.

```bash
(
  set -e
  archive=/mnt/d/GSE-research-archives/group2-offline-218bda39.zip
  expected=cb4e2e74b38690447fe7a01683f9c7ab86cb062915577772db3d76a18b8d2efe
  printf '%s  %s\n' "$expected" "$archive" | sha256sum --check
  work=$(mktemp -d)
  unzip -p "$archive" recover.py > "$work/recover.py"
  unshare --user --map-root-user --net python3.11 -I -B "$work/recover.py" \
    "$archive" "$work/restored" "$expected"
  cat "$work/restored/restore.json"
)
```

An offline restore from this 273,012,323-byte backup saw only the loopback
interface. It checked all 5,700 tracked files against the preparation seed,
reproduced all 2,133 build files byte-for-byte and passed the seven worker-entry
tests. The receipt is stored beside the ZIP as `group2-offline-218bda39-restore.json`.
This establishes input recovery. Formal qualification requires the original
native run, its run-bound artifacts and independent replay.

## Configure the actual workspace

Inspect the attached disk by device ID and cloud disk ID before formatting.
Format only the newly created empty workspace disk as ext4, mount it at
`/srv/gse-v53`, and persist its filesystem UUID in `fstab`. Existing partitions,
filesystems or evidence require investigation; never blindly run `mkfs` on a
reused device. Put the runner installation, `_work` (including `_temp` and
`_tool`), Maven cache and retained archives on this volume. The boot disk is not
the evidence workspace.

Before the maximum-native dispatch, save the guest's CPU model and the
effective JDK SHA-256 settings next to the machine and disk receipts. Use the
same JDK as the test worker. These observations help compare installations of
the same machine type. On run 48536120085 the Compute API reported Intel
Broadwell, but the original attempt did not record the worker's intrinsic flags.

The maximum-native test now prints `v53MaximumNativeWorker` in its Maven log
before creating the original seed. The line contains the worker PID, JDK
version, effective `UseSHA` and effective `UseSHA256Intrinsics`. The maximum
profile unlocks diagnostic options so the forked test JVM can read the latter
flag. A value of `false` means disabled and `unavailable` means the JVM could
not report it. Compare this line with the guest probe when interpreting a run.

```bash
lscpu
"$JAVA_HOME/bin/java" -XX:+UnlockDiagnosticVMOptions -XX:+PrintFlagsFinal -version 2>&1 \
  | grep -E 'UseSHA(256Intrinsics)?[[:space:]]|version "'
```

On WSL, sixteen SHA-256 passes over the recovered 67,108,832-byte image took
0.57–0.58 CPU seconds with the local JVM default and 4.39–4.41 with its
SHA-256 intrinsic disabled. This probe measured thread CPU over bytes already
in memory. It establishes sensitivity to hardware acceleration for that
operation. End-to-end timing still requires the native history.

A second local probe sent one fixed duplicate prefix request to the restored
leader from run 48536120085. Both JVM configurations returned identical reply
bytes and read about 539 MB per call. Across three calls per configuration,
median thread CPU was 0.341 s with the intrinsic and 2.262 s with it disabled.
The native worker's settings and its complete execution time still require
measurement. [Samples and archive digest](phase3-evidence/restored-prefix-sha-48536120085.json)

Install the runner using GitHub's current repository **Settings → Actions →
Runners → New self-hosted runner → Linux x64** instructions, checking the supplied
download hash. Use a short-lived registration token on the VM; do not commit it
or place it in this plan. Configure `--name gse-v53-large-runner`,
`--labels gse-v53-large-evidence`, and an absolute work directory under
`/srv/gse-v53`. Keep the runner offline until registration/source review is
complete. [Runner installation](https://docs.github.com/en/actions/how-tos/manage-runners/self-hosted-runners/add-runners).

The repository setup action supplies pinned Temurin and Python; use its exact
tool versions and checksum-pinned Maven wrapper. Validate that the service user
can write the workspace/tool cache and establish local TCP sockets. No changes
to the existing local WSL/V5.2 runner are required.

The dedicated user's home must also be on `/srv/gse-v53`, so default Maven and
other caches cannot fill the 32 GiB boot disk. Set
`AGENT_TOOLSDIRECTORY=/srv/gse-v53/runner/_work/_tool` in the runner's own `.env`
before starting its service, and make that path owned by the service user.
This is supported by [setup-python on Ubuntu self-hosted runners](https://github.com/actions/setup-python/blob/main/docs/advanced-usage.md#ubuntu).
Keep `_work/_temp` on the same filesystem, and confirm the service user's
effective environment rather than only an interactive shell. Install native
runner prerequisites (`git`, `curl`, `tar`, `gzip`, `unzip`, CA certificates and
the runner's published Linux dependencies) before starting the service.
Registration and runner tokens belong only on that dedicated host, never in
retained evidence. Do not install GCP application credentials on the runner.

From the reviewed checkout on that machine:

```bash
export V53_WORKSPACE=/srv/gse-v53/runner/_work/GeneralSearchEngine/GeneralSearchEngine
findmnt -T "$V53_WORKSPACE"
df -h "$V53_WORKSPACE"
python3.11 -B -m scripts.v53.large_runner_readiness --workspace "$V53_WORKSPACE"
```

The probe checks all five existing gates, reports every blocker and exits 2 if
any is blocked. It neither builds nor starts a workload. An empty-host PASS is
only preparation: each workflow checks capacity again after its actual inputs
arrive. Final replay needs 448 GiB free **after** inputs, so retain failed runs
off-host or expand storage if needed; never delete originals just to pass.

## Manual workflow registration, separately reviewed

Remote master was read again on 2026-11-16 UTC:
`1216bc9e87fd6cc0ce96c44903864a882950035e`. Four manual workflows still require
default-branch registration: queue-resources, maximum-transition,
maximum-native-resources and maximum-queue.

A refreshed local review package is at `target/v53-prelaunch-20261116/registration/`:
`master-registration.patch`, `stubs/`, `manifest.json`, `PR.md` and `COMMANDS.md`.
The previous package is retained unchanged. Its four
default-branch stubs deliberately fail with an explanation if run from master.
They contain no checkout, cloud action or self-hosted job. Their purpose is
registration only; dispatch against the reviewed V5.3 branch uses that branch's
complete workflow, source guards and independent readers. The manifest hashes
both the stubs and actual development workflow bytes. No patch was applied to
master and no registration PR was created.

Before applying in a separately reviewed default-branch checkout, confirm that
these paths are still absent, check the patch with `git apply --check`, and
inspect the resulting diff. After merging registration, verify dispatchability
through the API without dispatching. Do not merge all unfinished V5.3 code merely
to register the four entries. Regenerate the execution plan from the final clean
development source; never treat this preparation's baseline SHA as new evidence.

## Execution and retirement procedure

The ordinary queue-resources workflow uses a GitHub-hosted runner. The
three large workflows share a serialized queue on the dedicated host so each
history retains its reservations. For a new authorized execution, use the
frozen planner's commands and record its own source, attempt and resource IDs.

Record VM/disk IDs, source/ref, run/attempt, start/stop times, input/output sizes
and egress estimates. Retain raw failures and replay results. Verify downloaded
archives and hashes before de-registering the runner and deleting the VM/disk.
`auto-delete=no` preserves the data disk on VM deletion; it continues to incur
charges until deliberately removed. Stopping compute alone is not final cleanup.

For maximum-native and maximum-queue, preserve both the guest workspace and the
original GitHub ZIP containers. The runner's artifact download step extracts
`manifest.json` and `bundle.tar.gz`. Those files preserve the bundle, but the
outer ZIP has its own GitHub digest. Download each exact-attempt seed and raw
artifact by ID as it becomes available, using the
[ZIP and bundle directory layout](PHASE_3_MAXIMUM_EXTERNAL_ATTESTATION.md#bind-the-actual-retained-bytes).
Verify the repository, workflow, ref, commit, run and attempt, then the ZIP byte
count and SHA-256. Check both member hashes against the guest download when it
exists. Save the API metadata with the copy. A failed upload can leave the only
raw evidence on the guest work disk. Keep the disk until that evidence has been
backed up and verified off-host.

For an offline check after retirement, recover the guest's
`download-seed/{manifest.json,bundle.tar.gz}` and
`execute/artifact/{manifest.json,bundle.tar.gz}` from the archived attempt.
If the verification job downloaded the raw artifact, also recover
`download-raw/{manifest.json,bundle.tar.gz}`. The retained
`restore_evidence.py guest PATH OUTPUT` command checks the guest file's
content chunks. Pass each recovered directory, its original GitHub ZIP and the
archived artifact metadata to `scripts.v53.maximum_resource_artifacts.zip_binding`
using the attempt's original context, profile and artifact kind. This reads
the compressed members directly and avoids expanding the whole experiment.

This procedure recovered the successful maximum-transition attempt
`43876770063/2` from D. The producer's raw bundle and the verification job's
download both matched GitHub artifact `14324108620` and the original passing
receipt. Its inventory describes 18,448 files and 69,312,624,274 bytes. For
the failed maximum-native attempt `44854501978/1`, the seed and the producer's
raw bundle also matched. The verification job had no raw download, and the
owning verifier reproduced its recorded refusal on the failed execution. Both
checks rejected a different attempt and seed ZIP metadata supplied for the
raw ZIP. The current paid attempt needs its own original and physical
replay. [Offline recovery measurements](phase3-evidence/offline-transport-43876770063-44854501978.json)

To repeat those two historical checks from the repository root with the
December 1 guest archive mounted on D, run the saved driver in a fresh local
temporary directory. It writes its receipt there and leaves the archive intact.

```bash
(
  set -eu
  tmp=$(mktemp -d)
  cp /mnt/d/GSE-research-archives/v53-offline-transport-recovery-20261210/qualify.py "$tmp/"
  printf '%s  %s\n' 1d4717daf9d304fb9db910e880e1ff0b37c566fa70fab8b42421aaebcd0b259c "$tmp/qualify.py" | sha256sum --check
  PYTHONPATH="$PWD" python3.11 -B "$tmp/qualify.py"
  cmp "$tmp/result.json" docs/v5x/v5.3/phase3-evidence/offline-transport-43876770063-44854501978.json
)
```

Retirement order: stop accepting runner jobs after the active workflow finishes;
download and verify original/replay inventories off-host; remove runner registration;
verify the recorded VM/disk IDs still match; delete only that VM, its retained
work disk and this campaign's isolated firewall/subnet/network. Check the resource
API again for absence. Keep cleanup observations and cost/egress notes with the
run record. If evidence transfer is incomplete, preserve the disk and record its
ongoing cost rather than deleting the only copy. Never use broad project cleanup
or alter the existing V5.2 runner/network during this process.

### Recovering the sole work disk after a provider deadline

For [second-group run 48536120085, attempt 1](https://github.com/patricklfdm/GeneralSearchEngine/actions/runs/48536120085),
the provider deadline was 2026-12-12 19:24:38 UTC. The recorded VM termination
action was `DELETE`, with auto-delete enabled for the boot disk and disabled
for the 1 TiB work disk. Use the attempt's own off-host observations for recovery.
The following paths and IDs identify that historical attempt.

1. On return, read `launch.json`, `lifetime.json` and `work-disk-observed.json`
   from `D:\GSE-research-archives\v53-maximum-native-48536120085-1`. Query
   `gse-research-517101`, zone `us-central1-a`, for the VM and work disk. Match
   the disk's numeric ID `5800258082511992091` and check its attachments. An
   unexpected attachment or ID requires investigation before any recovery action.
2. If the original VM is still available, use the normal backup monitor. If the
   VM is gone and the D-drive guest copy is incomplete, retain the detached
   disk. Recovery requires a Linux host in the same zone. Attach the disk
   read-only, keep auto-delete disabled, and mount its ext4 filesystem read-only
   with journal replay disabled (`ro,noload`). If it cannot be read that way,
   preserve the original while assessing recovery on a separate copy.
3. Copy the exact attempt directory under
   `runner/_work/GeneralSearchEngine/GeneralSearchEngine/target/v53-maximum-native-hosted/48536120085-1`
   and the `retained` directory from the disk. Include partial execution files.
   Write any recovery archive to separate storage with sufficient capacity.
   Verify its complete path inventory, file lengths and contents against the
   source, and verify the archive digest again on D. Keep the GitHub artifact
   ID and ZIP digest records alongside it. The seed ZIP alone covers only the
   prepared inputs.
4. Record the run, attempt, source, disk ID and verified backup digest. Detach
   the disk from the recovery host, recheck its ID and absence of attachments, then
   delete that exact disk and verify its absence. Retire any temporary recovery
   resources and record the time. An absent VM or an incomplete backup leaves
   work-disk retirement pending.
