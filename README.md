Pact Magic (1.21.1 NeoForge)

Pact Magic (mod id otherverse) is a magic mod by Tickbug (shermansplanet) about practising rites in a pocket world, binding spirits and mobs, and building ruins and demesnes. This branch is a port of Pact Magic 1.4.0 from Forge 1.20.1 to Minecraft 1.21.1 on NeoForge, made with Tickbug's permission by ReversTeam.

Original mod: https://www.curseforge.com/minecraft/mc-mods/pactmagic
Original source: https://github.com/shermansplanet/otherverse
License: MIT (see the original repository)
Requirements
	Version
Minecraft	1.21.1
NeoForge	21.1.200 or newer (built against 21.1.268, tested on 21.1.265)
Pehkui	3.8.3+1.21 (required)
Patchouli	1.21.1-93 (required)
GeckoLib	4.9.x (required)
Curios	9.5.1+1.21.1 (required)
JEI	19.x (optional; Too Many Recipe Viewers also works)

Caelus is no longer needed: flight uses NeoForge's built-in creative-flight attribute.

Building

You need Java 21.

gradlew build

The jar is written to build/libs/otherverse-1.21.1-1.4.0.jar.

Testing
gradlew runClient starts a development client.
gradlew runGameTestServer boots a real server and runs a smoke test that creates every Pact Magic item, places every block and spawns every entity. It exits on its own and fails if anything throws.
gradlew runClientSmoke starts the client, waits for the title screen (mods loaded, client mixins applied, models baked), then quits.

The smoke-test code lives in src/main/java/.../devtest and is left out of the built jar.

What changed in the port
Item NBT moved to data components (minecraft:custom_data, through the ItemData helper).
Networking moved to NeoForge payloads; capabilities and saved data moved to block capabilities and data attachments.
Enchantments are data-driven (data/otherverse/enchantment/blood_mending.json).
Datapack folders and formats were updated for 1.21 (recipe, loot_table, tags/item, recipe results as {"id": ...}), and forge: tags became c: tags.
Mixins were checked against 1.21.1 and updated: beacon effects as Holders, horse inventory columns, model baking, respawn logic and more.
JEI recipes for practice-world transfusions are added at runtime once the server sends them.
Patchouli book pages use the 1.21 item syntax (tag:c:dyes).
An echo summoned with no mob inside now removes itself instead of crashing the server.
Known gaps

The port has passed a clean build, the server smoke test, a client boot and a load in a large modpack. It has not been fully playtested. Rituals, the dimensions, the custom renderers (hallows, idols, echoes, beacon beams) and the familiar horse inventory need in-game checking. Please report problems on this repository, not to the original author.

Credits
Tickbug / shermansplanet: original mod, art and design
ReversTeam: 1.21.1 NeoForge port
