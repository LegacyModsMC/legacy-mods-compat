# static facade fields the mods read that nothing ever sets: python3 -I tools/scripts/quick/empty_fields.py <surface.tsv...>
import re,glob,sys,os
want={}
for t in sys.argv[1:]:
    for l in open(t):
        c=l.rstrip('\n').split('\t')
        if c[0]=='FIELD': want.setdefault((c[1],c[2]),[c[3],0]); want[(c[1],c[2])][1]+=int(c[8] or 0) if c[8].isdigit() else 0
allsrc=''.join(open(f).read() for d in('facade/src/main/java','backend/src/main/java') for f in glob.glob(d+'/**/*.java',recursive=True))
root='facade/src/main/java/legacybridge/v1122/'
for (o,n),(mcp,sites) in sorted(want.items()):
    f=root+o.split('$')[0]+'.java'
    if not os.path.exists(f): continue
    s=open(f).read()
    m=re.search(r'^\s*(?:@\S+ )*public static (final )?([\w.<>\[\], ?]+?) (?:\w+, )*'+re.escape(n)+r'\s*;',s,re.M)
    if not m or m[2] in('int','boolean','float','double','long','byte','short','char'): 
        if not m: continue
    if re.search(r'\b'+re.escape(n)+r'\s*=[^=]',allsrc) and n.startswith('field_'): continue
    if o.startswith("net/minecraft/init/"): continue  # filled at start
    print(o.replace('net/minecraft/','').replace('net/minecraftforge/','F:'),n,mcp,m[2].split('.')[-1],sites)
