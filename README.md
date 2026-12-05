# SingleTesting

SingleTesting is a Fabric client/server mod prototype for Minecraft **1.21.1** that gives each integrated singleplayer world its own `plugins` directory and provides a pause-menu screen to inspect and load Bukkit plugin JARs through an already-installed Cardboard runtime.

## Requirements

- Minecraft 1.21.1
- Java 21
- Fabric Loader 0.16.5 or newer
- Fabric API for 1.21.1
- A Cardboard build for Minecraft 1.21.1 that is compatible with your Fabric installation and supports the integrated server

Cardboard is a separate project and is **not bundled** in this repository. Install its mod JAR in the instance's `mods` folder. SingleTesting does not contain Bukkit or Paper implementation code.

## Build on GitHub

1. Create an empty GitHub repository.
2. Upload the contents of this folder (the `build.gradle`, `gradle.properties`, `settings.gradle`, `.github`, and `src` entries must be at repository root).
3. Open **Actions** and run **Build SingleTesting** (or push to `main`/`master`).
4. Download the `single-testing` artifact from the completed workflow run.

The workflow installs Gradle 8.10.2 and JDK 21; a local Gradle installation or wrapper is not required for GitHub Actions.

## Use

1. Install Fabric Loader, Fabric API, Cardboard, and SingleTesting in the same Minecraft instance.
2. Launch a singleplayer world.
3. Open the pause menu and select **SingleTesting**.
4. Use **Open folder**. Put compatible Bukkit/Spigot plugin `.jar` files in that world's `plugins` folder.
5. Return to the screen and choose **Refresh**, then **Load detected JARs**.

World directory layout:

```text
.minecraft/saves/<world-name>/plugins/<plugin>.jar
```

The directory is derived from Minecraft's active save root; it is not a shared global `mods` or `plugins` folder.

## Important compatibility limits

- This project does not bundle Cardboard. Bukkit loading works only if Cardboard has initialized a Bukkit server and exposes the Bukkit `PluginManager` API in the same Minecraft process.
- Cardboard's 1.21.1 branch is listed as low-development-priority upstream. SingleTesting's reflective bridge is intentionally runtime-checked; it reports an unavailable backend instead of pretending a plugin was loaded.
- Bukkit plugins can keep static state, threads, tasks, listeners, and references after being disabled. Bukkit does not provide a general safe hot-unload API. SingleTesting disables plugins it loaded when the world session ends, but **cannot guarantee full classloader or JVM-state isolation** between worlds. Restart Minecraft between worlds when testing plugins that retain global state.
- Loading arbitrary third-party plugin JARs executes their code with the permissions of the Minecraft process. Only use plugins you trust.
- This repository has a GitHub build workflow, but the source could not be compiled against the remote Fabric Maven repositories in the authoring environment. The first GitHub Actions run is the authoritative compile check.

## What the current version does

- Adds a pause-menu entry for integrated singleplayer.
- Creates one `plugins` directory per saved world.
- Lists regular `.jar` files (does not follow symbolic links).
- Calls Bukkit `PluginManager.loadPlugin(File)` and `enablePlugin(Plugin)` on the integrated server thread when Cardboard is available.
- Calls `disablePlugin(Plugin)` in reverse load order when that world session stops.

It does not promise compatibility with every Bukkit/Spigot/Paper plugin. Plugins depending on Paper-only APIs, server-specific internals, or external services may not work on Cardboard.
