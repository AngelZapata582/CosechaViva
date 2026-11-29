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
- **Worldgen 26.3**: ya no hay `ConfiguredFeature`; los features son registros (`Registries.FEATURE`) cuyo valor lleva su configuración (`record ... implements Feature` con `codec()`; los tipos se registran en `BuiltInRegistries.FEATURE_TYPE`). Los parches tampoco usan `random_patch`: el placed feature repite el feature con `CountPlacement` + `OffsetPlacement.ofTriangle`. Ver `registry/ModWorldgen` y `worldgen/WildCropFeature`.
- Datagen de worldgen: `DataGeneratorEntrypoint.buildRegistry` (bootstrap de `FEATURE` y `PLACED_FEATURE`) + `FabricDynamicRegistryProvider` con `entries.addAll(...)` (solo escribe los del mod).
- Biomas: `BiomeModifications.addFeature(BiomeSelectors.includeByKey(...), VEGETAL_DECORATION, placedKey)`.
- Durante la generación del mundo no hay luz calculada: `CropBlock.canSurvive` fallaría; los silvestres comprueban solo el suelo.
- Loot de bloques vanilla: `LootTableEvents.MODIFY` + `Blocks.X.getLootTable()`.
- **Recetas 26.3**: `FabricRecipeProvider.createRecipeProvider(registries, recipes, advancements)` devuelve un `RecipeProvider` anónimo con `public void buildRecipes()` (Fabric lo hace público). Builders: `shapeless/shaped(...)` del provider, `SimpleCookingRecipeBuilder.smelting/smoking/campfireCooking`; `unlockedBy(..., has(item))` genera el avance que desbloquea la receta en el libro.
- Remanentes: `Item.Properties.craftRemainder(...)` (la poción de agua no tiene; por eso existe `recipe/KitchenRecipe`, serializer `cosechaviva:kitchen`). El datagen la produce convirtiendo la `ShapelessRecipe` del builder por codec (`ModRecipeProvider.kitchenOutput`). Botella de agua como ingrediente: `DefaultCustomIngredients.components(Ingredient.of(POTION), potion_contents=water)`.
- `RecipeSerializer` es un record `(MapCodec, StreamCodec)`; se registra en `BuiltInRegistries.RECIPE_SERIALIZER`.
- Comida: `Item.Properties.food(FoodProperties, Consumable)`; efectos con `ApplyStatusEffectsConsumeEffect`/`RemoveStatusEffectsConsumeEffect`; recipiente al comer `usingConvertsTo`.
- Bloques tipo pastel: `block/SliceableFoodBlock` (propiedad de mordidas estática en la subclase). Modelos: el pastel de fresa hereda `minecraft:block/cake*`; la pizza, plantillas propias estáticas `models/block/template_pizza*.json`.
- **Comercios 26.3**: registros de datos `villager_trade` (`VillagerTrade.builder(new TradeCost(item, n), new ItemStackTemplate(item, n), usos, xp, descuento)`) agrupados por tag en un `trade_set` (`amount` al azar). Cada nivel de profesión apunta a un solo `trade_set` fijado en `VillagerProfession` (código): para sumar ofertas sin perder las vanilla hace falta el mixin `VillagerTradesMixin` (TAIL de `Villager.updateTrades`, invoker de `AbstractVillager.addOffersFromTradeSet`). Para el errante basta añadir al tag `minecraft:wandering_trader/common`. Ver `registry/ModTrades`.
- Aldeanos que cultivan: tags `minecraft:villager_plantable_seeds` (plantan `BlockItem` en tierra de cultivo) y `villager_picks_up`; cosechan cualquier `CropBlock` maduro.
- Comida de animales: tags `minecraft:chicken_food`, `pig_food`, `fox_food`.
- Datagen: los componentes de los ítems no están enlazados (`item.components()` falla); y `Map.of` cambia de orden en cada ejecución (usar orden fijo para que el JSON no cambie).
- Servidor dedicado en pruebas: `context.worldBuilder().createServer()` + `server.connect()`. Corre en `build/run/clientGameTest` y **exige el EULA**. Angel lo aceptó (28/11/2026): `accept_minecraft_eula=true` en `gradle.properties` → `-Dcosechaviva.acceptEula` → el test escribe `eula.txt` (la carpeta se limpia en cada ejecución). Con `false`, se salta.
- Tags `c:` nuevos necesitan traducción `tag.item.c.<ruta con puntos>` o Fabric avisa en el log; `runClientGameTest` lleva `missingTagTranslationWarning=VERBOSE` para listar los que falten.
- Código fuente de referencia: descompilar `~/.gradle/caches/fabric-loom/26.3/minecraft-merged.jar` con Vineflower (`~/.gradle/caches/modules-2/.../vineflower-1.12.0.jar`).

## Arte
- `tools/textures/generate.py` (Pillow), determinista. En este PC: `UV_SYSTEM_CERTS=1 uv run --no-project --python ~/AppData/Roaming/uv/python/cpython-3.14.8-windows-x86_64-none/python.exe --with pillow python tools/textures/generate.py` (sin `UV_SYSTEM_CERTS` falla el TLS por Avast). PNG retocadas a mano: añadirlas a `KEEP`.

## Pruebas
- `./gradlew runClientGameTest`: `Phase1ClientGameTest` (plantar con el ítem y no en suelo incorrecto, crecer con `random_tick_speed`, polvo de hueso, rangos de drops, cosecha y no-daño del arbusto de fresas, compostaje) y capturas `cosecha-*`.
- `Phase2ClientGameTest`: plantar, crecer (arroz lejos del agua no crece), maíz (polvo de hueso por arriba, tope de piedra, romper por arriba suelta una vez), drops, semillas del pasto (3000 tiradas), cada feature silvestre y su presencia en los biomas, y un recorrido por 7 biomas reales generando chunks para encontrar cada cultivo silvestre. Capturas `fase2-*`.
- `Phase3ClientGameTest`: cada receta del mod se fabrica/cocina con muestras de sus ingredientes, recipientes devueltos (20 recetas comprobadas a mano), avance de desbloqueo de cada receta y desbloqueo en vivo, valores de hambre/saturación de la tabla y efectos, pizza y pastel por rebanadas. Capturas `fase3-*`.
- `Phase4ClientGameTest`: granjero aprendiz (2 vanilla + 2 semillas, 12 veces; novato sin semillas), 40 comerciantes errantes, 400 cofres de cada aldea, comida de animales (y una gallina en celo con semillas de tomate), tags `c:`, un aldeano granjero real que cosecha y replanta tomates, y un servidor dedicado con un cliente conectado (captura `fase4-servidor-dedicado`).
- **Sprites v2** (29/11/2026): `tools/textures/sprites.py` (motor: cuadrículas de 16x16 caracteres → materiales con rampas de 5 tonos y sombreado automático, luz arriba-izquierda), `sprites_items.py` (los 49 ítems) y `sprites_crops.py` (todas las etapas de cultivos; las intermedias se derivan de la planta adulta con `cut`/`overlay`). `generate.py` los llama al final y pisan lo generado antes (respetan `KEEP`); pizza y pastel en bloque siguen saliendo de `phase3.py`. Para retocar un sprite, editar su cuadrícula.
- Arte de la fase 3 en `tools/textures/phase3.py` (lo importa y llama `generate.py`; se ejecuta igual, con el mismo comando).
