#!/usr/bin/env bash
set -euo pipefail
PKG=com.vinayak.badminton.premiumv24
TEST_PKG="$PKG.pilot.test"
RUNNER=androidx.test.runner.AndroidJUnitRunner
api=$(adb shell getprop ro.build.version.sdk | tr -d "\r")
[[ "$api" == 30 || "$api" == 33 || "$api" == 34 ]]
EVIDENCE="$RUNNER_TEMP/v28-signed-upgrade-evidence/api$api"
mkdir -p "$EVIDENCE"
adb install "$RUNNER_TEMP/Badminton-Pilot.apk"
adb install "$RUNNER_TEMP/pilot-tests.apk"
adb shell getprop ro.build.version.sdk | tee "$EVIDENCE/api.txt" | grep -q "$api"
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
instrument_premium_case "com.vinayak.badminton.nativepreview.RC22Test" demoPaymentsAndPrivacy compat-payment.txt
instrument_premium_case "com.vinayak.badminton.nativepreview.RC24Test" captionAndPeriodReview compat-caption.txt
instrument_premium_case "com.vinayak.badminton.nativepreview.RC25Test" compatibilityReview compat-readiness.txt
grep -Fq 'pilotCompatibility=7 PDFs verified inside pilot, 11 pages' "$EVIDENCE/compat-readiness.txt"
instrument_premium_case "com.vinayak.badminton.nativepreview.RC26Test" reviewDetailsAndReports compat-details.txt
instrument_premium_case "com.vinayak.badminton.nativepreview.RC27Test" recoveryAndDuplicateReview compat-backup.txt
instrument_premium_case "com.vinayak.badminton.nativepreview.RC28Test" collectionEdges compat-collection.txt
instrument_premium_case "com.vinayak.badminton.nativepreview.RC29Test" monthlyReviewAndCapacity compat-reconcile.txt
instrument_premium_case "com.vinayak.badminton.nativepreview.RC30Test" continuityAndCorrections compat-continuity.txt
instrument_premium_case "com.vinayak.badminton.nativepreview.RC31Test" yearAndShuttles compat-year.txt
instrument_premium_case "com.vinayak.badminton.nativepreview.RC31Test" whatsappAndDrafts compat-wa.txt
instrument_premium_case "com.vinayak.badminton.nativepreview.RC32Test" suggestionsAndFilters compat-fees32.txt
instrument_premium_case "com.vinayak.badminton.nativepreview.RC32Test" historyAndBalance compat-history32.txt
instrument_premium_case "com.vinayak.badminton.nativepreview.RC33Test" overviewAndReport compat-summary33.txt
instrument_premium_case "com.vinayak.badminton.nativepreview.RC33Test" backupAndProjection compat-backup33.txt
instrument_premium_case "com.vinayak.badminton.nativepreview.RC34Test" allocateAndRecover compat-allocation34.txt
instrument_premium_case "com.vinayak.badminton.nativepreview.RC34Test" reviewWithoutSaving compat-quick34.txt
instrument_premium_case "com.vinayak.badminton.nativepreview.RC35Test" annualAndRoster compat-annual35.txt
instrument_premium_case "com.vinayak.badminton.nativepreview.RC35Test" budgetAndBackup compat-budget35.txt
instrument_premium_case "com.vinayak.badminton.nativepreview.RC36Test" compactHistory compat-compactHistory36.txt
instrument_premium_case "com.vinayak.badminton.nativepreview.RC36Test" consentAndReissue compat-consentAndReissue36.txt
instrument_premium_case "com.vinayak.badminton.nativepreview.RC37Test" matrixAndYear compat-matrixAndYear37.txt
instrument_premium_case "com.vinayak.badminton.nativepreview.RC37Test" dashboardAndRehearsal compat-dashboardAndRehearsal37.txt
instrument_premium_case "com.vinayak.badminton.nativepreview.RC38Test" assignedAdvance compat-assignedAdvance38.txt
instrument_premium_case "com.vinayak.badminton.nativepreview.RC38Test" directoryAndThanks compat-directoryAndThanks38.txt
instrument_premium_case "com.vinayak.badminton.nativepreview.RC39Test" periodArchive compat-periodArchive39.txt
instrument_premium_case "com.vinayak.badminton.nativepreview.RC40Test" importedMonths compat-importedMonths40.txt
instrument_premium_case "com.vinayak.badminton.nativepreview.RC45Test" externalAndReports rc45-externalAndReports.txt
instrument_premium_case "com.vinayak.badminton.nativepreview.RC45Test" screens rc45-screens.txt
instrument_premium_case "com.vinayak.badminton.nativepreview.RC46Test" midnightAndEmerald rc46-midnight.txt
instrument_premium_case "com.vinayak.badminton.nativepreview.RC39Test" historyAndRecovery compat-historyAndRecovery39.txt
adb shell am force-stop "$PKG.pilot"
adb shell wm size 720x1520
adb shell wm density 320
adb shell settings put system font_scale 2.0
adb shell am force-stop "$PKG.pilot"
instrument_premium_case "com.vinayak.badminton.nativepreview.RC27Test" compactQuickPreview compat-large-text.txt
instrument_premium_case "com.vinayak.badminton.nativepreview.RC39Test" compactNight compat-night39.txt
