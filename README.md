1# TP - AYED Tactics

<p align="center">
   <img src="Banner.png" alt="TP-2c2026"><br>
</p>

## Alumno

- APELLIDO, NOMBRE - PADRÓN

## Entregables

1. [Video de demostración del programa](https://www.enlaceaca.com/)

## Configuración del proyecto

El proyecto está configurado usando [Maven](https://maven.apache.org/),
y puede ser compilado, empaquetado y probado fácilmente usando los siguientes comandos:

### Compilar

```
mvn compile
```

### Empaquetar

```
mvn package
```

### Pruebas

```
mvn test
```

Corre las pruebas de **todas** las entregas. Es lo mismo que hace la corrección automática,
así que es esperable que fallen las de las entregas que todavía no encaraste.

### Pruebas de una entrega

Cada suite está etiquetada con la entrega a la que pertenece, así que se pueden correr
por separado:

```
mvn test -Dgroups=entrega1
```

Para correr una entrega junto con las anteriores, que es como se corrige cada una:

```
mvn test -Dgroups=entrega1,entrega2
```

### Pruebas de un solo TDA

Mientras estás implementando algo puntual conviene correr solamente su suite:

```
mvn test -Dtest=ListaTest -DfailIfNoSpecifiedTests=false
```

También se pueden encadenar varias separándolas con comas:

```
mvn test -Dtest=PilaTest,ColaTest -DfailIfNoSpecifiedTests=false
```

Estas son las suites de cada entrega:

| Entrega | Suites |
| :-- | :-- |
| 1 | `VectorEstaticoTest`, `VectorDinamicoTest`, `MatrizTest`, `RarezaTest`, `EstadisticasTest`, `ComponenteTest`, `CampeonTest`, `BancoTest`, `TableroTest`, `CatalogoTest`, `TiendaTest`, `EjercitoTest` |
| 2 | `ListaTest`, `PilaTest`, `ColaTest`, `ColaPrioridadTest`, `DiccionarioOrdenadoTest`, `ConjuntoOrdenadoTest`, `CampeonCombateTest`, `CombinadorTest`, `CombateTest` |
| 3 | `DiccionarioTest`, `ConjuntoTest` |

MVN ## Aclaraciones para el corrector

Si necesitás aclarar o justificar alguna decisión de implementación,
lo podés hacer escribiendo en esta sección del README.

---

## Licencia y Propiedad Intelectual

Todo el código producido por los estudiantes debe ser de código abierto bajo la **Licencia MIT**.

**Aviso Legal:** Este proyecto es un trabajo práctico educativo, **no comercial**. Todos los
recursos visuales y los nombres de campeones, rasgos y objetos del juego original son propiedad
intelectual de **Riot Games** y se utilizan en este repositorio únicamente con fines educativos y
de aprendizaje sobre estructuras de datos y algoritmos.
