#!/bin/sh
# SideLoad - 静默 APK 安装器构建脚本
set -u
APP_DIR="$(cd "$(dirname "$0")" && pwd)"
ANDROID_SDK="${ANDROID_SDK:-$ANDROID_HOME}"
AJ="${ANDROID_SDK}/platforms/android-35/android.jar"
BT="${ANDROID_SDK}/build-tools/35.0.0"
OUT="$APP_DIR/out"
PROPS="$APP_DIR/keystore.properties"

cd "$APP_DIR" || exit 1
[ -f "$PROPS" ] || { echo "错误: 缺少 keystore.properties"; echo "先执行: cp keystore.properties.example keystore.properties"; exit 1; }
. "$PROPS"

echo "== 1. clean =="
rm -rf build out; mkdir -p build/classes build/dex "$OUT"

echo "== 2. javac =="
javac -encoding UTF-8 -source 8 -target 8 -nowarn -classpath "$AJ" -d build/classes $(find src -name '*.java') || exit 1

echo "== 3. d8 =="
"$BT/d8" --lib "$AJ" --min-api 24 --output build/dex $(find build/classes -name '*.class') || exit 1

echo "== 4. aapt2 =="
rm -f build/res.zip
[ -d res ] && "$BT/aapt2" compile --dir res -o build/res.zip || exit 1
"$BT/aapt2" link -o build/base.apk -I "$AJ" --manifest AndroidManifest.xml --min-sdk-version 24 --target-sdk-version 33 build/res.zip || exit 1

echo "== 5. dex + assets =="
cp build/dex/classes.dex build/classes.dex
( cd build && zip -q -u base.apk classes.dex ) || exit 1
[ -d assets ] && ( cd . && zip -q -r -u build/base.apk assets ) || exit 1

echo "== 6. zipalign =="
"$BT/zipalign" -f -p 4 build/base.apk build/aligned.apk || exit 1

echo "== 7. sign =="
rm -f "$OUT/sideload.apk"
"$BT/apksigner" sign --ks "$KEYSTORE" --ks-key-alias "$KEY_ALIAS" \
    --ks-pass "pass:$KEYSTORE_PASS" --key-pass "pass:$KEY_PASS" \
    --v1-signing-enabled true --v2-signing-enabled true \
    --out "$OUT/sideload.apk" build/aligned.apk || exit 1

echo "== 8. verify =="
"$BT/apksigner" verify --print-certs "$OUT/sideload.apk" | head -3
ls -l "$OUT/sideload.apk"
echo "BUILD_OK"
