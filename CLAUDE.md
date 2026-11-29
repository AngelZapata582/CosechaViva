# Cosecha Viva — mod de Minecraft (contexto del proyecto)

Mod privado de Fabric de comida: cultivos nuevos, ingredientes y recetas al estilo vanilla. Especificación en
`docs/ESPECIFICACION.md`; se implementa por fases (estado en `README.md`).

## Sobre el desarrollador
- Angel programa sobre todo en C#/.NET. Al explicar Java/Fabric, comparar con C# cuando ayude. Responder en español.

## Stack
- Igual que los otros mods (`../faunasalvaje`, `../pueblovivo`, `../goddessduel-kit/goddessduel-kit`, `../backrooms`): Minecraft 26.3, Java 25, Fabric Loader 0.20.1, Fabric API 0.165.0+26.3, Loom 1.19-SNAPSHOT, Gradle 9.8.2. Sin mappings: nombres oficiales de Mojang. Si cambian las versiones en uno, cambiarlas en todos (comparten servidor).
- `gradlew` necesita `JAVA_HOME` apuntando a `~/.jdks/jdk-25.0.5+8`.
- modid `cosechaviva`, paquete `com.bigdragon.cosechaviva`; `src/main` (común/servidor), `src/client` (cliente y **datagen**), `src/gametest`.
- **Datagen** (`configureDataGeneration { client = true }`): `./gradlew runDatagen` escribe en `src/main/generated` (se commitea). Modelos, estados de bloque, definiciones de ítem, loot, tags y traducciones salen de ahí; no escribir esos JSON a mano.
- Idiomas: los textos están en `datagen/ModLanguageProvider` (español y inglés en la misma línea). `es_mx` se copia al compilar a `es_es`, `es_ar`, `es_cl`, `es_ec`, `es_uy`, `es_ve`.
- Comida: todos los valores en `registry/ModFoods`.

## API de 26.3 aprendida aquí
- Compostaje: `Item.Properties.compostable(ContextIntProviders.COMPOSTABLE_LOW | MEDIUM | MEDIUM_HIGH | ALWAYS_ADD_ONE)` = 30/65/85/100 %. No hay registro de compostables que usar.
- Comida a los aldeanos: `Item.Properties.villagerFood(n)`. Recipiente al comer: `usingConvertsTo(Items.BOWL)`; en recetas: `craftRemainder(...)`.
- Capas de render: no se registran; el juego elige cutout/translúcido por la transparencia de la textura (`ChunkSectionLayer.byTransparency`).
- Ítem que planta un bloque pero se llama como ítem: `new BlockItem(block, props.useItemDescriptionPrefix())`.
- Loot: `ContextIntProviders.between(a, b)` sustituye a `UniformGenerator`; condición de estado con `MatchBlock.blockMatches(this.blocks, block, StatePropertiesPredicate...)`.
- Datagen de modelos: `BlockModelGenerators.createCropBlock(block, AGE_n, etapas...)` y `createCrossBlock(block, PlantType, prop, etapas...)` son accesibles (access wideners de Fabric) y ya registran el ítem plano de `block.asItem()`. `ItemModelGenerators.generateFlatItem(item, ModelTemplates.FLAT_ITEM)`.
- Tags en datagen: el appender pide `ResourceKey`: `BuiltInRegistries.BLOCK.getResourceKey(block).orElseThrow()` (`builtInRegistryHolder` está obsoleto).
- Pestañas vanilla: sus claves son privadas; `ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace("food_and_drinks"))` y `CreativeModeTabEvents.modifyOutputEvent(key)`.
- Comercios de aldeanos: en datos (ver `../pueblovivo/CLAUDE.md`, `trade_set`).
- Código fuente de referencia: descompilar `~/.gradle/caches/fabric-loom/26.3/minecraft-merged.jar` con Vineflower (`~/.gradle/caches/modules-2/.../vineflower-1.12.0.jar`).

## Arte
- `tools/textures/generate.py` (Pillow), determinista. En este PC: `UV_SYSTEM_CERTS=1 uv run --no-project --python ~/AppData/Roaming/uv/python/cpython-3.14.8-windows-x86_64-none/python.exe --with pillow python tools/textures/generate.py` (sin `UV_SYSTEM_CERTS` falla el TLS por Avast). PNG retocadas a mano: añadirlas a `KEEP`.

## Pruebas
- `./gradlew runClientGameTest`: `Phase1ClientGameTest` (plantar con el ítem y no en suelo incorrecto, crecer con `random_tick_speed`, polvo de hueso, rangos de drops, cosecha y no-daño del arbusto de fresas, compostaje) y capturas `cosecha-*`.
