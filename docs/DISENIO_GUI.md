# Diseño de Interfaz Gráfica — Yu-Gi-Oh! Tactics (`800x600`)

## 1. Decisiones Técnicas y Estéticas

* **Motor gráfico:** LibGDX `1.14.2` en Java 21 (integrado en Maven, conectado exclusivamente a la capa `org.ayed.aplicacion` / `ServicioPartida`).
* **Resolución virtual:** `800x600` (relación de aspecto 4:3 retro), `FitViewport`, con escalado de texturas `Nearest` para conservar píxeles nítidos sin suavizado.
* **Fondos de inicio:** `Start.jpeg` y `Menu.jpeg` tienen resolución `1152x864` (4:3), compatible con la resolución virtual sin estirar ni recortar.
* **Identidad visual (estilo *Yu-Gi-Oh! Forbidden Memories*):**
  * Paneles y ventanas en azul pizarra con marcos tallados en piedra egipcia (`NinePatch` en LibGDX), manteniendo el mismo lenguaje visual en barras y paneles laterales para que no parezcan dos juegos pegados.
  * Tipografía bitmap pixelada de alto contraste y efectos de sonido/sprites extraídos del juego original.
* **Tablero y bandos:**
  * Vista 2D cenital sobre una plataforma elevada con tablilla dorada y textura de piedra más lavada/mate (evitando amarillos metálicos saturados). Todas las casillas se ven del mismo tamaño: no se aplica reducción por perspectiva.
  * El área visual total de la plataforma es de `384x384 px`; dentro de ella, la grilla jugable ocupa `336x336 px`, con casillas de `42x42 px`. Los `24 px` restantes en cada lado permiten representar los bordes elevados y el friso/escarabajo decorativo inferior, sin invadir las filas jugables.
  * Líneas de grilla finas, oscuras y de bajo contraste para que las 64 casillas y los marcos de bando destaquen al instante.
  * **Bando claro:** Bordes azules/celestes en unidades aliadas y bordes rojizos/bordó en unidades enemigas.
* **Combate y animaciones:**
  * Las fichas se deslizan entre casillas y los proyectiles, cortes o curaciones se disparan sobre el casillero objetivo.
  * Mini barras de vida y maná sobre las fichas y números flotantes de daño, curación o escudo.
* **Controles:** Las acciones se realizan con clics separados: un clic selecciona el elemento y otro clic el destino o la acción. No se mantiene el botón presionado ni se arrastran elementos. El arrastrar y soltar queda diferido hasta que la interfaz funcional esté completa.
* **Fusiones:** Automáticas en la lógica; cualquier indicador visual de *"con una compra sube"* queda diferido para más adelante.
* **Flujo de pantallas:**
  1. **Start:** Muestra `Start.jpeg`. Al presionar Enter o hacer clic/toque, avanza al menú.
  2. **Menú Principal:** Muestra `Menu.jpeg` con *Nueva Partida* y *Cargar Partida*.
  3. **Arena Principal:** Es el fondo persistente durante la partida. Una partida nueva entra a la arena con el fondo oscurecido y un selector superpuesto para elegir los dos componentes iniciales; al terminar la selección queda visible la preparación. Cargar una partida entra directamente a la arena en preparación.
  4. **Fin de Partida:**
     * **Victoria:** Congelar el tablero y reproducir una vez la música de victoria. Si corresponde elegir una recompensa, oscurecer el fondo y mostrar en primer plano botones con la estética del menú. Cuando termine la música y se haya elegido la recompensa, si aplica, limpiar el estado del combate y pasar a la preparación del siguiente nivel.
     * **Derrota:** Mostrar `GameOver.png` y reproducir la música de Game Over. Al presionar Enter, volver al menú principal.
     * **Empate:** Caso raro; queda fuera del alcance inicial.
* **Música:** `Start.mp3` comienza en Start y continúa sin reiniciarse al pasar al menú. Como objetivo futuro, al comenzar una partida nueva se cambia a la música de selección de componentes y luego a la de preparación; al cargar, se cambia directamente a la música de preparación. La música de victoria se reproduce una vez al ganar, y la de Game Over al perder.

## 2. Distribución Espacial de la Arena Principal (`800x600`)

```text
+-----------------------------------------------------------------------------+ 0 px
|  BARRA SUPERIOR (40 px alto): Oro | Nivel / Combate X/10 | Refrescar / Combatir / Guardar |
+------------------+---------------------------------------+------------------+ 40 px
|                  |      PLATAFORMA ELEVADA               |                  |
|  PANEL IZQ       |          (384 x 384 px)               |  PANEL DER       |
|  (180 px ancho)  |      TABLERO 8x8 (336 x 336 px)       |  (180 px ancho)  |
|                  |       [Casillas de 42x42 px]          |                  |
|  Sinergias       |     - Vista cenital, 24 px de borde   |  Inspector       |
|  activas         |       alrededor de la grilla          |  (carta ampliada |
|  (ícono + nombre |     - 4 filas arriba: Enemigos        |   + stats)       |
|   + contador)    |     - 4 filas abajo: Aliados          |                  |
|  Inventario      |       (ficha, bando, ★, PV/maná)      |                  |
+------------------+---------------------------------------+------------------+ 424 px
|  ZONA INFERIOR (176 px alto, y: 424-600; banca 530 px / tienda 270 px):   |
|  [ Banca: 9 slots compactos (izq)        ] [ Tienda: 5 slots (der) o Log ] |
+-----------------------------------------------------------------------------+ 600 px
0 px             180 px                                  620 px             800 px
```

*(Quedan `28 px` de margen/aire a cada lado del tablero central para que los marcos de piedra no se encimen).*

* **Barra superior (`40 px` alto):** Oro y nivel/combate `X/10`, más los controles `Refrescar`, `Combatir` y `Guardar` a la derecha. Los controles de velocidad (`1x`/`2x`) y pausa quedan diferidos; el combate avanza automáticamente a velocidad fija en la primera versión.
* **Panel izquierdo (`180 px` ancho, `y: 40–424`):** Sinergias activas (`TIPO` y `ESTRELLA_GUARDIANA`) con ícono, nombre y contador, más el inventario.
* **Plataforma central (`384x384 px`, `y: 40-424`):** Plataforma elevada vista desde arriba. El tablero `8x8` ocupa `336x336 px`, con casillas uniformes de `42x42 px` (4 filas superiores para enemigos, 4 inferiores para aliados); quedan `24 px` por lado para los bordes de la plataforma y el friso/escarabajo inferior. La decoración no invade las casillas jugables.
* **Panel derecho (`180 px` ancho, `y: 40–424`):** Inspector de la unidad/carta seleccionada (ficha ampliada + estadísticas completas). El inspector cambia al seleccionar con clic, no al mover el cursor.
* **Zona inferior (`176 px` alto, `y: 424–600`):**
  * **En Preparación:** **Banca con 9 slots** a la izquierda, en un panel de `530 px`, y **Tienda con 5 slots** a la derecha, en un panel de `270 px`. La banca recibe más ancho para que sus nueve cartas no invadan la tienda.
  * **En Combate:** Se ocultan los paneles laterales y la zona inferior para ampliar el tablero; no se muestra log de batalla.

## 3. Contenido por Formato de Carta y Niveles de Lectura

| Formato / Zona | Presentación | Información visible |
| :--- | :--- | :--- |
| **Tablero (`42x42 px`)** | Ficha cuadrada | Retrato cuadrado, marco de bando (azul/celeste aliado, rojo/bordó enemigo), ícono de Estrella Guardiana, estrellas (`1★–3★`) y barras de PV/maná. |
| **Banca (9) y Tienda (5)** | Composición y medidas finales pendientes. El prototipo actual usa marcos de `54x124 px` en banca y `50x124 px` en tienda, demasiado altos para el arte que muestran. | Arte, ícono de `ESTRELLA_GUARDIANA`, ícono de `TIPO` y costo. No incluir nombre ni abreviatura, PV ni texto "ORO". El tratamiento de las estrellas propias del campeón en banca queda pendiente. |
| **Inspector (panel derecho)** | Carta/ficha ampliada | Arte ampliado, nombre, `TIPO`, `ESTRELLA_GUARDIANA`, PV, ATK, DEF/rango/cadencia, habilidad y objetos equipados. |

### Decisión pendiente: cartas de banca y tienda

La prioridad visual es el arte; los datos van en una franja compacta, sin nombre del campeón. La estrella guardiana y el tipo se mostrarán con íconos, y el costo debe seguir siendo fácil de leer. No se deben aumentar más los marcos en altura: en el prototipo actual el retrato se dibuja con solo `42 px` de alto dentro de marcos de `124 px`, por lo que queda mucho espacio vacío y el arte no crece.

Para aumentar el arte habrá que replantear el ancho o la cantidad/distribución de cartas visibles, no hacerlas más altas. La composición y las dimensiones definitivas se decidirán al contar con los íconos de tipos. La apariencia de la estrella propia de un campeón en banca (por ejemplo, un cambio de color del borde) queda expresamente diferida y no debe confundirse con el ícono de Estrella Guardiana.

### Asociación de campeones con el arte

* El atlas original `docs/Sprites/Cartas.png` se conserva sin modificar. `docs/Sprites/CartasCoordenadas.png` es solo una guía visual de sus coordenadas.
* El atlas tiene 25 columnas (`0–24`) y 29 filas (`0–28`), numeradas desde cero, con el origen en la esquina superior izquierda. Las coordenadas se escriben como fila y luego columna.
* La asociación se guarda en un archivo propio de presentación, separado de `src/main/resources/config/campeones.csv` y del modelo del juego: `src/main/resources/interfaz/campeones.csv`.
* El archivo ya contiene los 33 campeones. Los nombres coinciden con la primera columna de `config/campeones.csv`; las coordenadas están dentro del atlas y no se repiten.

```csv
nombre;fila;columna
DragonBebe;0;3
```

`CartasMarcos.png` no se utilizará. `PantallaArena` ya carga este mapa y usa las coordenadas para dibujar los retratos en banca y tienda. Los íconos de Estrellas Guardianas están separados, pero su limpieza/normalización está pendiente. Faltan los íconos de `TIPO`; se incorporarán cuando estén disponibles las imágenes de referencia.

### 3 niveles de lectura
* **Siempre visible (en banca/tienda):** Arte, íconos de Estrella Guardiana y tipo, y costo. No mostrar el nombre ni la abreviatura del campeón.
* **Al seleccionar con clic (inspector):** Estadísticas base (`PV`, `ATK`, velocidad/rango), sinergias que aporta (`TIPO` y `ESTRELLA_GUARDIANA`), descripción corta de la habilidad y objetos equipados. Mover el cursor no cambia la selección.
* **Solo en combate (sobre la ficha):** Barra de vida, barra de maná y números flotantes de daño, curación o escudo.

## 4. Hoja de Ruta de Implementación (4 Hitos)

1. **Hito 1 — Base gráfica y arena (`800x600`):** **Implementado parcialmente:** dependencias de LibGDX, ventana con `FitViewport`, pantallas Start y menú, primera vista de arena con sus zonas, plataforma de `384x384 px`, grilla uniforme de `42x42 px` y selector inicial superpuesto. La arena lee el estado proyectado por `ServicioPartida`; la interacción de preparación y los detalles visuales siguen pendientes.
2. **Hito 2 — Preparación jugable y presentación:** Las acciones de banca y tienda ya están conectadas a `ServicioPartida`. Queda rediseñar la composición de las cartas para priorizar el arte y mostrar ícono de Estrella Guardiana, tipo y costo; definir dimensiones después de contar con los íconos de tipos. No incluir el nombre del campeón. El tratamiento de las estrellas propias de campeones en banca queda diferido. Arrastrar y soltar también queda para después.
3. **Hito 3 — Combate animado y cierre de ronda:** **Implementado parcialmente:** el combate avanza automáticamente por ciclos, presenta el tablero ampliado con barras de vida/maná y conecta los resultados de victoria/derrota y la selección de recompensa. No se incluye log de batalla. Quedan pendientes las animaciones de movimiento/ataque, proyectiles y curaciones, números flotantes, música y arte de victoria/derrota. Los controles de velocidad/pausa y el empate quedan diferidos.
4. **Hito 4 — Arte y sonido de *Forbidden Memories*:** Reemplazar contenedores por `NinePatch` de piedra egipcia, tablilla dorada mate con grilla de bajo contraste, tipografía pixelada, retratos PNG, íconos de Estrellas Guardianas y efectos de sonido.