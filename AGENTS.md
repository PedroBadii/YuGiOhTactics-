# AGENTS.md - Instrucciones del Repositorio (Yu-Gi-Oh! Tactics)

Este proyecto es un autobattler táctico por turnos en Java 21 inspirado en *Yu-Gi-Oh! Forbidden Memories*. Evolucionó a partir de un trabajo práctico universitario; ya no está sujeto a entregas académicas ni restricciones de cátedra, sino enfocado en mantener una arquitectura limpia, extensible y lista para incorporar una interfaz gráfica (GUI) en el futuro.

## Comandos de compilación y ejecución

- **Compilar:** `mvn compile`
- **Ejecutar pruebas completas:** `mvn test`
- **Ejecutar una clase de test puntual:** `mvn test -Dtest=CombateTest -DfailIfNoSpecifiedTests=false`
- **Ejecutar el juego en consola:** `./YuGiOhTactics.bash` (o `java -cp target/classes org.ayed.Main`)
- Todos los tests de `mvn test` deben pasar tras cualquier cambio o refactorización. No hay plugins de lint configurados en Maven.

## Arquitectura y separación de responsabilidades

- `src/main/java/org/ayed/tda/`: Estructuras de datos y algoritmos propios (`VectorEstatico`, `VectorDinamico`, `Lista`, `Cola`, `ColaPrioridad`, `Diccionario`, `DiccionarioOrdenado`, `Conjunto`, `ConjuntoOrdenado`, `Grafo`, `Matriz`, iteradores, tuplas y excepciones).
- `src/main/java/org/ayed/tft/`: **Dominio / Motor del juego** (`campeon/`, `objeto/`, `tablero/`, `tienda/`, `ejercito/`, `combate/`, `configuracion/`, `rng/`).
- `src/main/java/org/ayed/aplicacion/`: **Capa de aplicación** (`ServicioPartida`, `VistaPartida`, `VistaCombate`). Expone los casos de uso y proyecciones de lectura para que cualquier interfaz los consuma sin depender de agregados mutables del dominio.
- `src/main/java/org/ayed/interfaz/`: **Capa de presentación en consola** (`MenuConsola`, `RenderizadorCombateConsola`, `RegistroCombateArchivo`, `GeneradorAbreviaturas`).
- `src/main/java/org/ayed/persistencia/`: **Persistencia de partidas guardadas** (`PersistenciaPartida`, `PersistenciaEjercito` y sus excepciones). Es la única capa que conoce el formato de archivo.
- `src/test/java/`: Tests unitarios y de integración en JUnit 5.

### Reglas de arquitectura (Objetivo: habilitar futura GUI)
1. **Dependencia unidireccional:** La capa de presentación (`org.ayed.interfaz` o futuras interfaces gráficas) puede depender de `org.ayed.aplicacion` y de `org.ayed.tft`, pero **el dominio (`org.ayed.tft`) nunca debe importar paquetes de interfaz, de aplicación ni de persistencia**.
2. **Dominio agnóstico a la vista:** `org.ayed.tft` no debe contener `System.out`, `System.err`, `Scanner`, códigos ANSI ni formato de texto pensado para consola. Toda información hacia la UI debe viajar como datos o eventos estructurados.
3. **Reglas centralizadas en el dominio:** La UI no debe duplicar constantes de negocio (costos de refresco, máximos de combates, cantidades iniciales) ni recalcular reglas del juego (como sinergias activas, selección de componentes iniciales, recompensas o validación de zona aliada `fila >= filas / 2`).
4. **Casos de uso en la capa de aplicación:** Las interfaces deben ejecutar las acciones de la partida a través de `ServicioPartida` para compartir el mismo flujo entre consola y GUI.
5. **Libertad de refactorización:** Se permite modificar firmas de métodos, crear nuevas clases/enums y reorganizar responsabilidades dentro del dominio para mejorar el diseño, siempre manteniendo los tests en verde y actualizando los tests afectados.

## Convenciones técnicas del proyecto

- **Uso de TDAs propios:** Seguir utilizando las estructuras genéricas de `org.ayed.tda` en el modelo del juego en lugar de reemplazarlas por colecciones estándar de Java (`java.util.*`), salvo donde interoperen con APIs estándar (por ejemplo, streams de I/O).
- **Copias defensivas:** Los constructores de copia deben clonar almacenamiento y estado sin compartir referencias mutables; al copiar un campeón se reinicia su estado de combate (`vidaActual`, `manaActual`) conservando identidad, rareza, estrellas y objetos.
- **Contratos existentes:**
    - `Comparador<T>.comparar(...)` devuelve `-1`, `0` o `1` (`1` indica mayor prioridad en `ColaPrioridad`).
    - `RNG.entero(desde, hasta)` opera sobre el intervalo `[desde, hasta)` y se inyecta (usando `RNGFijo` en tests deterministas).
    - Las estadísticas efectivas escalan vida y daño según estrellas (`1x`, `2x`, `4x`) más bonificaciones de objetos equipados.

## Reglas de estilo de código (Obligatorias)

- **Un único `return` por método:** Todo método o función debe tener un único punto de salida (`return`). Si existen múltiples caminos lógicos, almacenar el resultado en una variable auxiliar y retornarlo al final. Única excepción: métodos recursivos.
- **Encapsulamiento:** Todos los atributos de instancia deben ser `private`.
- **Idioma:** Nombres de clases, métodos, variables, tests y comentarios en español (respetando `PascalCase` y `camelCase` de Java).