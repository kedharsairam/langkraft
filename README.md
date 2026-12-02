# LangKraft

An offline travel phrasebook for 19 languages. Every phrase is written in Latin letters with a
pronunciation guide, so you can say it without reading the language.

19 languages · 35 lessons each · 8,731 phrases · no account, no data collection.

## What's in it

- **Languages** — pick a language, then browse 35 lessons in seven travel situations, or jump straight
  into one from the Home situation chips or a conversation kit.
- **Search** — relevance-ranked lookup with language/situation filters and cross-language comparison.
- **Lesson** — one phrase at a time: the words, how to say them, and a short tip. Use ‹ › to move;
  star a phrase to save it.
- **Hard** — your starred phrases, grouped by language. No scores, streaks or grading.
- **Numbers** — pick a language and read its numbers.
- **Emergency** — eleven fixed crisis lines for every language, ready in one tap.
- **Briefing** — a short note on sounds and politeness when you first open a language.
- **Options** — Guide, Your data (export/import), Support, About, Accessibility, Exit.

Everything works offline. The only network request is an optional update check you trigger
from About.

## Privacy

No data is collected; nothing is sent automatically. The manifest declares one permission,
INTERNET, used solely for the manual "Check for updates" call to the public GitHub Releases
API. No microphone, location, analytics, ads or accounts. `allowBackup` is false.

## Languages

| Status | Languages |
|---|---|
| Ready (11) | Arabic, French, Hindi, Indonesian, Mandarin, Portuguese, Russian, Spanish, Swahili, Thai, Vietnamese |
| Bench (8) | Farsi, German, Italian, Japanese, Korean, Serbian, Tamil, Turkish |

## Build

JDK 21, Android SDK 35, Node 20+.

```bash
./gradlew testDebugUnitTest assembleDebug assembleRelease
node pipeline/lint.mjs
for c in spa ind por hin fra ara cmn swh rus vie tha tur jpn kor deu ita fas srp tam; do
  python3 pipeline/validate_content.py "$c"
done
```

Release signing uses a local, gitignored `keystore.properties`.

## Licence

Code: MIT (`LICENSE`). Bundled phrase content: Wikivoyage sources under CC BY-SA 4.0 plus
original writing; see `app/src/main/assets/ATTRIBUTION.txt` for sources and terms. Bundled
fonts are under SIL OFL 1.1 and icons under MIT.

## Documentation

`docs/INDEX.md` lists current and historical documents. `docs/ARCHITECTURE.md` explains the layers,
content pipeline and verification gates; `docs/CONTRIBUTING.md` lists the gates to run before a change.

## Content

Credits and sources are in `app/src/main/assets/ATTRIBUTION.txt`.
