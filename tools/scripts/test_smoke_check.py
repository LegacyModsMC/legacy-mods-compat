import copy, pathlib, sys, unittest
sys.path.insert(0, str(pathlib.Path(__file__).parent))
from smoke_check import problems

GOOD = {"time": "now", "serverStarted": True, "legacyMods": {"ic2": {"init": "ok", "placeBlock": "ok"}}, "stubHits": {}, "legacySmelting": 125,
        "machines": {"status": "ok"}, "iridiumsource": {"status": "ok"}, "ic2classic": {}}
CLASSIC = ["-PlegacyDir=legacy-classic"]


class SmokeCheck(unittest.TestCase):
    def bad(self, change, gradle=0, options=()):
        r = copy.deepcopy(GOOD)
        change(r)
        self.assertTrue(problems(r, gradle, options))

    def test_good_report_passes(self):
        self.assertEqual(problems(GOOD, 0), [])

    def test_broken_reports_fail(self):
        self.bad(lambda r: None, gradle=1)
        self.bad(lambda r: r.update(serverStarted=False))
        self.bad(lambda r: r.update(legacyMods={}))
        self.bad(lambda r: r["legacyMods"]["ic2"].update(placeBlock="ic2:x: read back lava"))
        self.bad(lambda r: r["machines"].update(status="error"))
        self.bad(lambda r: r.update(machines={}))
        self.bad(lambda r: r["machines"].update(note="skipped: not loaded"))

    def test_chosen_mods_may_skip_but_not_fail(self):
        r = copy.deepcopy(GOOD)
        r["machines"]["note"] = "skipped: not loaded"
        self.assertEqual(problems(r, 0, ["-PexcludeLegacy=ic2"]), [])
        self.bad(lambda r: r["machines"].update(status="error"), options=["-PexcludeLegacy=ic2"])

    def test_chosen_sections_must_run(self):
        r = copy.deepcopy(GOOD)
        r["iridiumsource"] = {}  # left out
        self.assertEqual(problems(r, 0, ["-Psections=machines"]), [])
        self.assertTrue(problems(r, 0, ["-Psections=machines,iridiumsource"]))
        self.assertTrue(problems(r, 0, ["-Psections=machnies"]))
        self.assertTrue(problems(r, 0))  # the full run still wants everything

    def test_classic_set(self):
        r = copy.deepcopy(GOOD)
        r.update(ic2classic={"status": "ok"}, machines={"status": "ok", "note": "skipped: IC2 not loaded"})
        self.assertEqual(problems(r, 0, CLASSIC), [])
        self.bad(lambda r: None, options=CLASSIC)  # ic2classic has no result
        self.bad(lambda r: r.update(ic2classic={"status": "ok", "note": "skipped: IC2 Classic not loaded"}), options=CLASSIC)
        self.bad(lambda r: r.pop("ic2classic"), options=CLASSIC)


if __name__ == "__main__":
    unittest.main()
