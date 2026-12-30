# Minecraft members a mod looks up by name (text in its classes) that the facade doesn't have: python3 -I tools/scripts/quick/reflected.py <mod.jar>...
import re,sys,struct,zipfile,glob
have=set(re.findall(r'\b(?:field|func)_\w+',''.join(open(f).read() for d in('facade','backend') for f in glob.glob(d+'/src/main/java/**/*.java',recursive=True))))
def strings(b):
    n,=struct.unpack('>H',b[8:10]); i=10; utf={}; refs=[]; k=1
    while k<n:
        t=b[i]
        if t==1: l,=struct.unpack('>H',b[i+1:i+3]); utf[k]=b[i+3:i+3+l]; i+=3+l
        elif t in(3,4,9,10,11,12,17,18): i+=5
        elif t in(5,6): i+=9; k+=1
        elif t==15: i+=4
        else:
            if t==8: refs.append(struct.unpack('>H',b[i+1:i+3])[0])
            i+=3
        k+=1
    return [utf[r].decode('utf8','replace') for r in refs if r in utf]
for jar in sys.argv[1:]:
    print('##',jar.split('/')[-1])
    z=zipfile.ZipFile(jar)
    for e in z.namelist():
        if e.endswith('.class'):
            miss=sorted({s for t in strings(z.read(e)) for s in re.findall(r'\b(?:field|func)_\d+_\w+',t)}-have)
            if miss: print(' ',e[:-6],' '.join(miss))
