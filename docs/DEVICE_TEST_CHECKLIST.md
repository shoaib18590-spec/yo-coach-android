# Yo! Coach real-device acceptance checklist

**Target device:** Samsung Galaxy S23 (Android version as installed at test time)  
**Build:** Integrated debug APK from the final passing application-source verification; debug-signed test build only, not a production release  
**Purpose:** Validate real Android behavior that an emulator cannot fully prove.

Do not start this checklist until the integrated build has passed the final automated verification.

## 1. Install and first launch

- [ ] Install the APK on a clean test profile or after uninstalling the previous test build.
- [ ] Confirm the preserved Yo! Coach launcher/adaptive icon, app name, dark launch window and portrait startup splash appear correctly without cropping the artwork.
- [ ] Confirm the first-run age gate accepts ages 14–120 and rejects ages below 14 or invalid values.
- [ ] Confirm ages 14–17 can complete onboarding, receive no adult BMI reference guidance, and cannot configure or use external AI API providers.
- [ ] Check the AICore/ML Kit runtime status on this Galaxy S23; do not assume Gemini Nano is supported. Confirm supported on-device Gemini Nano is the only AI provider eligible for under-18 profiles. If unavailable, adult Coach use requires an enabled cloud provider and the user's own API key.
- [ ] Complete profile, goal, height/units, home-or-gym, weekly target and basic health-screening steps.
- [ ] Skip optional nutrition targets and confirm onboarding still completes.
- [ ] Confirm AI provider setup can be skipped without blocking the rest of the app.

## 2. AI Coach

- [ ] Confirm no provider is connected by default.
- [ ] Confirm the paid-AI master switch is OFF on a fresh install and requires explicit confirmation before enabling.
- [ ] Confirm each provider/model billing note is visible and paid providers require individual approval even when the master switch is ON.
- [ ] Turn the paid-AI master switch OFF during testing and confirm cloud paid routing stops immediately.
- [ ] Connect one supported provider using a test API key and verify the first response.
- [ ] Confirm message sharing must be enabled before any provider request is sent.
- [ ] Confirm every context category starts off and only selected categories are included.
- [ ] Revoke message or category consent while a request is being prepared and confirm no provider call occurs.
- [ ] Connect two providers and test automatic fallback using a deliberately unavailable/quota-limited first provider.
- [ ] Confirm fallback never uses a provider the user did not select.
- [ ] Confirm paid providers are skipped unless their explicit paid-use approval is enabled.
- [ ] Confirm API credentials are not shown in plaintext after saving and are not included in exported backups.
- [ ] Confirm a provider failure leaves the user's message in local history and shows a clear retry/error state.
- [ ] Confirm oversized messages are capped at 4,000 characters.
- [ ] Confirm the Coach explains that it learns from accumulated logs and that its advice is not medical care.
- [ ] Confirm Coach cannot directly change programmes, settings or logged data.

Use only free-tier provider credentials for the first pass unless paid use is deliberately approved. Provider pricing and quotas are controlled by the provider, not Yo! Coach.

## 3. Health Connect and Samsung Health

- [ ] Confirm the Health Connect connection card reports unavailable/update-required states correctly.
- [ ] Grant read-only step permission.
- [ ] Confirm today's step total matches Samsung Health records shared to Health Connect.
- [ ] Confirm non-Samsung step records are not included.
- [ ] Revoke step permission and confirm the app stops displaying stale totals.
- [ ] Confirm refresh and resume correctly detect permission changes.
- [ ] Confirm no sleep, heart-rate, location or write permissions are requested.
- [ ] Confirm no sleep tracking or sleep-hours field appears in recovery check-ins.

## 4. Training

- [ ] Create or activate a gym programme and a home programme independently.
- [ ] Generate plans at 1, 2, 3, 4, 5, 6 and 7 days per week; confirm each has the selected number of editable days and uses catalogue exercises only.
- [ ] Confirm generated home programmes contain bodyweight-only exercises and generated prescriptions can be edited before saving.
- [ ] Confirm the frequency control is not presented as a youth-mode weekly target.
- [ ] Confirm the home library filters to bodyweight exercises and blocks a home programme containing equipment-based exercises.
- [ ] Confirm available exercise illustrations appear on library cards and details expand on demand.
- [ ] Start two separate sessions and verify their set records remain independent.
- [ ] Confirm only the next incomplete set editor is shown.
- [ ] Record reps and load for a set and confirm the set completes.
- [ ] Confirm the rest-timer dialog opens after set completion and counts down.
- [ ] Background and resume the app during a session; confirm persisted session and set records remain. Separately observe force-stop/reboot recovery and record the state. An abruptly interrupted in-progress session has a known duration-reconciliation limitation and must not be treated as fully accepted until a recovery decision flow is verified.
- [ ] Complete a session and confirm it appears in history and updates the weekly checklist.
- [ ] Confirm manual completed/incomplete/missed day statuses persist.
- [ ] Confirm the weekly percentage uses the selected target days and its ring transitions red at 0%, amber around 50%, and green at 100%.
- [ ] Confirm progression proposals require explicit user approval and pain/poor recovery blocks increases.

## 5. Nutrition

- [ ] Add, edit and delete a manual food entry.
- [ ] Scan an EAN/UPC barcode and confirm the returned product code matches exactly before use.
- [ ] Confirm incomplete or implausible product nutrition is rejected, values are labelled community-sourced, and package-label values can be manually corrected.
- [ ] Confirm barcode lookup does not claim halal certification and does not populate a product when no exact record exists.
- [ ] Confirm barcode scanning gracefully offers manual entry when Google Play services scanning is unavailable or the device is offline.
- [ ] Open a meal photo and confirm it reveals the dish name and ingredients rather than opening an image-only popup.
- [ ] Confirm meal estimates cannot be saved until the user confirms the serving.
- [ ] Add water and confirm hydration remains separate from food diary entries.
- [ ] Import a food photo, verify classification/manual correction and delete the photo.
- [ ] Confirm food photos remain private to app storage and work offline after assets have been installed.

## 6. Progress, recovery and achievements

- [ ] Add and edit a weight entry and confirm unit conversion.
- [ ] Add and delete a body measurement.
- [ ] Confirm weight and measurement charts update from saved records.
- [ ] Add a progress photo using camera and photo picker; verify it displays without cropping away the subject.
- [ ] Delete a progress photo and confirm its private file is removed.
- [ ] Complete a recovery check-in using readiness, energy, soreness and pain only. Confirm there is no sleep-tracking field.
- [ ] Confirm the first workout achievement appears only after the first completed session.
- [ ] Confirm later milestones unlock at the displayed completed-session thresholds.

## 7. Profile, notifications and data safety

- [ ] Change profile and weekly workout target settings.
- [ ] Enable a reminder and grant Android notification permission; confirm it fires within Android's inexact-alarm delivery window around the selected local time.
- [ ] Deny notification permission and confirm the app explains that reminders are blocked.
- [ ] Export a manual backup and confirm the unencrypted-archive warning is shown.
- [ ] Confirm the Restore control remains disabled and no file picker or destructive restore confirmation can be opened. Do not attempt restore while the global safeguard is active.
- [ ] Confirm the exported ZIP includes the intended food/progress photographs and manifest/hash entries; do not attempt a restore.
- [ ] Confirm API credentials and Android Keystore secrets are excluded from the export.
- [ ] Do not open a restore file picker or attempt a damaged-archive restore while the global restore-disabled safeguard is active.
- [ ] Defer database replacement, rollback, corruption rejection and photo-reconciliation tests until restore is separately approved and re-enabled after automated round-trip coverage passes.
- [ ] Confirm 14–17 profiles cannot export backups. Restore remains disabled for all ages.
- [ ] Confirm planned workout dates are included in the adult-only export archive settings payload; restore remains unavailable.
- [ ] Confirm Health Connect permission must be granted again where Android does not preserve it.

## 8. Offline and lifecycle

- [ ] Turn on airplane mode and confirm local workout, nutrition, progress and recovery records remain usable.
- [ ] Confirm AI requests fail gracefully without internet and do not lose local messages.
- [ ] Rotate the device and switch between tabs during a workout.
- [ ] Background and resume the app.
- [ ] Restart the device and confirm local data remains intact.
- [ ] Check text scaling, TalkBack labels, touch targets and contrast on the device.

Record screenshots or exact error messages for every failed step. Do not delete app data or reinstall during a restore test until the exported backup has been verified.
