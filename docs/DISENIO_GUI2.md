# Diseño de Interfaz Gráfica — Yu-Gi-Oh! Tactics (`800x600`)

## 1. Decisiones Técnicas y Estéticas

* **Motor gráfico:** LibGDX `1.14.2` en Java 21 (integrado en Maven, conectado exclusivamente a la capa `org.ayed.aplicacion` / `ServicioPartida`).
* **Resolución virtual:** `800x600` (relación de aspecto 4:3 retro), `FitViewport`, con escalado de texturas `Nearest` para conservar píxeles nítidos sin suavizado.
* **Identidad visual (estilo *Yu-Gi-Oh! Forbidden Memories*):**
  * Paneles y ventanas en azul pizarra con marcos tallados en piedra egipcia (`NinePatch` en LibGDX), manteniendo el mismo lenguaje visual en barras y paneles laterales para que no parezcan dos juegos pegados.
  * Tipografía bitmap pixelada de alto contraste y efectos de sonido/sprites extraídos del juego original.
* **Tablero y bandos:**
  * Vista 2D cenital sobre una tablilla dorada con textura de piedra más lavada/mate (evitando amarillos metálicos saturados) y relieve/escarabajo decorativo únicamente en el borde o friso inferior, sin invadir las filas jugables.
  * Líneas de grilla finas, oscuras y de bajo contraste para que las 64 casillas y los marcos de bando destaquen al instante.
  * **Bando claro:** Bordes azules/celestes en unidades aliadas y bordes rojizos/bordó en unidades enemigas.
* **Combate y animaciones:**
  * Las fichas se deslizan entre casillas y los proyectiles, cortes o curaciones se disparan sobre el casillero objetivo.
  * Mini barras de vida y maná sobre las fichas y números flotantes de daño, curación o escudo.
* **Controles:** Selección por dos clics (clic en origen + clic en destino) para mover, desplegar, comprar y equipar objetos.
* **Fusiones:** Automáticas en la lógica; cualquier indicador visual de *"con una compra sube"* queda diferido para más adelante.
* **Flujo de pantallas (3 pantallas):**
  1. **Menú Inicial:** Título, *Nueva Partida* (elección de 2 componentes iniciales) y *Cargar Partida*.
  2. **Arena Principal:** Pantalla única de preparación y combate automático.
  3. **Fin de Partida:** Pantalla de *Victoria* (combate 10 completado) o *Derrota*, con regreso al menú.

## 2. Distribución Espacial de la Arena Principal (`800x600`)

```text
+-----------------------------------------------------------------------------+ 0 px
|  BARRA SUPERIOR (40 px alto): Oro | Nivel / Combate X/10 | Velocidad/Pausa |
+------------------+---------------------------------------+------------------+ 40 px
|                  |                                       |                  |
|  PANEL IZQ       |            TABLERO 8x8                |  PANEL DER       |
|  (180 px ancho)  |          (384 x 384 px)               |  (180 px ancho)  |
|                  |       [Casillas de 48x48 px]          |                  |
|  Sinergias       |     - Tablilla dorada c/ grilla       |  Inspector       |
|  activas         |       de bajo contraste y relieve     |  (carta ampliada |
|  (ícono + nombre |     - 4 filas arriba: Enemigos        |   + stats)       |
|   + contador)    |     - 4 filas abajo: Aliados          |  + Inventario    |
|                  |       (ficha, bando, ★, PV/maná)      |  + Botones       |
+------------------+---------------------------------------+------------------+ 424 px
|  ZONA INFERIOR (176 px alto, y: 424-600, ~390 px por mitad c/ NinePatch):  |
|  [ Banca: 8 slots compactos (izq) ]   |   [ Tienda: 5 slots (der) o Log ]   |
+-----------------------------------------------------------------------------+ 600 px
0 px             180 px                                  620 px             800 px
```

*(Quedan `28 px` de margen/aire a cada lado del tablero central para que los marcos de piedra no se encimen).*

* **Barra superior (`40 px` alto):** Oro, nivel/combate `X/10` y controles de velocidad/estado (`1x`/`2x`/pausa).
* **Panel izquierdo (`180 px` ancho, `y: 40–424`):** Sinergias activas (`TIPO` y `ESTRELLA_GUARDIANA`) con ícono, nombre y contador.
* **Tablero central `8x8` (`384x384 px`, `y: 40–424`):** Casillas de `48x48 px` exactos (4 filas superiores para enemigos, 4 inferiores para aliados) sobre piedra dorada mate con friso/escarabajo en el borde inferior.
* **Panel derecho (`180 px` ancho, `y: 40–424`):** Inspector de unidad/carta seleccionada (ficha ampliada + estadísticas completas), inventario de componentes/objetos y botones (`Refrescar`, `Iniciar Combate`, `Guardar`).
* **Zona inferior (`176 px` alto, `y: 424–600`):**
  * **En Preparación:** **Banca con 8 slots** a la izquierda y **Tienda con 5 slots** a la derecha (opción B: cartas compactas y legibles, sin forzar el ancho de `48 px` del tablero ni texto largo).
  * **En Combate:** La mitad derecha (donde estaba la tienda) pasa a log/cuadro de diálogo de combate en tiempo real.

## 3. Contenido por Formato de Carta y Niveles de Lectura

| Formato / Zona | Presentación | Información visible |
| :--- | :--- | :--- |
| **Tablero (`48x48 px`)** | Ficha cuadrada | Retrato cuadrado, marco de bando (azul/celeste aliado, rojo/bordó enemigo), ícono de Estrella Guardiana, estrellas (`1★–3★`) y barras de PV/maná. |
| **Banca (8) y Tienda (5)** | Cartas compactas | Arte/marco reconocible, costo en oro (solo tienda), nivel de estrellas (`★`) y 1–2 íconos clave (ej. `ESTRELLA_GUARDIANA` o `TIPO`); texto largo y desglose en el inspector. |
| **Inspector (panel derecho)** | Carta/ficha ampliada | Arte ampliado, nombre, `TIPO`, `ESTRELLA_GUARDIANA`, PV, ATK, DEF/rango/cadencia, habilidad y objetos equipados. |

### 3 niveles de lectura
* **Siempre visible (en banca/tienda):** Costo en oro (solo tienda), estrellas (`★`), arte reconocible y 1–2 íconos clave.
* **Al seleccionar / hover (inspector):** Estadísticas base (`PV`, `ATK`, velocidad/rango), sinergias que aporta (`TIPO` y `ESTRELLA_GUARDIANA`), descripción corta de la habilidad y objetos equipados.
* **Solo en combate (sobre la ficha):** Barra de vida, barra de maná y números flotantes de daño, curación o escudo.

## 4. Hoja de Ruta de Implementación (4 Hitos)

1. **Hito 1 — Esqueleto LibGDX (`800x600`):** Configurar dependencia en `pom.xml`, abrir ventana virtual `800x600` con `FitViewport` y dibujar las zonas y casillas `48x48` leyendo `servicioPartida.obtenerEstado()`.
2. **Hito 2 — Preparación jugable (con medidas finales):** Dibujar banca (8 slots), tienda (5 slots), sinergias e inspector con las proporciones del diagrama y conectar los clics (origen → destino) a `ServicioPartida`.
3. **Hito 3 — Combate animado:** Consumir los eventos estructurados de combate para deslizar fichas entre casillas, lanzar proyectiles/cortes/curaciones sobre el objetivo, actualizar barras de vida/maná, mostrar números flotantes y alimentar el log inferior.
4. **Hito 4 — Arte y sonido de *Forbidden Memories*:** Reemplazar contenedores por `NinePatch` de piedra egipcia, tablilla dorada mate con grilla de bajo contraste, tipografía pixelada, retratos PNG, íconos de Estrellas Guardianas y efectos de sonido.