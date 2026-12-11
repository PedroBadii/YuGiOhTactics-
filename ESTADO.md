# Estado de trabajo

## Objetivo

Preparar el proyecto para incorporar una interfaz gráfica (libGDX u otra) manteniendo una separación clara entre dominio, aplicación, persistencia y presentación. La consola y una futura GUI deben compartir los mismos casos de uso; el dominio no debe depender de las interfaces.

## Rama y último commit publicado

- Rama actual: `capa-aplicacion`, con seguimiento de `origin/capa-aplicacion`.
- Último commit: `d9311e2 agrega capa de aplicación para partidas`.
- La Fase 5 de persistencia quedó en el commit anterior de la historia: `53f6e4a mueve la persistencia de partidas fuera del dominio`.
- No se hizo commit ni push de los cambios descritos abajo.

## Trabajo actual: paso 1, limitar el acceso de presentación al dominio

Se reemplazó el acceso directo de la presentación a `Partida`, `Ejercito` y `Tablero` por `ServicioPartida` y proyecciones de lectura:

- Nuevos `org.ayed.aplicacion.VistaPartida` y `VistaCombate`, con colecciones inmutables y datos para presentar la partida y el combate.
- `ServicioPartida` arma esas vistas y ya no expone getters públicos para obtener directamente `Partida`, `Ejercito`, `Combate` o `Tablero`. Las elecciones de componentes se solicitan por índice.
- `MenuConsola` y `BienvenidaConsola` reciben el servicio. `RenderizadorCombateConsola` dibuja `VistaCombate`, sin acceder a entidades del dominio.
- `Main` crea el servicio y lo entrega a la presentación.
- `Combate.esAliado(Campeon)` expone al servicio la pertenencia al equipo sin duplicar esa regla.
- Se actualizaron y ampliaron pruebas; `AGENTS.md` describe las proyecciones nuevas.

## Validación realizada

- `mvn -q test`: pasó después de los cambios.
- `git diff --check`: pasó.
- Búsquedas confirmaron que las clases de `org.ayed.interfaz` no importan ni reciben directamente `Partida`, `Ejercito`, `Tablero` o `Combate`.

## Estado del árbol de trabajo

Cambios locales sin commit:

- Modificados: `AGENTS.md`, `src/main/java/org/ayed/Main.java`,
  `src/main/java/org/ayed/aplicacion/ServicioPartida.java`,
  `src/main/java/org/ayed/interfaz/BienvenidaConsola.java`,
  `src/main/java/org/ayed/interfaz/MenuConsola.java`,
  `src/main/java/org/ayed/interfaz/RenderizadorCombateConsola.java`,
  `src/main/java/org/ayed/tft/combate/Combate.java`,
  `src/test/java/org/ayed/aplicacion/ServicioPartidaTest.java`,
  `src/test/java/org/ayed/interfaz/MenuConsolaTest.java` y
  `src/test/java/org/ayed/interfaz/RenderizadorCombateConsolaTest.java`.
- Nuevos: `src/main/java/org/ayed/aplicacion/VistaPartida.java` y
  `src/main/java/org/ayed/aplicacion/VistaCombate.java`.

## Punto de continuación

Antes de cerrar este paso, revisar el diff completo y validar la presentación del combate durante movimiento y derrota de unidades, no solo el caso inicial cubierto por las pruebas existentes. `ServicioPartida.obtenerEventosCombateDesde` todavía entrega eventos tipados del dominio a la interfaz; decidir si se conserva ese contrato compartido o si se proyectan también a tipos de aplicación. Luego ejecutar `mvn -q test` y, si el cambio queda aprobado, hacer commit y push a `capa-aplicacion`.

La consola aún conoce enums, eventos y excepciones del dominio, además de gestionar rutas de guardado. La presentación puede depender del dominio según las reglas actuales; separar los errores y la persistencia de la UI corresponde al siguiente trabajo de arquitectura, no está incluido en este paso.
