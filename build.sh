#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")" && pwd)"
JDK="${JDK:-$HOME/.local/jdks/jdk-25.0.5.1+2/bin}"
PRISM="${PRISM:-$HOME/.local/share/PrismLauncher}"
VERSION="1.0.0"
OUT="$ROOT/build/zerotelemetry-26.3-${VERSION}-modrinth.jar"

CP=$(python3 - "$PRISM" <<'PY'
import json, os, sys
prism = sys.argv[1]
libs = os.path.join(prism, "libraries")
meta = os.path.join(prism, "meta")
jars = []
def add_maven(name):
    parts = name.split(":")
    g, a, v = parts[0], parts[1], parts[2]
    c = parts[3] if len(parts) > 3 else None
    fn = f"{a}-{v}" + (f"-{c}" if c else "") + ".jar"
    p = os.path.join(libs, g.replace(".", "/"), a, v, fn)
    if os.path.exists(p):
        jars.append(p)
pack = json.load(open(os.path.join(prism, "instances/26.3/mmc-pack.json")))
files = [os.path.join(meta, c["uid"], c["version"] + ".json") for c in pack["components"]]
for p in files:
    if not os.path.exists(p):
        continue
    d = json.load(open(p))
    for lib in d.get("libraries", []):
        if "rules" in lib:
            allow = False
            for r in lib["rules"]:
                osn = r.get("os", {}).get("name")
                if osn is None or osn in ("linux", "linux-arm64"):
                    allow = (r["action"] == "allow")
            if not allow:
                continue
        if "name" in lib:
            add_maven(lib["name"])
    if "mainJar" in d and "name" in d["mainJar"]:
        add_maven(d["mainJar"]["name"])
jars.append(os.path.join(libs, "com/mojang/minecraft/26.3/minecraft-26.3-client.jar"))
seen = []
for j in jars:
    if j not in seen:
        seen.append(j)
print(":".join(seen))
PY
)

rm -r "$ROOT/build/classes" 2>/dev/null || true
mkdir -p "$ROOT/build/classes"

"$JDK/javac" --release 25 -cp "$CP" -d "$ROOT/build/classes" \
  "$ROOT/src/main/java/dev/zerotelemetry/"*.java \
  "$ROOT/src/main/java/dev/zerotelemetry/mixin/"*.java

cp -r "$ROOT/src/main/resources/"* "$ROOT/build/classes/"
cp "$ROOT/LICENSE" "$ROOT/build/classes/LICENSE"
"$JDK/jar" cf "$OUT" -C "$ROOT/build/classes" .
echo "Built $OUT ($(stat -c%s "$OUT") bytes)"
sha256sum "$OUT"
