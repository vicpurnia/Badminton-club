#!/usr/bin/env bash
set -euo pipefail
PKG=com.vinayak.badminton.premiumv24
TEST_PKG="$PKG.pilot.test"
RUNNER=androidx.test.runner.AndroidJUnitRunner
instrument_premium_case(){
 local target_class="$1" method="$2" evidence="$3"
 adb shell am instrument -w -r -e class "$target_class#$method" "$TEST_PKG/$RUNNER" \
  | tee "$EVIDENCE/$evidence"
 grep -q 'INSTRUMENTATION_CODE: -1' "$EVIDENCE/$evidence"
 grep -q "INSTRUMENTATION_STATUS: test=$method" "$EVIDENCE/$evidence"
 grep -q 'INSTRUMENTATION_STATUS_CODE: 0' "$EVIDENCE/$evidence"
 grep -q 'OK (1 test)' "$EVIDENCE/$evidence"
 if grep -Eq 'FAILURES!!!|INSTRUMENTATION_FAILED|shortMsg=|Process crashed' "$EVIDENCE/$evidence"; then
  echo "Focused premium UI test failed: $method"; exit 1
 fi
}
[[ "$GITHUB_ACTIONS" == true && "$(adb shell getprop ro.kernel.qemu | tr -d '\r')" == 1 ]]
EVIDENCE="$RUNNER_TEMP/v28-signed-upgrade-evidence/upgrade46"
mkdir -p "$EVIDENCE/files"
adb install "$RUNNER_TEMP/rc45-fixed/Badminton-Pilot.apk"
adb install "$RUNNER_TEMP/pilot-tests.apk"
instrument_premium_case com.vinayak.badminton.nativepreview.RC40SeedTest seedPilot45 before.txt
adb install -r "$RUNNER_TEMP/Badminton-Pilot.apk"
instrument_premium_case com.vinayak.badminton.nativepreview.RC40Test upgradePilot46 after.txt
instrument_premium_case com.vinayak.badminton.nativepreview.RC46Test midnightAndEmerald theme46.txt
adb pull "/sdcard/Android/data/$PKG.pilot/files/synthetic-2820/." "$EVIDENCE/files/"
cmp "$EVIDENCE/files/rc45.sha" "$EVIDENCE/files/rc46.sha"
