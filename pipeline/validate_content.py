"""Hard validation gate for LangKraft content. Run: python3 pipeline/validate_content.py <code>

Every language must pass before it ships. Checks the rules that matter and that
tests do not currently cover: full lesson coverage, Latin-script-only, anchors,
provenance, and CAPS stress.
"""
import datetime
import json, os, re, sys, unicodedata

BASE = os.path.join(os.path.dirname(__file__), "..", "app", "src", "main", "assets", "langkraft")
REQUIRED = ["id", "lang", "theme", "english", "romanization", "youSay", "soundTip", "note", "source", "checked", "anchor"]
EXPECTED_LESSONS = {1,2,8,9,10,11,12,52,56,57,58,70,71,74,75,76,78,79,81,82,84,89,90,91,92,93,94,96,97,98,99,100,118,123,125}
MIN_ROWS, MAX_ROWS = 450, 470
ALLOWED_SOURCE = re.compile(r'^(Wikivoyage: |LangKraft authored)')

# Cross-field consistency. Shape checks alone let a pasted-in field ship: a row whose
# youSay is one chunk while its romanization has three words, or whose romanization is
# one word while both english and youSay are full phrases. Waivers are reviewed cases
# where the short side is correct (placeholders, single-word phrases); every entry must
# carry a reason. Adding a row here is a claim about that row, not about the rule.
SHORT_YOU_SAY_WAIVED = {
    "ara-397": "short pronunciation is correct for this phrase",
    "cmn-007": "name placeholder ___ in both fields",
    "cmn-330": "X-ray is a two-syllable loan in Mandarin",
    "tha-007": "name placeholder ______ in both fields",
}
SHORT_ROMANIZATION_WAIVED = {
    "fas-014": "single-word greeting",
    "fra-014": "single-word greeting",
    "fra-407": "single-word imperative phrase",
    "jpn-014": "single-word greeting",
    "jpn-128": "single-word verb phrase",
    "kor-101": "single-word verb phrase",
    "kor-124": "single-word question",
    "kor-264": "single-word question",
    "swh-024": "single-word question",
    "swh-107": "single-word verb",
    "swh-108": "single-word verb phrase",
    "swh-217": "single-word verb phrase",
    "swh-400": "single-word verb phrase",
    "tur-010": "single-word question",
    "tur-107": "single-word verb",
    "tur-163": "single-word verb phrase",
    "tur-288": "single-word noun (döküntü)",
    "tur-304": "single-word verb",
}
# Reviewed corrections from 2026-11-29. Guard against a future bad fix restoring them.
CORRECTED_2026_11_29 = {
    "spa-169": ("youSay", "SOHY-ah-LEHR-gee-koh-AH-VAH-ryohs-ah-lee-MEHN-tohs"),
    "ita-383": ("english", "Do you have a room available?"),
    "fra-363": ("youSay", "PWEE-zhuh-VWAHR-VOH-truh-ay-tee-KEHT-SEEL-VOO-PLEH"),
    "swh-397": ("youSay", "nee-ngeh-PEH-ndah-koo-KAH-hah-PAH"),
    "tur-337": ("romanization", "Göç"),
    "tur-166": ("romanization", "Kuruyemişe alerjim var"),
    "tur-288": ("youSay", "dö-KÜN-tü"),
    "vie-403": ("youSay", "ban-vwee-long-goy-zoop-toy-moht-cheehk-tak-see-duhrok-KOHNG"),
    "vie-404": ("youSay", "toy-koh-theh-dohn-tak-see-uh-DOW"),
    "vie-405": ("youSay", "toy-kan-moht-seh-tak-SEE"),
    "vie-449": ("youSay", "toy-kohng-kan-sehm-TEE-vee"),
    "ind-266": ("romanization", "Apakah anda perawatnya?"),
    "ind-269": ("romanization", "Dapatkah anda mengganti ini segera?"),
    "por-110": ("romanization", "Onde fica o provador?"),
    "por-339": ("youSay", "doh-koo-MEHN-toh-DEH-ee-dehn-tee-fee-kah-SOWN"),
    "spa-132": ("youSay", "MEH-loh-PWEH-deh-ah-pah-TAHR"),
    "spa-330": ("romanization", "Libre de impuestos"),
    "swh-110": ("romanization", "Naweza kujaribu?"),
    "swh-111": ("romanization", "Wapi chumba cha kubadilisha nguo?"),
    "swh-349": ("romanization", "Sanduku"),
    "vie-448": ("youSay", "toy-kohng-MOOEN-choe-tro-choe-trehn-VI-dee-oh"),
}


def _walk_strings(obj):
    if isinstance(obj, str):
        yield obj
    elif isinstance(obj, dict):
        for v in obj.values():
            yield from _walk_strings(v)
    elif isinstance(obj, list):
        for v in obj:
            yield from _walk_strings(v)


def is_latin_script(s, allow_telugu=False):
    """Latin text; Telugu is a sound reference and only valid in soundTip/note."""
    for c in s:
        if not c.isalpha():
            continue
        name = unicodedata.name(c, "")
        if "LATIN" in name:
            continue
        if allow_telugu and "TELUGU" in name:
            continue
        return False
    return True


def validate(code, base=None):
    """Validate one language. `base` lets the self-test run against a mutated copy."""
    base = base or BASE
    errors = []
    path = os.path.join(base, f"{code}.jsonl")
    if not os.path.exists(path):
        return [f"missing {path}"]
    rows = []
    for i, line in enumerate(open(path, encoding="utf-8"), 1):
        if not line.strip():
            continue
        try:
            rows.append(json.loads(line))
        except Exception as e:
            errors.append(f"line {i}: bad JSON {e}")
            continue
    if not (MIN_ROWS <= len(rows) <= MAX_ROWS):
        errors.append(f"row count {len(rows)} outside {MIN_ROWS}-{MAX_ROWS}")
    # README promises sequential unique IDs; enforce it (was never checked).
    ids = [r.get("id") for r in rows]
    if len(ids) != len(set(ids)):
        errors.append("duplicate phrase IDs")
    expected_ids = [f"{code}-{n:03d}" for n in range(1, len(rows) + 1)]
    if ids != expected_ids:
        errors.append("phrase IDs are not sequential from 001")
    lessons = {r.get("theme") for r in rows}
    if lessons != EXPECTED_LESSONS:
        errors.append(f"lesson set mismatch: missing {sorted(EXPECTED_LESSONS - lessons)}, extra {sorted(lessons - EXPECTED_LESSONS)}")
    for i, r in enumerate(rows, 1):
        for k in REQUIRED:
            if k not in r:
                errors.append(f"row {i}: missing {k}")
        # note and soundTip are intentionally optional in value ("only when it matters").
        for k in ("id", "lang", "theme", "english", "romanization", "youSay", "source", "checked", "anchor"):
            if not str(r.get(k, "")).strip():
                errors.append(f"row {i}: empty {k}")
        if r.get("lang") != code:
            errors.append(f"row {i}: lang {r.get('lang')} != {code}")
        if not re.fullmatch(r"\d{4}-\d{2}-\d{2}", str(r.get("checked", ""))):
            errors.append(f"row {i}: bad checked date")
        elif str(r.get("checked", "")) > datetime.date.today().isoformat():
            errors.append(f"row {i}: checked date is in the future")
        if not ALLOWED_SOURCE.match(str(r.get("source", ""))):
            errors.append(f"row {i}: bad source string")
        if not re.fullmatch(r"LingoHut L\d{2,3}: .+", str(r.get("anchor", ""))):
            errors.append(f"row {i}: bad anchor")
        ys = str(r.get("youSay", ""))
        if not any(c.isupper() for c in ys):
            errors.append(f"row {i}: youSay has no CAPS stress")
        if not re.fullmatch(r"[A-Za-zÀ-ɏ'’.\- ]+", ys):
            errors.append(f"row {i}: youSay has unexpected characters")
        if ys.strip().endswith("-"):
            errors.append(f"row {i}: youSay ends with a hyphen (truncated)")
        # Cross-field consistency: catch a field pasted from a different row.
        chunks = [c for c in re.split(r"[- ]+", ys) if c]
        roman_words = str(r.get("romanization", "")).split()
        english_words = str(r.get("english", "")).split()
        rid = str(r.get("id", ""))
        if len(chunks) <= 2 and len(roman_words) >= 3 and rid not in SHORT_YOU_SAY_WAIVED:
            errors.append(f"row {i}: youSay has {len(chunks)} chunk(s) for a {len(roman_words)}-word romanization")
        if (len(roman_words) <= 1 and len(english_words) >= 4 and len(chunks) >= 3
                and rid not in SHORT_ROMANIZATION_WAIVED):
            errors.append(f"row {i}: one-word romanization for a full english prompt and youSay")
        if rid in CORRECTED_2026_11_29:
            field, expected = CORRECTED_2026_11_29[rid]
            if str(r.get(field, "")) != expected:
                errors.append(f"row {i}: {field} regressed from the reviewed 2026-11-29 correction")
        # No target-language script may be shown anywhere in the app. Telugu is allowed
        # only as a sound reference. Check EVERY displayed field, including soundTip and
        # note — a script leak in a tip is still a script leak the user can see.
        for field in ("english", "romanization", "youSay", "soundTip", "note"):
            value = str(r.get(field, ""))
            if not is_latin_script(value, allow_telugu=field in ("soundTip", "note")):
                errors.append(f"row {i}: {field} contains a non-Latin script")
            for c in value:
                if not c.isalpha():
                    continue
                name = unicodedata.name(c, "")
                if "LATIN" not in name and not (field in ("soundTip", "note") and "TELUGU" in name):
                    errors.append(f"row {i}: {field} has native script {c!r}")
                    break
    for extra, loader in (("numbers", True), ("soundcheck", False)):
        p = os.path.join(base, f"{extra}-{code}.json")
        if not os.path.exists(p):
            errors.append(f"missing {p}")
            continue
        try:
            d = json.load(open(p, encoding="utf-8"))
            if loader and len(d) < 20:
                errors.append(f"{extra} has only {len(d)} entries")
            if not loader:
                expected_keys = {"lang", "newSounds", "rhythm", "registerFirst", "trap"}
                if not isinstance(d, dict) or set(d.keys()) != expected_keys:
                    errors.append(f"{extra}: expected exactly {sorted(expected_keys)}")
                else:
                    if d.get("lang") != code:
                        errors.append(f"{extra}: lang {d.get('lang')} != {code}")
                    for key in ("newSounds", "rhythm", "registerFirst", "trap"):
                        if not str(d.get(key, "")).strip():
                            errors.append(f"{extra}: empty {key}")
            if loader:
                for j, n in enumerate(d, 1):
                    ys = str(n.get("youSay", ""))
                    if not any(c.isupper() for c in ys):
                        errors.append(f"{extra} row {j}: youSay has no CAPS stress")
                    if not re.fullmatch(r"\d{4}-\d{2}-\d{2}", str(n.get("checked", ""))):
                        errors.append(f"{extra} row {j}: bad checked date")
                    elif str(n.get("checked", "")) > datetime.date.today().isoformat():
                        errors.append(f"{extra} row {j}: checked date is in the future")
                    if not ALLOWED_SOURCE.match(str(n.get("source", ""))):
                        errors.append(f"{extra} row {j}: bad source string")
                values = [str(n.get("value", "")) for n in d]
                if len(values) != len(set(values)):
                    errors.append(f"{extra}: duplicate values")
            # No target-language script may be shown anywhere in the app.
            # Telugu is allowed as a sound reference in notes/soundTips.
            for field_value in _walk_strings(d):
                for c in field_value:
                    n = unicodedata.name(c, "")
                    if c.isalpha() and "LATIN" not in n and "TELUGU" not in n:
                        errors.append(f"{extra}: non-Latin script character {c!r} ({n})")
                        break
        except Exception as e:
            errors.append(f"{extra}: bad JSON {e}")
    cat = os.path.join(base, "catalog.json")
    if os.path.exists(cat):
        catalog = json.load(open(cat, encoding="utf-8"))
        codes = {x["code"] for x in catalog}
        if code not in codes:
            errors.append("code missing from catalog.json")
        matches = [x for x in catalog if x["code"] == code]
        if len(matches) != 1:
            errors.append(f"catalog: {code} appears {len(matches)} times")
        else:
            entry = matches[0]
            if not str(entry.get("name", "")).strip():
                errors.append("catalog: empty language name")
            if entry.get("status") not in ("committed", "bench"):
                errors.append(f"catalog: bad status {entry.get('status')!r}")
            if entry.get("kitTotal") != len(rows):
                errors.append(f"catalog: kitTotal {entry.get('kitTotal')} != {len(rows)} rows")
    # The emergency card is a build-time copy; it must match the shipped rows exactly.
    epath = os.path.join(base, "emergency.json")
    if os.path.exists(epath):
        try:
            card = json.load(open(epath, encoding="utf-8"))
            prompts = card["prompts"]
            entries = card["languages"][code]
            if len(prompts) != 11 or len(entries) != 11:
                errors.append(f"emergency: expected 11 lines, got {len(prompts)} prompts / {len(entries)} entries")
            if [x["english"] for x in entries] != prompts:
                errors.append("emergency: prompt order/content mismatch")
            by_english = {r["english"]: r for r in rows}
            for item in entries:
                src = by_english.get(item["english"])
                if src is None:
                    errors.append(f"emergency: {item['english']!r} is not in the phrase file")
                    continue
                for field in ("romanization", "youSay", "soundTip", "note"):
                    if item.get(field) != src.get(field):
                        errors.append(f"emergency: {item['english']!r} {field} differs from source")
        except Exception as e:
            errors.append(f"emergency: bad card {e}")
    return errors


if __name__ == "__main__":
    code = sys.argv[1]
    base = sys.argv[sys.argv.index("--base") + 1] if "--base" in sys.argv else None
    errs = validate(code, base=base)
    if errs:
        print(f"FAIL {code}: {len(errs)} error(s)")
        for e in errs[:40]:
            print("  " + e)
        sys.exit(1)
    print(f"PASS {code}: rows in range, {len(EXPECTED_LESSONS)} lessons, Latin-only, anchored")
