"""Build-time provenance cross-check.

Run: python3 pipeline/source_crosscheck.py [--base DIR]

Every Wikivoyage attribution in the shipped rows must correspond to a phrasebook listed in
ATTRIBUTION.txt. This is a provenance check, not a content re-verification: the original research
snapshots are no longer in the repository, and web access is not assumed at build time.
"""
import glob
import json
import os
import re
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ASSETS = os.path.join(HERE, "..", "app", "src", "main", "assets")
ATTRIBUTION = os.path.join(ASSETS, "ATTRIBUTION.txt")

ALIASES = {
    "Egyptian Arabic": "Arabic",
    "Chinese": "Chinese (Mandarin)",
    "Persian": "Persian (Farsi)",
}


def check(base=None):
    base = base or ASSETS
    errors = []
    text = open(os.path.join(base, "ATTRIBUTION.txt"), encoding="utf-8").read()
    lines = text.splitlines()
    start = next((i for i, line in enumerate(lines)
                  if line.startswith("Wikivoyage phrasebooks used")), None)
    if start is None:
        return ["ATTRIBUTION.txt has no Wikivoyage list"], 0
    block = []
    for line in lines[start + 1:]:
        if not line.strip():
            break
        block.append(line.strip())
    listed = {part.strip(" .").lower() for part in " ".join(block).split(",") if part.strip()}

    found = set()
    paths = glob.glob(os.path.join(base, "langkraft", "*.jsonl")) or glob.glob(os.path.join(base, "*.jsonl"))
    for path in paths:
        for line in open(path, encoding="utf-8"):
            if not line.strip():
                continue
            source = json.loads(line).get("source", "")
            m = re.match(r"Wikivoyage: (.+) phrasebook \(CC BY-SA 4\.0\)", source)
            if m:
                found.add(ALIASES.get(m.group(1), m.group(1)))
    for name in sorted(found):
        if name.lower() not in listed:
            errors.append(f"Wikivoyage source {name!r} is not listed in ATTRIBUTION.txt")
    if not found:
        errors.append("no Wikivoyage rows found — provenance check matched nothing")
    return errors, len(found)


if __name__ == "__main__":
    base = sys.argv[sys.argv.index("--base") + 1] if "--base" in sys.argv else None
    errors, count = check(base)
    if errors:
        for e in errors[:20]:
            print("FAIL", e)
        sys.exit(1)
    print(f"PASS {count} Wikivoyage phrasebooks cross-checked against ATTRIBUTION.txt")
