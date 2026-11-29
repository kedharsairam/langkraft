# LangKraft

An offline travel phrasebook for 19 languages. Every phrase is written in Latin letters with a
pronunciation guide, so you can say it without reading the language.

19 languages · 35 lessons each · 8,731 phrases · no network, no account, no permissions.

## What's in it

- **Languages** — pick a language, then browse 35 lessons in seven travel situations.
- **Lesson** — one phrase at a time: the words, how to say them, and a short tip. Use ‹ › to move;
  star a phrase to save it.
- **Search** — find a phrase across all languages and open it directly.
- **Hard** — your starred phrases. Review them with Again / Steady / Easy; no scores or streaks.
- **Numbers** — pick a language and read its numbers.
- **Briefing** — a short note on sounds and politeness when you first open a language.
- **Options** — Guide, Your data, About, Accessibility, Exit.

Everything works offline. Nothing leaves the device.

## Privacy

The manifest declares no permissions. No INTERNET, microphone, location, analytics, ads or
accounts. `allowBackup` is false. The only entry in the built APK is AndroidX's own internal
permission.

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

## Content

Credits and sources are in `app/src/main/assets/ATTRIBUTION.txt`.
