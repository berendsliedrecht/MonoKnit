# MonoKnit

A knitting row counter for the Mudita Kompakt, built with MMD (Mudita Mindful Design). It shows on your launcher as "Knit". Each project keeps its own row count and reminders for things you repeat every few rows, like decreases. There is no network access and no accounts; the only permission is vibrate, for a short buzz on each count, and projects never leave the device.

## What it does

The list shows your projects with the row each one is on, newest first. The plus button starts a project and long-pressing one deletes it. Opening a project shows the current row in large digits with two big buttons below it, a wide plus for the next row and a smaller minus to go back one.

Reminders are set in the project editor (the pencil icon): an action, the row it starts on, how many rows apart it repeats, and how many times. "Decrease from row 10, every 6 rows, 8 times" falls on rows 10, 16, 22 and so on up to 52. Under the counter each reminder says when it comes up next and how many repeats are done, and on a row where it's due it gets a thick frame with "Now: 3 of 8". The editor is also where you rename a project, set the row directly, or delete it.

The settings icon on the project list has one option: keep the screen on while Knit is open, so the counter stays awake on your lap.

## Install

Download the latest APK from the [releases page](../../releases) and sideload it,
or build from source:

    ./gradlew installDebug

## Structure

- `MainActivity.kt` - switches between the list, the counter and the editor, applies keep screen on
- `KnitViewModel.kt` - project state, counting, saving, and the keep screen on setting
- `data/Project.kt` - projects and reminders, with the row math for when a reminder is due
- `data/ProjectsStore.kt` - all projects in one JSON file in app-private storage
- `ui/ListScreen.kt` - project list, new-project button and the settings sheet
- `ui/CounterScreen.kt` - big row number, reminder status, plus and minus buttons
- `ui/EditScreen.kt` - project name, current row and reminder editing
- `ui/Components.kt` - dotted divider, outlined add button, delete confirmation sheet

## Support

If you find this app useful, consider [sponsoring me](https://github.com/sponsors/berendsliedrecht).

## License

[MIT](LICENSE)
