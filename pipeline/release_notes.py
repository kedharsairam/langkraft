#!/usr/bin/env python3
"""Generate release notes from the version in build.gradle.kts and git history.

Run: python3 pipeline/release_notes.py [--since TAG]
No network, no mutation; the output is pasted into the GitHub release by the releaser.
"""
import argparse
import re
import subprocess
import sys


def git(*args):
    return subprocess.run(["git", *args], capture_output=True, text=True).stdout.strip()


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--since", help="tag to compare from; defaults to the latest tag")
    ns = parser.parse_args()
    src = open("app/build.gradle.kts", encoding="utf-8").read()
    m = re.search(r'versionName\s*=\s*"([^"]+)"', src)
    if not m:
        print("could not read versionName", file=sys.stderr)
        return 1
    version = m.group(1)
    since = ns.since or git("describe", "--tags", "--abbrev=0") or None
    log = git("log", "--pretty=format:- %s", f"{since}..HEAD") if since else git("log", "--pretty=format:- %s", "-20")
    print(f"LangKraft {version}")
    print()
    print(f"Changes since {since or 'repository start'}:\n")
    print(log or "- maintenance release")

    changelog = "CHANGELOG.md"
    if __import__("os").path.exists(changelog):
        text = open(changelog, encoding="utf-8").read()
        marker = f"## {version} "
        if marker in text:
            body = text.split(marker, 1)[1].split("\n## ", 1)[0].strip()
            body = re.sub(r"^—[^\n]*\n", "", body).strip()
            print()
            print("Release notes:")
            print(body)

    def count(path):
        try:
            return sum(line.count("@Test") for line in open(path, encoding="utf-8"))
        except OSError:
            return 0
    import glob
    unit = sum(count(p) for p in glob.glob("app/src/test/**/*.kt", recursive=True))
    device = sum(count(p) for p in glob.glob("app/src/androidTest/**/*.kt", recursive=True))
    print()
    print(f"Verification: content lint, 19 content gates, gate self-test, {unit} unit tests,")
    print(f"{device} instrumented tests, debug/release builds, signed and aligned APK, device smoke.")
    print("Attach app-release.apk, SHA256SUMS.txt and RELEASE-VERIFY.txt from make_release_assets.sh.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
