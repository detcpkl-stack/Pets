# Pet Paradise Android app (Java)

Starter Android e-commerce app with product catalog, search, cart, checkout form, COD and UPI intent, and locally saved demo order history.

## Build APK in GitHub Actions
1. Create a GitHub repository named `PetParadise`.
2. Upload the files/folders from this project to repository root.
3. Open **Actions** tab and select **Build Pet Paradise APK**.
4. Click **Run workflow** (or push to main/master).
5. Open completed run > Artifacts > `Pet-Paradise-debug-apk` and download the ZIP containing `app-debug.apk`.

## Important production setup
This project is a functional UI/checkout starter, but its orders are saved locally, not shared with a shop admin or customer across devices. Replace the local order store with Firebase/your server for production. The UPI address in `MainActivity.java` is a placeholder (`merchant@upi`); replace it with your verified merchant UPI ID. UPI intent return is not a verified payment signal; use a payment gateway/server verification for real payment confirmation. Do not collect or store sensitive payment credentials in this app.

No `gradlew` wrapper is included; GitHub runner uses its installed Gradle command.
