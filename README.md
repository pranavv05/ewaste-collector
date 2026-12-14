# E-Waste Collector (Android, Java + XML + Room)

## Run it
1. Install Android Studio (Koala or newer) and open this folder (`EWasteCollector`).
2. Let Gradle sync (needs internet the first time; use Gradle 8.7+ / JDK 17).
3. Run on a phone (USB debugging) or an emulator (API 24+): press Run, or build `Build > Build APK(s)`.

## Run the tests
- Unit tests (JVM): right-click `app/src/test` > Run Tests, or `./gradlew testDebugUnitTest`
- Integration tests (device/emulator): right-click `app/src/androidTest` > Run Tests,
  or `./gradlew connectedDebugAndroidTest`
- HTML reports: `app/build/reports/tests/` and `app/build/reports/androidTests/connected/`

## Structure
- `data/`  Room entities, DAOs, database (users, ewaste_items, pickup_requests)
- `util/`  Validator, PasswordHasher (salted SHA-256), StatusFlow, SessionManager
- `ui/`    Login, Register, Home (items), AddEWaste, RequestPickup, Requests (tracking)
- Test IDs UT-01..UT-16 (unit) and IT-01..IT-12 (integration) match the report tables.
