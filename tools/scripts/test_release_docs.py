"""Checks the three player docs in docs/release. Run: python3 -m unittest tools/scripts/test_release_docs.py"""
import re, unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
REL = ROOT / "docs" / "release"
# Classic jars live in legacy-classic/ (separate install), the rest in the repo root.
JAR_DIRS = [ROOT, ROOT / "legacy-classic"]
VERSION = re.search(r"^mod_version=(.+)$", (ROOT / "backend/gradle.properties").read_text(encoding="utf-8"), re.M).group(1)


def read(name):
    return (REL / name).read_text(encoding="utf-8")


class ReleaseDocs(unittest.TestCase):
    def rows(self):
        out = []
        for line in read("MODS.md").splitlines():
            cells = [c.strip() for c in line.strip().strip("|").split("|")]
            if line.startswith("|") and len(cells) >= 5 and cells[1].startswith("`"):
                out.append(cells)
        return out

    def test_jars_exist(self):
        jars = [j for r in self.rows() for j in re.findall(r"`([^`]+\.jar)`", r[1])]
        if not any(ROOT.glob("*.jar")):
            self.skipTest("no mod jars in repo root (fresh clone)")
        self.assertGreater(len(jars), 10)
        for j in jars:
            self.assertTrue(any((d / j).is_file() for d in JAR_DIRS), j)

    def test_every_mod_credited(self):
        credits = (ROOT / "CREDITS.md").read_text(encoding="utf-8")
        for r in self.rows():
            self.assertIn(f"| {r[0]} |", credits)

    def test_install(self):
        t = read("INSTALL.md")
        for s in ("26.3.0.101", "Java 25", "delete any older", f"legacy-mods-compat-{VERSION}.jar", "legacy-mods-compat-loader.jar"):
            self.assertIn(s, t)

    def test_titles_name_the_version(self):
        for n in ("INSTALL.md", "MODS.md", "KNOWN_ISSUES.md"):
            self.assertIn(VERSION, read(n).splitlines()[0], n)

    def test_no_leaks(self):
        for n in ("INSTALL.md", "MODS.md", "KNOWN_ISSUES.md"):
            t = read(n)
            for bad in ("/home/", "192.168.", "/tmp/claude"):
                self.assertNotIn(bad, t, f"{n}: {bad}")


if __name__ == "__main__":
    unittest.main()
