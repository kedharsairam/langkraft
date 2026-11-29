"""Build the fixed emergency card from the shipped phrase files.

Run from the repo root: python3 pipeline/build_emergency.py
The output is committed; the app never parses the full corpus for this screen.
"""
import json
import os

BASE = os.path.join(os.path.dirname(__file__), "..", "app", "src", "main", "assets", "langkraft")
PROMPTS = [
    "It is an emergency",
    "Help",
    "Help me",
    "Could you please call a doctor?",
    "I need to see a doctor",
    "I have an allergy",
    "I don't understand",
    "Fire",
    "Police",
    "I need the police",
    "I am lost",
]
FIELDS = ("english", "romanization", "youSay", "soundTip", "note")


def main():
    catalog = json.load(open(os.path.join(BASE, "catalog.json"), encoding="utf-8"))
    out = {}
    for info in catalog:
        code = info["code"]
        rows = [json.loads(line) for line in
                open(os.path.join(BASE, f"{code}.jsonl"), encoding="utf-8") if line.strip()]
        by_english = {r["english"]: r for r in rows}
        missing = [p for p in PROMPTS if p not in by_english]
        if missing:
            raise SystemExit(f"{code}: missing emergency prompts {missing}")
        out[code] = [{k: by_english[p][k] for k in FIELDS} for p in PROMPTS]
    path = os.path.join(BASE, "emergency.json")
    with open(path, "w", encoding="utf-8") as f:
        json.dump({"prompts": PROMPTS, "languages": out}, f, ensure_ascii=False, indent=2)
        f.write("\n")
    print(f"Wrote {path}: {len(PROMPTS)} lines x {len(out)} languages")


if __name__ == "__main__":
    main()
