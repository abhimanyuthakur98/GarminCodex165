## 0.38.0 — Weekly quest

The gold star opens the selected week's challenges. Move uses a step goal or completed workout, Rest uses sleep duration and Reflect uses a saved journal check-in. Each awards 10 XP once per local day. Weekly badges unlock at 30, 90 and 150 XP. Results recalculate from local history and current goals. No account or additional permission is required. Hide challenges under Settings → Overview. This display preference stays on the device.

Today sets the date for Journal, the Trends window and the initial training week. Opening a date from the quest board updates this context.

## 0.37.0 — metric transitions and readable history

Today expands supported metric tiles from the tapped position and reverses the animation on dismissal. The activity summary uses the local time, sleep history and recorded goals. Trends uses labelled axes, bars for totals and lines for other measurements. Average, low and high use recorded days only. Select a point or use the date controls to inspect a day.

## 0.36.0 — daily flow

Today opens on the selected date with one activity summary. Inspect a bar and choose Open day to see that date throughout Today. Tap the date for calendar controls. Journal opens the selected day from Today. Trends opens Fitness Age and preserves your chart on return. Workouts and Journal use the same section controls. Healthy imports show their timestamp in the header. The source link opens connection details.

## 0.35.0 — visual redesign

Dark gradient cards, segmented step progress, an active calorie arc, a floating navigation bar and highlighted trend charts. Journal → Rhythm includes monthly streaks. Tap a day to open its check-in. The 12-week heatmap remains below the calendar. Existing preferences, permissions and measurement calculations are unchanged.

## 0.34.0 — personal records and training consistency

Workouts → Records uses the active sport and grouping preference. Compare two four-week blocks ending last Sunday, based on recorded session starts. Time differences require sessions in every week. Personal records span all imported dates. Distance milestones rank whole sessions at 100–102% of the target by elapsed time including pauses. Tap a record to inspect the original workout. No new permissions.

## 0.33.0 — eight-week workout progress

Below recent sessions, choose time, starts or distance. Tap a bar to inspect the week or open it in the calendar dashboard. Highlights open the longest and farthest recorded workouts in the window. The selected sport and grouping preference apply throughout. The trend assigns whole sessions to their start week, while the daily chart splits elapsed time at midnight. Missing distances are flagged. Weeks without imports do not establish inactivity.

## 0.32.0 — sport-specific workout reports

Workouts → Options offers optional distance and speed permission. A refresh reads same-app records within each session. Overlapping or straddling distance intervals are excluded from totals. Reports distinguish elapsed and timer rates, cycling speed, swimming pace and strength session history. Room 8 preserves earlier data and adds optional source fields.

## 0.31.0 — weekly workout dashboard

Select a sport, navigate calendar weeks and tap a day to inspect recorded sessions. Switch between elapsed time and session starts. History searches original imports across all dates. Closely matching FIT and Health Connect sessions are grouped by default in this dashboard only. Tap Separate to inspect both. Original records and check-ins remain available. No additional permissions required.

## 0.30.0 — arrangement polish and personal setup backup

Arrange Home adds Undo for the last hidden card, labelled drop positions and gradual, frame-paced edge scrolling. Undo restores visibility while keeping any later card-order changes.

Settings → Overview now exports and restores a small JSON settings file through Android's document picker. Backups include colours, goals, sleep/heart-rate targets, age, wake time, units, activity source and both dashboard layouts. Restore validates the entire file and shows a confirmation preview before applying it. Invalid, oversized or unsupported backups are rejected. Restored settings survive app restarts and trigger a fresh health import; existing health history and journal entries are retained. Health permissions, reminders, health records and journal contents are not included in this settings backup.

Same Pulse Personal package and signing certificate; install over 0.29.0.

## 0.29.0 — import clarity and useful metric summaries

Home shows a compact import status with the last import time and a direct retry for failed or partial imports. Metric details also offer retry and sharing controls. Steps, calories and sleep share daily goal progress and week/month summaries with recorded-day coverage, averages and goal-day counts. Missing days stay missing; today is excluded from completed goal-day counts. Total energy never counts towards the active-calorie goal. Activity detail charts and summaries use one source consistently across the selected period.

Same Pulse Personal package and signing certificate as 0.28.0; install as an update.

## Release and recovery policy

Batch changes locally, verify the complete candidate on a build branch through GitHub Actions, then update main once the build and signing pass. Every delivered APK must have its source on main, with its build commit and verification recorded. See [AGENTS.md](AGENTS.md) for the release checklist. Source backups and signing-key backups are separate: GitHub stores the app code and public certificate fingerprint, while the private key and password must stay in secure private storage. Keep a recovery copy on a separate drive or in a secure vault; a local archive alone does not protect against losing this computer.

## 0.28.0 — natural scrolling and full-size arrangement cards

Swipe directly over cards to scroll in Arrange Home. Reordering starts only after holding a card; a normal swipe never saves a new order. The editor renders the same activity, sleep, weekly and health-stat components as Home, with matching horizontal spacing and full-/half-width layout. It receives the saved goals, sleep target, sync state and history, so previews match the dashboard. A touch shield prevents opening details while arranging without blocking scrolling.

Pulse Personal is the explicitly authorized replacement: package `com.garmincodex.app.personal`, installed alongside 0.27.0. The old cache-only private key is unavailable, so this release cannot update the old package. Health permissions and preferences must be set again in Personal. Existing Pulse is untouched.

CI builds unsigned APKs; `scripts/sign-apk.ps1` signs locally and verifies the certificate pinned in `signing-certificate.sha256`. The durable keystore and password are maintained outside this repository with a separate private backup archive. Never regenerate this key for an update, put it in Git, or rely on a CI cache as the sole copy. Future Personal releases use this same package and key.

## 0.27.0 — hold to arrange and clearer detail screens

Hold a Home card to enter a visual arrangement mode with wiggling card previews, a lifted drag preview, edge scrolling, hide controls, and Done. Steps and calories remain paired. Drop saves the new order; cancelling a drag preserves it. Accessible move actions and Settings' list editor remain available; hidden cards can be restored. The pencil shortcut is removed.

Metric details keep source and Pulse import time visible, and steps/calories/sleep gain a seven-day strip with direct day navigation. Missing records remain gaps; activity strips use the selected record's source. Total-energy fallback uses total-energy comparisons and clearly separates the active goal. No device sync timestamp is invented. Same package and signing identity as 0.26.0.

## 0.26.0 — colourful cards and icon categories

Home categories use five accessible icon tabs; Edit home and Journal use labelled icon buttons. Summary cards have brighter surfaces and accent borders to separate them from the background. Activity cards share equal dimensions, stronger accent gradients and readable goal states; sleep gains a richer violet tint. Calories prefer recorded active energy, then show explicitly labelled total energy when active energy is unavailable. Total energy never advances or celebrates the active-calorie goal. Missing data still links to sharing and permission diagnostics. Garmin source filtering is preserved.

Same package and signing identity as 0.25.0; install as an update.

## 0.25.0 — visual overhaul

Home now leads with larger white activity totals on softly tinted cards, paired steps and calories, and a compact sleep timeline. The calendar opens from the date, leaving more room for stats. Navigation uses a compact icon dock and consistent underlined section tabs. Neutral near-black surfaces and restrained accent colours retain every personal colour option.

Trends, Fitness Age, Workouts and Settings share clearer headings, quieter cards and consistent spacing. Fitness Age separates the estimate from a recorded-day readiness ring. Settings groups connections, targets, colours and Home arrangement into direct rows. Existing data calculations, Garmin preference, package ID and signing identity are preserved; install over 0.24.0.

## 0.24.0 — everyday polish

Saved health history starts loading with the ViewModel and remains cached while it lives. Sync progress updates no longer remap that history; only database or activity-source changes do. The initial local-read state is distinct from an empty account, and a same-day foreground refresh already in progress is not queued again. New-day follow-up refreshes remain supported. Refresh wording stays steady while saved stats remain usable.

Home adds one concise activity takeaway that respects missing records and failed imports. Favourites use animated lazy rows, a 48dp drag handle and measured row heights for larger text. Back from a Home category returns to favourites. Existing package, signing key, settings and Garmin preference are preserved. These reduce unnecessary work; no physical-device startup timing claim is made.

## 0.23.0 — chart inspection and simpler details

Trend, hourly activity and heart-rate charts accept taps and horizontal dragging, while sliders remain available for accessibility. Trend charts add previous/next date buttons and selected-record source labels. Sleep details gain an interactive stage timeline that leaves gaps unclassified and an expandable stage list.

Detail screens use metric titles, tighter spacing and expandable metadata/explanations. Import warnings remain visible when metadata is collapsed. Historical comparisons use at least seven recorded days in the preceding fourteen, exclude duplicates and the selected day, and match the activity source. Today is explicitly partial rather than compared as a completed day. Heart-rate inspection identifies the nearest recorded five-minute average.

Same package and signing identity; install over 0.22.0.

## 0.22.0 — sync confidence and sleep routine

Partial-import category warnings and failed-attempt status survive reopening. Today, metric details and Connections distinguish saved values from failed refreshes. Connections offers retry/device-app actions and category buttons that route to permission or sharing settings. A successful import clears the last error; clearing imports removes these diagnostics. Source labels describe imported activity, not a claim about the watch's latest sync.

The Sleep hub adds stage durations with explicit missing-stage handling, seven-night session times, circular clock averages across midnight and average consecutive-night wake-time changes. Missing/invalid sessions are excluded; sparse or widely scattered timings do not receive an average. Dates are wake dates and times use the phone's current time zone. Existing package, signing key, Garmin preference and personal settings are preserved.

## 0.21.0 — clearer Today and weekly takeaways

Today puts activity and sleep higher with a compact edit action, shorter source/import control and tighter sleep card. Existing favourites, colour choices and Garmin activity preferences are preserved.

Weekly reports lead with step, active-calorie and sleep goal days, followed by compact daily averages. Goal strips distinguish met, below-goal and missing records. Complete weeks show absolute changes; incomplete coverage does not claim improvement. Sleep uses hours/minutes. Recovery and strain remain available under an expandable section. Today is excluded, duplicate dates count once, and goals use the current saved targets.

Same application ID and signing identity as 0.20.0; install as an update.

## 0.20.0 — favourites, sleep and weekly insights

Home now has saved, reorderable favourites plus Activity, Sleep hub, Vitals and Weekly views. Hold a favourite handle to drag it, or use the accessible move buttons. Hiding a favourite does not remove its category. Settings → Layout also opens the favourites editor.

Metric details share Day/Week/Month controls and historical navigation; Month shows a rolling 30-day window. Missing dates stay empty. Sleep combines the stage timeline, bedtime plan, wake-time consistency and recorded-night goal summary. Weekly reports compare completed days with the preceding week and include goal progress and workout records.

Activity details identify the imported source; other measurements identify Health Connect, and derived recovery/strain identify Pulse estimates. Import time is separate from the last heart-rate sample time. Garmin activity preference and the existing package/signing identity are preserved.

## 0.19.0 — daily overview and Garmin activity

Today now combines compact step/calorie cards, sleep stages and a six-metric health grid with direct detail links. Trends adds completed-day averages; Workouts adds a seven-day summary; Settings separates connections, appearance and layout. The shared card system uses quieter slate surfaces, consistent spacing and readable metric typography.

The update selects Garmin Connect once for steps and active/total/basal energy. Later source choices remain saved. All daily and hourly activity queries filter by that source; unavailable Garmin data is not replaced with another app. Garmin must share records through Health Connect. Source provenance is stored per day, and cached totals from a different/legacy source are hidden until refreshed. Database migration preserves history and journal records. Existing package and signing identity remain unchanged.

Implementation reference: https://developer.android.com/health-and-fitness/health-connect/aggregate-data#filter-by-data-origin

## 0.18.0 — charcoal dashboard

Redesigned from the supplied visual references: black backgrounds, charcoal cards, large accent metrics, a compact navigation bar, visible week selector, real seven-day step bars and a heart-rate spark chart. Journal Rhythm adds a 12-week check-in heatmap and accurate streak/count summaries. Custom accents, goal celebrations, sleep stages and lighter syncing remain. Same update package and signing identity.

## 0.17.0 — personal goals and lighter refresh

- Steps and active calories side by side, with an imported sleep-stage timeline below. Brief, clipped goal celebrations can be replayed. Missing values never celebrate.
- Custom RGB/hex colours persist alongside presets; tile text and UI accents adapt for contrast. Rounded Material Symbols replace the hand-drawn navigation icons (Apache 2.0, see MATERIAL_SYMBOLS_LICENSE.txt).
- Pull to refresh; compact stage/day progress instead of a large indefinite spinner. Routine sync updates three calendar days, retaining older records and baseline inputs. Full 29-calendar-day reconciliation runs at least daily and after permissions/profile/source changes, with a manual full import in Settings. Historical source edits/deletions outside the routine window appear after that full import.
- Source: https://developer.android.com/develop/ui/compose/components/pull-to-refresh and https://developer.android.com/health-and-fitness/health-connect/rate-limiting

## 0.16.0 — daily dashboard redesign

- Fixed top app bar with Settings at the upper right; four primary bottom destinations. Settings returns to the screen you opened it from.
- New activity hero, compact recovery summary, health-card grid and clearer typography. All four palettes remain available.
- Same package and signing certificate as 0.14.1/0.15.0; install as an update.
- Design references: Samsung Health tracker cards (https://www.samsung.com/us/support/answer/ANS10001351/) and upper-right settings/profile navigation (https://www.samsung.com/ca/support/apps-services/manage-your-samsung-health-profile/).

## 0.15.0: personal themes and Settings

- Settings replaces Connect in the bottom dock. Connections & imports is a nested screen; Back returns to Settings. Existing connection shortcuts open that screen directly.
- Neon Cyan (default), Neon Lime, Neon Violet and Midnight Blue apply immediately to cards, charts and controls and persist independently of imported health data.
- Update identity is unchanged from 0.14.1: com.garmincodex.app.testing2, versionCode 17. CI now fails if its existing signing key is unavailable or the certificate differs from 0.14.1. It never silently generates a replacement key. Install over 0.14.1 without uninstalling; Android retains settings, permissions and local records.

## 0.14.1: import compatibility hotfix

- Read requests end at the current time; hourly aggregates use one metric and one calendar day per request. Daily step totals retain full-day bounds.
- Provider argument/unsupported-feature errors are isolated by category, with prior values retained when available. Permission, I/O and cancellation errors still abort the import transaction. Partial imports explicitly list unavailable categories; a completely rejected first import does not report success.
- Signing now uses an explicit .signing/pulse-test.jks path, cached by CI and verified using apksigner. The earlier default-path cache was empty, so the previous testing key cannot be recovered. This hotfix uses com.garmincodex.app.testing2 to install alongside 0.14.0 without deleting its data. It is a testing identity; a durable private release key is still needed before production distribution.

## 0.14.0: step totals and refreshed interface

- Step counts use local calendar-day bounds, including the end of today, so cumulative full-day source records are not prorated at the current time. No hourly cap is applied. Hourly steps are withheld when the selected source supplies intervals longer than an hour; daily totals remain visible.
- Connect now compares today’s per-app step totals and lets you choose one source or Health Connect priority. Counts are never summed across providers. Pulse refreshes every two minutes while foregrounded, in addition to manual refresh and resume. Device apps must still write their latest records to Health Connect.
- Refreshed navy, blue, violet and peach palette, softer cards, larger movement values, animated navigation selection, eased page/graph entrances and a sync progress rail. Fitness Age motion is automatic; no Play/Pause control. System reduced-motion settings are respected.
- The testing package is now com.garmincodex.app.testing, named Pulse, to preserve the previous Preview installation despite its unavailable signing key. CI caches the new testing identity for subsequent updates; keep the old app if it contains journal data.

## 0.13.0 test build: Fitness Age v2 and device-independent imports

- Fitness Age v2 uses all qualifying days from a rolling 28-day window (14 minimum, at least 4 in the last week). Today is excluded. Missing/invalid records do not become zero scores. Each day needs nonnegative steps, known sleep (no more than 30 unknown minutes) and at least eight hours of HR coverage with valid zone totals.
- Weights: daily movement 30%, sleep duration 20%, activity consistency 10%, cardio 40%. Movement and sleep are capped per day; excess on one day cannot erase a deficit on another. Recovery is context for advice, not another sleep-derived input. Factors, habit suggestions, data coverage, history and the full formula are visible in the Fitness Age tab.
- The numerical age mapping remains an **unvalidated illustration**, not Garmin Fitness Age, physiological age, VO₂ max or a longevity prediction. The reference settings and arbitrary age mapping are disclosed in-app. v1 history is recomputed under v2, clearly labelled.
- Health Connect reads are no longer restricted to Garmin. Samsung Health and other apps can supply the supported record types when the user enables sharing. Android pairing alone does not provide data. No claim of compatibility with every device or of completed physical-device testing is made.
- Activity totals use Health Connect aggregation and its source priority. Raw HR uses the source with most usable coverage per day; resting HR/HRV use one source per day. Main sleep is selected once per wake date. Mirrored workouts of the same type with at least 80% overlap across different sources are counted once. These deterministic policies avoid blending raw sensor streams but cannot resolve every differently named mirrored workout.
- Sync refreshes the preceding 28 days plus today, within the initial Health Connect reading window. Source apps may not backfill history. Days with unstaged sleep remain unknown rather than inventing asleep time.
- **Testing APK:** debug builds use package com.garmincodex.app.preview, labelled **Pulse Preview**, and install alongside the existing app. This checkout does not contain its original signing key. Connect permissions and set age/HR profile again in Preview; existing Pulse data is untouched. Future updates need a stable signing key before shipping as the original package.

References: [Android aggregate/source priority](https://developer.android.com/health-and-fitness/health-connect/aggregate-data), [Samsung Health Connect support](https://developer.samsung.com/health/health-connect-faq.html), [WHO activity guidance](https://www.who.int/europe/news-room/fact-sheets/item/physical-activity), [CDC sleep guidance](https://www.cdc.gov/sleep/about/). These support general habits/integration, **not** the age conversion, weights or HR-zone proxy.

# Pulse 165 — real Garmin daily dashboard

Native Android / Kotlin / Compose companion for Garmin Forerunner 165. Version **0.12.0** refines navigation, remembered tab state, refresh feedback and keyboard handling. The app name and pulse icon are unchanged.

## Install and connect (Android 14+, including Android 17)

1. Install the new APK over the previous locally built APK. The application ID and local debug signing key are unchanged; Room migrates existing live history without destructive recreation.
2. In Android **Settings → Health Connect → App permissions / Your Health Apps → Garmin Connect**, enable Garmin's **write** access for heart rate, sleep, steps and total calories. Menu labels vary by phone.
3. Open **Garmin Connect** and complete a watch sync. Health Connect receives data after a successful Garmin sync. Merely seeing Garmin listed does not mean every data category is enabled or populated.
4. Open **Pulse 165 → Connect → Connect Health Connect**. Allow read permissions, then tap **Import last 14 days**. Partial permissions are supported: other cards can populate independently.
5. Check the import status (number of HR samples and nights), then open **Today**, **Sleep**, **Strain**, or **Trends**. Use the date arrows to review prior days. Sleep belongs to the date you woke up.
6. Optional: **Enable background refresh** grants additional access and schedules WorkManager about hourly. Android controls the exact timing. Otherwise Pulse imports on app resume and manual Sync.

**You do not need to broadcast heart rate for the daily dashboard.** The data path is:

```text
Forerunner 165 → Garmin Connect sync → Android Health Connect → Pulse 165 → local Room history
```

The app reads only records attributed to Garmin Connect (`com.garmin.android.apps.connectmobile`). It does not scrape Garmin, access its private app database, request your Garmin password, or combine phone steps and duplicate provider streams. Garmin's direct Health Connect sharing requires Android 14+; standard BLE still works on Android 8+.

## What is real, what is estimated

| Card | Data and behavior |
| --- | --- |
| Daily HR | Actual imported samples; min/mean/max and a chart positioned by time of day. Five-minute chart bins reduce rendering cost. Missing intervals remain gaps. |
| Sleep | Main session, actual available stages and bedtime/wake time. Unknown stages stay unknown. Session duration alone is never asserted to be time asleep. Naps are excluded from the main sleep score. |
| Steps/calories | Health Connect aggregation restricted to Garmin, for each local calendar day. Missing values are `—`, not fabricated zeros. Active, total and basal energy are shown separately when supplied; only active energy fills the active goal ring. |
| Strain | Independent 0–21 HR-reserve estimate. Linear interval approximation between valid samples up to 5 minutes apart; longer gaps add no load. Coverage is displayed. Resting/max HR are editable. BLE strain stays separate to avoid double counting the same workout. |
| Recovery | Explicit **estimate** from sleep duration (40%), sleep efficiency (20%) and overnight HR versus the prior 7 days (40%). Needs 3 previous baseline nights, current sleep stages, overnight HR and no more than 30 unknown sleep minutes. Missing inputs show calibration rather than a fake score. |
| HRV/resting HR | Optional record reads; shown only if Garmin actually exports them. Garmin's published sharing list does not include these or Body Battery. Pulse does not synthesize them from normal HR. |
| Consistency | Wake-time consistency over up to 7 nights; needs 3 observations and handles midnight wraparound. |

The sleep goal defaults to 8 hours; HR profile defaults to resting 55/max 190. Change them under **Connect → Adjust sleep & heart-rate profile**, using your established profile. This recalculates the refreshed 14-day window. Strain weights for HR reserve `<.3, <.5, <.6, <.7, <.8, <.9, >=.9` are `0,1,2,3,5,8,12`. Weighted minutes map to `21 × (1 − exp(−load/180))`. These are experimental fitness estimates, not WHOOP, Garmin Training Readiness or medical scores.

## If the import is empty

- Verify Garmin has **write** access and Pulse has **read** access; these are separate.
- In Health Connect, inspect **Data and access** for heart rate and sleep and check whether Garmin records exist.
- Sync the watch in Garmin Connect, wait for that sync to finish, return to Pulse and tap Sync.
- If sharing was enabled today, older history may not be backfilled by Garmin. Pulse can only read records that actually exist in Health Connect. New activity and the next completed night may be the first records.
- Read the Connect status; a failed import preserves the previous complete cache. Permission denial, unavailable provider and empty data have distinct messages. No cloud credentials or proprietary SDK approval are needed for this route.
- Recovery will remain in calibration until enough real baseline nights exist. Sleep, steps and HR do not wait for recovery calibration.

## Optional live HR

On the watch enable **Health & Wellness → Wrist Heart Rate → Broadcast Heart Rate** (firmware wording may vary). In Pulse choose **Connect → Connect live HR sensor**, allow Nearby devices, and select your sensor. View live BPM under **Today → Strain**. BLE retries on disconnect with backoff and uses a connected-device foreground service. Stop via the UI/notification. No broadcasting is required for historical imports.

## UI and offline history

Compact sleep/recovery/strain rings, date navigation, metric tabs, recovery context, sleep hypnogram, daily heart-rate chart, zone durations and Trends. Real data is the default. **Connect → Open synthetic design preview** is a clearly labeled, in-memory visual preview; it never writes to imported history. Exit the banner to return to actual data. The original mock sensor implementation remains available to developers through the SensorFeed boundary.

Imports page through all readable HR/sleep records, normalize duplicates, aggregate cumulative data by local calendar day (including DST), and atomically replace the last 14 days. This reflects source corrections/deletions in that window. Older imported summaries remain for offline trends; use Clear to remove them. Room v1→v2→v3 migration preserves earlier BLE/demo daily records in a separate table.

## Privacy

Read-only Health Connect access, optional separate background permission, no remote upload, ads or analytics. Imported summaries and chart samples stay in Room on the phone, excluded from backup. The in-app permission rationale explains each use. **Connect → Clear imported data & disconnect** revokes access, cancels scheduled work and clears imported history; Garmin originals and legacy BLE rows are unchanged. Uninstall removes all local app data. Permission revocation alone stops future reads but does not erase the cache.

## Build and test

JDK 17; Android SDK 36 and build tools 36.0.0; Gradle wrapper 9.1.0; AGP 9.0.1 / built-in Kotlin 2.2.10. Set `ANDROID_HOME` or open in Android Studio.

```sh
./gradlew assembleDebug testDebugUnitTest lintDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Windows: `gradlew.bat`. The KSP compatibility setting `android.disallowKotlinSourceSets=false` is required by the pinned processor. Health Connect SDK 1.1.0, Room, WorkManager, Koin and lifecycle-aware StateFlow provide data, scheduling, storage, DI and MVVM.

Key modules: `HealthConnectSync.kt` (permission-aware import and worker), `DailyAnalysis.kt` (pure analysis), `Database.kt` (storage/migration), `DashboardUi.kt` (Compose), `Feeds.kt` (optional BLE/mock), `HealthRepository.kt` (live-session state).

Tests cover sparse HR/gaps, duplicates, unknown/overlapping stages, midnight sleep, baseline requirements, recovery response, consistency, packet decoding, Room upgrade and Compose navigation/rendering. UI test screenshots are written under `app/build/screenshots`. Physical Garmin export/permissions must still be exercised on the user's phone; synthetic rendering tests cannot verify their personal data flow.

## APK downloads

Open **Actions → Android APK → successful run → Artifacts → Pulse-Personal-unsigned-<SHA>** for the unsigned build. It is not installable until signed locally with `scripts/sign-apk.ps1` and the existing Pulse Personal keystore. Never distribute an unsigned artifact as an update. Signing verifies the pinned public certificate; the private key must remain outside the repository.

## Official references

- [Garmin → Health Connect sharing and data types](https://support.garmin.com/lv-LV/?faq=JToBEy0jfe6pIygark2Ui5)
- [Health Connect setup and permission rationale](https://developer.android.com/health-and-fitness/health-connect/get-started)
- [Read records, pagination and background access](https://developer.android.com/health-and-fitness/health-connect/read-data)
- [Garmin public SDKs/examples](https://github.com/garmin)
- [Garmin Health SDK (alternative approved integration)](https://developer.garmin.com/health-sdk/)

## 0.3.0: interactive insights and refreshed design

Install `Pulse165-0.3.0.apk` over the existing local build. Your imported days are preserved. After upgrading, go to **Connect → Review read permissions**, allow **Active calories burned** and optionally **Basal metabolic rate**, then sync again. No new Bluetooth pairing is needed. If Garmin does not supply a category, it remains unavailable.

- **Interactive charts:** tap recovery, sleep, strain or daily HR to open a full-screen breakdown. The HR detail supports point selection by tap or an accessible slider. Sleep details list actual stage intervals. Android Back or the visible Back button closes the screen.
- **Steps:** lime ring, custom daily goal, hourly bars, peak hour and selectable hour readouts. Tap the card for details or its **Edit** control to change the goal. Goal validation: 1,000–100,000 steps.
- **Calories:** orange ring tracks **active calories** against your target (100–5,000 kcal). Detail displays active, total, reported basal energy and derived resting/other separately. Resting/other is `total − active` only when both are present and nonnegative; it is **not measured BMR**. No fabricated active/BMR values or metabolic equations are used. Basal aggregation covers the imported day-to-date interval, not an assumed full-day rate.
- **Hourly data:** Health Connect duration aggregation restricted to Garmin. Missing hours retain empty slots; zero and missing are distinct. DST days can contain 23 or 25 hours; selected-hour labels include UTC offset. Hourly allocation can be apportioned from longer source intervals by Health Connect; it does not imply per-minute sensor precision. If the watch only exports coarse data, the app cannot recover more exact timing.
- **Fitness Age:** new tab and overview entry. Enter chronological age (18–100) locally. This is an explicitly **unvalidated wellness illustration**, not biological age, life expectancy, Garmin Fitness Age or WHOOP Age. It requires 7 complete days in the preceding 14, excluding today; each needs steps, sleep, recovery and ≥120 minutes HR coverage. Four equally weighted factors use fixed references: 8,000 steps/day, 480 sleep minutes/night, Pulse recovery percentage, and 30 minutes/day above 50% HR reserve. The mean index maps to entered age with `(70 − index) / 6`, capped at ±5 years and minimum age 18. Personal goal changes do not alter these fixed references. No pace-of-aging claim is made.
- **Visual refresh:** near-black backgrounds, subtle gradient cards, luminous lime/orange/mint accents, compact week strip, goal rings and a deterministic particle orb built directly in Compose Canvas. References inspire the style; app name/icon remain unchanged.

Goals persist in private on-device preferences. They apply globally to the viewed day; there is no dated goal history. Data imports migrate additively to Room v3 with nullable new calorie fields and empty hourly history until the next sync. Clearing imported health data leaves your personal goal preferences; uninstalling clears both.

Tests additionally cover goal validation/persistence, interactive goal editing and chart navigation, null/zero hourly encoding, missing-hour and DST preservation, calorie consistency, age-calibration bounds and exclusion of duplicate/current-day records, and preservation of v2 imported days during migration.

## 0.3.1: motion and compact-screen polish

- Goal rings use square geometry and auto-sized values so five- and six-digit step counts stay inside the ring. Paired cards keep equal heights.
- Rings, sleep timelines, HR lines, hourly bars, strain zones, trends and Fitness Age factors animate on entering their view. Animations use Compose duration scaling (including system-disabled animations).
- Fitness Age has gently morphing edges and drifting particles; the animation is decorative and does not encode additional health measurements.
- The calorie card now displays imported total calories separately and offers **Check access** when active energy is missing. Details show a clearly labelled total-energy chart when only total energy is available. Total energy never fills the active goal ring. Active/BMR data cannot be recovered if Garmin has not shared those record types; allow the category in both apps and sync again.
- Verification includes a 320dp ring layout with 10,911 steps, missing active energy with available total energy, permission-button routing, and deterministic entrance-animation timing.
## 0.4.0: daily coaching

- **Today → Overview:** a morning/day briefing summarises that wake-up date's sleep, recovery and yesterday's activity. Text is generated locally from recorded values, not a remote AI service; it does not infer causes of recovery changes.
- **Today → Sleep:** a planner saves a 24-hour wake time and subtracts the configured sleep goal to suggest bedtime. The seven-night shortfall sums recorded nights below your goal, excluding missing nights and without offsetting short nights with longer ones. It is not a clinical debt calculation. No alarm or notification is scheduled.
- **Trends:** weekly averages compare the last seven completed calendar days against the previous seven. Coverage is shown separately for each metric, and changes are only displayed with seven recorded values in both weeks. Historical sync availability can limit the previous week's coverage.
- **Connect → Data status:** expand categories to distinguish missing Pulse read permissions, imported records and categories with no Garmin record on the selected date. The timestamp is the last successful import, not a guarantee that the watch has synced recently.
- The Fitness Age orb is larger with centred text. Particles emerge behind the values, move outward, fade at the rim and restart, while the outline gently morphs. No additional score meaning is attached to the animation.

## 0.5.0: explore and personalise

- **Overview → Activity timeline:** three aligned hourly lanes show the selected day's main sleep-session overlap, imported steps and mean HR chart values. Tap an hour or use the accessible slider. The view spans local midnight to midnight, including 23/25-hour DST days; the selected timestamp includes its UTC offset. Missing samples stay missing. The sleep lane includes awake intervals inside the main session; open the full sleep view for stages and the previous-night portion.
- **Trends → Personal baselines:** sleep duration and overnight HR display seven daily values against a rolling band calculated separately for each date. Bands are the interpolated 25th–75th percentiles of that date's previous 14 days, require seven recorded values and exclude the current date. These describe personal history, not clinical healthy ranges. Tap or slide to inspect a date.
- **Connect → Customise dashboard:** show/hide Overview cards, reorder them with up/down controls, select the start tab, or reset defaults. Settings save locally immediately and survive restarts. Start tab applies to a fresh launch; Android state restoration preserves the current tab. Hidden cards do not delete data or stop imports. The overview rings, date navigation and connection controls remain available.
- No additional Health Connect permissions or database migration are needed for this update.

## 0.6.0: workout library and check-ins

- Open **Workouts → Allow exercise**, grant the new Exercise read category, then sync. Pulse reads Garmin-origin exercise session records and associates HR samples and available active calories within each session window. Exercise permission is optional for all existing daily features. The app reports the imported workout count; availability must be checked on your phone and cannot be inferred from daily HR data.
- Filter by activity type and the last 7/30 days. Open a session for elapsed duration, HR chart, HR-reserve zones, available energy and comparison with the most recent earlier session of the same type and source. Pauses are included in elapsed time and zone analysis; long missing-HR gaps do not count. Health Connect energy can be apportioned from longer source intervals and is labelled accordingly.
- **FIT fallback:** export an activity's original file from Garmin Connect, unzip if necessary, transfer the `.fit` file to your phone and choose **Workouts → Import FIT**. Parsing uses [Garmin's official FIT Java SDK](https://github.com/garmin/fit-java-sdk), pinned to 21.176.0. Files are validated, decoded on-device and limited to 10 MB / 200,000 HR samples / 100 sessions. No file upload or broad storage permission is used. Only complete sessions with timestamps are imported; planned workouts, courses, ZIPs and corrupt files are rejected.
- Exact file reimports update existing sessions using a file hash and session index. Different exports and Health Connect copies remain separate, visibly labelled entries. Comparisons remain within one source; workout imports never add load to the daily scores. FIT does not backfill daily sleep/recovery/steps. FIT entries can be removed from session details.
- Effort (1–10) and soreness (0–10) check-ins are saved locally, editable and retained through session refreshes. Clearing imported data removes workouts and check-ins too; Garmin originals are untouched.
- Room schema 4 adds workout and check-in tables with an automatic 3→4 migration. Existing daily history and settings are preserved.
- Garmin FIT SDK license: [FIT Protocol License](https://github.com/garmin/fit-java-sdk/blob/main/LICENSE.txt). Exercise integration follows [Android's workout guidance](https://developer.android.com/health-and-fitness/health-connect/experiences/workouts). GPS routes, distance and pace are not imported in this version.

## 0.7.0: journal and visual refresh

- The floating bottom dock uses five consistent vector-style line icons, compact single-line labels and animated selection colours. **Journal** is a persistent header action, not a crowded sixth tab; it can also be selected as the initial screen in dashboard customisation. The overview rings share a framed gradient panel, cards use coordinated lime/mint/lavender/orange accents, and the morning briefing expands on demand.
- **Journal → Check-in:** choose any past/current day; record energy, stress and soreness (1–5), last-caffeine timing, and whether a meal was within two hours of bedtime. Answers start blank. Tap a selected answer to clear it. Save before changing dates/tabs. Add up to 12 active custom habits, record explicit yes/no, archive or restore them. Editing replaces that date's entry; unrecorded habits are never assumed to be “no”.
- **Patterns:** uses the last 90 logged days paired with the following wake-up date's sleep duration and Pulse recovery. Each outcome needs at least five yes and five no paired records. Shows counts and an unadjusted difference in means, not a causal claim or personalised medical recommendation. Missing source data reduces sample counts. Archived habits retain historical patterns.
- **Calendar:** month navigation, recovery-tier colours, journal dots and workout diamonds. Tap a non-future day to edit it. Grey means no recovery score, not poor recovery.
- **Reminders:** off by default, optional notification permission on Android 13+, local HH:mm selection. WorkManager schedules the next local occurrence and then the following one; Android battery restrictions may delay delivery. No exact-alarm or health-background permission is required. Turn reminders off from Journal. Notifications contain no health values. Re-save the time after changing time zones to update an already scheduled reminder.
- Journal data is stored locally in Room schema 5 with an automatic 4→5 migration. **Clear journal & custom habits** removes it separately; clearing watch imports preserves journal entries. Uninstall removes all local records. No analytics, uploads or remote AI are involved.

## 0.8.0: visual insights, running details and home widget

- **Journal** now has a notebook icon, rounded tinted surface, visible border and a 48dp touch target in the header.
- **More visual summaries:** animated current/previous-week comparison bars; a tappable seven-night sleep chart with a goal line; 14-day import coverage tiles; elapsed/timer/moving-time bars; recorded lap-speed bars. Exact values remain visible, missing data is labelled, and bars within each comparison share a zero baseline. Lap detail text expands on demand.
- **Workouts → Kilometres / Miles** saves your distance preference. Reimport older FIT files to populate distance, speed, recorded laps, timer time and moving time. The identical file retains its identity and check-ins. Absent fields remain unavailable. These additions currently come from FIT, not the Health Connect exercise records.
- Tap or slide through the animated pace chart to see pace and the nearest HR within 60 seconds. Speed samples are averaged in time bins for display; gaps longer than one minute remain disconnected and zero speed has no pace. Average pace uses distance / timer time. Elapsed time includes pauses; moving time is shown only when explicitly supplied. Recorded laps can be partial or manual: selecting miles converts units, not lap boundaries.
- Previous-session comparisons require the same source and activity type and, when distance exists, a distance within 10%. No comparable session means an explicit empty state. Comparisons describe records, not proof of fitness improvement.
- **Home-screen widget:** long-press your Android home screen → Widgets → **Pulse Daily**, then add it. It displays today's imported steps/recovery, last import time, and a Journal shortcut. Tap the body to open Today. Updates follow successful imports/clearing and Android's approximately 30-minute widget refresh schedule; battery/launcher restrictions may delay updates. It reads the local cache and does not initiate a watch sync. Health values are visible on your home screen while the widget is installed. Remove it using your launcher to hide them.
- **Connect → Data status** shows 14 calendar days of data presence. Expanded diagnostics record the most recent successful import's sample/day counts and newest HR timestamp, separately from permissions. Filled coverage tiles mean some data exists, not full-day coverage. Missing categories require checking Garmin sharing and Pulse permissions; a recent import timestamp alone does not mean fresh watch data.
- Room schema 6 adds nullable FIT metrics and empty speed/lap histories via automatic 5→6 migration, preserving existing workouts, check-ins and journal entries. No extra health permissions are requested.
- Build: `./gradlew assembleDebug testDebugUnitTest lintDebug`. Install `app/build/outputs/apk/debug/app-debug.apk`. CI APK downloads remain under GitHub → Actions → Android build → Artifacts.

## 0.9.0: a calmer Today

- Today opens with a compact snapshot: one recovery summary, sleep and recorded strain, two activity-goal bars, and a recent HR chart average with its timestamp. No repeated briefing, timeline, setup instructions or Fitness Age promotion in the default feed. Missing metrics remain missing; an empty day gets one connection prompt.
- Tap any summary to open its existing chart/details. Steps and active calories still offer editable goals in their detail screens. **All details** opens the previous configurable feed, sleep planner and live-HR controls; **Back to snapshot** returns to the compact view. Dashboard visibility/order settings now apply to this detailed view, not the fixed snapshot.
- The existing Pulse icon replaces the text wordmark. The refresh icon has an accessible Sync health data label, disables during import and displays a progress indicator. The header retains a dated last-import indicator: imported data is not a live watch stream.
- **Journal** sits beside the date and opens the day currently being reviewed. Tap the date to reveal previous/next/today controls. Future dates remain disabled. Journal reminders and the home widget still open today's entry on a fresh launch.
- No new permissions, database changes or score changes. Existing imports, preferences, goals and journal entries remain intact.

## 0.10.0: focused Trends and calorie access

- **Trends:** choose one metric (sleep, recovery, strain, steps, active calories or overnight HR), then **History**, **Usual range**, or **Weekly**. History/range offer 7/14/30 calendar days with a tappable chart and accessible date slider. Open a selected day directly in Today. Only local records appear; requesting 30 days does not create or backfill unavailable data. Missing days stay gaps and today is labelled incomplete.
- Usual-range shading retains the preceding-14-day middle-50% calculation with seven prior values required. Weekly compares the last seven complete calendar days against the preceding seven, showing record counts rather than claiming incomplete weeks are equivalent. The old stacked reports no longer make Trends a long feed.
- **Calories → Fix:** separates missing Pulse read permission from a missing Garmin record. Buttons open Pulse permissions, Health Connect settings, Garmin Connect and a new Pulse import. Enable Garmin's **write** permission for **Active calories burned**, then sync the watch in Garmin Connect before importing in Pulse. If the category is absent, update Garmin Connect. The app cannot force Garmin to backfill historical records.
- [Garmin's Health Connect guide](https://support.garmin.com/en-US/?faq=JToBEy0jfe6pIygark2Ui5) lists active and total calories as supported. When only total energy arrives, Today labels it **Total calories**, hides the unavailable active-goal progress, and offers repair. Total calories never masquerade as active energy. This is better diagnosis and UI, not a guarantee that Garmin supplied your phone's missing records.
- Main tabs, metric views and detail screens use short 240ms fade/slide entrances; charts reveal over 650ms. Compose honours system animation duration scaling. No additional permissions or database migration.

## 0.11.0: visual Fitness Age and habit suggestions

- **Overview / Progress / Actions** replaces the long Fitness Age feed. Overview contains a fluid mint/ice-blue orb, a centred estimate, four tappable factor bars (0–100), and a suggested focus. Tap a factor to inspect its recorded average and one practical habit suggestion.
- The orb uses a softly morphing outline, luminous rim, outward-moving particles and a dark centre for readable text. **Pause motion** freezes the decorative drawing; animation never represents a hidden measurement. Tab/chart entrances follow the app's short motion style and system animation scaling.
- **Progress** shows 14 recomputed daily estimates with tap/slider selection. Each point uses only qualifying records before that date; missing history leaves gaps. Historical values use the currently entered chronological age, so editing it changes the chart. These are reconstructed estimates, not separately stored measurements.
- **Actions** chooses the weakest model component, except low current/average recovery takes priority. Suggestions focus on sustainable movement, regular sleep, comfortable activity and gradual progression. Low recovery never triggers advice to chase higher strain. No personalised suggestions appear until the age and required data are available.
- General habit guidance links to [CDC sleep guidance](https://www.cdc.gov/sleep/about/) and [NIDDK getting started with activity](https://www.niddk.nih.gov/health-information/weight-management/tips-get-active/tips-starting-physical-activity). These sources support general habits, not Pulse's illustrative age formula. Suggestions do not promise a reduction in age or reversal of aging.
- Existing formula, calibration gates and local records are unchanged. Fitness Age remains an unvalidated wellness illustration, not biological age, a lifespan prediction or Garmin/WHOOP's proprietary score. Model details remain expandable in Progress and Actions.

## 0.12.0: everyday refinements

- System **Back** returns other tabs to the Today snapshot, closes the expanded Today feed, and exits preview before leaving the app. Dialogs retain their own dismissal behaviour; Back at the main Today snapshot still uses Android's normal exit behaviour.
- Tabs keep their individual scroll positions and saveable view settings, including Trends metric/range, Fitness Age section, and workout filters. Tapping the active tab scrolls to the top; reselecting Today also returns to the current date and compact snapshot. Changing tabs clears text-field focus.
- Explicitly opening **Journal** from Today always opens that selected date's check-in, even if the Journal tab previously showed another date or section. Journal entries still require Save; this update does not autosave unfinished journal answers.
- Manual refresh reports completion or the current sync problem using a dismissible snackbar. Automatic resume/background imports do not produce completion popups. Earlier informational messages no longer stay permanently above the dashboard.
- Goal input survives activity recreation and goal/detail forms account for the on-screen keyboard. Empty filtered workout lists offer **Reset workout filters**.
- No database, permission, scoring or import-format changes. Existing records and targets remain intact.
