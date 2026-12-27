#!/usr/bin/env bash
set -euo pipefail
manifest=app/src/main/AndroidManifest.xml
cp app/build.gradle "$RUNNER_TEMP/rc.gradle"
cp "$manifest" "$RUNNER_TEMP/rc-manifest.xml"
restore_candidate() {
 cp "$RUNNER_TEMP/rc.gradle" app/build.gradle
 cp "$RUNNER_TEMP/rc-manifest.xml" "$manifest"
}
trap restore_candidate EXIT
python3 - <<'PY'
from pathlib import Path
g=Path('app/build.gradle')
s=g.read_text()
assert s.count('29.0-rc-test.')==1
s=s.replace('29.0-rc-test.','28.20-pilot.')
g.write_text(s+'\nandroid { defaultConfig { applicationIdSuffix ".pilot" } }\n')
p=Path("app/src/main/AndroidManifest.xml")
s=p.read_text()
assert 'android:label="Badminton Premium"' in s
s=s.replace('android:label="Badminton Premium"','android:label="Badminton Pilot"')
s=s.replace('com.vinayak.badminton.premiumv24.files','$'+'{applicationId}.files')
p.write_text(s)
PY
gradle --no-daemon :app:assembleRelease
file="$RUNNER_TEMP/Badminton-Pilot.apk"
cp app/build/outputs/apk/release/app-release.apk "$file"
bash tools/check-stable-signature.sh "$file" "$EXPECTED_CERT_SHA256"
aapt="$ANDROID_HOME/build-tools/36.0.0/aapt"
"$aapt" dump badging "$file" > "$RUNNER_TEMP/pilot-label.txt"
grep -E "^package: name='com\.vinayak\.badminton\.premiumv24\.pilot'.*versionName='28\.20-pilot\." "$RUNNER_TEMP/pilot-label.txt"
grep "^application-label:'Badminton Pilot'" "$RUNNER_TEMP/pilot-label.txt"
"$aapt" dump xmltree "$file" AndroidManifest.xml > "$RUNNER_TEMP/pilot-manifest.txt"
grep -F 'com.vinayak.badminton.premiumv24.pilot.files' "$RUNNER_TEMP/pilot-manifest.txt"
if grep -F 'com.vinayak.badminton.premiumv24.files' "$RUNNER_TEMP/pilot-manifest.txt"; then exit 1; fi
sha256sum "$file"
