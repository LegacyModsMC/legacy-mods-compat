import java.lang.classfile.*; import java.lang.classfile.instruction.*; import java.nio.file.*; import java.util.*; import java.util.jar.*; import java.util.stream.*;
/** Gap.java <surface-full.tsv> <facade.jar> <patched.jar>: per mod jar, MC/Forge elements missing or empty in the facade. */
class Gap {
  static final String P="legacybridge/v1122/";
  static Map<String,ClassModel> load(String jar) throws Exception { var m=new HashMap<String,ClassModel>(); try(var z=new JarFile(jar)){ for(var e:Collections.list(z.entries())) if(e.getName().endsWith(".class")){ var c=ClassFile.of().parse(z.getInputStream(e).readAllBytes()); m.put(c.thisClass().asInternalName(),c);} } return m; }
  static MethodModel find(Map<String,ClassModel> w,String o,String n,String d,Set<String> seen){ var c=w.get(o); if(c==null||!seen.add(o)) return null;
    for(var m:c.methods()) if(m.methodName().equalsString(n)&&m.methodType().stringValue().replace(P,"").equals(d)) return m;
    for(var s:sup(c)){ var r=find(w,s,n,d,seen); if(r!=null) return r; } return null; }
  static boolean field(Map<String,ClassModel> w,String o,String n,Set<String> seen){ var c=w.get(o); if(c==null||!seen.add(o)) return false;
    for(var f:c.fields()) if(f.fieldName().equalsString(n)) return true; for(var s:sup(c)) if(field(w,s,n,seen)) return true; return false; }
  static List<String> sup(ClassModel c){ var l=new ArrayList<String>(); c.superclass().ifPresent(s->l.add(s.asInternalName())); c.interfaces().forEach(i->l.add(i.asInternalName())); return l; }
  static boolean outside(Map<String,ClassModel> w,String o,Set<String> seen){ var c=w.get(o); if(c==null) return !o.equals("java/lang/Object"); if(!seen.add(o)) return false; for(var s:sup(c)) if(outside(w,s,seen)) return true; return false; }
  static int size(MethodModel m){ return m.code().map(c->(int)c.elementStream().filter(e->e instanceof Instruction).count()).orElse(-1); }
  static boolean empty(MethodModel m){ if(m.code().isEmpty()) return false; return m.code().get().elementStream().filter(e->e instanceof Instruction).allMatch(e->e instanceof ConstantInstruction||e instanceof ReturnInstruction); }
  public static void main(String[] a) throws Exception {
    var F=load(a[1]); var V=load(a[2]); var L=Files.readAllLines(Path.of(a[0])); var H=List.of(L.get(0).split("\t",-1)); int j0=H.indexOf("client_only_sites")+1,j1=H.indexOf("unresolved");
    for(int j=j0;j<j1;j++){ int[] t=new int[8]; var miss=new TreeMap<String,Integer>(); var hollow=new TreeMap<String,Integer>(); 
      for(var l:L.subList(1,L.size())){ var c=l.split("\t",-1); int n=Integer.parseInt(c[j]); if(n==0||!c[1].startsWith("net/minecraft")) continue;
        String o=c[1],k=c[0]; t[0]++; boolean has=F.containsKey(P+o), out=outside(F,P+o,new HashSet<>());
        if(!has){ t[1]++; miss.merge("CLASS "+o,n,Integer::sum); continue; }
        if(k.equals("TYPE")) continue;
        if(k.equals("FIELD")){ if(!field(F,P+o,c[2],new HashSet<>())&&!out){ t[2]++; miss.put("FIELD "+o+"."+c[2]+" "+c[3],n);} continue; }
        var m=find(F,P+o,c[2],c[4],new HashSet<>()); if(m==null){ if(!out){ t[3]++; miss.put(k+" "+o+"."+c[2]+" "+c[3],n);} else t[5]++; continue; }
        var v=find(V,o,c[2],c[4],new HashSet<>()); if(k.equals("METHOD")&&empty(m)&&v!=null&&!empty(v)&&v.code().isPresent()){ t[4]++; hollow.put(o+"."+c[2]+" "+c[3],n);} }
      System.out.printf("%n#### %s: used %d | in missing classes %d | fields missing %d | methods/overrides missing %d | empty stand-ins %d | not judged %d => %.0f%% real%n",H.get(j),t[0],t[1],t[2],t[3],t[4],t[5],100.0*(t[0]-t[1]-t[2]-t[3]-t[4]-t[5])/t[0]);
      for(var e:List.of(Map.entry("missing",miss),Map.entry("empty",hollow))){ System.out.println("-- "+e.getKey()); e.getValue().entrySet().stream().sorted((x,y)->y.getValue()-x.getValue()).limit(400).forEach(x->System.out.println("  "+x.getValue()+" "+x.getKey())); } } } }
