# Build Arix JARs — Minecraft 1.21.11

This repository contains two separate Fabric mods:

- `arix-client` → `arix-client-1.0.0.jar`
- `arix-ports` → `arix-ports-1.0.0.jar`

Both target Minecraft 1.21.11 and Java 21. The GitHub Actions workflow at
`.github/workflows/build.yml` builds each project independently and publishes
the resulting JARs as downloadable workflow artifacts.

## Build on GitHub (no local Gradle installation required)

1. Upload/push this repository to GitHub.
2. Open the repository's **Actions** tab.
3. Select **Build Arix Minecraft 1.21.11 JARs**.
4. Click **Run workflow** and wait for both matrix jobs to finish green.
5. Open the completed workflow run and download both artifacts:
   - `arix-client-minecraft-1.21.11`
   - `arix-ports-minecraft-1.21.11`

## Local build

Install a Java 21 JDK, then run from each project directory:

```bash
./gradlew clean build
```

On Windows use `gradlew.bat clean build`. The distributable JARs are written to
that project's `build/libs/` directory. Do not install the `*-sources.jar` file.

## Important

A JAR is only considered built after Gradle completes successfully. This
workspace currently cannot resolve `services.gradle.org`, so it cannot produce
or validate the compiled binaries locally. The GitHub Actions workflow uses a
GitHub-hosted runner with network access to resolve Gradle and Fabric dependencies.
