"""Complete-cohort orchestration with real maximum seed/API/archive readers.

History/resource JVM readers and native maximum child executions are synthetic.
These tests exercise admission and failure propagation, not hosted qualification.
"""
from contextlib import ExitStack,redirect_stdout
import copy
import io
from subprocess import CompletedProcess
import unittest
from unittest.mock import patch
from . import phase3_attested_cohort as c
from . import test_maximum_resource_attested as maximum_fixture


def write_observed_page(output, value):
    page = output/'api'/'sample'/'attempt-1'/'jobs-1.json'
    page.parent.mkdir(parents=True)
    raw = b'{"jobs": []}'
    page.write_bytes(raw)
    records = {page.relative_to(output).as_posix(): dict(endpoint='actions/runs/100/attempts/1/jobs?per_page=100&page=1',
                                                        sha256=c.h.digest(raw), bytes=len(raw))}
    c.h.save(output/'api-inventory.json', records)
    value['apiInventorySha256'] = c.h.digest(c.seeds.plan.encoded(records))


def workflow_index(owner, source, first_run):
    return dict(schema=owner.INDEX_SCHEMA, source=source, cohorts={
        name: dict(kind='github', repository=c.workflows.REPOSITORY, source=source, ref=adapter.BRANCH,
                   event='workflow_dispatch', run=str(i), attempt='1', workflow=adapter.WORKFLOW)
        for i,(name,adapter) in enumerate(owner.adapters().items(), first_run)})


def write_selection_inputs(root, history, largest, pins, maximum_bundles):
    source = history['source']
    supplemental = workflow_index(c.resource_workflows, source, 800)
    c.h.save(root/'resource-workflows.json', supplemental)
    c.h.save(root/'resource-index.json', dict(schema=c.resources.INDEX_SCHEMA, source=source, members={
        name: dict(profile=row[1], pins={k:pins[k] for k in c.resources.COMMON_PINS})
        for name,row in c.resources.MEMBERS.items()}))

    def manifest(bundle, adapter, ctx):
        path = bundle/'manifest.json'
        if path.exists(): return  # Keep the real packed maximum seeds when supplied by the fixture.
        bundle.mkdir(parents=True)
        (bundle/'bundle.tar.gz').write_bytes(b'synthetic archive for mocked readers')
        c.h.save(path, dict(schema=adapter.SCHEMA, kind='seed', context=ctx, inventory=dict(files={
            'producer/source.json':pins['sourceSha256'], 'producer/build.json':pins['buildSha256']})))

    for name,adapter in c.seeds.adapters().items():
        manifest(root/'seeds'/name, adapter, history['cohorts'][name])
    for name,adapter in c.resource_workflows.adapters().items():
        ctx = supplemental['cohorts'][name]
        manifest(root/'resource-bundles'/name/c.resource_workflows.artifact_name(name, ctx, 'seed'), adapter, ctx)
    for name,adapter in c.maximum.workflows.adapters().items():
        manifest(maximum_bundles/name/'seed', adapter, largest['cohorts'][name])


class Phase3AttestedMaximumTest(unittest.TestCase):
    def setUp(self):
        self.fixture=maximum_fixture.MaximumAttestedTest();self.fixture.setUp();self.addCleanup(self.fixture.doCleanups)
        self.root=self.fixture.root;self.sha=self.fixture.value['source'];self.calls=[];self.counter=0
        self.common={k:c.seeds.read(self.fixture.data['maximum-native']/'seed.json')[k] for k in c.seeds.COMMON_PINS}
        self.index=self.root/'history-index.json';history=workflow_index(c.seeds,self.sha,600)
        c.h.save(self.index,history)
        write_selection_inputs(self.root,history,self.fixture.value,self.common,self.fixture.bundles)
        self.resource_hash=c.h.digest((self.root/'resource-index.json').read_bytes())
        self.supplemental_hash=c.h.digest((self.root/'resource-workflows.json').read_bytes())
        self.history_error=None;self.resource_error=None;self.history_change=None
        self.stack=ExitStack();self.addCleanup(self.stack.close)
        for module,name,implementation in ((c.workflows,'collect',self.observe),(c.resource_workflows,'collect',self.observe),
                (c.resource_artifacts,'bind',self.bind),(c.resources,'inspect',self.inspect),
                (c.histories,'run',self.histories),(c.resources,'run',self.resources)):
            self.stack.enter_context(patch.object(module,name,side_effect=implementation))
        for module,name in ((c,'unchanged_originals'),(c.resources,'unchanged'),(c.resource_artifacts,'unchanged')):
            self.stack.enter_context(patch.object(module,name))

    def observe(self,index,output,get):
        output.mkdir();self.calls.append(output.name)
        value=dict(status='PARTIAL',workflowExecutionAttested=True,source=self.sha,
            indexSha256=c.h.digest(index.read_bytes()),
            contractsSha256='1'*64,observationsSha256='2'*64,selectedJobs=544 if index==self.index else 15,
            priorAttempts=0,priorAttemptsRequireReview=False,cohorts={})
        write_observed_page(output,value)
        c.h.save(output/'receipt.json',value);return value

    def inspect(self,*args):
        return dict(source=self.sha,indexSha256=self.resource_hash,commonPins={k:self.common[k] for k in c.resources.COMMON_PINS})

    def bind(self,index,resource_index,inputs,bundles,output):
        output.mkdir();value=dict(status='PARTIAL',resourceArtifactsBound=True,phase3Complete=False,source=self.sha,
            executionIndexSha256=self.supplemental_hash,resourceIndexSha256=self.resource_hash,commonPins=copy.deepcopy(self.common))
        c.h.save(output/'receipt.json',value);return value

    def histories(self,index,seeds,inputs,output,*,expected_common):
        self.assertEqual([],self.fixture.calls);self.assertEqual(self.common,expected_common)
        self.assertTrue((output.parent/'maximum/binding-before/receipt.json').is_file())
        self.calls.append('histories');output.mkdir()
        if self.history_error:raise ValueError(self.history_error)
        (output/'seeds').mkdir();c.h.save(output/'seeds/receipt.json',dict(commonPins=copy.deepcopy(expected_common)))
        value=dict(status='PARTIAL',source=self.sha,indexSha256=c.h.digest(self.index.read_bytes()),
            allDeclaredHistoriesReplayed=True,workflowExecutionAttested=False,phase3Complete=False,runtimeQualified=False,
            combinedPeakResourcesQualified=False,frozenScenarioCoverageQualified=False,
            historiesReplayed=566,groupsReplayed=260,rawArchives=500,candidateWitnesses={'synthetic':True})
        c.h.save(output/'receipt.json',value)
        if self.history_change:self.history_change()
        return value

    def resources(self,index,inputs,output,*,expected_common):
        self.assertEqual([],self.fixture.calls);self.assertEqual(self.common,expected_common)
        self.calls.append('resources');output.mkdir()
        if self.resource_error:raise ValueError(self.resource_error)
        value=dict(status='PARTIAL',source=self.sha,indexSha256=self.resource_hash,allSupplementalOriginalsReplayed=True,
            phase3Complete=False,combinedPeakResourcesQualified=False,resourceWorkflowExecutionAttested=False,
            historicalCapacityPrefixQualified=False)
        c.h.save(output/'receipt.json',value);return value

    def arguments(self):
        return dict(resource_index=self.root/'resource-index.json',resource_inputs=self.root/'resources',
            resource_execution_index=self.root/'resource-workflows.json',resource_bundles=self.root/'resource-bundles',
            maximum_index=self.fixture.index,maximum_zips=self.fixture.zips,maximum_bundles=self.fixture.bundles)

    def run_gate(self):
        self.counter+=1;self.output=self.root/('cohort-'+str(self.counter));self.fixture.output=self.output/'maximum'
        with redirect_stdout(io.StringIO()):
            return c.run(self.index,self.root/'seeds',self.root/'raw',self.output,self.fixture.fixture.get,**self.arguments())

    def test_complete_entry_runs_all_prerequisites_and_maxima_with_same_preparation(self):
        result=self.run_gate()
        self.assertEqual('gse-v53-phase3-attested-cohort-v4',result['schema']);self.assertEqual('PARTIAL',result['status'])
        self.assertEqual(['workflow-before','resource-workflow-before','histories','resources',
                          'workflow-after','resource-workflow-after'],self.calls)
        self.assertEqual(['maximum-native','maximum-queue'],self.fixture.calls)
        self.assertTrue(result['maximumComponentOriginalsReplayed']);self.assertTrue(result['maximumArtifactsBound'])
        self.assertTrue(result['maximumWorkflowExecutionAttested']);self.assertEqual(2,result['maximumHistories'])
        self.assertEqual((544,15,6),tuple(result[k] for k in ('selectedJobs','supplementalJobs','maximumJobs')))
        self.assertEqual(2,result['maximumPriorAttempts']);self.assertTrue(result['priorAttemptsRequireReview'])
        for key in ('combinedPeakResourcesQualified','frozenScenarioCoverageQualified','runtimeQualified','failedOriginalsReplayed','phase3Complete'):
            self.assertFalse(result[key])
        self.assertEqual(c.seeds.shared.tc.file_hash(self.output/'maximum/receipt.json'),result['receipts']['maximum'])

    def test_default_client_reads_exact_attempt_jobs_and_artifact_pages(self):
        def github_cli(command, **kwargs):
            self.assertEqual(command[:6], ['gh', 'api', '--hostname', 'github.com', '--method', 'GET'])
            prefix = 'repos/' + c.workflows.REPOSITORY + '/'
            self.assertTrue(command[-1].startswith(prefix))
            return CompletedProcess(command, 0, stdout=self.fixture.fixture.get(command[-1][len(prefix):]))

        self.output = self.root/'default-client'
        self.fixture.output = self.output/'maximum'
        with patch.object(c.workflows, 'subprocess') as runs, patch.object(c.maximum.artifacts, 'subprocess') as artifacts, \
                redirect_stdout(io.StringIO()):
            runs.run.side_effect = artifacts.run.side_effect = github_cli
            result = c.run(self.index, self.root/'seeds', self.root/'raw', self.output, **self.arguments())
        self.assertTrue(result['maximumArtifactsBound'])
        self.assertFalse(result['phase3Complete'])
        for ctx in self.fixture.value['cohorts'].values():
            base = 'actions/runs/' + ctx['run']
            self.assertIn(base + '/attempts/' + ctx['attempt'] + '/jobs?per_page=100&page=1', self.fixture.fixture.calls)
            self.assertGreaterEqual(self.fixture.fixture.calls.count(base + '/artifacts?per_page=100&page=1'), 2)

    def test_omitted_maximum_inputs_do_not_start_old_cohort(self):
        for key in ('maximum_index','maximum_zips','maximum_bundles'):
            args=self.arguments();args.pop(key)
            with self.subTest(key=key),self.assertRaises(TypeError):
                c.run(self.index,self.root/'seeds',self.root/'raw',self.root/'missing',**args)
        self.assertEqual([],self.calls);self.assertFalse((self.root/'missing').exists())

    def test_unqualified_host_stops_before_collection_or_hashing_originals(self):
        with patch.object(c.maximum,'capacity',side_effect=ValueError('native Linux required')), \
                patch.object(c.resources,'inspect') as inspect,self.assertRaisesRegex(ValueError,'native Linux required'):
            self.run_gate()
        inspect.assert_not_called();self.assertEqual([],self.calls);self.assertEqual([],self.fixture.fixture.calls)
        self.assertEqual('FAIL',c.seeds.read(self.output/'receipt.json')['status'])

    def test_missing_maximum_archive_stops_before_any_physical_reader(self):
        (self.fixture.bundles/'maximum-queue/raw/bundle.tar.gz').unlink()
        with self.assertRaises(ValueError):self.run_gate()
        self.assertNotIn('histories',self.calls);self.assertEqual([],self.fixture.calls)
        self.assertEqual('FAIL',c.seeds.read(self.output/'receipt.json')['status'])

    def test_mixed_supplemental_dependencies_fail_before_any_history(self):
        self.common['repositorySha256']='0'*64
        with self.assertRaisesRegex(ValueError,'differs from cohort'):self.run_gate()
        self.assertNotIn('histories',self.calls);self.assertEqual([],self.fixture.calls)

    def test_maximum_source_mismatch_stops_before_external_maximum_collection(self):
        value=copy.deepcopy(self.fixture.value);value['source']='b'*40
        for row in value['cohorts'].values():row['source']=value['source']
        c.h.save(self.fixture.index,value)
        with self.assertRaisesRegex(ValueError,'maximum source'):self.run_gate()
        self.assertEqual([],self.fixture.fixture.calls);self.assertEqual([],self.calls)

    def test_foreign_attempt_or_build_in_any_seed_is_rejected_before_collection(self):
        paths = sorted((self.root/'seeds').glob('*/manifest.json'))
        paths += sorted((self.root/'resource-bundles').glob('*/*/manifest.json'))
        paths += sorted(self.fixture.bundles.glob('*/seed/manifest.json'))
        self.assertEqual(18,len(paths))
        with patch.object(c.resources,'inspect') as inspect:
            for path in paths:
                raw = path.read_bytes()
                for mismatch in ('attempt','build'):
                    value = c.seeds.plan.decode(raw)
                    if mismatch == 'attempt': value['context']['attempt']='999'
                    else: value['inventory']['files']['producer/build.json']='0'*64
                    c.h.save(path,value)
                    with self.subTest(path=path,mismatch=mismatch), self.assertRaisesRegex(ValueError,'attested cohort seed'):
                        self.run_gate()
                    self.assertEqual('FAIL',c.seeds.read(self.output/'receipt.json')['status'])
                    path.write_bytes(raw)
        self.assertEqual([],self.calls);self.assertEqual([],self.fixture.fixture.calls);inspect.assert_not_called()

    def test_run_cannot_fill_both_history_and_supplemental_workflow_slots(self):
        path=self.root/'resource-workflows.json';value=c.seeds.read(path)
        value['cohorts']['required-four']['run']=c.seeds.read(self.index)['cohorts']['profiles']['run']
        c.h.save(path,value)
        with self.assertRaisesRegex(ValueError,'run selected for multiple workflows'):self.run_gate()
        self.assertEqual([],self.calls);self.assertEqual([],self.fixture.fixture.calls)

    def test_same_source_resource_index_replacement_after_selection_rejects_before_binding(self):
        with patch.object(c.resources,'inspect',return_value=dict(source=self.sha,indexSha256='0'*64)), \
                patch.object(c.resource_artifacts,'bind') as bind,self.assertRaisesRegex(ValueError,'resource index changed'):
            self.run_gate()
        self.assertEqual(['workflow-before'],self.calls);bind.assert_not_called()

    def test_prerequisite_failure_keeps_primary_error_and_prevents_maximum_readers(self):
        for field in ('history_error','resource_error'):
            setattr(self,field,'rejected original')
            with self.subTest(field=field),self.assertRaisesRegex(ValueError,'rejected original'):self.run_gate()
            value=c.seeds.read(self.output/'receipt.json');self.assertEqual('FAIL',value['status'])
            self.assertEqual('rejected original',value['failure']['message'])
            self.assertEqual([],self.fixture.calls);self.assertFalse(value['maximumComponentOriginalsReplayed'])
            self.assertTrue((self.output/'maximum/binding-before/receipt.json').is_file())
            self.assertFalse((self.output/'maximum/replay').exists())
            setattr(self,field,None)

    def test_replay_cannot_accept_changed_retained_workflow_observations(self):
        for name in ('workflow-before','resource-workflow-before'):
            for file, payload in [('api/sample/attempt-1/jobs-1.json',b'{"jobs": 12}'),
                                  ('receipt.json',b'{"status":"FAIL"}'), ('api-inventory.json',b'{}')]:
                with self.subTest(stage=name,file=file):
                    self.calls.clear()
                    self.fixture.calls.clear()
                    self.history_change=lambda: (self.output/name/file).write_bytes(payload)
                    with self.assertRaisesRegex(ValueError,'retained workflow'):
                        self.run_gate()
                    self.assertEqual('FAIL',c.seeds.read(self.output/'receipt.json')['status'])

    def test_maximum_attempt_change_during_old_histories_rejects_whole_cohort(self):
        self.history_change=lambda:self.fixture.fixture.api['actions/runs/100'].update(run_attempt=3)
        with self.assertRaisesRegex(ValueError,'exact context'):self.run_gate()
        self.assertEqual(['maximum-native','maximum-queue'],self.fixture.calls)
        self.assertTrue((self.output/'resources/receipt.json').is_file())
        self.assertFalse(c.seeds.read(self.output/'receipt.json')['maximumComponentOriginalsReplayed'])

    def test_maximum_original_failure_does_not_accept_preceding_readers(self):
        def failed(*args):raise ValueError('native original rejected')
        with patch.object(self.fixture.modules['maximum-native'],'verify',side_effect=failed), \
                self.assertRaisesRegex(ValueError,'native original rejected'):self.run_gate()
        self.assertTrue((self.output/'histories/receipt.json').is_file())
        self.assertFalse((self.output/'workflow-after').exists())
        value=c.seeds.read(self.output/'receipt.json');self.assertEqual('FAIL',value['status'])
        self.assertFalse(value['allDeclaredHistoriesReplayed']);self.assertFalse(value['phase3Complete'])


if __name__=='__main__':unittest.main()
