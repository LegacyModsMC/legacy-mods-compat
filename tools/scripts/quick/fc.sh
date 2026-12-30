#!/bin/bash
# quick compile of core + facade without Gradle (the shared lock is busy), into build/fc
cd "$(dirname "$0")/../../.." || exit 1; MAIN=$(dirname "$(git rev-parse --path-format=absolute --git-common-dir)"); mkdir -p build
[ -f build/fc.cp ] || find ~/.gradle/caches/modules-2/files-2.1 -name "*.jar" ! -name "*sources*" ! -name "*javadoc*" | command grep -E "/(com.google.guava|com.google.code.gson|com.google.code.findbugs|org.apache.logging.log4j|io.netty|com.mojang|org.ow2.asm|org.apache.commons|org.apache.maven|commons-[a-z]+|it.unimi.dsi|net.sf.trove4j|org.jspecify|org.joml|org.lwjgl|java3d|javax.vecmath|org.scala-lang|net.sf.jopt-simple)/" | sort -t/ -k9,9 -k10,10Vr | tr '\n' ':' > build/fc.cp
mkdir -p build/fc
nice -n 19 javac -proc:none -nowarn -Xmaxerrs 400 -d build/fc -cp "$(cat build/fc.cp)" $(find core/src/main/java facade/src/main/java -name "*.java") 2>&1 | command grep -vE "^Note:" 
