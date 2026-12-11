"""Exercise the real Python child entry points used by the maximum resource jobs."""
import json
from pathlib import Path
import subprocess
import sys
from tempfile import TemporaryDirectory
import unittest


@unittest.skipUnless(sys.platform == 'linux', 'resource readers measure Linux processes')
class MaximumReaderCliTest(unittest.TestCase):
    def test_both_children_read_the_pins_file_before_entering_verification(self):
        with TemporaryDirectory() as directory:
            root = Path(directory)
            pins = root / 'pins.json'
            for profile in ('native', 'queue'):
                module = 'scripts.v53.maximum_' + profile + '_reader'
                with self.subTest(profile=profile):
                    # A missing input gives a deterministic failure on any Linux host,
                    # after the real CLI has read pins and entered the measured child.
                    producer = root / 'missing-producer'
                    output = root / profile
                    command = [sys.executable, '-B', '-m', module, str(output),
                               '--producer', str(producer), '--pins', str(pins)]
                    pins.write_text('{"sourceSha256": "a", "sourceSha256": "b"}')
                    result = subprocess.run(command, capture_output=True, text=True, timeout=30)
                    self.assertNotEqual(0, result.returncode)
                    self.assertIn('REMOVE process matrix duplicate metadata key', result.stderr)
                    self.assertFalse(output.exists())

                    pins.write_text(json.dumps({key: 'a' * 64 for key in
                                                ('sourceSha256', 'buildSha256', 'toolchainSha256', 'readerSha256')}))
                    result = subprocess.run(command, capture_output=True, text=True, timeout=30)
                    self.assertNotEqual(0, result.returncode)
                    failure = json.loads((output / 'verification/receipt.json').read_bytes())['failure']
                    self.assertEqual('FileNotFoundError', failure['type'])
                    self.assertIn(str(producer), failure['message'])
                    memory = json.loads((output / 'memory.json').read_bytes())
                    self.assertEqual('FAIL', memory['status'])
                    self.assertEqual(failure, memory['failure'])
