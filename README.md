# Hasagi Progress Bar

An IntelliJ IDEA progress bar plugin featuring a pixel-art wheelchair Yasuo animation, independent frame timing, adaptive turquoise gradients for light and dark themes, and high-contrast sprite outlines.

## Preview

![Hasagi Progress Bar using the current C palette in light and dark IntelliJ IDEA themes](docs/images/hasagi-progress-bar-preview.png)

*Current C palette — light theme (top), dark theme (bottom).*

## Features

- Three-frame pixel-art animation running at about two complete loops per second.
- Slow indeterminate travel at 16 logical pixels per second for a deliberately labored movement effect.
- Independent frame and travel timing, so slowing the character down does not slow the sprite animation.
- Adaptive seafoam-to-turquoise track gradients designed separately for light and dark IDE themes.
- Ice-white outline around every frame to keep the character readable on both bright and dark backgrounds.
- Uniform track color with no sprite-local backdrop, moving spotlight, or rainbow trail.
- HiDPI support using `@2x` sprite resources and JetBrains UI scaling.
- A Plugin Manager icon derived from the same sprite artwork.

## Current visual design

The current **C palette** uses a restrained vertical turquoise gradient:

| Theme | Gradient |
| --- | --- |
| Light | `#C2DED4` → `#96C4B7` → `#6EA79B` |
| Dark | `#658F87` → `#52786F` → `#42625E` |

Determinate progress adds a subtle brightness lift and a thin bottom highlight. The track remains horizontally uniform, while the outlined sprite stays visually separated from the background without an artificial glow or local panel behind it.

## Animation behavior

- **Determinate progress bars:** the sprite position follows the actual Swing progress model range (`minimum..maximum`).
- **Indeterminate progress bars:** the sprite moves from left to right, wraps directly back to the left, and never turns backward.
- **Frame animation:** each frame is displayed for 167 ms, producing roughly two three-frame loops per second.
- **Shared clock:** one coalescing 50 ms Swing timer updates all visible decorated progress bars.

## Compatibility

| Component | Version |
| --- | --- |
| IntelliJ IDEA | 2024.2–2026.2 (`242..262.*`) |
| Java bytecode target | 21 |
| Gradle Wrapper | 9.5 |
| IntelliJ Platform Gradle Plugin | 2.18.1 |
| Kotlin Gradle Plugin | 2.3.20 |

The plugin targets IntelliJ IDEA and requires an IDE restart after installation or removal because it replaces a JVM-wide Swing UI default.

## Installation

### Install from a release

1. Download the plugin ZIP from the project's GitHub Releases page.
2. In IntelliJ IDEA, open **Settings/Preferences → Plugins**.
3. Select the gear icon and choose **Install Plugin from Disk...**.
4. Select the downloaded ZIP and restart the IDE.

Do not extract the ZIP before installing it.

### Build locally

Requirements: JDK 21 and a working internet connection for Gradle dependency resolution.

```powershell
./gradlew.bat test
./gradlew.bat buildPlugin
./gradlew.bat verifyPlugin
```

The installable archive is written to `build/distributions/`.

To launch a sandbox IDE:

```powershell
./gradlew.bat runIde
```

You can use a locally installed IntelliJ IDEA instead of the default platform dependency:

```powershell
./gradlew.bat -PlocalIdePath='C:\path\to\IntelliJ IDEA' runIde
```

Add `-PverifyLocalIdePath='C:\path\to\IntelliJ IDEA'` to include that installation in plugin verification.

## How it works

- `HasagiProgressBarListener` reapplies the UI hook after application activation and Look and Feel changes.
- `ProgressBarUiInstaller` preserves the native `ProgressBarUI` and registers a decorator through Swing `UIManager`.
- `HasagiProgressBarUI` retains the native delegate's lifecycle, accessibility behavior, and unsupported-layout fallback while painting the custom track and sprite on plain horizontal bars.
- `AdaptiveGradientTrackPainter` selects the light or dark turquoise palette from the surrounding theme background.
- `SharedAnimationClock` repaints only visible progress bars and keeps frame timing independent from horizontal travel.
- `YasuoWheelchairAnimation` loads the frames once, adds the emphasis outline, and caches the rendered images.

Vertical and right-to-left progress bars retain the native IntelliJ UI without the custom sprite.

## Project layout

```text
src/
  main/
    kotlin/com/tclx/hasagi/progressbar/
      animation/
      ui/
    resources/
      META-INF/plugin.xml
      META-INF/pluginIcon.svg
      images/yasuo/
  test/
    kotlin/com/tclx/hasagi/progressbar/
```

## Inspiration

The project was inspired by [Nyan Progress Bar](https://github.com/batya239/NyanProgressBar). Hasagi Progress Bar is a clean implementation with its own animation timing, theme-aware painter, outlined sprite pipeline, and current IntelliJ Platform build configuration.

## License

The source code is available under the [Apache License 2.0](LICENSE). Character artwork, names, and trademarks are not covered by this license and remain the property of their respective rights holders.

## Disclaimer

This is a fan-made project and is not affiliated with or endorsed by Riot Games or JetBrains. Yasuo, League of Legends, IntelliJ IDEA, and related names and artwork belong to their respective rights holders. Confirm that you have the necessary rights before redistributing character artwork or publishing the plugin to a marketplace.
