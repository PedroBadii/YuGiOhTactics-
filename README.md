1# TP - AYED Tactics

<p align="center">
   <img src="Banner.png" alt="TP-2c2026"><br>
</p>

## Alumno

- BADII, PEDRO KATÚ

## Entregables

1. [Video de demostración del programa](https://www.enlaceaca.com/)

## Ejecución

Se puede compilar y ejecutar el programa con un solo código:

``
./YuGiOhTactics.bash
``

## El juego

## Fase de Preparación 

Es un autobattler estilo TFT con temática de YuGiOh!.
Todo comienza en la fase de preparacion, en la que se puede:

``1 Comprar``\
``2 Refrescar (2 oro)``\
``3 Vender  ``\
``4 Desplegar  ``\
``5 Replegar``\
``6 Combinar componentes  ``\
``7 Equipar objeto  ``\
``8 Desequipar objeto``\
``9 Combatir  ``\
``10 Ver sinergias  ``\
``11 Guardar partida  ``\
``12 Cargar partida``\
``

## Fase de batalla

Luego de preparado la batalle y seleccionado ``9 Combatir`` la batalla ocurre automáticamente. Se podrá observar:\

- El movimiento de los campeones por el tablero. Esto se lleva a cabo mediante 

## Archivos de configuración

Los archivos están en `src/main/resources/config/` y usan `;` como separador.
Los nombres de estadísticas, rarezas, rasgos y habilidades son identificadores
del programa; no deben incluir espacios.

- `campeones.csv`:
  `nombre;abreviatura;rareza;vida;danio;rango;cadencia;manaMaximo;manaPorAtaque`.
  La abreviatura es un identificador visual único de cuatro caracteres alfanuméricos
  en mayúscula; se puede personalizar y aparece en los tableros. Si hay varias copias
  desplegadas, las posteriores reciben un sufijo numérico para distinguirlas. La cadencia
  es un entero positivo que indica ciclos entre acciones.
- `componentes.csv`: `nombre;estadistica;bonificacion`.
- `combinaciones.csv`: `componente1;componente2;objetoResultante`. El par no está
  ordenado; deben aparecer una vez los 15 pares posibles de los cinco componentes,
  incluidos los pares de un componente consigo mismo.
- `asignaciones_campeones.csv`: una fila por campeón con
  `campeon;estrellaGuardiana;tipo;habilidad`. Los identificadores de rasgos
  corresponden a `sinergias.csv`; debe existir una fila para cada campeón del catálogo.
- `sinergias.csv`: una fila por umbral, con
  `id;nombre;categoria;estadistica;cantidadMinima;bonificacion;ventajaContra`.
  `categoria` es `TIPO` o `ESTRELLA_GUARDIANA`; `ventajaContra` se usa para la
  relación de debilidad entre estrellas guardianas y queda vacío para los tipos.
  Los umbrales de cada identificador deben estar en orden creciente y compartir
  el resto de sus datos.
- `parametros_habilidades.csv`: una fila por habilidad parametrizada y rareza,
  con `habilidad;rareza;parametro1;parametro2`. Los parámetros son enteros y su
  significado depende del identificador de habilidad: `DANIO_DIRECTO` usa daño;
  `CURACION_PROPIA` y `CURACION_ALIADO`, curación; `DRENAJE`, daño y curación;
  `ONDA_EXPANSIVA`, daño; `AUMENTO_MANA_ALIADOS`, maná; y `EJECUCION`, el
  porcentaje de vida para ejecutar. `INTERRUPCION` y `MANIFESTACION_EXODIA` no
  tienen parámetros. Las habilidades sin parámetros no necesitan filas.
- `ejercitos_enemigos.csv`: una fila por campeón que se incorpora, con
  `combate;campeon;fila;columna;estrellas`. `combate` indica desde qué combate
  aparece el campeón; los siguientes lo conservan. Así, el combate 3 incluye las
  incorporaciones de los combates 1, 2 y 3. Se admite una incorporación por
  combate. Las posiciones son índices desde cero y deben ser distintas; las filas
  enemigas pertenecen a la mitad superior del tablero.

Los archivos de asignaciones y parámetros contienen los datos de los campeones.
Los ejércitos enemigos empiezan con una unidad y suman una por combate; todas
empiezan con una estrella y sin objetos.
Los valores actuales de `sinergias.csv` reflejan los definidos en el código.
`CargadorConfiguracion().cargar()` lee los recursos del classpath, construye el
catálogo y valida las referencias y posiciones repetidas; requiere una asignación
para cada campeón. Las pruebas usan archivos completos independientes en
`src/test/resources/config-prueba/`.

`Partida.cargarDesdeArchivos(rng, ciclosMaximos)` carga esta configuración y crea
la tienda, el banco y el tablero del jugador. Tras desplegar aliados usando
`obtenerEjercitoJugador()`, `crearCombate(numero)` combina ese despliegue con el
ejército enemigo configurado y las sinergias cargadas.
La partida comienza con 10 oros.
Para el ciclo de juego, `iniciarCombate()` comienza el nivel actual; `avanzar()`
resuelve un ciclo y `resolverCombate()` lo resuelve hasta el final. Una victoria
otorga la recompensa del nivel (20, 25, 30, 40, 50, 65, 80, 100, 120 o 145 oros);
al ganar o empatar se avanza de nivel y la tienda se actualiza sin costo. Un empate
no da oro y una derrota finaliza la partida. Completar el combate 10 marca la partida
como completada.

### Partidas guardadas

La pantalla de combate ocupa 120 columnas por 30 filas y se actualiza al ocurrir
acciones.

Al iniciar, se puede comenzar una partida nueva (y elegir sus dos componentes
iniciales) o cargar un archivo guardado. Las opciones 10 y 11 guardan y cargan
automáticamente `partidas/partida.save`, relativo al directorio desde donde se
ejecuta el programa. La opción 10 crea la carpeta si hace falta y reemplaza ese
único archivo; la opción 11 informa si todavía no existe. `Partida.guardar(ruta)` y
`Partida.cargar(ruta)` exponen las mismas operaciones desde el modelo; solo se
permiten durante la preparación. El guardado contiene registros separados por
`;`: `ORO`, `NIVEL`, `BANCO`, `TABLERO`, `INVENTARIO` y `RESERVA`. Los campeones
guardan estrellas y objetos; los componentes usan `C,nombre,estadistica,bonificacion`
y los objetos combinados `F,nombre,componente1,componente2`. Al cargar se
restauran las copias de la reserva y se generan nuevas ofertas para la tienda.

---

## Licencia y Propiedad Intelectual

Todo el código producido por los estudiantes debe ser de código abierto bajo la **Licencia MIT**.

**Aviso Legal:** Este proyecto es un trabajo práctico educativo, **no comercial**. Todos los
recursos visuales y los nombres de campeones, rasgos y objetos del juego original son propiedad
intelectual de **Riot Games** y **Konami**, y se utilizan en este repositorio únicamente con fines educativos y
de aprendizaje sobre estructuras de datos y algoritmos. Igual Yu Gi Oh tiene sus juegos re contra hackeados ya.
