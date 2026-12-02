"""Prove the content gate can fail. Run: python3 pipeline/gate_selftest.py

A validator that only ever prints PASS is decoration. Each case copies the real assets to a
temporary directory, injects one specific defect, and asserts the gate names it. The clean
baseline is checked too, so a gate that rejects everything cannot pass this test.
"""
import json
import os
import shutil
import sys
import tempfile

HERE = os.path.dirname(os.path.abspath(__file__))
SOURCE = os.path.join(HERE, "..", "app", "src", "main", "assets", "langkraft")
sys.path.insert(0, HERE)
import validate_content  # noqa: E402
import source_crosscheck  # noqa: E402

CODE = "spa"


def fresh_copy():
    tmp = tempfile.mkdtemp(prefix="langkraft-gate-")
    shutil.copytree(SOURCE, tmp, dirs_exist_ok=True)
    return tmp


def edit_jsonl(base, mutate):
    path = os.path.join(base, f"{CODE}.jsonl")
    rows = [json.loads(line) for line in open(path, encoding="utf-8") if line.strip()]
    mutate(rows)
    with open(path, "w", encoding="utf-8") as out:
        for row in rows:
            out.write(json.dumps(row, ensure_ascii=False) + "\n")


def edit_json(base, name, mutate):
    path = os.path.join(base, name)
    data = json.load(open(path, encoding="utf-8"))
    mutate(data)
    with open(path, "w", encoding="utf-8") as out:
        json.dump(data, out, ensure_ascii=False)


def edits(name, expected):
    def decorate(fn):
        CASES.append((name, fn, expected))
        return fn
    return decorate


CASES = []


@edits("native script in a visible field", "romanization contains a non-Latin script")
def _(base):
    edit_jsonl(base, lambda rows: rows[0].__setitem__("romanization", "Hola హ"))


@edits("duplicate phrase id", "duplicate phrase IDs")
def _(base):
    edit_jsonl(base, lambda rows: rows[1].__setitem__("id", rows[0]["id"]))


@edits("future checked date", "checked date is in the future")
def _(base):
    edit_jsonl(base, lambda rows: rows[0].__setitem__("checked", "2099-01-01"))


@edits("empty sound-check field", "soundcheck: empty trap")
def _(base):
    edit_json(base, "soundcheck-spa.json", lambda d: d.__setitem__("trap", ""))


@edits("catalog count disagrees with content", "catalog: kitTotal")
def _(base):
    def mutate(rows):
        for row in rows:
            if row["code"] == CODE:
                row["kitTotal"] = 1
    edit_json(base, "catalog.json", mutate)


@edits("emergency line drifts from its source row", "emergency:")
def _(base):
    def mutate(d):
        d["languages"][CODE][0]["youSay"] = "NOT-THE-SOURCE"
    edit_json(base, "emergency.json", mutate)


def main():
    clean = validate_content.validate(CODE, base=SOURCE)
    if clean:
        print("FAIL clean baseline:", clean[:5])
        return 1
    print("PASS clean baseline: gate accepts the shipped language")

    # Provenance cross-check must fail on an unlisted source.
    src_failed = False
    base = fresh_copy()
    try:
        shutil.copy(os.path.join(SOURCE, "..", "ATTRIBUTION.txt"), base)
        edit_jsonl(base, lambda rows: rows[0].__setitem__(
            "source", "Wikivoyage: Nonexistent phrasebook (CC BY-SA 4.0)"))
        src_errors, _ = source_crosscheck.check(base)
        if any("not listed in ATTRIBUTION.txt" in e for e in src_errors):
            print("PASS unlisted Wikivoyage source: cross-check reports it")
        else:
            print("FAIL unlisted Wikivoyage source: cross-check stayed silent")
            src_failed = True
    finally:
        shutil.rmtree(base)

    failures = 1 if src_failed else 0
    for name, mutate, expected in CASES:
        base = fresh_copy()
        try:
            mutate(base)
            errors = validate_content.validate(CODE, base=base)
            if any(expected in e for e in errors):
                print(f"PASS {name}: gate reports it")
            else:
                print(f"FAIL {name}: expected {expected!r}, got {errors[:5]}")
                failures += 1
        finally:
            shutil.rmtree(base)
    print(f"Gate self-test: {len(CASES) + 1 - failures}/{len(CASES) + 1} injected defects detected")
    return 1 if failures else 0


if __name__ == "__main__":
    sys.exit(main())
