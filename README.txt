Bus Tracker - Mobile Integration CA3 (Jetpack Compose)

HOW TO OPEN
1. Unzip this folder.
2. Android Studio > File > Open > choose the BusTracker folder.
3. Wait for the Gradle sync to finish (first time takes a few minutes), then press Run.

USING YOUR OWN SERVER DATA (optional)
1. Put server-data/buses.json in your GitHub repo.
2. Open the file on GitHub, click Raw, and copy the address up to the folder, for example:
   https://raw.githubusercontent.com/USER/REPO/main/server-data/
3. In the app: Settings > Server address > paste > Save and refresh.
If the server cannot be reached, the app shows the saved or demo data.

CORE TOPICS (where to find them)
Composable functions   ui/components, ui/screens
Logging                Log.d / Log.w in MainActivity, BusRepository, BusViewModel
LazyColumn + Cards     ui/screens/BusListScreen.kt, ui/components/BusCard.kt
Material Design        ui/theme/Theme.kt (Material 3 colours, top bars, chips, cards)
Animation              ui/components (CrowdBar, CrowdGauge, BusCard expand, list item animation)
Architecture           ui/BusViewModel.kt, data/BusRepository.kt, data/AppContainer.kt
Navigation             ui/BusTrackerApp.kt (NavHost, bottom bar)
Retrofit               data/remote/BusApi.kt
Adaptive screen sizes  ui/BusTrackerApp.kt (bar or rail), ui/screens/BusListScreen.kt (two panes)
Coil                   BusCard.kt, BusDetailScreen.kt (AsyncImage)
Room + DataStore       data/local (Room), data/SettingsRepository.kt (DataStore)
