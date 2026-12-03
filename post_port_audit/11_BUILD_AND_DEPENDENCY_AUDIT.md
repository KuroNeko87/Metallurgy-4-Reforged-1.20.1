# 11: Build and dependency audit

## 1. Build configuration

| Item | Value | Assessment |
|---|---|---|
| Gradle wrapper | 8.8 | OK for ForgeGradle 6 |
| ForgeGradle | `[6.0.24,6.2)` | OK |
| Minecraft / Forge | 1.20.1 / 47.3.0, official mappings | OK |
| Java | 17 (toolchain); `org.gradle.java.home=C:/Modding/Minecraft/Metallurgy/jdk-17.0.5` in `gradle.properties` | BLD-005 |
| Repositories | Forge, BlameJared (JEI), progwml6 (Tinkers/Mantle), CurseMaven (content-filtered to `curse.maven`) | OK |
| JEI | `compileOnly` API + `runtimeOnly` full mod | Correct pattern for an optional dependency |
| Spartan Weaponry | `implementation fg.deobf(curse.maven:spartan-weaponry-278141:6842571)` | BLD-001 |
| Tinkers + Mantle | `implementation fg.deobf(...)` | BLD-001 |
| Jar | `reobfJar`, manifest with spec/impl attributes, resources expanded into `mods.toml` | OK |
| Build output | `metallurgy_reforged-1.20.1-2.0.0-alpha.1.jar`, 9.2 MB, 18,240 entries, resources identical to `src/main/resources` | Runtime (the user built it after M9) |
| Compilation | The user's `gradlew build` succeeded after M9 (the jar exists with all 258 classes). This audit environment can only parse-check Java, so **compilation was verified on the user's machine, not here** | Runtime (user) |

### mods.toml

| Field | Value | Assessment |
|---|---|---|
| `license` | `GPL-3.0-only` | Matches the original licence |
| `issueTrackerURL` | `https://github.com/Davoleo/Metallurgy-4-Reforged/issues` | BLD-006 |
| `authors` / `credits` | Original authors + "1.20.1 port by KuroNeko87"; credits for Dynamic Raw Ores (LGPL-2.1), Spartan Weaponry (Apache-2.0), Tinkers' Construct (MIT) | Good. Texts missing from the jar: BLD-002 |
| `minecraft` | `[1.20.1,1.21)` | BLD-003 |
| `forge` / loader | `[47,)` | BLD-004 |
| `jei` | optional, `[15.20,)`, CLIENT | OK |
| `spartanweaponry` | optional, `[3.2,)`, BOTH | BLD-004 |
| `tconstruct` | optional, `[3.11,)`, BOTH | BLD-004 |

New mandatory dependencies added by the port: **none.** All integrations are optional (spec rule respected).

## 2. Findings

### BLD-001: Optional mods are `implementation` dependencies, so the dev client never runs without them
- **Severity:** Medium (testing gap that hides optional-dependency mistakes) | **Confidence:** High | **Status:** Static
- **Affected:** `build.gradle` L63-68.
- **Current:**
  - `implementation` puts Spartan, Tinkers and Mantle on the compile classpath *and* in every `runClient`/`runServer`.
  - Nothing at compile time stops common code from referencing their classes outside the guarded integration packages.
  - Every runtime test so far had both mods present.
- **Expected:**
  - Compile against them as `compileOnly`.
  - Add them as `runtimeOnly` only in a profile/flag, e.g. `-PwithIntegrations=true`.
  - Run at least one client and one server session without them.
- **Fix:** switch both to `compileOnly fg.deobf(...)` plus `if (project.hasProperty('withIntegrations')) runtimeOnly fg.deobf(...)`.
- **Risks:** none for the shipped jar (dependencies aren't bundled either way).
- **Validation:** `gradlew runClient` (no flag) loads, a world opens, and there are no `NoClassDefFoundError`s for `slimeknights` or `com.oblivioussp`. `gradlew runClient -PwithIntegrations` behaves as before.

### BLD-002: Licence texts aren't inside the distributed jar
- **Severity:** Medium (licence compliance for redistribution) | **Confidence:** High | **Status:** Static (jar listing)
- **Affected:** the jar has `META-INF/MANIFEST.MF` and `META-INF/mods.toml` but no `LICENSE*` file. The source tree has `LICENSE` (GPL-3.0), `tools/dynaores/LICENSE-LGPL-2.1.txt`, `tools/spartan/LICENSE-SpartanWeaponry` (Apache-2.0) and `tools/tinkers/LICENSE-TinkersConstruct` (MIT).
- **Why it matters:** the jar redistributes the GPL-3 mod and third-party-derived textures. Each of these licences asks for its text or notice to go with copies: GPL-3 §4/§6, LGPL-2.1 §1, Apache-2.0 §4(a) (and §4(b), a notice that the files were modified, which the "recoloured" credit partly covers), and MIT (copyright and permission notice). The `credits` line attributes the works but doesn't contain the licence texts. (This is a technical compliance observation, not legal advice.)
- **Fix:** in `build.gradle`, add `from('LICENSE') { into 'META-INF' }`, and copy the three third-party licences to `META-INF/licenses/` with a short `META-INF/licenses/NOTICE.txt` saying which textures derive from which project and that they were recoloured.
- **Validation:** `jar tf` lists the four licence files plus `NOTICE.txt`.

### BLD-003: Minecraft version range allows 1.20.2–1.20.6
- **Severity:** Low | **Confidence:** High | **Status:** Static
- **Affected:** `gradle.properties` `minecraft_version_range=[1.20.1,1.21)`.
- **Current:** Forge would let the mod load on a later 1.20.x. Those versions changed APIs (1.20.2 networking/recipes, 1.20.5 item components), so the mod would crash with an unclear error instead of a clean "requires 1.20.1" message. In practice, Forge 47 only exists for 1.20.1, so the forge range limits this already, but the Minecraft range should still be exact.
- **Fix:** `[1.20.1,1.20.2)`.

### BLD-004: Open-ended dependency ranges
- **Severity:** Low | **Confidence:** Medium | **Status:** Static
- **Affected:** `forge_version_range=[47,)` (built against 47.3.0), `loader_version_range=[47,)`, `spartanweaponry [3.2,)`, `tconstruct [3.11,)`.
- **Current / risk:**
  - The integration data formats (Tinkers material/modifier JSON, Spartan's `type_disabled` condition) were taken from the 3.11.2 and 3.2.1 sources, and a later major version could change them.
  - Forge 47.0–47.2 may lack APIs used here. Nothing specific was found, but nothing was tested below 47.3.0 either.
- **Fix:**
  - `forge_version_range=[47.3,)`.
  - `[3.2,4)` for Spartan and `[3.11,4)` for Tinkers. Tinkers' data formats have been stable within the 3.x line for 1.20.1.

### BLD-005: Machine-specific JDK path committed in `gradle.properties`
- **Severity:** Low | **Status:** Static
- `org.gradle.java.home=C:/Modding/Minecraft/Metallurgy/jdk-17.0.5` breaks builds on any other machine or CI. The comment in the file says so.
- **Fix:** move it to `%USERPROFILE%\.gradle\gradle.properties` (user-level) or rely on the toolchain block.

### BLD-006: Issue tracker points at the original authors' repository
- **Severity:** Low | **Status:** Static
- `mods.toml` `issueTrackerURL` is Davoleo's 1.12.2 repository. Bug reports about this unofficial port would go to the original authors, who don't maintain it.
- **Fix:** point it at KuroNeko87's own repository or tracker, or remove the field until one exists. Keep the original repository link in the description and credits.
