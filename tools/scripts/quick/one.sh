#!/bin/bash
# run one facade/core test class without Gradle: quick/one.sh legacybridge.facade.AccessTest (after quick/fc.sh)
cd "$(dirname "$0")/../../.." || exit 1; MAIN=$(dirname "$(git rev-parse --path-format=absolute --git-common-dir)"); mkdir -p build
J=$(find ~/.gradle/caches/modules-2/files-2.1/org.junit* ~/.gradle/caches/modules-2/files-2.1/org.opentest4j ~/.gradle/caches/modules-2/files-2.1/org.apiguardian -name "*.jar" ! -name "*sources*" | tr '\n' ':')
CP="build/fc:facade/src/main/resources:build/fct:$J$(cat build/fc.cp)"; mkdir -p build/fct
javac -proc:none -nowarn -d build/fct -cp "$CP" $(find facade/src/test/java core/src/test/java -name "*.java") 2>&1 | command grep -A2 error
cat > build/One.java <<'J'
class One { static void each(Class<?> c, Object o, Class<? extends java.lang.annotation.Annotation> a) throws Exception { for (var b:c.getDeclaredMethods()) if (b.isAnnotationPresent(a)) { b.setAccessible(true); b.invoke(o); } }
public static void main(String[] a) throws Exception { int bad=0; for (String n:a) { var c=Class.forName(n); var k=c.getDeclaredConstructor(); k.setAccessible(true); for (var m:c.getDeclaredMethods()) if (m.isAnnotationPresent(org.junit.jupiter.api.Test.class)) { m.setAccessible(true); var o=k.newInstance(); try { each(c,o,org.junit.jupiter.api.BeforeEach.class); try { m.invoke(o); } finally { each(c,o,org.junit.jupiter.api.AfterEach.class); } System.out.println("ok   "+n+"."+m.getName()); } catch (java.lang.reflect.InvocationTargetException e) { bad++; System.out.println("FAIL "+n+"."+m.getName()+" "+e.getCause()); } } } System.exit(bad); } }
J
java -Xmx2g -Dlegacybridge.modsDir="${MODS:-$PWD}" -Dlegacybridge.cacheDir=$PWD/.cache -Dlegacybridge.linkageLines=40 -cp "$CP" build/One.java "$@"
