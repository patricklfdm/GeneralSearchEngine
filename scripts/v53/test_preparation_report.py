import re
import unittest
import xml.etree.ElementTree as ET

from . import remove_process_hosted as hosted


def preparation_suite():
    cls = hosted.PREPARATION_CLASS
    suite = ET.Element('testsuite', name=cls, tests=str(len(hosted.PREPARATION_CASES)),
                       failures='0', errors='0', skipped='0')
    for name in sorted(hosted.PREPARATION_CASES):
        ET.SubElement(suite, 'testcase', classname=cls, name=name)
    return suite


class PreparationReportTest(unittest.TestCase):
    def test_inventory_matches_selected_junit_source(self):
        path = hosted.h.ROOT / hosted.h.MODULE / 'src/test/java' / (
            hosted.PREPARATION_CLASS.replace('.', '/') + '.java')
        source = path.read_text(encoding='utf-8')
        methods = re.findall(r'^\s*@Test\s+void\s+(\w+)\s*\(', source, re.MULTILINE)
        self.assertEqual(source.count('@Test'), len(methods))
        self.assertCountEqual(hosted.PREPARATION_CASES, methods)

    def test_order_is_irrelevant(self):
        suite = preparation_suite()
        suite[:] = reversed(list(suite))
        self.assertEqual(len(hosted.PREPARATION_CASES), hosted.preparation_test_count(suite))

    def test_missing_duplicate_unexpected_or_foreign_cases_are_rejected(self):
        for mutation in ('missing', 'duplicate', 'unlisted', 'foreign-class', 'foreign-suite', 'nested'):
            with self.subTest(mutation=mutation):
                suite = preparation_suite()
                if mutation == 'missing':
                    suite.remove(suite[0])
                    suite.set('tests', str(len(suite)))
                elif mutation == 'duplicate':
                    suite[0].set('name', suite[1].get('name'))
                elif mutation == 'unlisted':
                    suite[0].set('name', 'unknownMethod')
                elif mutation == 'foreign-class':
                    suite[0].set('classname', 'other.V53BallotAllocatorTest')
                elif mutation == 'foreign-suite':
                    suite.set('name', 'other.V53BallotAllocatorTest')
                else:
                    ET.SubElement(ET.SubElement(suite, 'testsuite'), 'testcase')
                with self.assertRaisesRegex(ValueError, 'preparation test inventory'):
                    hosted.preparation_test_count(suite)
