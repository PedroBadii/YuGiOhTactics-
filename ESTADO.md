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

## Próximo paso sugerido

Evaluar si el registro de combate en archivo (`RegistroCombateArchivo`) también debe moverse detrás de un puerto de aplicación/persistencia; hoy sigue siendo una salida de presentación y es el único componente de interfaz que maneja rutas y archivos.
