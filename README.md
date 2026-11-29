# Cosecha Viva

Mod de comida para **Minecraft Java 26.3** con **Fabric**: cultivos nuevos, ingredientes y recetas al estilo vanilla.
Especificación completa en [docs/ESPECIFICACION.md](docs/ESPECIFICACION.md).

## Estado

| Fase | Contenido | Estado |
|---|---|---|
| 1 | Base, datagen, tomate, cebolla, lechuga, arbusto de fresas, pestaña creativa | **Hecha** |
| 2 | Maíz (2 bloques), chile, arroz, frijol; parches silvestres; semillas del pasto | **Hecha** |
| 3 | Ingredientes, comidas y recetas; pizza y pastel de fresa | **Hecha** |
| 4 | Aldeanos, comerciante errante, cofres, animales, tags `c:`, servidor dedicado | **Hecha** |

### Fase 1
- **Tomate** (8 etapas): maduro suelta 1–3 tomates + 0–2 semillas; sin madurar, 1 semilla.
- **Cebolla** (4 etapas, se planta la propia cebolla): madura suelta 1–3 cebollas.
- **Lechuga** (4 etapas, crece rápido): madura suelta 1 lechuga + 0–2 semillas.
- **Arbusto de fresas** (4 etapas): se planta en pasto/tierra; clic derecho cosecha 1–3 fresas (etapa 3) o 1 (etapa 2)
  y vuelve a la etapa 1. No hace daño ni frena al pasar.
- Todos crecen con luz ≥ 9, aceptan polvo de hueso y se compostan (semillas 30 %, cosechas 65 %).
- Fortuna aumenta las cosechas. Los cultivos están en `minecraft:crops` (abejas) y el arbusto en `minecraft:bee_growables`.
- Pestaña "Cosecha Viva" (ícono: tomate); las semillas también en "Naturales" y las cosechas en "Comida y bebida".

### Fase 2
- **Maíz** (8 etapas, se planta con granos de maíz): de la etapa 4 en adelante tiene 2 bloques de alto. Romper
  cualquiera de las dos mitades rompe la planta y suelta el loot una sola vez (1–2 mazorcas + 0–2 granos). El polvo
  de hueso funciona sobre cualquiera de las mitades. Sin sitio arriba se queda en la etapa 3.
- **Chile** (8 etapas): 1–3 chiles + 0–1 semilla. Se come rápido.
- **Arroz** (8 etapas): 1–2 arroz + 0–2 semillas. Solo crece con agua a 2 bloques o menos (no basta con la tierra
  hidratada desde 4); el polvo de hueso sí funciona sin agua.
- **Frijol** (8 etapas, se plantan los frijoles): 2–4 frijoles.
- **Cultivos silvestres**: parches de plantas maduras al generar el mundo (cada ~24 chunks por cultivo y bioma):
  tomate y chile en sabana y jungla (y en el desierto junto al agua); maíz y frijol en llanuras y sabana; arroz en
  pantano y río (junto al agua); cebolla y lechuga en llanuras y bosque; fresas en bosque, bosque de flores y taiga.
  Las plantas silvestres crecen fuera de la tierra de cultivo (pasto, tierra, arena) y sueltan lo mismo que las
  plantadas.
- **Pasto** (corto o alto): 2 % por tipo de soltar semillas de tomate, lechuga, chile o arroz.

### Fase 3
- 14 ingredientes y 22 comidas (ver "Recetas"), con recipientes devueltos, efectos y desbloqueo en el libro.
- Pizza y pastel de fresa: bloques que se comen por rebanadas con clic derecho, como el pastel. Romperlos no suelta
  nada (como el pastel vanilla).
- Compostaje: ingredientes y comidas simples 85 %, comidas elaboradas 100 %.

### Fase 4
- **Granjero** aprendiz (nivel 2): además de sus 2 ofertas vanilla, vende 2 semillas del mod al azar (1 esmeralda
  por 8 semillas, 6 cebollas u 8 frijoles).
- **Comerciante errante**: puede ofrecer fresas (4) o granos de maíz (6) por 1 esmeralda, entre sus ofertas comunes.
- **Cofres de casas de aldea** (las 5 aldeas): 25 % de traer 1–3 semillas (o cebollas, frijoles, fresas) del mod.
- **Animales**: las gallinas comen las semillas nuevas (crían y te siguen), los cerdos mazorcas y tomates, los
  zorros fresas.
- **Aldeanos granjeros**: recogen las semillas nuevas, cosechan los cultivos maduros y los vuelven a plantar.
- **Chile**: crece un 20 % más rápido en biomas cálidos (temperatura ≥ 0.95: sabana, desierto, jungla, badlands).
- **Tags `c:`**: `c:crops/<cultivo>` y `c:seeds/<cultivo>` (dentro de `c:crops` / `c:seeds`), `c:foods` con todo lo
  comestible y subtags (`foods/fruit`, `foods/vegetable`, `foods/soup`, `foods/edible_when_placed`...), `c:drinks`.
- Probado en un servidor dedicado (el de las pruebas de Fabric) con un cliente conectado: el cliente recibe los
  ítems y recetas del mod y se pueden poner cultivos; sin errores en el log. El EULA de Minecraft, que ese servidor
  exige, se acepta con `accept_minecraft_eula=true` en `gradle.properties` (con `false`, esa parte se salta).
- Los subtags convencionales nuevos (`c:crops/tomato`, `c:seeds/rice`...) tienen nombre en español e inglés.

### Decisiones y simplificaciones
- Un único mixin (`mixin/VillagerTradesMixin`): en 26.3 cada nivel de una profesión usa un solo conjunto de comercios
  fijado en el código y Fabric no tiene API de comercios; sin él, las semillas solo podían mezclarse con las ofertas
  vanilla (y a veces no salir). El resto de la fase 4 son datos, tags y eventos de Fabric.
- Los aldeanos plantan maíz, chile, arroz, etc. pero no el arbusto de fresas (va en pasto, no en tierra de cultivo).
- Los cultivos tienen una propiedad `wild` (silvestre): solo la ponen los parches del mundo; no cambia el aspecto.
- El maíz no está en `minecraft:crops` (las abejas y los aldeanos cambian la edad directamente y no crearían la
  mitad de arriba). Los demás cultivos sí.
- Recetas sin forma propias (`cosechaviva:kitchen`): en 26.3 la botella de agua (una poción) no devuelve la
  botella al fabricar y no hay API de Fabric para cambiarlo. La receta propia devuelve la botella, deja dentro del
  resultado su recipiente (por eso "frijoles con arroz" devuelve un solo tazón) y puede devolver algo extra (el grano
  de la hoja de maíz).
- Palomitas: 4 granos de maíz + tazón dan un "tazón de granos" que se cocina; así el tazón no se duplica.
- Pastel de fresa: la especificación pide "como el pastel vanilla con fresas arriba"; como la mesa es de 3x3, la
  leche queda en la fila de abajo (1 cubeta en vez de 3).
- Ingredientes que se comen (tortilla, queso, salsa, arroz y frijoles cocidos, carne picada): la especificación no
  da números; valores modestos en `ModFoods`.
- La broma opcional del chile (náusea con la barra llena) no se hizo.
- Con tijeras el pasto también puede soltar semillas del mod (la condición "sin tijeras" de 26.3 es un predicado
  de registro y no merecía la complejidad).
- La cosecha con clic derecho del arbusto de fresas está en código (`StrawberryBushBlock`), no en una loot table de
  interacción como la de las bayas dulces vanilla. Romper el arbusto sí usa la loot table generada.
- Las fresas se comen rápido (0,8 s, como el alga seca).

## Comandos
- `./gradlew build` — compila el jar (`build/libs`, versión `0.1.<n.º de commits>`).
- `./gradlew runDatagen` — regenera los JSON en `src/main/generated` (modelos, loot, tags, traducciones). No editarlos a mano.
- `./gradlew runClient` / `runServer` — probar el mod.
- `./gradlew runClientGameTest` — checklist automático de cada fase en un mundo real; capturas en
  `build/run/clientGameTest/screenshots`.
- Texturas: `UV_SYSTEM_CERTS=1 uv run --no-project --python ~/AppData/Roaming/uv/python/cpython-3.14.8-windows-x86_64-none/python.exe --with pillow python tools/textures/generate.py`
  (cualquier PNG se puede reemplazar a mano; añadirla a `KEEP` en el script para que no se pise).

## Recetas
"Sin forma" = cualquier orden en la mesa de trabajo. "Cocinar" = horno, ahumador o fogata. La botella de agua, la
cubeta de leche, la mermelada y los tazones de comida usados como ingrediente devuelven su recipiente. Cada receta
aparece en el libro al conseguir su ingrediente principal.

### Ingredientes
| Resultado | Receta |
|---|---|
| Masa de maíz | Sin forma: 2 mazorcas + botella de agua |
| Tortilla | Cocinar: masa de maíz |
| Hoja de maíz (+1 grano de vuelta) | Sin forma: 1 mazorca |
| 3 quesos | Sin forma: cubeta de leche |
| Masa de harina | Sin forma: 3 trigo + botella de agua |
| Salsa roja | Sin forma: tomate + chile + cebolla + tazón |
| Arroz cocido | Sin forma: 2 arroz + tazón + botella de agua |
| Frijoles cocidos | Sin forma: 3 frijoles + tazón + botella de agua |
| 2 carne asada picada | Sin forma: filete cocido |
| Tazón de granos de maíz | Sin forma: 4 granos de maíz + tazón |
| Quesadilla cruda | Sin forma: tortilla + queso |
| Tamal crudo | Sin forma: hoja de maíz + masa de maíz + carne picada |
| Chile relleno crudo | Sin forma: chile + queso + huevo |
| Pizza cruda | Con forma: `T M T` / `Q D Q` (tomate, champiñón, queso, masa de harina) |

### Comidas
| Comida | Receta | Hambre / sat. | Extra |
|---|---|---|---|
| Elote asado | Cocinar: mazorca | 5 / 0.6 | |
| Palomitas | Cocinar: tazón de granos de maíz | 3 / 0.3 | Rápido; tazón |
| Tomate asado | Cocinar: tomate | 3 / 0.5 | |
| Taco de asada | Sin forma: tortilla + carne picada + cebolla + salsa roja | 8 / 0.8 | Devuelve el tazón |
| Taco de pollo | Sin forma: tortilla + pollo cocido + lechuga + tomate | 7 / 0.8 | |
| Quesadilla | Cocinar: quesadilla cruda | 6 / 0.7 | |
| Tamal | Cocinar: tamal crudo | 9 / 0.8 | |
| Pozole | Sin forma: mazorca + chuleta cocida + chile + cebolla + tazón + botella de agua | 10 / 0.9 | Regeneración I 5 s |
| Chile relleno | Cocinar: chile relleno crudo | 6 / 0.7 | Resistencia al fuego 10 s |
| Frijoles con arroz | Sin forma: arroz cocido + frijoles cocidos | 9 / 0.8 | Devuelve 1 tazón |
| Agua de fresa | Sin forma: 3 fresas + azúcar + botella de agua | 3 / 0.3 | Velocidad I 10 s; bebida |
| Ensalada | Sin forma: lechuga + tomate + cebolla + tazón | 6 / 0.6 | Quita Hambre |
| Sopa de tomate | Sin forma: 3 tomates + cebolla + tazón | 7 / 0.6 | |
| Hamburguesa | Sin forma: pan + filete cocido + lechuga + tomate + queso | 11 / 0.9 | |
| Sándwich de pollo | Sin forma: pan + pollo cocido + lechuga | 8 / 0.7 | |
| Onigiri | Sin forma: arroz cocido + alga seca | 5 / 0.6 | Devuelve el tazón |
| 3 sushis | Sin forma: arroz cocido + alga seca + salmón crudo | 4 / 0.6 c/u | Rápido; devuelve el tazón |
| Arroz con pollo | Sin forma: arroz cocido + pollo cocido + cebolla | 10 / 0.8 | En el tazón del arroz |
| Mermelada de fresa | Sin forma: 4 fresas + azúcar + botella vacía | 4 / 0.3 | Bebida |
| Pan con mermelada | Sin forma: pan + mermelada | 8 / 0.6 | Devuelve la botella |
| Pizza (bloque) | Cocinar: pizza cruda | 6 rebanadas de 3 / 0.5 | |
| Pastel de fresa (bloque) | Con forma: `F F F` / `A H A` / `T L T` (fresa, azúcar, huevo, trigo, leche) | 7 rebanadas de 3 / 0.2 | Última rebanada: Absorción I 3 s |
