#!/usr/bin/env bash
set -euo pipefail
[[ "${GITHUB_ACTIONS:-}" == true && "$(adb shell getprop ro.kernel.qemu | tr -d '\r')" == 1 ]]
[[ "$(adb shell getprop ro.build.version.sdk | tr -d '\r')" == 35 ]]
PKG=com.vinayak.badminton.premiumv24.pilot
OUT="$RUNNER_TEMP/v28-signed-upgrade-evidence/roundtrip"
mkdir -p "$OUT"
[[ -z "$(adb shell pm path "$PKG")" && -z "$(adb shell pm path com.vinayak.badminton.premiumv24)" ]]
PILOT=/sdcard/Android/data/$PKG/files/synthetic-2820
phase=$1
on_exit(){
 local code=$?
 if [[ $code -ne 0 ]];then
  adb exec-out screencap -p > "$OUT/error-$phase.png" || true
  adb shell ls /sdcard/Download || true
 fi
 adb pull "$PILOT/." "$OUT/" || true
}
trap on_exit EXIT
run_case(){
 local phase="$1" class="$2" method="$3"
 adb shell am instrument -w -r -e class "com.vinayak.badminton.nativepreview.$class#$method" "$PKG.test/androidx.test.runner.AndroidJUnitRunner" | tee "$OUT/$phase.log"
 grep -q 'INSTRUMENTATION_CODE: -1' "$OUT/$phase.log"
 grep -q "INSTRUMENTATION_STATUS: test=$method" "$OUT/$phase.log"
 grep -q 'INSTRUMENTATION_STATUS_CODE: 0' "$OUT/$phase.log"
 grep -q 'OK (1 test)' "$OUT/$phase.log"
}
exercise(){
 run_case "$1" PilotRoundTripTest "$2"
}
install_pilot(){
 adb install -r "$RUNNER_TEMP/Badminton-Pilot.apk"
 adb shell dumpsys package "$PKG" | grep -F "versionName=29.0-pilot.$1" >> "$OUT/versions.txt"
}
if [[ $1 == source ]];then
 install_pilot 39
 adb install "$RUNNER_TEMP/pilot-tests.apk"
 run_case seed39 RC22Test demoPaymentsAndPrivacy
 exercise ledger39 checkpoint
 exercise export39 saveBackup
 json=$(adb shell 'ls /sdcard/Download/Badminton_Verified_*.json'|tr -d '\r')
 [[ "$json" =~ ^/sdcard/Download/Badminton_Verified_[0-9_]+.json$ ]]
 adb pull "$json" "$OUT/Roundtrip39.json"
 run_case history39 RC32Test historyAndBalance
 adb pull "$PILOT/receipt-both32.pdf" "$OUT/source-history.pdf"
 exercise spool39 printClassic
 file=$(adb shell 'ls /sdcard/Download/*.pdf'|tr -d '\r')
 [[ "$file" == /sdcard/Download/Badminton_Classic_A4_Landscape_2026-12*.pdf ]]
 adb pull "$file" "$OUT/printed.pdf"
else
 [[ $1 == destination && -s "$OUT/Roundtrip39.json" ]]
 install_pilot 39
 adb install "$RUNNER_TEMP/pilot-tests.apk"
 adb push "$OUT/Roundtrip39.json" /sdcard/Download/Roundtrip39.json
 adb shell am broadcast -a android.intent.action.MEDIA_SCANNER_SCAN_FILE -d file:///sdcard/Download/Roundtrip39.json
 sleep 3
 exercise restore39 restoreOnEmpty
 adb shell am force-stop "$PKG"
 exercise protection39 protectedReopen
 run_case reissue39 RC32Test historyAndBalance
 adb pull "$PILOT/receipt-both32.pdf" "$OUT/restored-history.pdf"
fi
adb pull "$PILOT/." "$OUT/"
for v in rc39 beforeExport afterExport;do cmp "$OUT/rc39.sha256" "$OUT/$v.sha256";done
if [[ $1 == source ]];then
 for v in beforePrint afterPrint;do cmp "$OUT/rc39.sha256" "$OUT/$v.sha256";done
else
 for v in restored reopened protected;do cmp "$OUT/rc39.sha256" "$OUT/$v.sha256";done
fi
[[ -z "$(adb shell pm path com.vinayak.badminton.premiumv24)" ]]
echo "Pilot only, API 35, $1 passed, canonical ledger identical" | tee "$OUT/$1-passed.txt"
