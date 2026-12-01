# Nametags

A [Stein Loader](https://github.com/Stein-Project) mod for Minecraft 1.8.9: the look of the names above heads.

- **Background**: its color and opacity (the game's 25% black by default), or no background at all; **rounded
  corners** and **padding**.
- **Text**: the game's **drop shadow**, a **text color**, and optionally that color for the whole name (rank and team
  colors ignored).
- **Size** and **height** of the label.
- **Your own name** above your head in third person (F5).

Only the look changes. Who shows a name is still the game's rule: sneaking players, invisible ones, the team's name
tag setting, F1, riding and the distance (64 blocks, 32 sneaking). Every option starts at the game's look.

The labels are drawn by the Stein renderer (Vulkan and OpenGL) from the Loader API's label description
(`NameLabelDecor` with one `NameLabelStyle`), with the same caching as the game's look; your own label is a small mixin
on the game's "show this label?" rule.

## Download

Nametags is an official extra: add it in the [Stein Client](https://stein-project.github.io/client/), or download
`Nametags.steinmod` from the [latest release](https://github.com/Stein-Project/nametags/releases/latest), put it in
`.minecraft/mods` and play with the **Stein Loader** profile.

## Building

You need **JDK 25 or newer**.
The [Stein SDK](https://github.com/Stein-Project/sdk) Gradle plugin prepares Minecraft 1.8.9 for compiling the
first time, from your own installation or from Mojang.

```sh
./gradlew build            # build/libs/Nametags.steinmod (also checks the formatting)
./gradlew spotlessApply    # format the code (google-java-format, AOSP style) and add the licence header
./gradlew installMod       # build and copy into .minecraft/mods
```

Before a Stein SDK release (developing the SDK and the mod together), build against a local SDK: in a clone of
[sdk](https://github.com/Stein-Project/sdk) run `./gradlew build publishPlugin`, then here
`./gradlew build -Pstein.sdkDir=<path to that clone>` (the plugin comes from its `build/maven-repo`, the SDK from
its `build/sdk/stein-sdk.jar`).

## Contributing

Bug reports, ideas and pull requests are welcome. Read the
[contributing guide](https://github.com/Stein-Project/.github/blob/main/CONTRIBUTING.md) first; your first pull
request asks you to sign the [CLA](https://github.com/Stein-Project/.github/blob/main/CLA.md). For a change to this
mod, also check in the game that the labels still follow the game's rules (sneaking, invisible, teams, F1) and that
they look the same on Vulkan, OpenGL and the fixed-function pipeline.

Releases are made by the maintainer: a `v<version>` tag, with `changelog/<version>.en_US.md` (and optionally
`.pt_BR.md`) written first. Each stable release carries the mod's index, `steinmods.json` (see
`.github/workflows/release.yml`).

## Licence

Nametags is licensed under the [Mozilla Public License 2.0](LICENSE). Third-party notices are in [NOTICE](NOTICE).
The Stein name and logo are not covered by the licence: see the
[trademark policy](https://github.com/Stein-Project/.github/blob/main/TRADEMARK.md).

Stein is not an official Minecraft product. It is not approved by or associated with Mojang or Microsoft.

Created by [Breno Xavier](https://github.com/brenoxavier).
