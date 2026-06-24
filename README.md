# TimeFlow

Persistent Android notification timetable widget. It renders a day timetable as a music-player-like timeline bitmap inside a foreground-service notification.

## Build

1. Open this folder in Android Studio Koala/Ladybug or newer.
2. Let Gradle sync.
3. Run on an Android 8.0+ device or emulator.

Command line:

```bash
./gradlew assembleDebug
```

APK path:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Install:

```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

## Notes

- The notification is a foreground service and updates every minute.
- Android notification permission is requested on Android 13+.
- Comcigan and Everytime imports are intentionally isolated as experimental importer stubs because stable official public APIs are not available.
- Safe imports implemented: CSV, JSON, ICS text parsing.

CSV format:

```csv
dayOfWeek,subjectName,startTime,endTime,colorHex,isHighlighted
MONDAY,Math,09:00,09:50,#4CAF50,true
```

JSON format:

```json
[
  {"dayOfWeek":"MONDAY","subjectName":"Math","startTime":"09:00","endTime":"09:50","colorHex":"#4CAF50","isHighlighted":true}
]
```
