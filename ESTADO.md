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
- La pantalla Start ya está implementada: muestra `Start.jpeg` y permite avanzar al menú con Enter o haciendo clic.
- La pantalla de menú ya está implementada sobre `Menu.jpeg`, con botones de Nueva Partida y Cargar Partida, animación de entrada, selección con teclado/ratón y mensajes de carga.
- La música iniciada en Start continúa durante la transición al menú. Desde el menú, Nueva Partida avanza a la selección de componentes y Cargar Partida intenta recuperar la partida guardada.

## Validación

- `mvn test`: pasó; 426 tests, sin fallos ni errores.
- `git diff --check`: pasó.
- Búsqueda en `org.ayed.aplicacion`: no aparecen imports de `org.ayed.persistencia`.

## Estado

La GUI ya cuenta con las pantallas Start y menú, conectadas al flujo de nueva partida y carga. La interfaz gráfica y su recorrido completo todavía requieren validación en ejecución.

## Decisión sobre el registro de combate

`RegistroCombateArchivo` queda en `org.ayed.interfaz`: es un registro de texto propio de la consola, no forma parte del estado persistente de la partida ni es un requisito para otras interfaces. Una futura GUI puede no crear estos logs. No se moverá detrás de un puerto común salvo que aparezca la necesidad de compartirlos entre presentaciones.

## Próximo paso

Validar en ejecución el recorrido gráfico desde Start y el menú, y continuar con las pantallas y acciones restantes del flujo de partida. Mantener la música y las pantallas como responsabilidades de presentación, usando `ServicioPartida` para las acciones del juego.
