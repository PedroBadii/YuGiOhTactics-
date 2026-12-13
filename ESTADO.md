# Estado de trabajo

## Objetivo

Preparar el proyecto para una futura interfaz gráfica, manteniendo una separación clara entre dominio, aplicación, persistencia y presentación. La consola y una GUI deben compartir los mismos casos de uso.

## Rama

- Rama actual: `main`.
- Los recursos de `docs` ya están en el commit `726ae54`.
- Los cambios de esta revisión siguen locales y sin commit.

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

## Validación

- `mvn -q test`: pasó.
- `git diff --check`: pasó.
- Búsqueda en `org.ayed.aplicacion`: no aparecen imports de `org.ayed.persistencia`.

## Estado

Los cambios de preparación para la GUI siguen locales y sin commit.

## Decisión sobre el registro de combate

`RegistroCombateArchivo` queda en `org.ayed.interfaz`: es un registro de texto propio de la consola, no forma parte del estado persistente de la partida ni es un requisito para otras interfaces. Una futura GUI puede no crear estos logs. No se moverá detrás de un puerto común salvo que aparezca la necesidad de compartirlos entre presentaciones.

## Próximo paso

Comenzar la GUI por la pantalla de inicio y su música, y conectar el botón Start con la selección de componentes usando `ServicioPartida`. `Main` puede crear e inyectar el servicio antes de abrir la GUI; las pantallas y la música siguen siendo responsabilidad de presentación.
