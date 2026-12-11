"""Synthetic disk/trace binding checks; no native history qualification credit."""
import copy
from pathlib import Path
import tempfile
import unittest

from . import queue_pressure_storage as m
from .test_queue_completion_run import pressure_storage


class QueuePressureStorageTest(unittest.TestCase):
    def setUp(self):
        temp=tempfile.TemporaryDirectory();self.addCleanup(temp.cleanup);self.root=Path(temp.name)
        source='00000000-0000-4000-8000-000000000001'
        digest=m.publication.sha(b'image')
        self.image_path=f'generations/a/{digest}.image'
        source_dir='sources/'+source
        self.original={'generations':None,'generations/a':None,self.image_path:b'image',
                       'generations/a/generation.gsr':b'metadata','sources':None,source_dir:None,
                       source_dir+'/'+digest+'.image':b'image',source_dir+'/source.gscp':b'packet',
                       'grants.gsr':b'journal','root.gsr':b'root'}
        self.storage=m.publication.baseline(self.original)
        usage=dict(self.storage,queued=50*1024**2)
        self.trace={'changes':[dict(usage=copy.deepcopy(usage),removed=[],added=[]) for _ in range(6)]}
        self.image_key=('APPLICATION','generation-a:'+digest+'.image')
        sizes={self.image_key:5,('APPLICATION',source+':'+digest):5,('GENERATION','a'):8,
               ('SOURCE',source):6,('MISC','current-authority'):2*1024**2,('JOURNAL','membership-grants'):32*1024**2}
        state={key:dict(unit=key[0],owner=key[1],bytes=size,claimSource='') for key,size in sizes.items()}
        self.states=[dict(state) for _ in self.trace['changes']]
        self.markers={name:dict(sequence=i*3,eventIndex=i+10,queued=usage['queued']) for i,name in enumerate(m.names())}
        self.points=[dict(event=name,node='node-1',eventIndex=marker['eventIndex'],beforeSequence=marker['sequence'],
                          afterSequence=marker['sequence']+2,files=m.file_rows(m.describe(self.original)['files'])) for name,marker in self.markers.items()]
        self.directory=self.root/m.DIRECTORY;self.directory.mkdir()
        for name in m.names():
            for relative,data in self.original.items():
                p=self.directory/name/relative
                if data is None:p.mkdir(parents=True,exist_ok=True)
                else:p.write_bytes(data)
        self.index={'schema':'gse-v53-queue-storage-captures-v1','points':self.points};self.save()

    def save(self):
        (self.directory/'index.json').write_bytes(m.publication.f.canonical(self.index))

    def value(self):
        return m.load(self.root,self.original)

    def replay(self,value):
        return m.replay(value,self.markers,self.trace,states=self.states)

    def test_same_owner_bytes_and_each_resource_transition_are_replayed(self):
        value=self.value();before=copy.deepcopy(value);result=self.replay(value);m.check_result(result)
        self.assertEqual(before,value)
        self.assertEqual([50*1024**2]*2,[p['queuedBytes'] for p in result['points']])
        self.assertEqual([2,2],[p['imageCopies'] for p in result['points']])
        self.assertEqual([10,10],[p['physicalApplicationBytes'] for p in result['points']])
        self.assertFalse(result['combinedMaximumQualified']);self.assertFalse(result['phase3Complete'])

    def test_equal_image_contents_count_as_distinct_physical_copies(self):
        result=m.describe(self.original)
        self.assertEqual(2,result['imageCopies']);self.assertEqual(10,result['physicalApplicationBytes'])

    def test_changed_snapshot_bytes_cannot_use_producer_hashes_as_authority(self):
        (self.directory/m.names()[0]/self.image_path).write_bytes(b'other')
        with self.assertRaisesRegex(ValueError,'differs from original joint authority'):self.value()

    def test_missing_or_extra_capture_directory_is_rejected(self):
        p=self.directory/m.names()[0];p.rename(self.directory/'wrong')
        with self.assertRaisesRegex(ValueError,'complete captures'):self.value()

    def test_extra_empty_storage_directory_is_not_hidden_by_file_only_hashes(self):
        (self.directory/m.names()[0]/'unowned').mkdir()
        with self.assertRaisesRegex(ValueError,'differs from original joint authority'):self.value()

    def test_symlinked_storage_or_index_is_rejected(self):
        p=self.directory/m.names()[0]/self.image_path;p.unlink();p.symlink_to(self.directory/m.names()[1]/self.image_path)
        with self.assertRaises(ValueError):self.value()
        p.unlink();p.write_bytes(b'image')
        index=self.directory/'index.json';index.rename(self.root/'index.json');index.symlink_to(self.root/'index.json')
        with self.assertRaises(ValueError):self.value()

    def test_missing_reordered_and_rehearsal_points_are_rejected(self):
        for points in (self.points[:1],list(reversed(self.points)),[dict(self.points[0],event='EIGHTH_SEND_DELIVERED'),self.points[1]]):
            self.index['points']=points;self.save()
            with self.subTest(points=points),self.assertRaisesRegex(ValueError,'exact index'):self.value()

    def test_foreign_owner_or_unrelated_queue_event_is_rejected(self):
        for field,changed,reason in (('node','node-2','original owner'),('eventIndex',999,'exact resource interval')):
            value=self.value();value['points'][0][field]=changed
            with self.subTest(field=field),self.assertRaisesRegex(ValueError,reason):self.replay(value)

    def test_moved_truncated_and_boolean_resource_sequences_are_rejected(self):
        for field,changed in (('beforeSequence',1),('beforeSequence',True),('afterSequence',6),('afterSequence',-1)):
            value=self.value();value['points'][0][field]=changed
            with self.subTest(field=field,changed=changed),self.assertRaisesRegex(ValueError,'exact resource interval'):
                self.replay(value)

    def test_extended_snapshot_cannot_overrun_the_next_snapshot(self):
        value=self.value();value['points'][0]['afterSequence']=4
        with self.assertRaisesRegex(ValueError,'exact resource interval'):
            self.replay(value)

    def test_changed_file_inventory_is_rejected(self):
        value=self.value();value['points'][0]['files']={}
        with self.assertRaisesRegex(ValueError,'original inventory'):self.replay(value)

    def test_physical_paths_require_ordered_unique_value_rows(self):
        for mode in ('object-keys','reordered','duplicate'):
            value=self.value();files=value['points'][0]['files']
            if mode=='object-keys':value['points'][0]['files']=m.describe(self.original)['files']
            elif mode=='reordered':files.reverse()
            else:files.append(files[0])
            with self.subTest(mode=mode),self.assertRaisesRegex(ValueError,'original inventory'):
                self.replay(value)

    def test_transient_storage_growth_cannot_be_hidden_by_equal_endpoints(self):
        self.trace['changes'][1]['usage']['metadata']+=1
        with self.assertRaisesRegex(ValueError,'original reservations'):self.replay(self.value())

    def test_equal_byte_image_charge_on_another_owner_cannot_cover_the_copy(self):
        state=self.states[self.points[1]['beforeSequence']]
        charge=state.pop(self.image_key)
        state['APPLICATION','foreign']=dict(charge,owner='foreign')
        with self.assertRaisesRegex(ValueError,'storage coverage original charge owner'):
            self.replay(self.value())

    def test_an_extra_byte_on_another_image_does_not_cover_an_undersized_copy(self):
        state=self.states[self.points[0]['beforeSequence']]
        other=next(key for key in state if key[0]=='APPLICATION' and key!=self.image_key)
        state[self.image_key]=dict(state[self.image_key],bytes=4)
        state[other]=dict(state[other],bytes=6)
        with self.assertRaisesRegex(ValueError,'storage coverage simultaneous owner extent'):
            self.replay(self.value())

    def test_reversible_storage_transfer_during_capture_preserves_totals_but_breaks_custody(self):
        charge=self.states[0][self.image_key]
        foreign=dict(charge,owner='foreign')
        self.trace['changes'][1].update(removed=[charge],added=[foreign])
        self.trace['changes'][2].update(removed=[foreign],added=[charge])
        with self.assertRaisesRegex(ValueError,'ownership changed during capture'):
            self.replay(self.value())

    def test_queue_only_transitions_do_not_change_physical_storage(self):
        usage=self.trace['changes'][1]['usage'];usage['counts']['CONTROL']=1;usage['leases']+=1;usage['queued']+=1024
        self.trace['changes'][1]['added']=[dict(unit='CONTROL',owner='send',bytes=1024,claimSource='')]
        self.trace['changes'][2]['removed']=self.trace['changes'][1]['added']
        m.check_result(self.replay(self.value()))

    def test_original_baseline_cannot_be_replaced_by_writer_reserved_bytes(self):
        value=self.value();value['storage']['staging']+=1
        with self.assertRaisesRegex(ValueError,'original reservations'):self.replay(value)

    def test_summary_cannot_claim_maximum_images_or_full_qualification(self):
        result=pressure_storage();m.check_result(result)
        with self.assertRaisesRegex(ValueError,'maximum original images'):m.check_result(result,image_bytes=64*1024**2)
        for field in ('phase3Complete','combinedMaximumQualified'):
            bad=copy.deepcopy(result);bad[field]=True
            with self.subTest(field=field),self.assertRaisesRegex(ValueError,'result scope'):m.check_result(bad)
        for field,changed in (('imageCopies',True),('queuedBytes',0),('reservedStagingBytes',0),('inventorySha256','0'*64)):
            bad=copy.deepcopy(result);bad['points'][0][field]=changed
            with self.subTest(field=field),self.assertRaises(ValueError):m.check_result(bad)

    def test_receipt_rejects_conflicting_extents_and_overlapping_snapshot_intervals(self):
        result=pressure_storage()
        for field,delta,reason in (('physicalBytes',-1,'original inventory'),('afterSequence',2,'capture order')):
            bad=copy.deepcopy(result);bad['points'][0][field]+=delta
            with self.subTest(field=field),self.assertRaisesRegex(ValueError,reason):
                m.check_result(bad)


if __name__=='__main__':unittest.main()
