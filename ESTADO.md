gh gu# Estado de trabajo

## Objetivo

Preparar el proyecto para una futura interfaz gráfica, manteniendo una separación clara entre dominio, aplicación, persistencia y presentación. La consola y una GUI deben compartir los mismos casos de uso.

## Rama

- Rama actual: `interfaz`.
- La preparación de la capa de aplicación está en el commit `81e299c`.
- La actualización del diseño y `docs/Sprites/Menu.jpeg` siguen pendientes de agregar/commitear.

## Trabajo completado

- La presentación usa `ServicioPartida` y vistas inmutables (`VistaPartida`, `VistaCombate`) en lugar de acceder directamente a agregados mutables.
- El servicio proyecta estados, resultados y eventos a tipos de aplicación, y traduce errores esperables del dominio a códigos de aplicación.
- `RepositorioPartidas` define el puerto de aplicación; `RepositorioPartidasArchivo` encapsula la ruta y las operaciones de archivos de partidas guardadas.
- `MenuConsola` ya no conoce tipos de error/evento del dominio ni maneja rutas o archivos de partidas guardadas.
- `Main` conecta el servicio con el adaptador de persistencia. El registro de combate en texto sigue siendo una responsabilidad de presentación.
- Se ampliaron pruebas para la presentación durante movimiento/derrota, proyección de eventos, traducción de errores y carga/guardado.
- `AGENTS.md` documenta la nueva frontera: la presentación depende de aplicación, no directamente de dominio ni persistencia.
- Se revisaron las operaciones y etapas de `ServicioPartida`: las acciones de preparación y combate están delimitadas, y la aplicación expone estado, resultados y eventos.
- Los errores de archivos ahora se traducen en `RepositorioPartidasArchivo`; `org.ayed.aplicacion` ya no importa clases de `org.ayed.persistencia`.
- Los eventos de aplicación que refieren a campeones incluyen identificadores que corresponden a `VistaCombate.Unidad`; se conservan los nombres para los registros.
- Las vistas de preparación y combate proyectan vida, daño, rango, cadencia y estadísticas de maná efectivas, además de maná actual, habilidad y objetos equipados. En combate se consultan los valores efectivos del dominio, incluidas sus bonificaciones.
- El flujo acordado es `Start` → menú (*Nueva Partida* / *Cargar*) → selección de componentes para partida nueva → preparación.
- `Start.jpeg` y `Menu.jpeg` miden `1152x864` (4:3), proporción compatible con la resolución virtual `800x600`.
- `Start.mp3` comienza en la pantalla Start y continúa sin reiniciarse en el menú principal. Las pantallas no deben detener ni recrear esa reproducción.
- Se agregaron las dependencias de LibGDX 1.14.2 para escritorio: núcleo, backend LWJGL3 y nativos de escritorio.
- `JuegoVentana` inicia la aplicación gráfica con un `FitViewport` virtual de `800x600`, y `LanzadorEscritorio` configura una ventana redimensionable. El `Main` de consola se conserva separado.
- La ventana gráfica inicia con fondo negro; todavía no contiene pantallas ni elementos de interfaz.

## Validación

- `mvn test`: pasó; 426 tests, sin fallos ni errores.
- `git diff --check`: pasó.
- Búsqueda en `org.ayed.aplicacion`: no aparecen imports de `org.ayed.persistencia`.

## Estado

La base para iniciar la GUI está implementada y compila. La imagen `Menu.jpeg` y la actualización de `DISENIO_GUI.md` aún están sin commit.

## Decisión sobre el registro de combate

`RegistroCombateArchivo` queda en `org.ayed.interfaz`: es un registro de texto propio de la consola, no forma parte del estado persistente de la partida ni es un requisito para otras interfaces. Una futura GUI puede no crear estos logs. No se moverá detrás de un puerto común salvo que aparezca la necesidad de compartirlos entre presentaciones.

## Próximo paso

Implementar las pantallas Start y menú usando los fondos existentes, manteniendo una sola reproducción de `Start.mp3` durante la transición. Los botones serán elementos de interfaz, no parte de las imágenes. *Nueva Partida* y *Cargar* se conectarán a `ServicioPartida`; la música y las pantallas seguirán siendo responsabilidad de presentación.
