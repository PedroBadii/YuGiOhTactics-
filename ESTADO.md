# Estado de trabajo

## Objetivo

Preparar el proyecto para una futura interfaz gráfica, manteniendo una separación clara entre dominio, aplicación, persistencia y presentación. La consola y una GUI deben compartir los mismos casos de uso.

## Rama

- Rama actual: `capa-aplicacion`.
- No se creó ningún commit ni se hizo push durante esta continuación.

## Trabajo completado

- La presentación usa `ServicioPartida` y vistas inmutables (`VistaPartida`, `VistaCombate`) en lugar de acceder directamente a agregados mutables.
- El servicio proyecta estados, resultados y eventos a tipos de aplicación, y traduce errores esperables del dominio a códigos de aplicación.
- `RepositorioPartidas` define el puerto de aplicación; `RepositorioPartidasArchivo` encapsula la ruta y las operaciones de archivos de partidas guardadas.
- `MenuConsola` ya no conoce tipos de error/evento del dominio ni maneja rutas o archivos de partidas guardadas.
- `Main` conecta el servicio con el adaptador de persistencia. El registro de combate en texto sigue siendo una responsabilidad de presentación.
- Se ampliaron pruebas para la presentación durante movimiento/derrota, proyección de eventos, traducción de errores y carga/guardado.
- `AGENTS.md` documenta la nueva frontera: la presentación depende de aplicación, no directamente de dominio ni persistencia.

## Validación

- `mvn -q test`: pasó; 419 pruebas en 44 clases, sin fallos, errores ni omisiones.
- `git diff --check`: pasó.
- Búsqueda en `org.ayed.interfaz`: no aparecen imports de `org.ayed.tft` ni de `org.ayed.persistencia`.

## Estado

Los cambios de esta fase siguen locales y sin commit.

## Decisión sobre el registro de combate

`RegistroCombateArchivo` queda en `org.ayed.interfaz`: es un registro de texto propio de la consola, no forma parte del estado persistente de la partida ni es un requisito para otras interfaces. Una futura GUI puede no crear estos logs. No se moverá detrás de un puerto común salvo que aparezca la necesidad de compartirlos entre presentaciones.

## Próximo paso

Revisar los casos de uso expuestos por `ServicioPartida`: comprobar que cubran las acciones necesarias, que respeten las etapas de la partida y que sus contratos de éxito/error sean claros para cualquier interfaz. Añadir o ajustar pruebas focalizadas según los hallazgos. No iniciar todavía el trabajo de GUI.
