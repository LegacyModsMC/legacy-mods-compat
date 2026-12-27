#!/usr/bin/env python3
"""Mistakes in the 1.12.2 copy that only show when a mod's code runs, found without running it. Run it when a mod is added.
api_audit.py <facade or legacybridge jar> <mod jars...>
1. A mod calls a class as an interface or the other way round (IncompatibleClassChangeError: Thaumcraft's bolts).
2. A mod reads a constant nothing in the source sets, so it is null (left out: init/*, filled at start; block properties are too, by VanillaContent: ignore those)."""
import glob, io, re, struct, sys, zipfile

PRE = "legacybridge/v1122/"
SRC = "facade/src/main/java/" + PRE
SIMPLE = ("int", "float", "double", "boolean", "long", "byte", "short", "char")


def pool(b):
    """A class file's constant pool and access flags."""
    n, p, i = struct.unpack(">H", b[8:10])[0], 10, 1
    c = [None] * n
    while i < n:
        t = b[p]
        if t == 1:
            size = struct.unpack(">H", b[p + 1:p + 3])[0]
            c[i] = (1, b[p + 3:p + 3 + size].decode("utf8", "replace")); p += 3 + size
        elif t in (7, 8, 16, 19, 20): c[i] = (t, struct.unpack(">H", b[p + 1:p + 3])[0]); p += 3
        elif t == 15: c[i] = (t,); p += 4
        elif t in (5, 6): c[i] = (t,); p += 9; i += 1
        else: c[i] = (t, *struct.unpack(">HH", b[p + 1:p + 5])); p += 5
        i += 1
    return c, struct.unpack(">H", b[p:p + 2])[0]


def classes(jar):
    for n in jar.namelist():
        if n.endswith(".jar"): yield from classes(zipfile.ZipFile(io.BytesIO(jar.read(n))))
        elif n.endswith(".class"): yield n.split("/")[-1][:-6], pool(jar.read(n))[0]


def unset():
    """Static object fields of the facade that no source line assigns."""
    fields = {}
    for p in glob.glob(SRC + "**/*.java", recursive=True):
        for m in re.finditer(r"public static ([\w.\[\]<>?]+) (\w+);", open(p).read()):
            if m[1] not in SIMPLE and "/init/" not in p: fields[(p[len(SRC):-5], m[2])] = m[1].split(".")[-1]
    source = "\n".join(open(p).read() for d in ("facade", "backend") for p in glob.glob(d + "/src/main/java/**/*.java", recursive=True))
    set_ = set(re.findall(r"\b(\w+) = ", source))
    return {k: v for k, v in fields.items() if k[1] not in set_}


def main(facade, *mods):
    z = zipfile.ZipFile(facade)
    kind = {n[len(PRE):-6]: bool(pool(z.read(n))[1] & 0x200) for n in z.namelist() if n.startswith(PRE) and n.endswith(".class")}
    empty, wrong, null = unset(), {}, {}
    for path in mods:
        jar = path.split("/")[-1]
        for name, c in classes(zipfile.ZipFile(path)):
            for x in c:
                if not x or x[0] not in (9, 10, 11): continue
                owner, member = c[c[x[1]][1]][1], c[c[x[2]][1]][1]
                if x[0] == 9:
                    if (owner, member) in empty: null.setdefault((owner, member), set()).add(jar + ":" + name)
                elif owner in kind and kind[owner] != (x[0] == 11): wrong.setdefault(owner, set()).add(jar + ":" + name)
    print(len(kind), "classes,", len(mods), "mod jars")
    for k, v in sorted(wrong.items()): print("WRONG KIND", k, "is" if kind[k] else "is no", "interface here:", *sorted(v)[:3])
    for k, v in sorted(null.items()): print("NEVER SET ", ".".join(k), empty[k], *sorted(v)[:3])
    return bool(wrong)


if __name__ == "__main__": sys.exit(main(*sys.argv[1:]))
