# Changelog

All notable changes to this project are documented here.
Format: [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [Unreleased]

### Added

- JaCoCo coverage report on `verify` and SonarCloud analysis in CI (MLS-290)

### Changed

- Compiled with Kotlin 2.5.0: consumers need Kotlin 2.4+ and get kotlin-stdlib 2.5.0 (MLS-288)
- Local toolchain (`.sdkmanrc`): Temurin 25.0.5.1, Maven 3.10.2, Kotlin 2.5.0; CI still floats on Java 25
