"""Regression cases for LIS translation checks."""
from pathlib import Path
from tempfile import TemporaryDirectory
import unittest

from check_translations import check


class TranslationTests(unittest.TestCase):
    def setUp(self):
        tmp = TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        self.res = Path(tmp.name)
        self.write("values/strings.xml", '<string name="title" translatable="false">LIS</string>')
        self.write("values/guide.xml", '<string name="version">%1$s (%2$d)</string>')
        self.write("values-fr/strings.xml", '<string name="version">%2$d (%1$s)</string>')

    def write(self, name, body):
        path = self.res / name
        path.parent.mkdir(exist_ok=True)
        path.write_text(f"<resources>{body}</resources>", encoding="utf-8")

    def test_split_files_and_reordered_arguments(self):
        self.assertEqual(check(self.res), 1)

    def test_missing_and_unexpected(self):
        self.write("values-fr/strings.xml", '<string name="title">LIS</string>')
        with self.assertRaises(ValueError) as error:
            check(self.res)
        self.assertIn("version: missing", str(error.exception))
        self.assertIn("title: unexpected", str(error.exception))

    def test_duplicate_in_another_file(self):
        self.write("values/other.xml", '<string name="version">Other</string>')
        self.assertRaisesRegex(ValueError, "duplicate", check, self.res)

    def test_empty_translation(self):
        self.write("values-fr/strings.xml", '<string name="version">  </string>')
        self.assertRaisesRegex(ValueError, "empty", check, self.res)

    def test_changed_placeholders(self):
        for text in ("%1$s", "%1$s %2$s", "%1$s %3$d", "%1$s %2$d %2$d", "%s %d", "%1$"):
            with self.subTest(text=text):
                self.write("values-fr/strings.xml", f'<string name="version">{text}</string>')
                self.assertRaisesRegex(ValueError, "version:", check, self.res)

    def test_literal_percent_and_styled_text(self):
        for folder in ("values", "values-fr"):
            self.write(folder + "/extra.xml", '<string name="rate"><b>%1$d</b>%%</string>'
                       '<string name="literal" formatted="false">100%</string>')
        self.assertEqual(check(self.res), 3)


if __name__ == "__main__":
    unittest.main()
