# Zombie Game

**Version:** 1.0.0

![License](https://img.shields.io/badge/license-MIT-blue.svg)
![Platform](https://img.shields.io/badge/platform-macOS%20%7C%20Windows%20%7C%20Linux-lightgrey.svg)
![Java](https://img.shields.io/badge/java-17%2B-blue.svg)
![Built with Greenfoot](https://img.shields.io/badge/built%20with-Greenfoot-green.svg)

**Zombie** is a wave based, top down PVE shooter I made sometime in highschool (~2018). I recently found this on an old PC and thought it would be fun to make it available on
my GitHub. After I added a proper package structure and reworked the logging and JSON file progress system to support cross-platform, I tackled the build. Now there is a full
Maven build process and build scripts for making executables using jpackage. So the game can now be played as it should.

It's highly unlikely that I'll ever touch this repository again, but you never know :)

<img src="./src/main/resources/screenshots/menu.png" alt="drawing" width="650"/> <img src="./src/main/resources/screenshots/ingame.png" alt="drawing" width="650"/>

## Requirements

- A full **JDK 17** or newer (not just a JRE)
- **Maven 3.6.3** or newer (3.9.x recommended)

## Build & Run

There are three options for building / running this project:

### 1. Just play it

To run the game straight from source, without packaging anything:

```bash
mvn clean javafx:run
```

### 2. Build the standalone app

This wraps the game in a self-contained executable app with its own bundled Java runtime. Run the script for your platform:

| Platform | Command                                     | Output                          |
|----------|---------------------------------------------|---------------------------------|
| macOS    | `./packaging/build-app.sh`                  | `dist/Zombie.app`               |
| Linux    | `./packaging/build-app.sh`                  | `dist/Zombie/` (run `./Zombie`) |
| Windows  | `powershell -File packaging\build-app.ps1`  | `dist\Zombie\Zombie.exe`        |

Native apps can only be built on the platform they target, so build each one on its own OS.

### 3. Just the jar

Alternatively you can only build and execute the jar (note that this is already an intermediary step in the full app packaging):

```bash
mvn -Pdist clean package
java -jar target/Zombie.jar
```

This bundles everything the game needs for the machine you build on. To build for a different target, set the platform explicitly, e.g. `-Djavafx.platform=linux`.

## Acknowledgements

Getting an old Greenfoot scenario to build and run under Maven took some figuring out. So I'd like to give credit to these two projects for figuring a lot of this out:

- [greenfoot-maven-demo](https://github.com/lfuelling/greenfoot-maven-demo) by [lfuelling](https://github.com/lfuelling)
- [greenfoot-maven-starter](https://github.com/LeoTuet/greenfoot-maven-starter) by [LeoTuet](https://github.com/LeoTuet)
