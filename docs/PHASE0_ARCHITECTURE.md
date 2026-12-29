# Architecture Overview

MVVM + Repository pattern.

Layers:
- UI: Jetpack Compose + Navigation Compose + Material 3
- ViewModels: StateFlow
- Domain: Use cases + deterministic CycleEngine
- Data: Room (single canonical DB) + DataStore + private file storage
- Services: Prayer calculator, AI provider abstraction, WorkManager

Package structure by feature. Explicit migrations. No secrets in APK.
