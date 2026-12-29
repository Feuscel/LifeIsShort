"""Create a versioned debug APK, offline checklist and checksums from one build."""
import hashlib
from html import escape
import os
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile
from zipfile import ZipFile

apk, output = map(Path, sys.argv[1:])
subprocess.run(["bash", "scripts/check-apk.sh", apk, "debug"], check=True)
name = os.environ["APP_VERSION_NAME"]
code = os.environ["APP_VERSION_CODE"]
label = f"LifeIsShort {name} ({code})"
stem = f"LifeIsShort-{name}-{code}-debug"
with ZipFile(apk) as archive:
    policies = []
    for locale, lang, title in (("raw", "en", "Privacy policy"), ("raw-fr", "fr", "Confidentialité")):
        policy = archive.read(f"res/{locale}/privacy.txt").decode()
        policies.append(f'<details lang="{lang}"><summary>{title}</summary>{escape(policy)}</details>')

page = f"""<!doctype html>
<html lang="en"><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>{label}</title>
<style>
:root{{color-scheme:light dark;font:110%/1.5 system-ui}}
body{{max-width:40rem;margin:auto;padding:1rem;overflow-wrap:anywhere}}
h1{{font-size:1.55rem;border-top:5px solid #fa4039;padding-top:1rem}}
summary,label{{display:block;padding:.8rem 0;cursor:pointer}}
details{{white-space:pre-line}}input{{width:1.3rem;height:1.3rem;vertical-align:middle}}
textarea{{width:100%;font:inherit}}
</style>
<h1>{label}</h1>
<p>Debug build · {stem}.apk</p>
<p>Check the version in Android App info. Stop if it differs.</p>
{''.join(policies)}
<h2>Device checks</h2>
<label><input type="checkbox"> The installed version matches this page.</label>
<label><input type="checkbox"> Consent and withdrawal work.</label>
<label><input type="checkbox"> Selected feeds are blocked.</label>
<label><input type="checkbox"> Allowed feeds and conversations remain accessible.</label>
<label>Test notes · Copy before closing. Nothing is sent.
<textarea rows="5">{label} · debug
</textarea></label>
</html>
"""
output.mkdir(parents=True, exist_ok=True)
with tempfile.TemporaryDirectory(dir=output) as temp:
    folder = Path(temp)
    binary = folder / f"{stem}.apk"
    shutil.copyfile(apk, binary)
    checklist = folder / f"{stem}.html"
    checklist.write_text(page, encoding="utf-8")
    (folder / f"{stem}.sha256").write_text("".join(
        f"{hashlib.sha256(file.read_bytes()).hexdigest()}  {file.name}\n"
        for file in (binary, checklist)
    ))
    folder.rename(output / stem)
print(output / stem)
