# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Changed

- The settings are grayed out while PolyBlur is off
- Hand Blur Strength is hidden on Minecraft 1.21.1, where it does nothing

## [2.2.13] - 2026-12-31

### Changed

- Improved blur performance on Minecraft 1.8.9
- Reduced video memory usage while blur is off or after changing the blur type
- Updated to OneConfig 1.13.0

### Fixed

- Fixed the blur being invisible on Intel GPUs that skip texture copies
- Fixed Unity and Hybrid blur turning off Argentum's Direct Rendering on 1.8.9
- Fixed Hybrid blur smearing the fire and underwater overlays on 1.8.9
- Fixed resource packs that change the blur shaders not applying until the window was resized or the game restarted on 1.8.9 and 1.21.1
- Fixed lag and growing video memory use when a resource pack breaks a blur shader on 1.8.9 and 1.21.1
- Fixed the blur staying off until a restart after a resource pack had an incomplete blur shader on 1.8.9 and 1.21.1

## [2.2.12] - 2026-12-09

### Added

- Added support for Minecraft 26.4

### Changed

- Updated to OneConfig 1.11.2

### Removed

- Dropped support for Minecraft 1.21.4–1.21.10

## [2.2.11] - 2026-11-17

### Changed

- Updated to OneConfig 1.8.0

## [2.2.10] - 2026-11-13

### Fixed

- Fixed parity with BLC blur

## [2.2.9] - 2026-11-12

### Added

- Added a mod icon (#27)

### Changed

- Optimized phosphor blur with Direct Rendering

### Fixed

- Fixed motion blur not getting longer as strength goes above the default (#30)
- Fixed phosphor alpha decay trails not growing past strength 7 (#30)

## [2.2.8] - 2026-10-20

### Changed

- Simplified phosphor feedback
- Raised phosphor strength max to 9.9

## [2.2.7] - 2026-10-15

### Changed

- Updated to OneConfig 1.4.2

### Fixed

- Fixed GPU crashes with Polydium's Vulkan renderer on 26.1

## [2.2.6] - 2026-10-08

### Fixed

- Fixed compatibility with CustomBlockHighlight on 1.8.9

## [2.2.5] - 2026-10-05

### Changed

- Changed the default phosphor mode to Alpha Decay
- Updated to OneConfig 1.2.10

### Fixed

- Fixed camera rotation tracking for motion blur on 1.8.9

## [2.2.4] - 2026-10-02

### Fixed

- Fixed visual issues on 1.8.9

## [2.2.3] - 2026-10-02

### Fixed

- Fixed visual issues

## [2.2.2] - 2026-10-02

### Fixed

- Fixed hybrid blur on 1.8.9

## [2.2.1] - 2026-09-17

### Added

- Ported to 1.8.9

### Changed

- Updated to OneConfig 1.2.1

### Fixed

- Fixed the game crashing because of invalid shaders

## [2.2.0] - 2026-09-15

### Added

- Added support for Minecraft 26.3

## [2.1.0] - 2026-08-18

### Added

- Added Velocity Buffer, Translation Parallax, and Blur Hand options for 1.21.1 and 1.21.4
- Added descriptions to config options (#20)

### Fixed

- Fixed black/gray screen when PolyBlur is enabled on 1.21.4

## [2.0.3] - 2026-08-08

### Fixed

- Fixed Iris compatibility on the hand (#14)
- Fixed other rare crashes

## [2.0.2] - 2026-08-01

### Fixed

- Fixed rendering issues on NVIDIA graphics cards

## [2.0.1] - 2026-07-31

### Changed

- Performance optimizations

## [2.0.0] - 2026-07-16

### Added

- Initial release for 1.21.1–26.2

### Removed

- Dropped support for Minecraft 1.8.9 and 1.12.2 Forge

## [1.0.2] - 2024-07-24

### Fixed

- Fixed compatibility with NEU negative cape

## [1.0.1] - 2024-06-30

### Fixed

- Fixed compatibility with SBA / SkyHanni / vanilla glowing shaders
- Fixed floating point errors at large coordinates
- Fixed entities disappearing with MonkeyBlur

## [1.0.0] - 2023-11-24

### Added

- Initial release
