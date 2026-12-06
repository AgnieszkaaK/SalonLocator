# Salon Locator

Salon Locator is an Android app built with Kotlin and XML layouts for Mobile Application Development 1 at SETU. It lets users save salon details, photos, map locations, and personal reviews in one place.

## Features

- Add, edit, and delete salons. Deleting a salon asks for confirmation.
- Save a salon photo and select its location on a map.
- Browse saved salons on the map. Tap a pin to see the salon’s name, location, and photo.
- Give salons a personal rating and review from a separate review screen.
- Sort the list by name or rating and filter it to show ratings of four stars or higher.
- Navigate between screens using the drawer and switch between light and dark mode. The app remembers the theme choice after a restart.

## How it works

The salon list uses RecyclerView. Salon records are saved to a local JSON file with Gson and loaded again when the app starts. The map uses OpenStreetMap through osmdroid.

The Add/Edit save flow uses `SalonPresenter` to decide whether to create a salon or update an existing one. The activity reads the form, validates inputs, and displays the result.

## Running the app

1. Clone or download this repository.
2. Open it in Android Studio and let Gradle sync.
3. Run the app on an Android emulator or connected device.

The submission version is tagged `v0.9.0`.
