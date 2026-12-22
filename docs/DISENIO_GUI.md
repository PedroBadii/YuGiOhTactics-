# Diseño de Interfaz Gráfica — Yu-Gi-Oh! Tactics (`800x600`)

## 1. Decisiones Técnicas y Estéticas

* **Motor gráfico:** LibGDX en Java 21 (integrado en Maven, conectado exclusivamente a la capa `org.ayed.aplicacion` / `ServicioPartida`).
* **Resolución virtual:** `800x600` (relación de aspecto 4:3 retro), con escalado de texturas `Nearest` para conservar píxeles nítidos sin suavizado.
* **Fondos Start y menú:** `Start.jpeg` y `Menu.jpeg` son de `1152x864` (4:3), por lo que conservan la proporción de la resolución virtual; se escalan sin estirar ni recortar.
* **Identidad visual (estilo *Yu-Gi-Oh! Forbidden Memories*):**
    * Paneles y ventanas con fondo azul oscuro y marcos tallados en piedra egipcia (implementados con `NinePatch` en LibGDX para no deformar esquinas).
    * Tipografía bitmap pixelada de alto contraste y efectos de sonido/sprites extraídos del juego original.
* **Representación de campeones:**
    * **Tienda y Banca:** Cartas rectangulares completas (retrato, nombre, costo, estrellas `1★/2★/3★`, Estrella Guardiana y estadísticas clave).
    * **Tablero 8x8:** Fichas cuadradas (retrato del monstruo, ícono de Estrella Guardiana, barra de vida y maná, y marco diferenciado por bando: azul/celeste para aliados, rojo/bordó para enemigos).
* **Controles:** Selección por dos clics (clic en origen + clic en destino) para mover, desplegar, comprar y equipar objetos.
* **Flujo de pantallas:**
    1. **Start:** Muestra `docs/Sprites/Start.jpeg` y reproduce `docs/Musica/Start.mp3`. Al presionar Enter o activar Start con clic/toque, avanza al menú sin reiniciar ni detener la música.
    2. **Menú Principal:** Muestra `docs/Sprites/Menu.jpeg` con las opciones *Nueva Partida* y *Cargar Partida*. La misma reproducción de `Start.mp3` continúa desde la pantalla Start.
    3. **Nueva Partida:** Permite elegir los dos componentes iniciales y luego pasa a la arena en preparación. *Cargar Partida* pasa directamente a la preparación guardada.
    4. **Arena Principal:** Pantalla única de preparación y combate automático.
    5. **Fin de Partida:** Pantalla de *Victoria* (combate 10 completado) o *Derrota*, con regreso al menú.

* **Música:** `Start.mp3` se reproduce desde la pantalla Start y continúa sin interrupción durante el menú principal. La reproducción debe sobrevivir al cambio de pantalla; las pantallas no deben reiniciarla ni detenerla al cambiar. Al elegir una partida nueva, la interfaz cambia a la música de selección de componentes y luego a la de preparación. Al cargar una partida, cambia directamente a la música de preparación.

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

* **Tablero central (`384x384 px`):** Casillas de `48x48 px` exactos (tamaño ideal para el retrato cuadrado, borde de facción, ícono de Estrella Guardiana y barras de vida/maná). Durante el combate, las fichas se interpolan suavemente entre casillas al moverse y disparan sprites de efecto encima del objetivo al atacar o usar habilidad.
* **Panel Izquierdo (`180x384 px`):** Lista de sinergias activas (`TIPO` y `ESTRELLA_GUARDIANA`) con ícono, nombre completo legible y progreso (`2/3`).
* **Panel Derecho (`180x384 px`):**
    * Mitad superior: **Inspector** con la carta ampliada y estadísticas completas (PV, daño, rango, cadencia, habilidad y objetos equipados) de la unidad o carta seleccionada.
    * Mitad inferior: **Inventario** de componentes/objetos + botones con marco egipcio (`Refrescar`, `Iniciar Combate`, `Guardar`).
* **Zona Inferior (`800x176 px`):**
    * **En Preparación:** Izquierda para la **Banca** y derecha para la **Tienda**, con espacio suficiente (`176 px` de alto) para cartas rectangulares con marco egipcio, retrato, nombre, costo y stats básicos.
    * **En Combate:** La mitad derecha (donde estaba la tienda) se convierte en el **cuadro de diálogo de piedra egipcia** mostrando los eventos del combate en tiempo real.
