"""Check the default English and French Android string resources."""
from pathlib import Path
import re
import sys
import xml.etree.ElementTree as ET


def placeholders(text, label):
    # LIS uses numbered Java format arguments so translators can reorder them.
    token = re.compile(r"%([1-9][0-9]*)\$([sd])")
    rest = text.replace("%%", "")
    if "%" in token.sub("", rest):
        raise ValueError(f"{label}: expected a numbered placeholder like %1$s or %2$d")
    return sorted(token.findall(rest))


def strings(folder, *, default=False):
    found = {}
    seen = set()
    for path in sorted(folder.glob("*.xml")):
        for node in ET.parse(path).getroot():
            if node.tag != "string" and not (node.tag == "item" and node.get("type") == "string"):
                continue
            name = node.attrib["name"]
            label = f"{path}: {name}"
            if name in seen:
                raise ValueError(f"{label}: duplicate string")
            seen.add(name)
            if node.get("translatable") == "false":
                if default:
                    continue
                raise ValueError(f"{label}: keep non-translatable strings in default resources only")
            text = "".join(node.itertext()).strip()
            if not text:
                raise ValueError(f"{label}: empty string")
            formatted = node.get("formatted", "true") != "false"
            found[name] = placeholders(text, label) if formatted else None
    return found


def check(res):
    en = strings(res / "values", default=True)
    fr = strings(res / "values-fr")
    if not en:
        raise ValueError("No default translatable strings found")
    errors = []
    for key in sorted(en.keys() | fr.keys()):
        if key not in fr:
            errors.append(f"{key}: missing French translation")
        elif key not in en:
            errors.append(f"{key}: unexpected French translation")
        elif en[key] != fr[key]:
            errors.append(f"{key}: format mismatch, English {en[key]}, French {fr[key]}")
    if errors:
        raise ValueError("\n".join(errors))
    return len(en)


if __name__ == "__main__":
    try:
        count = check(Path("app/src/main/res"))
    except (ValueError, ET.ParseError) as error:
        sys.exit(str(error))
    print(f"Checked {count} English and French strings")
