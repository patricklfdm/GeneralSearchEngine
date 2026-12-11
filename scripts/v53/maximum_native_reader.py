"""One fresh-process whole native replay, with measured process high-water RSS.

Memory is an observation of this complete execution, not a frozen runtime budget
or a claim about every possible input. No replay retry or size fallback exists.
"""
import argparse
import os
from pathlib import Path
import resource
import sys
import time
from . import required_four_resource_run as m
from . import maximum_transition_capacity as capacity

SCHEMA='gse-v53-maximum-native-reader-observation-v1'
PROFILE=m.MAXIMUM_PROFILE
need=m.need


def proc_peak(raw,pid):
    """VmHWM belongs to the post-exec address space; ru_maxrss may predate exec."""
    need(type(raw) is bytes and 0<len(raw)<=16384,'maximum native proc status size')
    need(type(pid) is int and pid>0,'maximum native proc status process binding')
    lines=[line.split() for line in raw.decode('ascii').splitlines()]
    pids=[v[1:] for v in lines if v and v[0]=='Pid:']
    peaks=[v[1:] for v in lines if v and v[0]=='VmHWM:']
    need(len(pids)==1 and len(pids[0])==1 and pids[0][0].isdigit() and int(pids[0][0])==pid,
         'maximum native proc status process binding')
    need(len(peaks)==1 and len(peaks[0])==2 and peaks[0][0].isdigit() and int(peaks[0][0])>0 and peaks[0][1]=='kB',
         'maximum native proc status peak units')
    return int(peaks[0][0])*1024


def run(output,producer,pins):
    output=Path(output)
    need(not output.resolve().is_relative_to(Path(producer).resolve()),'maximum native measurement original separation')
    output.mkdir(parents=True,exist_ok=False)
    start=time.monotonic_ns();cpu=time.process_time_ns()
    value=dict(schema=SCHEMA,status='FAIL',profile=PROFILE,processId=os.getpid(),
               scope='fresh-process-whole-resource-verification',retries=0,
               wholeReaderMemoryQualified=False,phase3Complete=False)
    try:
        need(sys.platform=='linux','maximum native reader Linux RSS units')
        m.verify(output/'verification',producer,PROFILE,pins)
        value['status']='PASS'
    except BaseException as error:
        value['failure']=dict(type=type(error).__name__,message=str(error));raise
    finally:
        failing=sys.exc_info()[0] is not None
        value.update(elapsedNanos=time.monotonic_ns()-start,cpuNanos=time.process_time_ns()-cpu)
        receipt=output/'verification/receipt.json'
        value['verificationReceiptSha256']=m.tc.file_hash(receipt) if receipt.is_file() else None
        try:
            raw=Path('/proc/self/status').read_bytes();peak=proc_peak(raw,os.getpid())
            (output/'memory-status.txt').write_bytes(raw)
            value.update(peakRssBytes=peak,procStatusSha256=m.h.digest(raw),rssSource='/proc/self/status:VmHWM',
                         rusagePeakRssBytes=resource.getrusage(resource.RUSAGE_SELF).ru_maxrss*1024)
        except BaseException as error:
            value.update(status='FAIL',measurementFailure=dict(type=type(error).__name__,message=str(error)))
            if not failing:raise
        finally:m.h.save(output/'memory.json',value)
    return value


def result(output,pins):
    """Validate the complete child result and exact measurement/result binding."""
    m.check_pins(pins)
    output=Path(output);value=m.read(output/'memory.json')
    fields={'schema','status','profile','processId','scope','retries','wholeReaderMemoryQualified','phase3Complete',
            'elapsedNanos','cpuNanos','peakRssBytes','verificationReceiptSha256','procStatusSha256','rssSource','rusagePeakRssBytes'}
    need(type(value) is dict and set(value)==fields and value['schema']==SCHEMA and value['status']=='PASS' and
         value['profile']==PROFILE and value['scope']=='fresh-process-whole-resource-verification' and
         type(value['retries']) is int and value['retries']==0 and
         all(type(value[k]) is int and value[k]>0 for k in ('processId','elapsedNanos','peakRssBytes','rusagePeakRssBytes')) and
         value['rssSource']=='/proc/self/status:VmHWM' and
         type(value['cpuNanos']) is int and value['cpuNanos']>=0 and
         value['wholeReaderMemoryQualified'] is False and value['phase3Complete'] is False,
         'maximum native complete reader measurement')
    raw=m.h.snapshot.s.regular(output/'memory-status.txt',16384)
    need(m.h.digest(raw)==value['procStatusSha256'] and proc_peak(raw,value['processId'])==value['peakRssBytes'],
         'maximum native measured proc status binding')
    path=output/'verification/receipt.json';qualified=m.read(path)
    need(value['verificationReceiptSha256']==m.tc.file_hash(path),'maximum native measurement result binding')
    need(type(qualified) is dict and qualified.get('schema')==m.SCHEMA and qualified.get('status')=='PASS' and qualified.get('profile')==PROFILE and
         qualified.get('scope')=='maximum-native-required-four-observed-ownership' and
         all(qualified.get(k)==v for k,v in pins.items()) and
         all(qualified.get(k) is True for k in ('originalFirst','originalPreserved','observedResourcesQualified')) and
         all(qualified.get(k) is False for k in ('combinedResourcesQualified','phase3Complete')),
         'maximum native measured qualification scope')
    m.check_markers(qualified,PROFILE);m.check_result(qualified.get('qualification'),PROFILE)
    capacity.validate(qualified.get('verificationCapacity'),'verify')
    need(all(m.shared.hash_field(qualified.get(k)) for k in ('producerReceiptSha256','rawInventorySha256')),
         'maximum native measured original binding')
    return qualified,value


def observe(output,producer,pins):
    """Use one child, so prior preparation/parent peaks cannot contaminate RSS."""
    m.check_pins(pins)
    output=Path(output).absolute();producer=Path(producer).absolute()
    need(not output.resolve().is_relative_to(producer.resolve()),'maximum native measurement original separation')
    output.mkdir(parents=True,exist_ok=False);m.h.save(output/'pins.json',pins)
    command=[sys.executable,'-B','-m','scripts.v53.maximum_native_reader',str(output/'reader'),
             '--producer',str(producer),'--pins',str(output/'pins.json')]
    execution=m.h.execute(command,m.h.ROOT,output/'reader.log',stage='maximum-native-whole-reader')
    m.h.save(output/'execution.json',dict(command=command,**execution))
    need(type(execution.get('exit')) is int and execution['exit']==0,
         'maximum native reader process failed; observations retained')
    need(m.read(output/'pins.json')==pins,'maximum native measurement pins changed')
    m.check_pins(pins)
    return result(output/'reader',pins)


if __name__=='__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('output', type=Path)
    parser.add_argument('--producer', type=Path, required=True)
    parser.add_argument('--pins', type=Path, required=True)
    args = parser.parse_args()
    run(args.output, args.producer, m.read(args.pins))
