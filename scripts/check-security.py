"""Fail CI on changes to the accessibility, backup or workflow trust boundaries."""
from pathlib import Path
import re
import sys
import xml.etree.ElementTree as ET

android = "{http://schemas.android.com/apk/res/android}"
main = Path("app/src/main")


def require(ok, reason):
    if not ok:
        sys.exit(reason)


manifest = ET.parse(main / "AndroidManifest.xml")
app = manifest.find("application")
service = app.find("service")
require(service.get(android + "name") == ".ScrollBlockerService" and
        service.get(android + "permission") == "android.permission.BIND_ACCESSIBILITY_SERVICE",
        "Require Android system binding for the accessibility service")
for component in app:
    if component.get(android + "exported") == "true":
        require(component is service or
                (component.tag == "activity" and component.get(android + "name") == ".MainActivity"),
                "Review newly exported Android component")

for attr, resource, paths in [
    ("fullBackupContent", "backup_rules", ["exclude"]),
    ("dataExtractionRules", "data_extraction_rules", ["cloud-backup/exclude", "device-transfer/exclude"]),
]:
    require(app.get(android + attr) == "@xml/" + resource, f"Missing {attr}")
    rules = ET.parse(main / "res/xml" / (resource + ".xml"))
    for path in paths:
        require(any(node.get("domain") == "sharedpref" and node.get("path") == "access_consent.xml"
                    for node in rules.findall(path)), f"Exclude consent in {resource}/{path}")

for workflow in Path(".github/workflows").glob("*.y*ml"):
    for line in workflow.read_text().splitlines():
        match = re.match(r"""\s*(?:-\s*)?uses:\s*['"]?([^\s'"]+)""", line)
        if match and not match[1].startswith("./"):
            require(re.fullmatch(r"[^@]+@[0-9a-f]{40}", match[1]),
                    f"{workflow}: pin {match[1]} to a full commit")

# Guard the release job boundaries in the checked-in workflow layout.
release = Path(".github/workflows/release.yml").read_text()
jobs = dict(re.findall(r"^  (\w+):\n(.*?)(?=^  \w+:|\Z)", release.split("\njobs:\n", 1)[1], re.M | re.S))
require(set(jobs) == {"verify", "release", "publish"}, "Review release job boundaries")
signing = jobs["release"]
require("    needs: verify" in signing.splitlines() and
        "    environment: release" in signing.splitlines(),
        "Require verification and release environment approval before signing")
require("    needs: release" in jobs["publish"].splitlines(),
        "Require successful signing before publishing")
for job in ("verify", "publish"):
    require("secrets." not in jobs[job], f"Keep signing credentials out of {job}")
require(release.count("contents: write") == 1 and "contents: write" in jobs["publish"],
        "Only publication needs write access")
