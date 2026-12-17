#!/bin/bash
set -euo pipefail
export PATH="$ANDROID_HOME/build-tools/35.0.0:$PATH"
jar="$ANDROID_HOME/platforms/android-35/android.jar"
mkdir -p build/{assets,res/drawable-nodpi,classes,dex}
cp mark.webp build/res/drawable-nodpi/
cp mark.webp logo.webp pr-*.webp meinfo/index.html MZDY-2.9.apk build/assets/
unzip -p MZDY-2.9.apk assets/logo.jpg > build/assets/mz.jpg
echo '1f74be9d1767c38a30de7fc799fbfb178f7fbae583f5e4f3f0f4c36fc9614f02  MZDY-2.9.apk'|sha256sum -c -
aapt2 compile --dir build/res -o build/res.zip
aapt2 link -I "$jar" --manifest meinfo/AndroidManifest.xml -A build/assets -o build/initial.apk build/res.zip
javac -encoding UTF-8 -source 8 -target 8 -classpath "$jar" -d build/classes meinfo/MainActivity.java
d8 --min-api 26 --lib "$jar" --output build/dex $(find build/classes -name '*.class')
zip -j build/initial.apk build/dex/classes.dex
zipalign -f 4 build/initial.apk build/aligned.apk
keytool -genkeypair -keystore build/dev.jks -alias meinfo -storepass android -keypass android -dname "CN=MEINFO Test" -keyalg RSA -keysize 2048 -validity 3650
apksigner sign --ks build/dev.jks --ks-pass pass:android --out MEINFO-1.0.apk build/aligned.apk
apksigner verify --verbose MEINFO-1.0.apk
