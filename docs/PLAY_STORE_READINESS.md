# Yo! Coach — Google Play Store Readiness Register

**Prepared:** 20 December 2026  
**Status:** NOT READY FOR SUBMISSION. This is an engineering checklist, not a Play Console declaration or legal approval.

## 1. Verified technical baseline

| Item | Observed value | Status |
|---|---|---|
| Application ID | `com.yocoach.android` | Verified from merged manifest in Run 1238 artifact |
| minSdk | 28 (Android 9) | Verified |
| targetSdk | 36 (Android 16) | Meets current new-app target API requirement |
| compileSdk | 36 | Verified from Gradle source |
| versionCode | 2 | Verified from Run 1238 merged manifest |
| versionName | `0.2.0-trial2` | Verified; owner must decide production version label |
| Release minification | R8 enabled | Source verified |
| Resource shrinking | Enabled | Source verified |
| Cleartext traffic | Disabled | Manifest verified |
| Android backup | Disabled | Manifest verified |
| Health permission | Read-only `READ_STEPS` | Manifest verified |
| Release APK/AAB | Build tasks pass | Run 1238, unsigned only |
| Production signing | Not supplied | BLOCKED BY OWNER |
| Public privacy URL | Placeholder/unconfigured by default | BLOCKED BY OWNER |
| Play Console declarations | Not inspected/submitted | BLOCKED BY OWNER |

Google Play's current guidance states that new apps and app updates must target Android 16 / API 36 or higher from 31 August 2026. The observed targetSdk 36 meets this technical threshold. Recheck the live policy immediately before submission.

## 2. Required Play Console declarations

Complete these in the owner's Play Console account. Do not guess answers or submit declarations from engineering inference alone.

- [ ] **App access:** Provide reviewer instructions and test credentials only if restricted areas require them. Do not share private credentials in repository files.
- [ ] **Target audience and content:** Declare the intended audience accurately, including the current 14+ age policy. Obtain legal/safeguarding review before deciding whether the app is directed to children or likely to be accessed by children.
- [ ] **Content rating:** Complete the official questionnaire accurately. Do not infer the rating from the onboarding minimum age.
- [ ] **Data Safety:** Complete every data type and sharing question based on the exact release build, all SDKs and external endpoints. Include Firebase Authentication/Google Sign-In, Google Play services Code Scanner, Health Connect, Open Food Facts lookups, and any provider enabled in the final build. The owner is responsible for the accuracy of the declarations.
- [ ] **Data deletion:** Complete the Data deletion questions. The app has an in-app Firebase account deletion flow, but the required external account-deletion web resource is not yet published.
- [ ] **Health Apps declaration:** Complete the Health Apps declaration. Yo! Coach includes activity/fitness, workout tracking, nutrition/weight-management and Health Connect step functionality. The declaration is required for apps published on Google Play, including testing tracks.
- [ ] **Privacy policy:** Add a public, non-editable, globally accessible HTTPS webpage in the Play Console field and ensure the same policy is linked in-app. The current draft contains controller/contact placeholders and is not publishable.
- [ ] **Ads declaration:** Confirm the actual release contains no ads, if that remains true.
- [ ] **Permissions declaration:** Explain the single Health Connect data type (steps), the user-facing purpose and the necessity. Do not request additional health data without a new review.
- [ ] **App content / health claims:** Confirm the app is fitness coaching and not a medical diagnosis or treatment service. Ensure required healthcare-professional disclaimers are visible and no unsubstantiated medical claims are made.

## 3. AI-generated content policy gate

The Coach UI and provider architecture exist, but external AI is disabled by default and the release Gradle variant now hard-sets `EXTERNAL_AI_ENABLED=false`. The signed-release workflow also supplies the false value rather than reading a repository variable.

If a future release enables generative AI:
- [ ] Implement semantic output safety and adversarial testing before enabling a provider.
- [ ] Add an in-app report/flag action for users to report offensive AI output, with a safe, privacy-minimised handling route.
- [ ] Define how reports are reviewed and used to improve filtering/moderation.
- [ ] Review the current Google Play AI-generated content policy again.
- [ ] Complete provider terms, age assurance, consent, data minimisation, retention, regional processing and cost reviews.
- [ ] Obtain owner approval for the exact provider and release build.

Current Coach screen source contains no report/flag action. Do not enable AI-generated responses in a Play release until this is addressed. With the release AI gate held false, no AI-generated content should be produced by the production build.

## 4. Account deletion and privacy

- [ ] Complete and publish `docs/PRIVACY_POLICY.md` after controller/legal review.
- [ ] Supply the real controller/developer identity and a monitored privacy contact.
- [ ] Confirm lawful bases and any Article 9 special-category condition for health-related data, data retention, rights handling and the ICO complaint route.
- [ ] Publish an external account-deletion request webpage and enter its URL in the Play Console Data deletion area.
- [ ] Ensure the external request route explains that Firebase sign-in deletion does not automatically delete local-only fitness records stored on a device; the in-app local-data deletion path must be clearly explained.
- [ ] Confirm the in-app account deletion path and local-data deletion path separately. Do not claim that Firebase account deletion wipes local records.
- [ ] Review third-party SDK disclosures and Data Safety answers against the exact release artifact.

## 5. Store listing and release assets

- [ ] App title, short description and full description approved by owner.
- [ ] App icon and feature graphic meet current Play asset specifications.
- [ ] Phone screenshots captured from the accepted Galaxy S23 build and checked for accuracy.
- [ ] Tablet/other form-factor assets only if the app supports those form factors.
- [ ] Support/contact website and email supplied.
- [ ] Release notes written for the actual shipped functionality.
- [ ] Store listing health and fitness claims reviewed and substantiated.
- [ ] Content rating and audience declarations agree with the privacy policy and onboarding behaviour.

No final Play listing asset set or Play Console submission has been verified in this audit.

## 6. Signing and build submission

The repository contains a manual-only signed release workflow. It requires protected owner secrets for:
- Upload keystore base64.
- Keystore password.
- Key alias.
- Key password.
- Firebase API key, app ID and project ID.
- Google OAuth web client ID.
- Public HTTPS privacy policy URL.

The workflow verifies the APK with `apksigner` and the AAB with `jarsigner`. No production keystore or credentials have been supplied. Never commit them or paste them into chat.

- [ ] Owner creates or supplies the Play upload key securely and configures protected GitHub secrets.
- [ ] Owner confirms Play App Signing setup in Play Console.
- [ ] Owner sets the public privacy URL and completes OAuth configuration.
- [ ] Run the manual signed-release workflow and inspect its signature verification and artifacts.
- [ ] Review the final AAB's package/version/permissions and Play Console pre-launch report.
- [ ] Upload only after all legal, safeguarding, privacy and device gates are closed.

## 7. Current release blockers

| ID | Blocker | Required owner / reviewer action |
|---|---|---|
| PLAY-001 | Privacy policy has placeholders and is not published | Owner supplies controller identity/contact; specialist reviews and publishes a public HTTPS page |
| PLAY-002 | External account-deletion URL missing | Owner publishes an accessible request page and enters URL in Play Console |
| PLAY-003 | Data Safety declarations not completed | Owner completes against exact release and all SDKs/endpoints |
| PLAY-004 | Health Apps declaration not completed | Owner completes the fitness/nutrition/Health Connect declaration |
| PLAY-005 | 14–17 safeguarding and age assurance not legally reviewed | UK privacy/safeguarding specialist reviews the product and guardian flow |
| PLAY-006 | Youth exercise professional review not completed | Qualified professional reviews catalogue and recommendation criteria |
| PLAY-007 | AI semantic moderation and report/flag UX absent | Keep release AI disabled; implement and verify before any future AI-enabled release |
| PLAY-008 | Production upload signing inputs absent | Owner provisions protected signing credentials |
| PLAY-009 | Galaxy S23 physical acceptance not performed | Owner completes the device checklist and supplies evidence |
| PLAY-010 | Store listing assets and Play Console declarations unverified | Owner completes listing, rating, access and policy forms |

## 8. Official policy references

- Target API level: https://support.google.com/googleplay/android-developer/answer/11926878
- Health Apps declaration: https://support.google.com/googleplay/android-developer/answer/14738291
- Health and medical apps policy: https://support.google.com/googleplay/android-developer/answer/16679511
- Data Safety: https://support.google.com/googleplay/android-developer/answer/10787469
- User Data and account deletion: https://support.google.com/googleplay/android-developer/answer/10144311
- AI-generated content: https://support.google.com/googleplay/android-developer/answer/13985936
- Prepare app for review: https://support.google.com/googleplay/android-developer/answer/9859455

**Submission decision:** NOT READY. Technical API target and unsigned package builds are evidenced, but the required owner/legal/device and Play Console gates remain open.
