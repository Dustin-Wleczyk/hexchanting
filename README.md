# hexchanting for NeoForge 26.3

**Unofficial port for Minecraft 26.3, NeoForge 26.3.0.98 through 26.3.0.102 and Java 25.** All credit for the original project goes to its original owners, authors and credited contributors. [Original project](https://github.com/arconyx/hexchanting) · [Pinned source and original notices](https://github.com/arconyx/hexchanting/tree/d65c1ee12f75b08def14138bc9dfecf0afef189a)

Please do not open pull requests on this fork. Send proposed changes for the original project to its maintainers under their contribution rules. Report problems specific to the NeoForge 26.3 port in this fork’s issue tracker when enabled. See the original material below for its authors, artist, translation, and contributor credits and relative asset links. Recorded attribution: ArcOnyx (2025)

## Build the port

From the root of a local checkout of the `neoforge-26.3` branch, use JDK 25 and the Gradle wrapper in `port/`. Guide conversion also uses Python 3. The first build needs network access for the wrapper, plugins and ordinary Gradle dependencies.

Set `HEXPORT_MAVEN` to a Maven directory containing the exact paths and SHA-256 values in the [build-input lock](port/dependency-lock.json). Use the pinned Hex Casting JAR and POM and any additional files listed for this project. The historical HexPort-produced artifacts are currently available through the local build-input kit. A fresh checkout needs access to those exact files before it can build.

```sh
cd port
./gradlew "-PhexLocalMaven=${HEXPORT_MAVEN:?Set HEXPORT_MAVEN to the extracted maven directory}" :jar
```

In Windows PowerShell, run `cd port` followed by `.\gradlew.bat "-PhexLocalMaven=$env:HEXPORT_MAVEN" :jar`. The gameplay JAR appears in `port/build/libs/` relative to the repository root. Copy that JAR and its required mods into a fresh NeoForge 26.3.0.98 through 26.3.0.102 profile’s `mods/` directory.

### Required runtime dependencies

- Hex Casting `[1.0.0]`
- Kotlin for Forge `[6.4.0,)`

### Optional runtime integrations

No addon-specific optional loader dependencies are declared.

### Pinned local build and verification inputs

- `at.petrak.hexcasting:hexcasting:1.0.0+26.3.r34.e4eb6b46ee9b` (pinned-base)

## Notices

The original notice and upstream authoring files are retained at their original paths. The port build also carries the applicable project notice. The pinned upstream source remains at the repository root. The NeoForge 26.3 implementation, build, and guide inputs live in `port/`. [Port provenance](port/PORT-SOURCE.json)


## Original upstream documentation

# Hexchanting

Imbue your equipment with the power of Hex
Casting. [Hex Book is here](https://arconyx.github.io/hexchanting/v/latest/main/en_us/). For Fabric on Minecraft 1.20.1.

## Features

- Craft amethyst axes, hoes, pickaxes and shovels that cast after breaking a block, pushing the location of the block to
  the stack. Enchantments propagate when the Break Block spell is cast using this tool.
- Wield an amethyst sword that casts on hit, pushing the targeted entity to the stack.
- Wear amethyst armour that casts on various triggers. Helmets cast on aggro, chestplate when damaged, leggings on death
  and boots when falling. The stack is initialised with relevant iotas.
- Fire amethyst arrows, with an embedded hex and a small media supply. Casts on hitting an entity or a block, pushing
  itself and the unfortunate target (or null) to the stack. ~~Are these discount projectile wisps? Yes.~~

## Config

### Data pack
The chestplate damage trigger ignores damage types listed in the tag `hexchanting:bypasses_armour_trigger`. By default,
this includes only `generic_kill` (as used by `/kill`).

### Config File
Additional config options are set in `config/hexchanting.properties`. A [default configuration file](resources/hexchanting.properties)
will be generated on launch and documentation can be found there.

The chestplate trigger resolution order can be adjusted here, so that damage is applied before or after the chestplate
hex is triggered. This is the default and historical behaviour. Adjust to taste.

## Notes

- Cast on mine doesn't work in creative because it bypasses the tool entirely.
- This is mostly made for personal use. Updates will be sporadic.
- If you want to know what you can do with this, go read the licence. I encourage you to tweak it, port it, borrow parts
  or whatever else you want to do and share the results with the world. PRs welcome.
- I am indebted to miyucomics and TechTastic, not that they know it, since their
  projects [Hexcellular](https://github.com/miyucomics/hexcellular/) and [HexWeb](https://github.com/TechTastic/HexWeb)
  were valuable reference points when I was getting started.
- Also to everyone involved in making [HexDoc](https://github.com/hexdoc-dev/hexdoc) because they made documentation easy.
- And to everyone who has offered feedback in the Hex Casting Discord.

## Development
A Nix flake is provided in this repository. This defines a stable development environment but isn't doing anything
special. Any standard Java/Kotlin setup should work.

### Reproducibility
The [org.gradlex.reproducible-builds](https://gradlex.org/reproducible-builds/) plugin is used to set defaults for 
Gradle's builtin tasks that aid reproducibility. Non-reproducible builds are considered low priority bugs. However,
there is no regular or automated reproducibility testing.

### Releases
Release are built from tagged commits on the main branch. These tags are immutable to the extent permitted by GitHub
rulesets. Release builds are signed using GitHub's [attestation tooling](https://docs.github.com/en/actions/concepts/security/artifact-attestations).

Beta builds are not currently handled by the release workflow and so are unsigned.

### Versioning
Since v1.1.1 Hexchanting versioning is approximately semantic - changes that break existing hexes or worlds should trigger
a major version bump. Minor and patch releases are made as seems appropriate.

## Futures

- Shields, if I can be bothered dealing with the all the hardcoded logic involved in the vanilla shield implementation.
- ~~No Forge port, unless I start playing on Forge.~~ Planned!
- Return identifiers when breaking blocks (wait on scrying being broken out of hexical)
- Apply arrow mishaps to the target? Maybe.
- Prohibit mending?
- Cast on mine for jeweller's hammer?
- Disable or reduce particles
- ???

## Build inputs from public sources

To prepare the locked dependencies from public sources, use the [Hex Casting bootstrap](https://github.com/Dustin-Wleczyk/HexMod/blob/neoforge-26.3/port/README.md#build-from-source) with this port and its producer checkouts. Pass its Maven directory to the documented wrapper command.
