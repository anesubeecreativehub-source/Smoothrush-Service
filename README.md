# SmoothRush Delivery — Android starter app

A Kotlin + Jetpack Compose Android Studio project branded with the supplied SmoothRush poster.

## Included in this MVP
- Customer delivery request form: customer details, pickup, destination, service type and notes.
- Fare estimator using `base fare + (distance in km × rate per km)`.
- Motorcycle partner registration form with rider and motorcycle information.
- About/services page with the SmoothRush contact numbers and website.
- Local on-device storage for submitted orders and rider applications.
- WhatsApp hand-off for a submitted delivery request.

## Important prototype limitations
- Fare inputs are illustrative defaults (US$1.00 base + US$0.50/km), not an approved SmoothRush tariff. Management should set the actual rate before public release.
- The customer must enter road distance manually. Automatic pickup/destination geocoding, route distance, live GPS tracking and driver assignment are not connected yet.
- Requests and rider applications are saved only on the phone where they are entered. They are not sent to a central SmoothRush office or rider dashboard.
- Registration fee is not charged in-app; management must confirm the low-cost fee and payment method.
- Before production, connect a secure backend, admin dashboard, rider app/dispatch workflow, maps/routing provider, authentication, privacy controls and payment provider. Protect national ID and licence data.

## Build in Android Studio
1. Install Android Studio (recent stable version) and Android SDK 35.
2. Open this `SmoothRushAndroid` folder as a project.
3. Allow Gradle sync to download dependencies.
4. Connect an Android phone with USB debugging enabled, or create an emulator.
5. Select **Run**. To create an APK, choose **Build → Build Bundle(s) / APK(s) → Build APK(s)**.

Package/application ID: `zw.smoothrush.delivery`
Minimum Android version: Android 7.0 (API 24)
