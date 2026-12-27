#!/usr/bin/env python3
"""Guard: verify reports/*/api-surface.tsv integrity for this repo.

Usage: tsv_guard.py [repo-root]   (default: current directory)
Exit 0 = clean, exit 1 = violations found. Read-only; writes nothing.

Checks per api-surface.tsv:
  - header present (kind\towner\tname\t...)
  - every row has exactly the header's column count
  - no true duplicates (kind, owner, name, desc)
  - kind is a known value; empty owner never; empty name only on TYPE rows
  - member names are valid Java identifiers or <init> (no whitespace/garbage)
  - site columns are non-negative integers
  - per-mod columns sum to total_sites; client_only_sites <= total_sites

Note: SRG (func_NNN_c) names only apply to Minecraft/Forge classes; third-party
libraries (Guava, gson, ...) keep real names, so this checks name *format*,
not obfuscation form.
"""
import re
import sys
from pathlib import Path

# Kinds observed in the reports (2026-11-29): TYPE, FIELD, METHOD, OVERRIDE.
# Add new kinds here when the analyser starts emitting them.
KNOWN_KINDS = {"TYPE", "FIELD", "METHOD", "OVERRIDE"}
IDENT = re.compile(r"^[A-Za-z_$][A-Za-z0-9_$]*$")

def check_tsv(path: Path) -> list[str]:
    issues: list[str] = []
    lines = path.read_text(encoding="utf-8").splitlines()
    hdr_i = next((i for i, l in enumerate(lines) if l.startswith("kind\t")), None)
    if hdr_i is None:
        return ["no header row (kind\\towner\\t...)"], 0, 0, 0, 1
    hdr = lines[hdr_i].split("\t")
    rows, seen = [], {}
    for ln, l in enumerate(lines[hdr_i + 1:], hdr_i + 1):
        if not l.strip():
            continue
        f = l.split("\t")
        if len(f) != len(hdr):
            issues.append(f"line {ln}: {len(f)} cols, header has {len(hdr)}")
            continue
        rows.append(f)
        key = (f[0], f[1], f[2], f[3])
        seen[key] = seen.get(key, 0) + 1
    idx = {h: i for i, h in enumerate(hdr)}
    modcols = [h for h in hdr if h not in
               ("kind", "owner", "name", "desc", "category", "area",
                "total_sites", "client_only_sites")]
    dup = sum(v - 1 for v in seen.values() if v > 1)
    if dup:
        issues.append(f"{dup} true duplicate rows (kind+owner+name+desc)")
    srg = 0
    for r in rows:
        kind, owner, name = r[0], r[1], r[2]
        if kind not in KNOWN_KINDS:
            issues.append(f"line ~: unknown kind '{kind}'")
        if not owner:
            issues.append(f"empty owner: {kind} {name}")
        if not name and kind != "TYPE":
            issues.append(f"empty name on non-TYPE row: {kind} {owner}")
        if name and not (name == "<init>" or IDENT.match(name)):
            issues.append(f"bad name format: {kind} {owner}.{name}")
        if "func_" in name or "field_" in name:
            srg += 1
        def num(h):
            v = r[idx[h]] if h in idx and idx[h] < len(r) else ""
            return int(v) if v.isdigit() else None
        tot, cli = num("total_sites"), num("client_only_sites")
        if tot is None:
            issues.append(f"total_sites not a non-negative int: {owner}.{name}")
        elif cli is None or cli > tot:
            issues.append(f"client_only_sites bad or > total: {owner}.{name}")
        elif sum((num(h) or 0) for h in modcols) != tot:
            issues.append(f"mod columns sum != total_sites: {owner}.{name}")
    n_issues = len(issues)
    if n_issues > 20:
        issues = issues[:20] + [f"... and {n_issues - 20} more"]
    return issues, len(rows), len(modcols), srg, n_issues

def main() -> int:
    root = Path(sys.argv[1] if len(sys.argv) > 1 else ".")
    reports = root / "reports"
    if not reports.is_dir():
        print(f"FAIL: no reports/ under {root}")
        return 1
    total_issues = 0
    for tsv in sorted(reports.glob("*/api-surface.tsv")):
        issues, n_rows, n_mods, n_srg, n_issues = check_tsv(tsv)
        rel = tsv.relative_to(root)
        if issues:
            total_issues += n_issues
            print(f"FAIL {rel}: {n_rows} rows, {n_mods} mod cols, {n_srg} SRG names")
            for i in issues:
                print(f"     - {i}")
        else:
            print(f"ok   {rel}: {n_rows} rows, {n_mods} mod cols, {n_srg} SRG names")
    if total_issues:
        print(f"RESULT: {total_issues} issue(s) — do not rely on these reports")
        return 1
    print("RESULT: all clean")
    return 0

if __name__ == "__main__":
    sys.exit(main())
