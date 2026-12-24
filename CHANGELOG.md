# Changelog

Based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and [Semantic Versioning](https://semver.org/).

## [Unreleased]

## [2.0.0] - 2026-12-24

### Changed

- Requires Paper 26.4 and Java 25. Stop the server and back up the old JAR and plugin folder before replacing the JAR. No configuration or data migration required. For rollback, restore the old server environment and backups.

Clean build passed with Java 25, Gradle 9.2.1 and Paper API `26.4.build.60-alpha`. No automated tests ran (`test NO-SOURCE`). Verified the packaged version and `api-version: 26.4`. No live Paper test.
