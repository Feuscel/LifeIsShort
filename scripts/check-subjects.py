"""Check PR titles and non-merge commit subjects without executing their text."""
import argparse
import re
import subprocess
import sys
from pathlib import Path

FORMAT = "[FEATURE], [BUGFIX], [DOCS] or [CHORE] followed by one space and a summary"


def valid(subject, *, merged=False):
    if merged:
        subject = re.sub(r" \(#[1-9][0-9]*\)$", "", subject)
    match = re.fullmatch(r"\[(?:FEATURE|BUGFIX|DOCS|CHORE)\] (\S.*)", subject)
    if not match or subject != subject.rstrip():
        return False
    summary = match[1]
    return (not summary.startswith("[") and any(c.isalpha() for c in summary)
            and not re.search(r"#[0-9]+", summary))


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    source = parser.add_mutually_exclusive_group(required=True)
    source.add_argument("--message", type=Path)
    source.add_argument("--range", dest="revisions", nargs=2, metavar=("BASE", "HEAD"))
    parser.add_argument("--title")
    parser.add_argument("--merged", action="store_true")
    args = parser.parse_args()
    checks = []
    if args.title is not None:
        checks.append(("PR title", args.title, False))
    if args.message:
        checks.append(("Commit", args.message.read_text().partition("\n")[0], False))
    else:
        base, head = args.revisions
        log = subprocess.check_output([
            "git", "log", "--no-merges", "--format=%h %s", "--end-of-options",
            f"{base}..{head}", "--"
        ], text=True, errors="replace")
        for line in log.split("\n"):
            if line:
                sha, _, subject = line.partition(" ")
                checks.append((sha, subject, args.merged))
    failed = False
    for label, subject, merged in checks:
        if not valid(subject, merged=merged):
            print(f"{label}: expected {FORMAT}. Put issue references in the body.", file=sys.stderr)
            failed = True
    return int(failed)


if __name__ == "__main__":
    sys.exit(main())
