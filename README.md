# TaskCycle

TaskCycle is an Android app for organizing recurring tasks and daily routines. Tasks are completed in a custom order, and once the final task is finished, the cycle starts again.

## Features

- Create and reorder task cycles and tasks.
- Add checklists, images, and videos to tasks.
- Focus on the current task in fullscreen mode.
- Complete tasks directly from customizable home screen widgets.
- Undo the last progress action.
- Choose between light and dark mode.
- Store progress locally and export or import backups.

## Getting Started

**Requirements:** Android Studio, Git, and an Android device or emulator (Android 7.0 / API 24 or newer).

1. Clone the repository:

   ```bash
   git clone https://github.com/C1wan/AndroidTaskApp.git
   cd AndroidTaskApp
   ```

2. Open the project folder in Android Studio.
3. Wait for Gradle synchronization and install any missing Android SDK components.
4. Select an emulator or connect an Android device with USB debugging enabled.
5. Click **Run ▶** to build and install the app.

To build a debug APK from the terminal (Linux/macOS):

```bash
./gradlew assembleDebug
```

The APK is generated in `app/build/outputs/apk/debug/`.

## Usage

1. Open the **Cycles** tab and create a cycle.
2. Add tasks with a title, optional checklist items (one per line), and media.
3. Select the cycle on the home screen and work through its tasks.
4. Finish a task to move on to the next one. After the last task, the cycle repeats.

Example: a household routine.

```text
Household
├── Kitchen
│   ├── Wash dishes
│   └── Wipe countertops
├── Living room
│   ├── Vacuum
│   └── Dust furniture
└── Laundry
    └── Fold clothes
```

### Home Screen Widget

Long-press an empty space on the Android home screen, open the widget picker, and add TaskCycle.

Select a cycle and customize its appearance using the larger widget's settings. In the compact 2×2 view, tapping anywhere completes the current checklist item. After the final item, the widget advances to the next task. Available widget sizes depend on the Android launcher.

## Data & Backups

All tasks, progress, and media are stored locally on the device. No account is required.

- **Export:** Open Settings → Backup and save a ZIP file containing your cycles, tasks, progress, and media.
- **Import:** Transfer the ZIP file to another device and import it through Settings.
- Imported cycles are added to existing data rather than replacing it.
- Individual widget settings must be configured again after moving to a new device.

Automatic cloud synchronization is not currently supported. Backups are not encrypted; keep them somewhere safe and export a backup before uninstalling the app.

## Built With

Kotlin, Jetpack Compose, Material 3, Room, AndroidX Glance, Coil, and Media3.

## Contributing

Ideas, feedback, and contributions are welcome!

- Open an issue to suggest a feature or report a bug.
- Fork the repository, implement your improvement on a separate branch, and submit a pull request.
- Describe what you changed and how to test it in your pull request.

## License

This project is licensed under the MIT License. See the [LICENSE](LICENSE) file for details.
