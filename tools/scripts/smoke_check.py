"""Reads the smoke report and exits 1 on any problem. Usage: smoke_check.py <report.json> <gradle exit code> [the gradle options smoke.sh got]"""
import json, sys

# plain data, no "status" of their own
DATA = {"legacyMods", "stubHits", "bridged", "placedBlocks", "legacyRecipes", "legacySmelting"}
CLASSIC = {"ic2classic", "iridiumsource"}  # what the IC2 Classic set must really run; the full set runs everything but ic2classic


def problems(report, gradle, options=()):
    out = []
    if gradle != 0:
        out.append(f"gradle exit {gradle}")
    if report.get("serverStarted") is not True:
        out.append("the server did not start")
    mods = report.get("legacyMods") or {}
    if not mods:
        out.append("no legacy mods in the report")
    for mod, steps in mods.items():
        out += [f"{mod} {step}: {result}" for step, result in steps.items() if result != "ok"]

    opts = " ".join(options)
    classic = "classic" in opts
    chosen = next((o.split("=", 1)[1].split(",") for o in options if o.startswith("-Psections=")), None)  # some sections, while trying a fix
    if chosen:
        out += [f"section {name}: no such section" for name in chosen if not isinstance(report.get(name), dict) or name in DATA]
    partial = not classic and ("-PexcludeLegacy" in opts or "-PlegacyDir" in opts)  # a chosen few mods: the rest may be skipped
    for name, section in report.items():
        if name in DATA or not isinstance(section, dict):
            continue
        required = name in CLASSIC if classic else name != "ic2classic" and not partial
        if chosen:
            required = name in chosen
        status = section.get("status")
        if status != "ok" and (required or status is not None):
            why = [str(v) for k, v in section.items() if k.endswith(("Failed", "Error"))]
            out.append(f"section {name}: {status or 'no result'}" + (f" ({'; '.join(why)})" if why else ""))
        elif required and str(section.get("note")).startswith("skipped"):
            out.append(f"section {name}: {section['note']}")
    if classic:
        out += [f"section {name}: missing" for name in sorted(CLASSIC - report.keys())]
    return out


if __name__ == "__main__":
    try:
        with open(sys.argv[1]) as f:
            bad = problems(json.load(f), int(sys.argv[2]), sys.argv[3:])
    except (OSError, ValueError) as e:
        bad = [f"no usable report: {e}"]
    some = [o for o in sys.argv[3:] if o.startswith("-Psections=")]
    if some:
        print(f"PARTIAL RUN ({some[0].split('=', 1)[1]}): not the merge check")
    print("smoke:", ("these sections ok" if some else "all mods and sections ok") if not bad else "FAILED")
    for b in bad:
        print("  -", b[:400])
    sys.exit(1 if bad else 0)
