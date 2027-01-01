# placeholders (Stub.hit) that the mods call: run from the checkout root: python3 -I tools/scripts/quick/placeholders.py <surface.tsv>
import re,glob,sys,collections
hits={}
for f in glob.glob('facade/src/main/java/legacybridge/v1122/**/*.java',recursive=True):
    s=open(f).read(); pkg=f.split('v1122/')[1].rsplit('/',1)[0]
    for m in re.finditer(r'Stub\.hit\("([\w$]+)\.([\w<>$]+)(\([^"]*)?"',s): hits[(pkg+'/'+m[1],m[2],m[3] or '')]=f
for l in open('facade/placeholders.txt'):
    if l[0]!=' ': cls=l.strip().removeprefix('legacybridge/v1122/')
    else: _,n,d=l.split(); hits[(cls,n,d.replace('legacybridge/v1122/',''))]=cls
bridged=''.join(open(f).read() for d in('facade/src/main/java/legacybridge/facade','backend/src/main/java') for f in glob.glob(d+'/**/*.java',recursive=True))
over=set(re.findall(r'(\w+)\(',bridged))
out=collections.defaultdict(list)
for l in open(sys.argv[1]):
    c=l.rstrip('\n').split('\t')
    if c[0]!='METHOD': continue
    k=(c[1],c[2],c[4])
    if k in hits:
        out[c[1].replace('net/minecraft/','').replace('net/minecraftforge/','F:')].append(('*' if c[2] in over else '')+c[2]+' '+c[3]+' '+c[8])
for o in sorted(out): print(o+': '+', '.join(out[o]))
