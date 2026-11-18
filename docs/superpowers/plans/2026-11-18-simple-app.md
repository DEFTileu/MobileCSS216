# Simple ExcuseLab Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans. Steps use checkbox syntax for tracking.

**Goal:** Simplify the existing application without losing Week 12 requirements.
**Architecture:** Preserve domain, repositories and screen ViewModels. Replace elaborate presentation with standard Compose components.
**Tech Stack:** Existing Kotlin, Compose Material 3, Navigation, Room and DataStore; no new dependencies anticipated.
**Spec:** docs/superpowers/specs/2026-11-18-simple-app-design.md

## Global Constraints
- Preserve git history and real timestamps; commit each meaningful completed change.
- Keep all seven screens, navigation arguments, StateFlow and offline persistence.
- Keep system font, light/dark support and accessible controls.

## Review Focus
- Storage failure must show an error and permit retry.
- Narrow screens and large fonts must allow scrolling and wrapping.
- Back must return to the previous screen with its selection.
- Favorites and history must retain their existing persistence behavior.
- Clear-history must preserve favorite records.

### Task 1: Standard theme and controls
- [ ] Replace core/designsystem typography/colors/theme and simplify core/components buttons and category cards. Keep component interfaces stable until screen migration.
- [ ] Verify assembleDebug and existing testDebugUnitTest; inspect new layout on device.
- [ ] Commit the visual foundation.

### Task 2: Home and category screens
- [ ] Rewrite feature/home/HomeScreen.kt as a scrolling list with explicit navigation links, latest item and random generation.
- [ ] Rewrite feature/category/CategoryScreen.kt with radio buttons, slider and Generate button. Preserve labels used in navigation tests.
- [ ] Verify build; add device coverage for selecting a tone, passing the category and returning back.
- [ ] Commit each screen migration independently.

### Task 3: Reliable, simple generator
- [ ] Add GeneratorViewModelTest.saveFailureIsVisibleAndRetryWorks: failing save yields error, clears busy state, retry produces a stored id and clears error. Observe failure before implementing.
- [ ] Add error state and IOException handling to GeneratorViewModel; cancellation remains uncaught.
- [ ] Rewrite GeneratorScreen.kt with plain result card, metadata, buttons, error and retry. Preserve copy/share while saving and disable save until persisted.
- [ ] Run targeted test then full tests and build. Commit behavior and presentation separately.

### Task 4: Collections and settings
- [ ] Simplify shared list rows, detail and settings, keeping confirmations and undo.
- [ ] Remove obsolete animation modifiers and route transitions after all callers migrate.
- [ ] Run existing persistence tests and navigation tests on an available emulator. Commit cohesive migrations.

### Task 5: Documentation and delivery
- [ ] Replace outdated screenshots/docs; list real team names without invented contributions.
- [ ] Run assembleDebug, testDebugUnitTest, lintDebug, connectedDebugAndroidTest when a device is available.
- [ ] Request independent review, address concrete findings, commit and push the feature branch with a reviewable PR.
