# Market Place — Night Bazaar

<p align="center">
  <img width="512" height="512" alt="supermarket" src="https://github.com/user-attachments/assets/aa1cffdd-8c4c-45a7-8c6c-1c26670e3a83" />

</p>

<p align="center"><strong>A Firebase marketplace for giving useful things a second light.</strong></p>

## Overview

**Market Place** is a Kotlin Android marketplace application built with Firebase Authentication and Cloud Firestore. Signed-in users can open a seller account, browse newly listed goods, search the bazaar, save favourites, publish one-photo product listings, and manage only their own listings.

The interface uses an original **Night Bazaar** direction: midnight-plum storefront surfaces, lantern-amber calls to action, lilac category labels, mint market signs, warm paper backgrounds, and layered stall cards. The visual system is intentionally built around an evening market rather than a generic community feed or dashboard.

## Features

### Account and access

- Email/password account registration and sign-in
- Case-insensitive, unique seller-name reservation using `usernames/{lowercaseUsername}`
- Remembered Firebase session
- Password-reset email request
- Re-authenticated password update
- Secure logout from the market drawer

### Browse and save listings

- Live Firestore feed of up to 100 recent listings
- Search by product name, category, or pickup area without case sensitivity
- Product cards show image, price, category, pickup location, seller, listing date, and description
- Save or remove a listing with **Save / Saved** actions
- A dedicated **Saved finds** page automatically shows only a user’s favourites
- Pull down to refresh the Browse and Saved finds lists

### Seller stall

- Publish one product photo with a name, category, BDT price, pickup area, and description
- Photo preview before publishing
- Small JPEG data-URI storage in Firestore for no-Cloud-Storage classroom projects
- **My stall** shows only listings owned by the signed-in seller
- Inline listing editor supports product details, price, area, description, and photo replacement
- Owner-only deletion with a confirmation dialog

### Security

- Firebase Authentication protects every marketplace read and write
- Firestore rules allow only an owner to edit/delete their own listing
- Favourite records are readable, creatable, and removable only by their owner
- Private seller profiles are accessible only to the authenticated owner
- No Firebase configuration or secret keys are included in this project

## Night Bazaar UI

| Sign in | Seller registration | Browse the bazaar |
|---|---|---|
| <img width="738" height="1600" alt="image" src="https://github.com/user-attachments/assets/6bcf4073-67fe-4b4e-b00f-23446d1e4d80" />| <img width="738" height="1600" alt="image" src="https://github.com/user-attachments/assets/fcea0d7d-1201-41ed-b58f-f40320d5c408" />| <img width="738" height="1600" alt="image" src="https://github.com/user-attachments/assets/0810a7d3-acc4-4256-9299-0cdca40964d8" />|

| Saved finds | Set up a stall | My stall |
|---|---|---|
| <img width="738" height="1600" alt="image" src="https://github.com/user-attachments/assets/e4763136-396c-41a9-8113-43da78048392" /> |<img width="738" height="1600" alt="image" src="https://github.com/user-attachments/assets/a78ab012-f328-4884-b2ed-253d028eeb87" />|<img width="738" height="1600" alt="image" src="https://github.com/user-attachments/assets/25718c0b-1433-48f2-95b0-395cc97c7915" />|

| Account security |
|---|
| <img width="738" height="1600" alt="image" src="https://github.com/user-attachments/assets/58fdec09-504c-4854-b54d-e40366970fca" />|

See [`docs/UI_DESIGN.md`](docs/UI_DESIGN.md) for the visual-system implementation notes.

## Data model

```text
users/{uid}
  uid, username, usernameLowercase, email, createdAt

usernames/{lowercaseUsername}
  uid, username

listings/{listingId}
  uid, username
  name, nameLowercase
  category, categoryLowercase
  price, location, locationLowercase
  description, photoBase64, createdAt, updatedAt

favorites/{uid}_{listingId}
  uid, listingId, createdAt
```

## Run in Android Studio

1. Download and extract the project ZIP.
2. Open the outer **`MarketPlace`** folder in Android Studio — not only the `app` folder.
3. Use **JDK 17** (or Android Studio’s compatible embedded JDK) for Gradle.
4. Create a Firebase project and register an Android application with this package name:

   ```text
   com.marketplace.app
   ```

5. Download Firebase’s `google-services.json` and add it here:

   ```text
   MarketPlace/app/google-services.json
   ```

   `google-services.json.example` is a placeholder only. Never publish your real Firebase file.

6. In Firebase Console, enable **Email/Password** under Authentication → Sign-in method.
7. Create a **Cloud Firestore** database in Production mode.
8. Publish the contents of [`firebase/firestore.rules`](firebase/firestore.rules) in Firestore Database → Rules.
9. Select an emulator/device running Android 7.0 (API 24) or newer and select **Run**.

> This project uses **Cloud Firestore**, not Firebase Realtime Database. Do not paste the Firestore rules into Realtime Database rules.

## Image-storage note

Firebase Cloud Storage is not used. For a small classroom/demo marketplace, `ImageCodec` resizes and JPEG-compresses one selected listing photo before storing it as a small data URI in the Firestore listing document. This avoids a paid-storage dependency, but it is not suitable for a large production image marketplace. For production, use Cloud Storage or a dedicated image service and save the hosted image URL in Firestore.

## Project layout

```text
MarketPlace/
├── app/
│   ├── src/main/java/com/marketplace/app/
│   │   ├── data/       # Listing model and Firebase repository
│   │   ├── ui/         # Activity, fragments, and RecyclerView adapter
│   │   └── util/       # Image compression and view helpers
│   └── src/main/res/   # Night Bazaar XML resources and layouts
├── docs/
│   ├── images/         # Logo and Night Bazaar UI mock-ups
│   └── UI_DESIGN.md
├── firebase/
│   ├── firestore.rules
│   └── storage.rules   # Cloud Storage deliberately disabled
├── README.md
└── build.gradle.kts
```

## Manual test checklist

- [ ] Invalid email, weak password, non-matching confirmation, and duplicate seller name show feedback.
- [ ] A signed-in seller reopens directly at Browse the bazaar.
- [ ] A listing cannot be published without one photo, valid name/category/price/location, and a 10–1024 character description.
- [ ] Search finds product names, category values, and pickup areas regardless of capitalization.
- [ ] Saving a listing updates Saved finds; removing it removes it from Saved finds.
- [ ] My stall never shows another seller’s listing.
- [ ] A non-owner cannot update or delete a listing through Firestore rules.
- [ ] Changing password rejects a wrong current password.
- [ ] Logout returns to sign in and protected destinations cannot be reopened with Back.

## Technology

- Kotlin + XML + View Binding
- AndroidX Navigation, DrawerLayout, RecyclerView, SwipeRefreshLayout, Material Components
- Firebase Authentication
- Cloud Firestore and Firestore Security Rules
- Android API 24+ · compile/target SDK 35 · Java/Kotlin JVM target 17

## Author

- **Majboul Hok Payel**
- **Majboulhokpayel10@gmail.com**
- **Department of CSE**
- **University of Brahmanbaria**
