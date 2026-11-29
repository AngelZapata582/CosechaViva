# Cosecha Viva — Especificación para Claude Code

Mod de comida para **Minecraft Java 26.3** con **Fabric**. Agrega cultivos nuevos, ingredientes y muchas recetas, sin romper el estilo vanilla.

> **Instrucciones para Claude Code:** lee este documento completo antes de escribir código. Trabaja por fases (sección 9) y no avances a la siguiente fase hasta que la anterior compile, arranque con `runClient` y cumpla su checklist. Si algo de la API de Fabric/Minecraft 26.3 no coincide con lo que asumes, **verifica en la documentación oficial de Fabric (docs.fabricmc.net) y en el código de Minecraft 26.3** en vez de adivinar. Toma como referencia la configuración de Gradle de los otros mods del autor (GoddessDuel, Backrooms, PuebloVivo) para usar las mismas versiones de Loom, Fabric Loader y Fabric API.

---

## 1. Datos del proyecto

| Campo | Valor |
|---|---|
| Nombre | Cosecha Viva |
| modid | `cosechaviva` |
| Paquete | `com.bigdragon.cosechaviva` |
| Minecraft | 26.3 (Java) |
| Loader | Fabric (Fabric API obligatoria) |
| Idiomas | `es_mx` (principal) y `en_us` |
| Lado | Cliente + servidor (debe funcionar en un servidor dedicado para jugar con amigos) |

## 2. Objetivos de diseño

1. **Sentirse vanilla:** texturas 16×16 estilo Minecraft, mecánicas parecidas a las del trigo, zanahoria y bayas dulces.
2. **Dar razones para cocinar:** las comidas elaboradas llenan más y dan más saturación que los ingredientes crudos; algunas dan efectos cortos.
3. **Basado en datos:** recetas, loot tables, tags, modelos y traducciones se generan con la **Fabric Data Generation API** (no escribir los JSON a mano salvo que no se pueda).
4. **Compatible:** usar tags convencionales `c:` (`c:crops`, `c:seeds`, `c:foods`, etc.) para que otros mods puedan usar los ingredientes.

## 3. Cultivos nuevos

Todos se plantan en tierra de cultivo (farmland), crecen con luz ≥ 9, aceptan polvo de hueso y se pueden compostar.

| Cultivo | Semilla / cómo se planta | Etapas | Cosecha (madura) | Notas |
|---|---|---|---|---|
| Tomate | Semillas de tomate | 8 (0–7) | 1–3 tomates + 0–2 semillas | — |
| Maíz | Granos de maíz | 8, **2 bloques de alto** | 1–2 mazorcas + 0–2 granos | Ver 3.1 |
| Chile | Semillas de chile | 8 | 1–3 chiles + 0–1 semilla | Crece 20 % más rápido en biomas cálidos (opcional, fase 4) |
| Arroz | Semillas de arroz | 8 | 1–2 arroz + 0–2 semillas | Necesita agua a ≤ 2 bloques (no solo hidratada a 4) — si complica, dejarlo como cultivo normal |
| Cebolla | La propia cebolla (como la papa) | 4 | 1–3 cebollas | Planta directa como zanahoria/papa |
| Lechuga | Semillas de lechuga | 4 | 1 lechuga + 0–2 semillas | Crece rápido |
| Frijol | Frijoles (se plantan directamente) | 8 | 2–4 frijoles | — |
| **Arbusto de fresas** | Fresas | 4 (como bayas dulces) | 1–3 fresas | Se planta en pasto/tierra, se cosecha con clic derecho sin romperlo, **no** daña al pasar (a diferencia de las bayas dulces) |

### 3.1 Maíz de 2 bloques
- Etapas 0–3: solo el bloque inferior.
- Etapas 4–7: aparece un bloque superior (usar una propiedad `half=lower/upper` como las plantas altas vanilla).
- Romper cualquiera de las dos mitades rompe la planta completa y suelta el loot una sola vez.
- El polvo de hueso sobre cualquiera de las mitades hace crecer la planta.
- Si esta mecánica da muchos problemas en la fase 1, implementar el maíz primero como cultivo de un bloque y dejar el de 2 bloques para la fase 4, anotándolo en el README.

### 3.2 Cómo conseguir las semillas
- **Cultivos silvestres:** parches pequeños (3–6 plantas maduras) que generan en el mundo, como decoración de worldgen (feature + placed feature + modificación de biomas con la Biome Modification API de Fabric):
  - Tomate y chile: sabana, desierto (cerca de agua), jungla.
  - Maíz y frijol: llanuras, sabana.
  - Arroz: pantano, bordes de ríos.
  - Cebolla y lechuga: llanuras, bosque.
  - Fresas: bosque, bosque de flores, taiga.
- **Pasto:** romper pasto alto tiene una probabilidad baja (≈ 2 % por tipo) de soltar semillas de tomate, lechuga, chile o arroz (modificar la loot table del pasto con `LootTableEvents.MODIFY`).
- **Comercio:** el aldeano granjero vende 2 semillas al azar del mod en nivel aprendiz; el comerciante errante puede ofrecer fresas o granos de maíz.
- **Cofres:** probabilidad pequeña de semillas en cofres de aldea.

## 4. Ingredientes intermedios

| Ítem | Cómo se obtiene | ¿Se come? |
|---|---|---|
| Masa de maíz | Sin forma: 2 mazorcas + 1 botella de agua (devuelve la botella vacía) | No |
| Tortilla | Horno/ahumador/fogata: masa de maíz | Sí (poco) |
| Hoja de maíz | Sin forma: 1 mazorca → 1 hoja de maíz + 1 grano de maíz | No |
| Queso | Sin forma: 1 cubeta de leche → 3 quesos (devuelve la cubeta) | Sí |
| Masa de harina | Sin forma: 3 trigo + 1 botella de agua | No |
| Salsa roja | Sin forma: tomate + chile + cebolla + tazón | Sí (tazón) |
| Arroz cocido | Sin forma: 2 arroz + tazón + botella de agua → tazón de arroz cocido | Sí |
| Frijoles cocidos | Sin forma: 3 frijoles + tazón + botella de agua | Sí |
| Carne asada picada | Sin forma: 1 filete cocido → 2 carne picada | Sí |

> Todas las recetas que usan botella de agua o cubeta deben **devolver el recipiente** (remainder). Verificar cómo se definen remainders en 26.3; si la receta sin forma no lo permite con datos, usar una receta personalizada mínima.

## 5. Comidas

`Hambre` = puntos de hambre (2 = un muslo completo). `Sat.` = modificador de saturación (vanilla: pan 0.6, filete 0.8). Las comidas en tazón devuelven el tazón; las de botella devuelven la botella.

### 5.1 Crudos / simples
| Comida | Receta | Hambre | Sat. | Extra |
|---|---|---|---|---|
| Tomate | Cosecha | 2 | 0.3 | — |
| Chile | Cosecha | 1 | 0.1 | Se come rápido; 3 s de Náusea si se come con la barra llena (broma) — opcional |
| Mazorca | Cosecha | 2 | 0.3 | — |
| Elote asado | Horno/ahumador/fogata: mazorca | 5 | 0.6 | — |
| Palomitas | Horno: granos de maíz (×4 en receta sin forma con tazón) | 3 | 0.3 | Se come rápido |
| Cebolla | Cosecha | 1 | 0.2 | — |
| Lechuga | Cosecha | 1 | 0.3 | — |
| Fresa | Cosecha | 2 | 0.2 | Se come rápido |
| Tomate asado | Horno/fogata: tomate | 3 | 0.5 | — |

### 5.2 Cocina mexicana
| Comida | Receta (sin forma salvo que se indique) | Hambre | Sat. | Extra |
|---|---|---|---|---|
| Taco de asada | tortilla + carne picada + cebolla + salsa roja | 8 | 0.8 | Devuelve el tazón de la salsa |
| Taco de pollo | tortilla + pollo cocido + lechuga + tomate | 7 | 0.8 | — |
| Quesadilla | Fogata/horno: tortilla + queso (primero receta sin forma "quesadilla cruda", luego se cocina) | 6 | 0.7 | — |
| Tamal | Horno/ahumador: "tamal crudo" (hoja de maíz + masa de maíz + carne picada) | 9 | 0.8 | — |
| Pozole | maíz + cerdo cocido + chile + cebolla + tazón + botella de agua | 10 | 0.9 | Regeneración I por 5 s |
| Chile relleno | Horno: chile + queso + huevo (receta "chile relleno crudo") | 6 | 0.7 | Resistencia al fuego 10 s |
| Frijoles con arroz | arroz cocido + frijoles cocidos (devuelve 1 tazón) | 9 | 0.8 | — |
| Agua de fresa | 3 fresas + azúcar + botella de agua | 3 | 0.3 | Velocidad I por 10 s; es bebida (animación de beber) |

### 5.3 Otras cocinas
| Comida | Receta | Hambre | Sat. | Extra |
|---|---|---|---|---|
| Ensalada | lechuga + tomate + cebolla + tazón | 6 | 0.6 | Elimina Hambre (efecto) |
| Sopa de tomate | 3 tomates + cebolla + tazón | 7 | 0.6 | — |
| Hamburguesa | pan + filete cocido + lechuga + tomate + queso | 11 | 0.9 | — |
| Sándwich de pollo | pan + pollo cocido + lechuga | 8 | 0.7 | — |
| Pizza (bloque) | Horno: "pizza cruda" (con forma: masa de harina + tomate ×2 + queso ×2 + champiñón) | — | — | Bloque que se come por rebanadas como el pastel: 6 rebanadas de 3 hambre / 0.5 |
| Onigiri | arroz cocido + alga seca | 5 | 0.6 | Devuelve el tazón |
| Sushi | arroz cocido + alga seca + salmón crudo (→ 3 sushis) | 4 c/u | 0.6 | Se come rápido |
| Arroz con pollo | arroz cocido + pollo cocido + cebolla | 10 | 0.8 | — |
| Mermelada de fresa | 4 fresas + azúcar + botella de vidrio | 4 | 0.3 | Bebida |
| Pan con mermelada | pan + mermelada (devuelve la botella) | 8 | 0.6 | — |
| Pastel de fresa (bloque) | Con forma, como el pastel vanilla pero con fresas en la fila de arriba | — | — | 7 rebanadas de 3 hambre / 0.2; al comer la última rebanada, 3 s de Absorción I |

Todas las recetas deben desbloquearse en el libro de recetas al conseguir el ingrediente principal (advancements de receta generados por datagen).

## 6. Pestaña creativa e integración

- Pestaña propia "Cosecha Viva" con ícono de tomate: primero semillas, luego cosechas, ingredientes y comidas.
- Además, agregar los ítems a las pestañas vanilla correspondientes ("Comida y bebida", "Naturales").
- **Compostaje:** semillas 30 %, cosechas 65 %, comidas simples 85 %, comidas elaboradas 100 % (registro de compostables de Fabric).
- **Animales:** las gallinas aceptan las semillas nuevas para reproducirse y seguir al jugador (tag de comida de gallina); los cerdos aceptan mazorcas y tomates; los zorros pueden comer fresas.
- **Aldeanos granjeros:** que puedan recoger y plantar los cultivos nuevos *si la API de 26.3 lo permite sin mixins frágiles*; si no, dejarlo fuera y anotarlo.
- **Tags `c:`:** registrar cada cosecha en `c:crops/<nombre>`, semillas en `c:seeds/<nombre>`, comidas en `c:foods`.

## 7. Texturas y modelos

- Claude Code **genera todas las texturas** con un script de Python (Pillow) en `tools/textures/`, en pixel art 16×16 con una paleta limitada estilo vanilla (contorno oscuro, 3–4 tonos por color, sin antialiasing).
- Cultivos: una textura por etapa de crecimiento, modelo `crop` (o `cross` para el arbusto de fresas).
- Maíz: texturas para mitad inferior y superior en las etapas altas.
- Pizza y pastel de fresa: modelos de bloque con las rebanadas, igual que el pastel vanilla.
- El script debe poder volver a correrse para regenerar las texturas; el autor puede reemplazar cualquier PNG a mano después.
- Usar el formato de definiciones de modelos de ítem vigente en 26.3 (carpeta `assets/<modid>/items/`); verificarlo antes de generar.

## 8. Estructura de código sugerida

```
com.bigdragon.cosechaviva
├── CosechaViva.java            // ModInitializer: registra todo
├── CosechaVivaClient.java      // ClientModInitializer: render layers (cutout) de cultivos
├── registry/
│   ├── ModBlocks.java
│   ├── ModItems.java
│   ├── ModFoods.java           // FoodProperties / consumibles en un solo lugar
│   ├── ModCreativeTabs.java
│   └── ModWorldgen.java        // parches silvestres + Biome Modification
├── block/
│   ├── TallCornBlock.java
│   ├── StrawberryBushBlock.java
│   ├── RiceCropBlock.java
│   └── SliceableFoodBlock.java // base común para pizza y pastel de fresa
├── event/
│   ├── LootModifiers.java      // pasto, cofres de aldea
│   └── VillagerTrades.java
└── datagen/
    ├── CosechaVivaDataGenerator.java
    ├── ModRecipeProvider.java
    ├── ModBlockLootProvider.java
    ├── ModModelProvider.java
    ├── ModLanguageProvider.java  // es_mx y en_us
    └── ModTagProviders.java
```

Los valores de hambre/saturación/efectos de la sección 5 deben quedar en **un solo archivo** (`ModFoods.java`) para poder balancearlos fácilmente.

## 9. Fases

### Fase 1 — Base y primeros cultivos
- Proyecto Fabric 26.3 que compila, con datagen configurado.
- Tomate, cebolla, lechuga y arbusto de fresas completos (bloque, semilla, cosecha, loot, texturas, traducciones).
- Pestaña creativa.
- **Checklist:** se pueden plantar, crecen, aceptan polvo de hueso, sueltan lo correcto, se compostan.

### Fase 2 — Resto de cultivos
- Maíz (2 bloques), chile, arroz, frijol.
- Parches silvestres en worldgen y semillas desde el pasto.
- **Checklist:** en un mundo nuevo se encuentran parches de cada cultivo en sus biomas.

### Fase 3 — Comidas y recetas
- Todos los ingredientes intermedios (sección 4) y comidas (sección 5) con sus recetas, efectos y recipientes devueltos.
- Pizza y pastel de fresa como bloques por rebanadas.
- Desbloqueo en el libro de recetas.
- **Checklist:** cada receta aparece en el libro, se puede fabricar y devuelve el recipiente correcto; cada comida da los valores de la tabla.

### Fase 4 — Integración y pulido
- Comercio de aldeanos y comerciante errante, loot de cofres, comida de animales, tags `c:`.
- Opcionales: bonificación de clima para el chile, aldeanos que plantan los cultivos nuevos.
- README con la lista de recetas.
- **Checklist:** probado en servidor dedicado (`runServer`) con un cliente conectado, sin errores en el log.

## 10. Reglas generales
- No usar mixins si existe un evento o API de Fabric para lo mismo.
- Todos los textos visibles deben tener traducción `es_mx` y `en_us` (nada de claves sin traducir).
- Al terminar cada fase: hacer commit con un mensaje descriptivo y actualizar una sección "Estado" en el README.
- Si una mecánica de este documento resulta demasiado complicada o frágil en 26.3, implementar la versión simple, anotarlo en el README y seguir adelante en vez de bloquearse.
