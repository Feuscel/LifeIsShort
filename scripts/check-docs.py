"""Check repository-relative Markdown links and screenshots without network access."""
import re
import subprocess
import sys
from pathlib import Path
from urllib.parse import unquote, urlsplit

root = Path.cwd()
errors = []
files = subprocess.check_output(["git", "ls-files", "-z", "*.md"], text=True)
for name in filter(None, files.split("\0")):
    page = Path(name)
    body = page.read_text()
    if name == "README.md" and re.search(r"[\U0001F000-\U0001FAFF\u2600-\u27bf]", body):
        errors.append("README.md should use plain text without emoji")
    for link in re.findall(r'(?:\]\(|(?:href|src)=")([^\s")]+)', body):
        url = urlsplit(link)
        if url.scheme or url.netloc:
            continue
        target = (page.parent / unquote(url.path) if url.path else page).resolve()
        if not target.is_relative_to(root) or not target.exists():
            errors.append(f"{page}: missing {link}")
        elif url.fragment and target.suffix == ".md":
            headings = re.findall(r"^#+ (.+)$", target.read_text(), re.M)
            anchors = {re.sub(r"[^\w -]", "", h.lower()).replace(" ", "-") for h in headings}
            if unquote(url.fragment) not in anchors:
                errors.append(f"{page}: missing heading {link}")
if errors:
    sys.exit("\n".join(errors))
