#!/bin/bash
# quick compile of the backend without Gradle, after quick/fc.sh, into build/fcb
cd "$(dirname "$0")/../../.." || exit 1; MAIN=$(dirname "$(git rev-parse --path-format=absolute --git-common-dir)"); mkdir -p build
C=~/.gradle/caches/modules-2/files-2.1; mkdir -p build/fcb
[ -s build/fcb.cp ] || { find $C/net.neoforged/neoforge/26.3.0.101 $C/com.google.code.gson/gson/2.13.2 $C/net.neoforged.fancymodloader/loader/12.0.12 -name "*.jar" ! -name "*sources*" ! -name "*userdev*"; find $C -name "*.jar" ! -name "*sources*" ! -name "*javadoc*" ! -path "*neoforge/26.4*" ! -path "*loader/13*" | command grep -E "neoforged|fancymodloader|mojang|jei|night-config|jspecify|slf4j|spongepowered|jline"; } | tr '\n' ':' > build/fcb.cp
nice -n 19 javac -proc:none -nowarn -Xmaxerrs 60 -d build/fcb -cp "build/fc:$MAIN/backend/build/moddev/artifacts/minecraft-patched-26.3.0.101.jar:$(cat build/fcb.cp)$(cat build/fc.cp)" $(find backend/src/main/java -name "*.java") < /dev/null 2>&1 | command grep "error" -A1 | cut -c1-220 | head -30
