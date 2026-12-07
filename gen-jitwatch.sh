#!/usr/bin/env bash
rm -r DUMP_LAMBDA_PROXY_CLASS_FILES/
./gradlew -q installDist && JAVA_OPTS="-Djdk.invoke.LambdaMetafactory.dumpProxyClassFiles -DYEAR=$YEAR -DDAY=$DAY -XX:+UnlockDiagnosticVMOptions -XX:+LogCompilation -XX:LogFile=jit.log -XX:+PrintAssembly" WARMUP_JIT=1 build/install/aoc/bin/aoc >/dev/null
