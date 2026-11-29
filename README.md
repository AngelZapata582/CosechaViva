# Cosecha Viva

Mod de comida para **Minecraft Java 26.3** con **Fabric**: cultivos nuevos, ingredientes y recetas al estilo vanilla.
Especificación completa en [docs/ESPECIFICACION.md](docs/ESPECIFICACION.md).

## Estado

| Fase | Contenido | Estado |
|---|---|---|
| 1 | Base, datagen, tomate, cebolla, lechuga, arbusto de fresas, pestaña creativa | **Hecha** |
| 2 | Maíz (2 bloques), chile, arroz, frijol; parches silvestres; semillas del pasto | Pendiente |
| 3 | Ingredientes, comidas y recetas; pizza y pastel de fresa | Pendiente |
| 4 | Aldeanos, comerciante errante, cofres, animales, tags `c:`, servidor dedicado | Pendiente |

### Fase 1
- **Tomate** (8 etapas): maduro suelta 1–3 tomates + 0–2 semillas; sin madurar, 1 semilla.
- **Cebolla** (4 etapas, se planta la propia cebolla): madura suelta 1–3 cebollas.
- **Lechuga** (4 etapas, crece rápido): madura suelta 1 lechuga + 0–2 semillas.
- **Arbusto de fresas** (4 etapas): se planta en pasto/tierra; clic derecho cosecha 1–3 fresas (etapa 3) o 1 (etapa 2)
  y vuelve a la etapa 1. No hace daño ni frena al pasar.
- Todos crecen con luz ≥ 9, aceptan polvo de hueso y se compostan (semillas 30 %, cosechas 65 %).
- Fortuna aumenta las cosechas. Los cultivos están en `minecraft:crops` (abejas) y el arbusto en `minecraft:bee_growables`.
- Pestaña "Cosecha Viva" (ícono: tomate); las semillas también en "Naturales" y las cosechas en "Comida y bebida".

### Decisiones y simplificaciones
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
Llegan en la fase 3.
