# Diseño de Interfaz Gráfica — Yu-Gi-Oh! Tactics (`800x600`)

## 1. Decisiones Técnicas y Estéticas

* **Motor gráfico:** LibGDX en Java 21 (integrado en Maven, conectado exclusivamente a la capa `org.ayed.aplicacion` / `ServicioPartida`).
* **Resolución virtual:** `800x600` (relación de aspecto 4:3 retro), con escalado de texturas `Nearest` para conservar píxeles nítidos sin suavizado.
* **Identidad visual (estilo *Yu-Gi-Oh! Forbidden Memories*):**
    * Paneles y ventanas con fondo azul oscuro y marcos tallados en piedra egipcia (implementados con `NinePatch` en LibGDX para no deformar esquinas).
    * Tipografía bitmap pixelada de alto contraste y efectos de sonido/sprites extraídos del juego original.
* **Representación de campeones:**
    * **Tienda y Banca:** Cartas rectangulares completas (retrato, nombre, costo, estrellas `1★/2★/3★`, Estrella Guardiana y estadísticas clave).
    * **Tablero 8x8:** Fichas cuadradas (retrato del monstruo, ícono de Estrella Guardiana, barra de vida y maná, y marco diferenciado por bando: azul/celeste para aliados, rojo/bordó para enemigos).
* **Controles:** Selección por dos clics (clic en origen + clic en destino) para mover, desplegar, comprar y equipar objetos.
* **Flujo de pantallas (3 pantallas):**
    1. **Menú Inicial:** Título, *Nueva Partida* (elección de 2 componentes iniciales) y *Cargar Partida*.
    2. **Arena Principal:** Pantalla única de preparación y combate automático.
    3. **Fin de Partida:** Pantalla de *Victoria* (combate 10 completado) o *Derrota*, con regreso al menú.

## 2. Distribución Espacial de la Arena Principal (`800x600`)

```text
+-----------------------------------------------------------------------------+ 0 px
|  BARRA SUPERIOR (40 px alto): Oro | Nivel / Combate X/10 | Velocidad 1x/2x  |
+------------------+---------------------------------------+------------------+ 40 px
|                  |                                       |                  |
|  PANEL IZQ       |            TABLERO 8x8                |  PANEL DER       |
|  (180 px ancho)  |          (384 x 384 px)               |  (180 px ancho)  |
|                  |       [Casillas de 48x48 px]          |                  |
|  Sinergias       |     - 4 filas arriba: Enemigos        |  Inspector de    |
|  activas         |     - 4 filas abajo: Aliados          |  carta/unidad    |
|  (ícono + nombre |                                       |  + Inventario    |
|   + contador)    |                                       |  + Botones       |
+------------------+---------------------------------------+------------------+ 424 px
|  ZONA INFERIOR (176 px alto):                                               |
|  [ Banca (izquierda, ~390 px) ]      |   [ Tienda o Log combate (~390 px) ] |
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
