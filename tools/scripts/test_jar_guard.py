import pathlib, sys, tempfile, unittest, zipfile
sys.path.insert(0, str(pathlib.Path(__file__).parent))
import jar_guard

LIC = ["META-INF/licenses/trove-LGPL-2.1.txt", "META-INF/licenses/vecmath-LICENSE.txt"]


class ReleaseCheck(unittest.TestCase):
    def make(self, extra=None, licenses=True):
        d = tempfile.mkdtemp()
        self.addCleanup(__import__("shutil").rmtree, d)
        p = str(pathlib.Path(d) / "t.jar")
        with zipfile.ZipFile(p, "w") as z:
            for n in (LIC if licenses else []):
                z.writestr(n, "licence text")
            for n, data in (extra or {}).items():
                z.writestr(n, data)
        return p

    def test_release_flags_home_path(self):
        self.assertEqual(jar_guard.main_release(self.make({"a.txt": "/home/someone/x"})), 1)

    def test_release_flags_lan_ip(self):
        self.assertEqual(jar_guard.main_release(self.make({"a.txt": "192.168.1.1"})), 1)

    def test_release_requires_licenses(self):
        self.assertEqual(jar_guard.main_release(self.make(licenses=False)), 1)

    def test_release_clean_jar_passes(self):
        self.assertEqual(jar_guard.main_release(self.make({"a.txt": "hello"})), 0)


if __name__ == "__main__":
    unittest.main()
