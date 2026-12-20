# Yo! Coach — External Account Deletion Web Page Template

**Status:** Draft only. This file is not a published deletion service and must not be entered into Play Console as a working URL.

## Account deletion request

Yo! Coach offers optional Google Sign-In for account-backed authentication. Users can delete their Yo! Coach Firebase Authentication account from within the app after fresh Google reauthentication.

Google Play also requires an external web resource where users can initiate an app-account deletion request when an app allows account creation. The owner must publish this page at a stable public HTTPS URL and configure that URL in Play Console.

## What account deletion does

Deleting the Firebase Authentication account removes the Yo! Coach sign-in account. It does not delete the user's Google Account.

The current app does not synchronise workout, nutrition, progress, photo or Health Connect records to Firestore. Those records are stored locally on the Android device. Deleting the Firebase sign-in account therefore does not automatically delete those local records.

To delete local Yo! Coach records, the user must separately use the in-app **Profile → Delete all local data** flow, or clear/uninstall app data. Exported ZIP archives saved outside the app must be deleted separately by the user.

## Request route to be completed by owner

Before publication, the owner must choose and implement a monitored request mechanism, for example:
- a secure authenticated web request flow; or
- a monitored privacy-support email/form with identity verification and a documented deletion procedure.

Do not publish a dead link, an unmonitored inbox, or a request route that cannot be fulfilled. Do not invent contact details.

### Owner completion fields

- Legal data controller / developer: [OWNER TO SUPPLY]
- Public support/privacy contact: [OWNER TO SUPPLY]
- Public deletion request URL: [OWNER TO HOST]
- Identity verification procedure: [OWNER / LEGAL REVIEW]
- Request response and completion targets: [OWNER / LEGAL REVIEW]
- Retention exceptions and explanation: [OWNER / LEGAL REVIEW]
- Last reviewed date: [OWNER TO COMPLETE]

## Operational procedure required before launch

1. Receive and acknowledge the request through the published route.
2. Verify the requester controls the relevant Yo! Coach account without requesting unnecessary identity documents.
3. Delete the Firebase Authentication account using an authorised backend/admin process or the in-app reauthentication flow.
4. Confirm no remote user-owned records exist for the current release. If remote data is introduced later, delete it and all subcollections as required.
5. Explain that local-only records and exported archives require separate user action unless a supported remote process is later added.
6. Record the request outcome without retaining unnecessary sensitive data.
7. Escalate exceptions or legal retention obligations to the controller/privacy adviser.

**Do not claim external account deletion is available until this page is hosted, the request mechanism is operational and the Play Console URL is configured.**
