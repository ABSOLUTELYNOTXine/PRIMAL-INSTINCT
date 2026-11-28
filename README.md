# Primal Instinct

Primal Instinct is a Minecraft Forge 1.20.1 survival-atmosphere mod. Its first prototype senses nearby surface threats and expresses that unease through short, uncertain internal thoughts rendered in the HUD. It does not show coordinates, exact enemy counts, outlines, or a directional radar.

## Current project target

- Minecraft 1.20.1
- Forge 47.4.28
- Java 17
- Mod ID: `primal_instinct`

## Build and run

Use Java 17 and Gradle 8.1.1:

```powershell
gradle build
gradle runClient
```

The GitHub Actions workflow builds on a GitHub-hosted `windows-2022` runner and uploads the resulting JAR as an artifact.

## First prototype scope

The first prototype intentionally has **no audio**. It includes the threat scanner, surface filtering, hostility/size classification, group selection, visual awareness in darkness, the JSON thought library, and animated HUD rendering.

Read `AI_START_HERE.md`, `docs/DESIGN.md`, `docs/IMPLEMENTATION_PLAN.md`, and `docs/FIRST_PROTOTYPE_TESTS.md` before changing behavior.
