# Prototype (GoF) en la plataforma universitaria

Caso de uso en Java del patrón creacional **Prototype**: abrir los cursos de un nuevo semestre
**copiando una plantilla ya configurada**, sin que el cliente conozca la clase concreta ni ejecute `new` sobre ella.

## 1. Problema y caso de uso

En la plataforma universitaria cada semestre se abren varios grupos del mismo curso (por ejemplo, *Patrones de diseño*).
Un curso tiene mucha configuración: clave, créditos, unidades temáticas, rubros de evaluación que deben sumar 100 % y un horario semanal.

**Problema:** capturar todo eso de cero para cada grupo es repetitivo y propenso a errores, y si el código que abre los cursos
construye cada uno con `new PlantillaCurso(...)` queda acoplado a esa clase y a su configuración.

**Caso de uso (apertura de semestre):** la coordinación configura **una sola vez** la plantilla del curso y la registra con una clave.
Para abrir un grupo, `AperturaSemestre` pide una **copia** por clave y solo cambia lo que es distinto (docente, periodo, aula).
Ajustar un grupo no debe alterar a los demás ni a la plantilla.

## 2. Patrón aplicado

| Rol GoF | Clase en este proyecto | Responsabilidad |
|---|---|---|
| **Prototype** (interfaz) | `nucleo/Prototipo<T>` | Declara el método de copia explícito `clonar()` |
| **ConcretePrototype** | `dominio/PlantillaCurso`, `dominio/Evaluacion`, `dominio/Horario` | Implementan `clonar()` con un constructor de copia privado |
| **Client** | `aplicacion/AperturaSemestre` | Pide copias por clave; nunca usa `new` sobre un curso |
| Administrador de prototipos | `nucleo/RegistroPrototipos<T>` | Guarda modelos configurados y entrega siempre copias nuevas |

Se eligió un método de copia propio (`clonar()` en una interfaz) en lugar de `Cloneable`, porque `Cloneable` no declara `clone()`,
obliga a usar casts y su copia por defecto es superficial.

## 3. Qué se copia en profundidad y qué de forma superficial

`PlantillaCurso` tiene tres niveles de estado: atributos simples, listas y objetos mutables anidados (`PlantillaCurso → Horario → lista de sesiones`).

| Elemento | ¿Mutable? | Tratamiento al clonar | Por qué |
|---|---|---|---|
| `clave`, `nombre`, `docente`, `periodo` (`String`) | No | Se comparte la referencia | Un `String` no cambia; compartirlo es seguro |
| `creditos` (`int`) | No (primitivo) | Se copia el valor | Un primitivo siempre se copia por valor |
| `UnidadTematica` (record) y su lista | El record no; la lista sí | **Lista nueva**, elementos compartidos (**superficial**) | El record es inmutable, pero la lista debe ser propia para poder agregar/quitar unidades |
| `Evaluacion` | Sí (`setPonderacion`) | `clonar()` de cada una (**profunda**) | Si se compartiera, cambiar un porcentaje en la copia cambiaría el original |
| `Horario` | Sí (`agregarSesion`, `cambiarAula`) | `clonar()` (**profunda**) y su lista se copia | Tiene su propia lista mutable |
| `SesionClase` (record) | No | Se comparte (**superficial**) | Es inmutable |

El constructor de copia de `PlantillaCurso` (`dominio/PlantillaCurso.java`) combina ambos tratamientos:

```java
this.unidades.addAll(otra.unidades);              // lista nueva, unidades inmutables compartidas
for (Evaluacion evaluacion : otra.evaluaciones) {
    this.evaluaciones.add(evaluacion.clonar());    // cada evaluación mutable se copia
}
this.horario = otra.horario.clonar();             // horario mutable con lista propia
```

## 4. Cuándo conviene Prototype

**Conviene cuando:**
- Los objetos son largos o costosos de configurar y las variantes solo cambian unos pocos datos (grupos de un mismo curso, plantillas de documentos, formatos).
- El cliente no debe depender de la clase concreta del objeto que necesita.
- Se quiere agregar o cambiar modelos en tiempo de ejecución, solo registrándolos.

**No conviene (o hay que tener cuidado) cuando:**
- Los objetos son simples y un constructor basta: clonar no aporta nada.
- Hay referencias circulares o estructuras muy anidadas: la copia profunda se vuelve difícil de mantener.
- Se agregan atributos mutables y se olvida actualizar el constructor de copia: aparece estado compartido entre copias (los tests de este proyecto están hechos para detectar justo eso).

## 5. Estructura de carpetas

```
.
├── README.md
├── .gitignore
├── src/
│   ├── main/java/universidad/prototipo/
│   │   ├── Demostracion.java              # programa principal ejecutable
│   │   ├── nucleo/                        # el patrón: Prototipo y RegistroPrototipos
│   │   ├── dominio/                       # PlantillaCurso, Evaluacion, Horario, SesionClase, UnidadTematica
│   │   └── aplicacion/                    # AperturaSemestre (cliente / caso de uso)
│   └── test/java/universidad/prototipo/pruebas/
│       ├── PruebasClonacion.java          # clonar mediante la interfaz y conservar valores
│       ├── PruebasIndependenciaDeLaCopia.java   # independencia y estado mutable anidado
│       ├── PruebasRegistroYCliente.java   # registro y cliente desacoplado
│       ├── PruebasAtributosRelevantes.java      # reglas de los atributos del dominio
│       └── marco/                         # mini marco de pruebas propio y EjecutorPruebas (main)
├── scripts/
│   ├── probar.sh / probar.bat             # compila y ejecuta las pruebas
│   └── ejecutar.sh / ejecutar.bat         # compila y ejecuta la demostración
└── docs/
    ├── flujo_agentico.md                  # flujo de trabajo asistido
    ├── infografia_patron.png / .svg       # infografía del patrón
    ├── resultado_pruebas.txt              # salida real de las pruebas
    ├── salida_demostracion.txt            # salida real de la demostración
    └── uml/
        ├── diagrama_clases.puml / .png / .svg      # diagrama de clases (fuente + exportación)
        ├── diagrama_secuencia.puml / .png / .svg   # diagrama de secuencia (fuente + exportación)
        └── mermaid/                                # fuente Mermaid usada para generar las exportaciones
```

## 6. Requisitos

- **JDK 17 o superior** (el código usa `record` y *pattern matching* de `instanceof`). Comprueba con `java -version` y `javac -version`.
- No se necesita Maven, Gradle ni JUnit: las pruebas usan un mini marco propio incluido en `src/test`.
- Linux/macOS: `bash`. Windows: `cmd` o PowerShell.

## 7. Cómo ejecutar

```bash
# Linux / macOS
bash scripts/ejecutar.sh

# Windows
scripts\ejecutar.bat
```

Sin scripts (desde la raíz del repositorio, en Linux/macOS):

```bash
mkdir -p out/main
javac -encoding UTF-8 -d out/main $(find src/main/java -name "*.java")
java -cp out/main universidad.prototipo.Demostracion
```

Salida esperada (`docs/salida_demostracion.txt`):

```text
=== Prototype: apertura de semestre en la plataforma universitaria ===
Curso abierto: ISC-301 - Patrones de diseño | 2027-1 | docente: Dra. Ramírez | unidades: 2 | evaluaciones: [Proyecto (40%), Examen final (40%), Tareas (20%)] | horario: 2 sesiones, 4.0 h/semana
Curso abierto: ISC-301 - Patrones de diseño | 2027-1 | docente: Mtro. Hernández | unidades: 2 | evaluaciones: [Proyecto (40%), Examen final (40%), Tareas (20%)] | horario: 2 sesiones, 4.0 h/semana

--- Después de modificar solo la segunda copia ---
Primera copia   : proyecto = Proyecto (40%), lunes en Aula 12
Segunda copia   : proyecto = Proyecto (50%), lunes en Laboratorio 3
Prototipo origen: proyecto = Proyecto (40%), lunes en Aula 12
¿Se compartieron las unidades inmutables? true
¿Se compartió el objeto Evaluacion mutable? false
```

## 8. Pruebas automatizadas

```bash
# Linux / macOS
bash scripts/probar.sh

# Windows
scripts\probar.bat
```

Sin scripts (desde la raíz, Linux/macOS):

```bash
mkdir -p out/main out/test
javac -encoding UTF-8 -d out/main $(find src/main/java -name "*.java")
javac -encoding UTF-8 -cp out/main -d out/test $(find src/test/java -name "*.java")
java -cp out/main:out/test universidad.prototipo.pruebas.marco.EjecutorPruebas
```

El programa termina con código 0 si todas pasan y 1 si alguna falla. Resultado real (`docs/resultado_pruebas.txt`):

```text
Suite: Clonación mediante la interfaz Prototipo
  [OK]    Las clases del dominio implementan la interfaz Prototipo
  [OK]    Un cliente genérico clona sin conocer la clase concreta
  [OK]    La copia es un objeto distinto al original
  [OK]    La copia conserva los atributos simples
  [OK]    La copia conserva las unidades, evaluaciones y horario
  [OK]    La copia es igual por contenido y tiene el mismo hashCode
  [OK]    Clonar no modifica el prototipo
  [OK]    Se puede clonar una copia (copia de copia) conservando los valores

Suite: Independencia de la copia y estado mutable anidado
  [OK]    Cambiar docente y periodo de la copia no cambia el original
  [OK]    Agregar una unidad a la copia no cambia la lista del original
  [OK]    Agregar una evaluación a la copia no cambia la lista del original
  [OK]    Nivel 1 mutable: cambiar una evaluación de la copia no afecta al original
  [OK]    Nivel 2 mutable: agregar una sesión al horario de la copia no afecta al original
  [OK]    Nivel 2 mutable: cambiar el aula en la copia no cambia el aula del original
  [OK]    Independencia inversa: cambiar el original después de clonar no afecta a la copia
  [OK]    Dos copias del mismo prototipo son independientes entre sí
  [OK]    Copia profunda en objetos mutables y compartición en objetos inmutables
  [OK]    Las vistas de lista no permiten modificar la copia por la puerta de atrás

Suite: Registro de prototipos y cliente desacoplado
  [OK]    El registro entrega una copia nueva en cada solicitud
  [OK]    El registro guarda su propia copia: cambiar el modelo externo no lo altera
  [OK]    Modificar lo que entrega el registro no cambia los pedidos siguientes
  [OK]    El registro rechaza claves inexistentes, duplicadas y valores nulos
  [OK]    El registro funciona con cualquier clase que implemente Prototipo
  [OK]    Las claves del registro se listan en orden alfabético
  [OK]    AperturaSemestre abre cursos copiando la plantilla con periodo y docente
  [OK]    Ajustar un curso abierto no afecta a otros cursos ni a la plantilla registrada
  [OK]    No se abre un curso cuyas evaluaciones no suman 100 %
  [OK]    AperturaSemestre exige un registro

Suite: Comportamiento de los atributos relevantes
  [OK]    La ponderación de una evaluación debe estar entre 0 y 100
  [OK]    Los datos de una unidad temática se validan
  [OK]    Los datos de la plantilla de curso se validan
  [OK]    Las evaluaciones del prototipo y de la copia suman 100 % y validan igual
  [OK]    Buscar una evaluación inexistente falla con un mensaje claro
  [OK]    Una sesión debe terminar después de empezar y tener aula
  [OK]    El horario rechaza sesiones empalmadas, también en la copia
  [OK]    El horario calcula las horas por semana
  [OK]    Cambiar el aula afecta solo a las sesiones de ese día
  [OK]    Una copia modificada deja de ser igual al original (equals por contenido)
  [OK]    toString de la plantilla muestra clave, periodo y docente

Resultado: 39 pruebas, 39 exitosas, 0 fallidas.
```

### Criterios de aceptación y pruebas que los cubren

| Criterio de aceptación | Suite | Pruebas que lo verifican |
|---|---|---|
| Clonar un prototipo configurado mediante interfaz o método de copia explícito | `PruebasClonacion` | Las clases implementan `Prototipo`; un cliente genérico clona sin conocer la clase concreta; el clon es otro objeto |
| La copia conserva los valores requeridos | `PruebasClonacion` | Atributos simples, unidades, evaluaciones y horario iguales; `equals`/`hashCode`; clonar no altera el prototipo; copia de copia |
| Modificar la copia no cambia el original | `PruebasIndependenciaDeLaCopia` | Docente/periodo, unidades, evaluaciones; independencia inversa; dos copias independientes entre sí |
| Maneja el estado mutable anidado | `PruebasIndependenciaDeLaCopia` | Nivel 1 (`Evaluacion`) y nivel 2 (`Horario` con su lista de sesiones); mutables se copian, inmutables se comparten; vistas de solo lectura |
| Cliente no acoplado a la clase concreta | `PruebasRegistroYCliente` | El registro funciona con una clase ajena al dominio; entrega copias nuevas; guarda su propia copia; `AperturaSemestre` abre cursos independientes |
| Comportamiento de los atributos relevantes | `PruebasAtributosRelevantes` | Validaciones, suma de ponderaciones a 100 %, empalme de sesiones, horas por semana, cambio de aula por día, `equals` tras modificar la copia |

**¿Las pruebas realmente detectan una copia mal hecha?** Se comprobó con tres "mutaciones" temporales del código (no incluidas en el repositorio):
compartir las `Evaluacion` entre copias hizo fallar 8 pruebas; compartir el `Horario`, 4; y compartir solo la lista de sesiones del `Horario`, 3.
Con el código correcto pasan las 39.

## 9. UML

Fuentes PlantUML y exportaciones en [`docs/uml/`](docs/uml/).

**Diagrama de clases** (roles del patrón):

![Diagrama de clases](docs/uml/diagrama_clases.png)

**Diagrama de secuencia** (abrir un curso del semestre 2027-1):

![Diagrama de secuencia](docs/uml/diagrama_secuencia.png)

> Nota: las exportaciones PNG/SVG se generaron con Mermaid a partir de una versión equivalente de los diagramas (`docs/uml/mermaid/`).
> Para exportar desde las fuentes `.puml` con PlantUML: `plantuml -tpng docs/uml/*.puml` (o pegarlas en <https://www.plantuml.com/plantuml>).

## 10. Infografía

![Infografía del patrón Prototype](docs/infografia_patron.png)

Archivo: [`docs/infografia_patron.png`](docs/infografia_patron.png) (fuente editable: [`docs/infografia_patron.svg`](docs/infografia_patron.svg)).

## 11. Flujo de trabajo asistido

El proceso de construcción con asistencia de IA, las herramientas usadas y la validación humana están en [`docs/flujo_agentico.md`](docs/flujo_agentico.md).
