#!/usr/bin/env bash
set -euo pipefail
p=com.vinayak.badminton.premiumv24.pilot
ns=com.vinayak.badminton.nativepreview
out="$RUNNER_TEMP/v28-signed-upgrade-evidence"
mkdir -p "$out"
[[ $(adb shell getprop ro.kernel.qemu | tr -d '\r') == 1 || $(adb shell getprop ro.boot.qemu | tr -d '\r') == 1 ]]
[[ $(adb shell getprop ro.build.version.sdk | tr -d '\r') == 33 ]]
cd "$RUNNER_TEMP"
sha256sum Badminton-Pilot.apk | tee "$out/pilot.sha256"
adb install Badminton-Pilot.apk
adb install pilot-tests.apk
adb shell dumpsys package "$p" | grep -E 'versionName=|versionCode=|signatures=' > "$out/package.txt"
grep -q 'versionCode=33060 ' "$out/package.txt"
grep -Fq 'versionName=29.0-pilot.39' "$out/package.txt"
if adb shell pm path com.vinayak.badminton.premiumv24 | grep -q 'package:';then exit 1;fi
dir="/sdcard/Android/data/$p/files/synthetic-2820"
trap 'adb logcat -d -v threadtime RC39Probe:I AndroidRuntime:E ActivityTaskManager:I WindowManager:W "*:S" | tail -700 > "$out/events.txt" || true' EXIT
run_case(){
 local name=$1 method=$2 dest="$out/$1.txt"
 adb shell am instrument -w -r -e class "$ns.$method" "$p.test/androidx.test.runner.AndroidJUnitRunner" | tee "$dest"
 grep -Fq "INSTRUMENTATION_STATUS: test=${method##*#}" "$dest"
 grep -q '^INSTRUMENTATION_STATUS_CODE: 0' "$dest"
 grep -q '^OK (1 test)' "$dest"
 grep -q '^INSTRUMENTATION_CODE: -1' "$dest"
 if grep -Eq 'FAILURES!!!|INSTRUMENTATION_FAILED|shortMsg=|Process crashed' "$dest";then exit 1;fi
}
for i in 1 2 3;do
 if [[ $i != 1 ]];then
  adb shell am force-stop "$p"
  adb uninstall "$p"
  adb install Badminton-Pilot.apk
  if ! adb shell pm path "$p.test" | grep -q package:;then adb install pilot-tests.apk;fi
 fi
 run_case "fresh-$i" 'RC22Test#demoPaymentsAndPrivacy'
 adb pull "$dir/receipt-payment.pdf" "$out/receipt-payment-$i.pdf"
 adb pull "$dir/receipt-reissue.pdf" "$out/receipt-reissue-$i.pdf"
done
run_case standard 'RC39Acceptance#repeatedOpenAndCancel'
adb logcat -d -s RC39Probe:I > "$out/standard-events.txt"
for mode in 0 1; do adb pull "$dir/payment-$mode.png" "$out/standard-$mode.png";done
adb shell am force-stop "$p"
adb shell wm size 720x1520
adb shell wm density 320
adb shell settings put system font_scale 2.0
sleep 2
run_case compact 'RC39Acceptance#repeatedOpenAndCancel'
adb logcat -d -s RC39Probe:I > "$out/compact-events.txt"
for mode in 0 1; do adb pull "$dir/payment-$mode.png" "$out/compact-$mode.png";done
adb shell am force-stop "$p"
adb shell wm size reset
adb shell wm density reset
adb shell settings put system font_scale 1.0
sleep 2
run_case export 'RC39Acceptance#exportForReopen'
adb shell am force-stop "$p"
if adb shell pidof "$p" | grep -q '[0-9]';then exit 1;fi
echo 'Verified no live pilot process between export and recovery.' > "$out/restart.txt"
run_case restore 'RC39Acceptance#restoreAfterProcessExit'
adb pull "$dir/recovered.txt" "$out/recovered.txt"
run_case print 'RC39Acceptance#printPreviewOnly'
adb pull "$dir/system-preview.png" "$out/system-preview.png"
adb pull "$dir/classic39.pdf" "$out/classic39.pdf"
adb shell am force-stop "$p"
