# Guess the Build Solver

A lightweight client-side Fabric mod for Minecraft 1.21.11 that helps you solve themes in **Guess the Build** minigame on the **Hypixel** network.

## Features
- **Auto-Detection**: Intercepts ActionBar hints (e.g. `Theme: S_____e` or `Тема: С_______`) and automatically searches for matching words in the built-in database.
- **Bilingual Support**: Supports both **English** and **Russian** languages. It automatically detects the language based on the ActionBar text and uses the corresponding dictionary (`words.txt` or `words_ru.txt`).
- **Anti-Spam**: Displays results in the chat only when the hint actually changes, preventing chat flooding.
- **Clean UI**: Outputs matching options in clean and aesthetic colors: blue prefix (`[GuessTheBuild Solver]`), white text (`Possible options:`), light-blue/aqua word list, and a gray inaccuracy disclaimer.

## How to Compile
You can compile this mod manually from the source code:
1. Ensure you have **Java 21+** installed on your system.
2. Clone/download these sources.
3. Open a terminal in the project directory and run:
   ```bash
   # On Windows
   gradlew.bat build
   
   # On Linux/macOS
   ./gradlew build
   ```
4. Find the compiled `.jar` file in the `build/libs/` directory.
5. Place the compiled jar file into your Minecraft `.minecraft/mods/` folder.

## Authors
- **slavyano4kaa** (Creator & Owner)
