# Robot Game

A Kotlin Multiplatform (KMP) maze game where a robot navigates through a procedurally generated maze.

## Features
- **Procedural Maze Generation**: Uses Recursive Backtracker algorithm.
- **Pathfinding Strategies**: Includes Left-Hand Rule algorithm.
- **Cross-Platform**: Runs on Android and Desktop.
- **Theming**: Multiple visual themes (Neon, Matrix, classic, etc.).
- **Interactive**: Manual control mode and automated simulation.

## Building the Project

### Prerequisites
- JDK 17+
- Android Studio / IntelliJ IDEA

### Desktop
Run the desktop application:
```bash
./gradlew :composeApp:run
```

### Android
Connect a device or start an emulator, then run:
```bash
./gradlew :composeApp:installDebug
```

## Structure
- `composeApp`: Main game logic and UI (Common code).
  - `game`: Core game logic (Maze generation, models, strategies).
  - `ui`: Compose UI components.
