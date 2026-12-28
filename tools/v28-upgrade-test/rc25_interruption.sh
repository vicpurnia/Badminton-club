#!/usr/bin/env bash
# Sourced only in the ephemeral emulator workflow after populated pilot tests.
# Force-stop with an open Room transaction, never clear data or uninstall.
set -euo pipefail
[[ "$PKG" == "com.vinayak.badminton.premiumv24" ]]
[[ "$TEST_PKG" == "$PKG.pilot.test" ]]
[[ "$(adb shell getprop ro.kernel.qemu | tr -d '\r')" == 1 || "$(adb shell getprop ro.boot.qemu | tr -d '\r')" == 1 ]]
rc25=com.vinayak.badminton.nativepreview.RC25Test
instrument_premium_case "$rc25" summaryBoundaries rc25-summary.txt
for cycle in 1 2; do
signal="/sdcard/Android/data/$PKG.pilot/files/synthetic-2820/ready30.signal"
diagnostic="$RUNNER_TEMP/hold30-$cycle.log"
if adb shell test -e "$signal"; then echo "Stale signal"; exit 1; fi
adb shell am instrument -w -r -e class "com.vinayak.badminton.nativepreview.RC30Test#interrupt30" "$TEST_PKG/$RUNNER" > "$diagnostic" 2>&1 &
hold_pid=$!
ready=0
for i in $(seq 1 100); do
 if adb shell cat "$signal" 2>/dev/null | grep -q 'OPEN'; then ready=1;break;fi
 kill -0 "$hold_pid" 2>/dev/null || break
 sleep 0.5
done
if [[ "$ready" != 1 ]];then cat "$diagnostic";exit 1;fi
adb shell pidof "$PKG.pilot" > "$EVIDENCE/pilot-before-stop-$cycle.txt"
adb shell am force-stop "$PKG.pilot"
wait "$hold_pid" || true
if adb shell pidof "$PKG.pilot"; then echo "Pilot still running";exit 1;fi
instrument_premium_case "com.vinayak.badminton.nativepreview.RC30Test" restart30 "rc30-restart-$cycle.txt"
done
signal="/sdcard/Android/data/$PKG.pilot/files/synthetic-2820/ready25.signal"
diagnostic="$RUNNER_TEMP/hold25.log"
if adb shell test -e "$signal"; then echo "Stale signal"; exit 1; fi
adb shell am instrument -w -r -e class "$rc25#holdOpenTransaction" "$TEST_PKG/$RUNNER" > "$diagnostic" 2>&1 &
hold_pid=$!
ready=0
for i in $(seq 1 100); do
 if adb shell cat "$signal" 2>/dev/null | grep -q 'OPEN'; then ready=1;break;fi
 kill -0 "$hold_pid" 2>/dev/null || break
 sleep 0.5
done
if [[ "$ready" != 1 ]];then cat "$diagnostic";exit 1;fi
adb shell pidof "$PKG.pilot" > "$EVIDENCE/pilot-before-stop.txt"
adb shell am force-stop "$PKG.pilot"
wait "$hold_pid" || true
if adb shell pidof "$PKG.pilot"; then echo "Pilot still running";exit 1;fi
echo "Stopped pilot while a synthetic contribution was visible inside the uncommitted transaction." > "$EVIDENCE/forced-stop.txt"
instrument_premium_case "$rc25" rollbackAndRapidTaps rc25-rollback.txt
adb shell am force-stop "$PKG.pilot"
adb shell wm size 1600x2200
adb shell wm density 320
adb shell settings put system font_scale 1.0
adb shell am force-stop "$PKG.pilot"
instrument_premium_case "$rc25" restartCommittedAndWideReview rc25-restart.txt
instrument_premium_case "$rc25" tenYearReports rc25-decade.txt
