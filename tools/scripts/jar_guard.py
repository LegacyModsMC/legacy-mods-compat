#!/usr/bin/env python3
"""jar_guard.py — AGENTS.md rule: mod jars are supplied by hand, never committed.

Checks:
  1. git tracks no .jar or .class files, except the allowlisted
     gradle/wrapper/gradle-wrapper.jar (standard Gradle bootstrap, not a mod
     jar — required for ./gradlew on fresh clones).
  2. the repo would actually ignore a new .jar (git check-ignore, real behavior).

Exit 0 = clean, 1 = violation.
"""
import subprocess
import sys
import zipfile

ALLOW = {"gradle/wrapper/gradle-wrapper.jar"}


LEAK_MARKERS = [b"/home/", b"192.168.", b"/tmp/claude"]
REQUIRED_LICENSES = ["META-INF/licenses/trove-LGPL-2.1.txt",
                     "META-INF/licenses/vecmath-LICENSE.txt"]
# (entry, marker) pairs that are third-party and fine; one line of why each.
RELEASE_ALLOW = set()


def check_release(jar_path):
    """Release jar problems: leaked local paths/IPs, missing bundled licences."""
    problems = []
    with zipfile.ZipFile(jar_path) as z:
        names = set(z.namelist())
        for lic in REQUIRED_LICENSES:
            if lic not in names:
                problems.append(f"missing licence entry: {lic}")
        for info in z.infolist():
            if info.is_dir():
                continue
            data = z.read(info)
            for m in LEAK_MARKERS:
                if m in data and (info.filename, m.decode()) not in RELEASE_ALLOW:
                    problems.append(f"{info.filename}: contains {m.decode()!r}")
    return problems


def main_release(jar_path):
    problems = check_release(jar_path)
    for p in problems:
        print(f"RELEASE VIOLATION: {p}")
    print("FAIL" if problems else "OK: release jar clean")
    return 1 if problems else 0


def main(root="."):
    tracked = subprocess.run(
        ["git", "-C", root, "ls-files"], capture_output=True, text=True
    ).stdout.splitlines()
    bad = [f for f in tracked
           if f.lower().endswith((".jar", ".class")) and f not in ALLOW]
    allowed = [f for f in tracked
               if f.lower().endswith((".jar", ".class")) and f in ALLOW]

    probe = subprocess.run(
        ["git", "-C", root, "check-ignore", "-q", "jar_guard_probe.jar"],
        capture_output=True, text=True,
    )
    ignored = probe.returncode == 0

    if bad:
        for f in bad:
            print(f"VIOLATION: tracked jar/class file: {f}")
    if not ignored:
        print("VIOLATION: a new .jar file would NOT be git-ignored "
              "(git check-ignore failed) — add '*.jar' to .gitignore")

    if bad or not ignored:
        print(f"FAIL: {len(bad)} tracked jar(s), "
              f"ignore={'ok' if ignored else 'MISSING'}")
        return 1
    print(f"OK: no tracked mod jars ({len(tracked)} files checked), "
          f"gitignore covers *.jar"
          + (f" [{len(allowed)} allowlisted wrapper jar(s)]" if allowed else ""))
    return 0


if __name__ == "__main__":
    if sys.argv[1:2] == ["--release"]:
        sys.exit(main_release(sys.argv[2]))
    sys.exit(main(*sys.argv[1:]))
