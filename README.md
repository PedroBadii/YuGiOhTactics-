1# TP - AYED Tactics

<p align="center">
   <img src="Banner.png" alt="TP-2c2026"><br>
</p>

## Alumno

- BADII, PEDRO KATÚ

## Entregables

1. [Video de demostración del programa](https://drive.google.com/drive/folders/1GIecyZ9Vd8e29cX1tmTkImknTKZsXpiY?usp=sharing)

## Ejecución

Para iniciar la interfaz gráfica:

```bash
./YuGiOhTactics.bash
```

Para iniciar la versión de consola:

```bash
./YuGiOhTactics.bash --consola
```

---

## El juego

## Fase de Preparación 

Es un autobattler estilo TFT con temática de YuGiOh!.
Todo comienza en la fase de preparacion, en la que se puede:

1. Comprar
2. Refrescar (2 oro)
3. Vender
4. Desplegar
5. Replegar
6. Combinar componentes
7. Equipar objeto
8. Desequipar objeto
9. Combatir
10. Ver sinergias
11. Guardar partida
12. Cargar partida

## Fase de batalla

Luego de preparado la batalle y seleccionado ``9 Combatir`` la batalla ocurre automáticamente. Se podrá observar:

- El movimiento de los campeones por el tablero se resuelve de la siguiente manera:                             
  - Se ejecuta un `Recorrido BFS` desde la posición del atacante sobre el grafo de casillas                                                                 
  transitables, para obtener la distancia mínima a cada casilla alcanzable.                                                                             
  - Para cada enemigo vivo, se utiliza la `Distancia Manhattan` y el rango del atacante                                                                     
  para encontrar las casillas desde las que se lo puede atacar. De esas casillas se                                                                     
  elige la que tenga menor distancia `BFS` desde el atacante.                                                                                             
  - Se selecciona como objetivo al enemigo cuya casilla de ataque tenga la menor distancia                                                                
    `BFS`. Si ningún enemigo tiene una casilla alcanzable, se usa la menor `Distancia Manhattan`                                                              
  como criterio de desempate.                                                                                                                           
  - Si el objetivo ya está dentro del rango `Manhattan`, el campeón lo ataca sin moverse.                                                                   
  Si no, reconstruye el camino `BFS` hasta su casilla de ataque y avanza una sola casilla                                                                 
  por turno. Si no hay camino, permanece quieto hasta que se libere el paso

- Se podrá visualizar cada movimiento de campeón en el tablero, además de los logs de las acciones realizadas:
  - Ataques, y su consecuencia en la vida del objetivo
  - Carga de maná por ataque
  - Lanzamiento de Habilidades
  
## Avance del Juego

- Por cada victoria, el jugador obtiene oro y 1 componente.
- No se puede desplegar una cantidad de campeones mayor al nivel del jugador
- El juego se completa al ganar el nivel 10.

---

## Sinergias:

Bonificaciones que se activan al desplegar campeones que compartan `Sinergia`
Se activan al juntar 2/4/6/8/10 campeones distintos con la misma `Sinergia`, a mayor sinergia mayor bonificación. Las sinergias son dos:

## Tipos

Da una bonificación estadística a todo el equipo.

## EstrellaGuardiana

Da una bonificación de ataque cuando un campeón con una `Sinergia` de tipo `EstrellaGuardiana` está activada. Esta bonificación es solo de danio de ataque, y solo se aplica si el atacante tiene ventaja de `EstrellaGuardiana` contra su objetivo.
En pocas palabras, funciona como los tipos débiles/efectivos en Pokemón.

La tabla de eficacia es la siguiente:

`Sol` le gana a `Luna`\
`Luna` le gana a `Venus`\
`Venus` le gana a `Mercurio`\
`Mercurio` le gana a `Sol`

---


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

Al iniciar, se puede comenzar una partida nueva (y elegir sus dos componentes
iniciales) o cargar un archivo guardado. Las opciones **11** (guardar) y **12**
(cargar) usan automáticamente `partidas/partida.save`, relativo al directorio
desde donde se ejecuta el programa. La opción 11 crea la carpeta si hace falta
y reemplaza ese único archivo; la opción 12 informa si todavía no existe.

Los registros se separan con `;`:

| Registro | Formato |
| --- | --- |
| `ORO` | `ORO;<oro>` |
| `NIVEL` | `NIVEL;<nivel>` |
| `BANCO` | `BANCO;<indice>;<campeon>;<estrellas>[;<objeto>...]` |
| `TABLERO` | `TABLERO;<fila>;<columna>;<campeon>;<estrellas>[;<objeto>...]` |
| `INVENTARIO` | `INVENTARIO;<objeto>` |
| `RESERVA` | `RESERVA;<campeon>;<copias>` |

Los objetos usan `,`: `C,nombre,estadistica,bonificacion` para un componente y
`F,nombre,<componente1>,<componente2>` para un objeto fusionado.

---

## Licencia y Propiedad Intelectual

Todo el código producido por los estudiantes debe ser de código abierto bajo la **Licencia MIT**.

**Aviso Legal:** Este proyecto es un trabajo práctico educativo, **no comercial**. Todos los
recursos visuales y los nombres de campeones, rasgos y objetos del juego original son propiedad
intelectual de **Riot Games** y **Konami**, y se utilizan en este repositorio únicamente con fines educativos y
de aprendizaje sobre estructuras de datos y algoritmos. Igual Yu Gi Oh tiene sus juegos re contra hackeados ya.
