# Hollow Bend: Slender Man horror mod (Minecraft 1.21.4, NeoForge)

Status: **complete first version, not compiled in-game.** The sandbox has no Minecraft or NeoForge
libraries, so the Java code was checked for syntax and its game rules were tested without the game.
Structures and sounds were generated and verified in files, but not seen in a running world.

## What is included
- **Slender Man** (`entity/SlenderManEntity`): server-driven, no HP, cannot be damaged, no vanilla Enderman
  behaviour. Each creature belongs to one player, so multiplayer worlds get separate ones.
- **Stages** (`HorrorController`, phase from play time, one phase per 10 minutes, max 4):
  - 0: stands 24-32 blocks away and stares while in view; vanishes and reappears 30 blocks away if approached.
  - 1: sanity drains faster while it is seen.
  - 2: teleports behind the player when they are not looking.
  - 3: distortion (`Anomalies`): torches near the creature go out every 30 seconds.
  - 4: hunts by pathfinding toward the player; blinds at close range.
  - Despawns beyond 96 blocks.
- **Sanity** (0-100, `HorrorMath`): drains while seen, recovers otherwise. At 0 the player gets Nausea.
- **Anomalies** (`Anomalies`): unscripted events every few minutes: a whisper from an unseen point,
  footsteps behind the player, and a short blindness from phase 1 on.
- **Notes** (`FieldNoteItem`, 6 items): reading one shows the text in chat and saves it to the player's log.
  The story has contradictions (the founding date changes between notes) and three endings hinted at in the last notes.
- **Structures** (9 templates in `data/hollowbend/structure`, one structure set with spacing 40 and separation 16,
  so they do not cluster). Chests use the `hollowbend:chests/hollow_bend` loot table, which holds the notes.
  Templates are simple generated boxes, not hand-built.
- **Sound**: `whisper.ogg`, generated noise (3 seconds).
- **Language**: Russian and English for items, notes and messages.

## What is not done
- Endings: the notes hint at them, but no ending logic is implemented.
- Proper models and textures. `slender_man.png` is a flat black placeholder, and the notes use the vanilla paper texture.
- Hand-built structures. The templates are plain boxes; the ones in the design (bunker, lab, cabin) need detailing in-game.
- Photographs as items, and the HUD and vignette.
- Anomalies beyond the three above (light inversion of whole rooms, block shifts) and the 3-stage sound muting.
- Stage 4 hunting is basic pathfinding; it has no special chase audio.

## Tests and generators
- `tools/HorrorMathTest.java`: logic tests for phases, sanity drain and regeneration (plain Java, no game). Run:
  `javac -d /tmp/ht src/main/java/com/hollowbend/HorrorMath.java tools/HorrorMathTest.java && java -cp /tmp/ht HorrorMathTest`
- `tools/gen_assets.py`: writes the sound, note models, loot table and structures. Needs Python 3 and ffmpeg.

## Before building
1. Set `neo_version` in `gradle.properties` to the latest 21.4.x build.
2. Pin `net.neoforged.moddev` in `build.gradle` to the latest 2.x release.
3. Run `./gradlew runClient`. The likeliest API mismatches are the entity builder `build(String)`,
   `DeferredRegister.createItems`, the `EntityRenderersEvent` names, and `Entity.getPersistentData`.
4. Check `/give` for the notes and `/locate structure hollowbend:bunker` to confirm the structures generate.
