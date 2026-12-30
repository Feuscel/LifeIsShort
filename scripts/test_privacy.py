"""Small offline examples for the differences between app and web policies."""
from pathlib import Path
from tempfile import TemporaryDirectory
import unittest

from check_privacy import check

PAGE = """<p>Newer builds also offer in-app consent and withdrawal.</p>
<h2>Screen access</h2>
<p>We open TikTok Inbox. Newer test builds open TikTok Profile instead.
If you enable the separate DM video rule, LIS uses screen layout changes to go back to the chat.</p>
<p>No <strong>ads</strong> &amp; no tracking.</p>
<p>In builds that support it, use Withdraw consent in the app.</p>
<p>Email <a href="mailto:contact@feuscel.dev">contact@feuscel.dev</a>.</p>"""


class PrivacyTests(unittest.TestCase):
    def setUp(self):
        tmp = TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        self.res = Path(tmp.name)
        for folder in ("raw", "raw-fr", "values"):
            (self.res / folder).mkdir()
        (self.res / "values/strings.xml").write_text(
            '<resources><string name="privacy_url">https://lis.feuscel.dev/privacy/</string></resources>')
        (self.res / "raw-fr/privacy.txt").write_text("Contactez contact@feuscel.dev.")
        (self.res / "raw/privacy.txt").write_text("""LifeIsShort (LIS) by Feuscel

Screen access

We open TikTok Profile. If enabled, it goes back to the chat.

No ads & no tracking.

Use Withdraw consent here.

Email contact@feuscel.dev.""")

    def test_allowed_differences_and_html(self):
        check(PAGE, self.res)

    def test_web_drift(self):
        for phrase in ("no tracking", "TikTok Inbox", "TikTok Profile", "Withdraw consent",
                       "in-app consent", "mailto:contact", "screen layout changes"):
            with self.subTest(phrase=phrase):
                self.assertRaises(ValueError, check, PAGE.replace(phrase, "changed"), self.res)
        self.assertRaises(ValueError, check, PAGE + "<p>Extra claim</p>", self.res)

    def test_app_drift(self):
        for path, phrase in (("raw/privacy.txt", "No ads"), ("raw/privacy.txt", "TikTok Profile"),
                             ("raw-fr/privacy.txt", "contact@"), ("values/strings.xml", "https:")):
            with self.subTest(path=path, phrase=phrase):
                file = self.res / path
                original = file.read_text()
                file.write_text(original.replace(phrase, "changed"))
                self.assertRaises(ValueError, check, PAGE, self.res)
                file.write_text(original)


if __name__ == "__main__":
    unittest.main()
