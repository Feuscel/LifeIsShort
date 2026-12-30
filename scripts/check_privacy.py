"""Compare the published LIS policy with the offline Android policy."""
from html.parser import HTMLParser
from pathlib import Path
import re
import sys
import xml.etree.ElementTree as ET

RES = Path("app/src/main/res")
URL = "https://lis.feuscel.dev/privacy/"
CONTACT = "contact@feuscel.dev"

# Translate only these reviewed differences into the website's multi-version wording.
WEB_WORDING = {
    "open TikTok Profile. If enabled, it goes back to the chat":
        "open TikTok Inbox. Newer test builds open TikTok Profile instead. "
        "If you enable the separate DM video rule, LIS uses screen layout changes to go back to the chat",
    "Use Withdraw consent here": "In builds that support it, use Withdraw consent in the app",
}


def normalize(text):
    return " ".join(text.split())


class PolicyPage(HTMLParser):
    def __init__(self):
        super().__init__()
        self.blocks = []
        self.links = []
        self.text = None

    def handle_starttag(self, tag, attrs):
        if tag in {"p", "h2"}:
            self.text = []
        if tag == "a":
            self.links.append(dict(attrs).get("href"))

    def handle_data(self, data):
        if self.text is not None:
            self.text.append(data)

    def handle_endtag(self, tag):
        if tag in {"p", "h2"} and self.text is not None:
            self.blocks.append((tag, normalize("".join(self.text))))
            self.text = None


def check(html, res=RES):
    url = ET.parse(res / "values/strings.xml").findtext("./string[@name='privacy_url']")
    if url != URL:
        raise ValueError("Review the Android privacy URL and website check together")
    page = PolicyPage()
    page.feed(html)
    page.close()
    policy = (res / "raw/privacy.txt").read_text(encoding="utf-8")
    french = (res / "raw-fr/privacy.txt").read_text(encoding="utf-8")
    for language, text in (("English", policy), ("French", french)):
        if [word.rstrip(".") for word in text.split() if "@" in word] != [CONTACT]:
            raise ValueError(f"Check the {language} privacy contact")
    if "mailto:" + CONTACT not in page.links:
        raise ValueError("Check the website privacy contact link")

    # The website introduces supported versions before the first shared section.
    start = page.blocks.index(("h2", "Screen access"))
    intro = " ".join(text for _, text in page.blocks[:start])
    if "Newer builds also offer in-app consent and withdrawal." not in intro:
        raise ValueError("Review the website guidance on consent across versions")
    blocks = [normalize(p) for p in re.split(r"\n\s*\n", policy.strip())]
    if blocks[:2] != ["LifeIsShort (LIS) by Feuscel", "Screen access"]:
        raise ValueError("Review the Android policy introduction")
    expected = "\n".join(blocks[1:])
    for app, web in WEB_WORDING.items():
        if expected.count(app) != 1:
            raise ValueError(f"Review version-specific policy wording near {app!r}")
        expected = expected.replace(app, web)
    actual = [text for _, text in page.blocks[start:]]
    for number, (app, web) in enumerate(zip(expected.splitlines(), actual), 1):
        if app != web:
            raise ValueError(f"Website differs from app at block {number} starting with {app[:65]!r}")
    if len(actual) != len(blocks) - 1:
        raise ValueError("Website and app have different numbers of policy blocks")


if __name__ == "__main__":
    try:
        check(Path(sys.argv[1]).read_text(encoding="utf-8"))
    except ValueError as error:
        sys.exit(str(error))
