# Flujo de trabajo asistido (agéntico)

Este documento describe cómo se construyó el proyecto con ayuda de un asistente de IA, qué herramientas intervinieron
y qué debe revisar y confirmar el equipo antes de entregarlo.

## 1. Objetivo

Construir y verificar un caso de uso en Java del patrón **Prototype** (GoF) para la plataforma universitaria
(apertura de semestre copiando plantillas de curso), con pruebas automatizadas, UML, infografía y documentación,
cumpliendo los criterios de aceptación de la actividad.

## 2. Entradas

| Entrada | Descripción |
|---|---|
| Enunciado de la actividad | Caso de uso con Prototype, criterios de aceptación y 7 entregables obligatorios |
| Dominio del proyecto personal | Plataforma universitaria (cursos, evaluaciones, horarios) |
| Restricciones | Código, variables y mensajes en español; carpetas organizadas; código comentado; sin dependencias externas |
| Entorno de trabajo | JDK 21 (sin acceso a internet, por eso no se usó Maven/JUnit) |

## 3. Pasos

| # | Paso | Resultado | Cómo se comprobó |
|---|---|---|---|
| 1 | Traducir los criterios de aceptación a requisitos verificables | Tabla criterio → prueba (README, sección 8) | Revisión de que cada criterio tiene al menos una prueba |
| 2 | Diseñar el dominio con tres niveles de estado (simple, listas, mutable anidado) para que la copia profunda importe | `PlantillaCurso → Evaluacion` y `PlantillaCurso → Horario → lista de sesiones` | Revisión de diseño |
| 3 | Implementar el patrón: interfaz `Prototipo`, constructores de copia, `RegistroPrototipos`, cliente `AperturaSemestre` | Código en `src/main/java` | Compilación con `javac` |
| 4 | Escribir pruebas por criterio de aceptación | 4 suites, 39 pruebas | Ejecución: 39 exitosas, 0 fallidas |
| 5 | **Probar las pruebas** con mutaciones temporales del código (copia superficial a propósito) | Compartir `Evaluacion`: 8 pruebas fallan; compartir `Horario`: 4; compartir su lista: 3 | Ejecución de las suites sobre cada mutación; luego se descartaron las mutaciones |
| 6 | Revisar comentarios | Todas las clases con Javadoc y todos los métodos de varias líneas comentados | Revisión automática (15 archivos) |
| 7 | Dibujar UML (fuente `.puml` y exportación) | `docs/uml/` | Revisión visual de los PNG |
| 8 | Elaborar la infografía con ilustraciones vectoriales (hojas, personas, pantalla, íconos) | `docs/infografia_patron.png` y `.svg` | Revisión visual del PNG; se corrigieron textos desbordados y ilustraciones encimadas |
| 9 | Redactar README y este documento con salidas reales | README con comandos y resultados | Las salidas pegadas son las generadas por los scripts |
| 10 | Verificación final desde una copia limpia del repositorio | Compilar y ejecutar desde cero | Mismo resultado: 39/39 |

## 4. Agentes y herramientas utilizadas

| Agente / herramienta | Para qué se usó |
|---|---|
| Asistente de IA (Claude, de Anthropic) | Proponer el diseño, generar código, pruebas, diagramas, infografía y documentación; ejecutar los comandos de compilación y prueba |
| JDK 21 (`javac`, `java`) | Compilar y ejecutar código, demostración y pruebas |
| Mini marco de pruebas propio (`src/test/.../marco`) | Ejecutar las pruebas sin JUnit y devolver código de salida 0/1 |
| Mermaid CLI (`mmdc`) + Chromium sin interfaz | Exportar los diagramas UML a PNG y SVG |
| Script de Python que genera SVG + Chromium sin interfaz | Generar la infografía en SVG (ilustraciones dibujadas con formas vectoriales, sin fotografías) y exportarla a PNG |
| Scripts `scripts/*.sh` y `scripts/*.bat` | Repetir compilación, pruebas y demostración en cualquier equipo |

## 5. Archivos generados

| Archivo | Contenido |
|---|---|
| `src/main/java/universidad/prototipo/**` | Código del patrón, dominio, caso de uso y demostración |
| `src/test/java/universidad/prototipo/pruebas/**` | 4 suites de pruebas y marco de pruebas |
| `scripts/*` | Compilar, probar y ejecutar |
| `docs/uml/*.puml` | Fuentes PlantUML (clases y secuencia) |
| `docs/uml/*.png`, `docs/uml/*.svg` | Exportaciones de los diagramas |
| `docs/uml/mermaid/*.mmd` | Versión Mermaid equivalente usada para exportar |
| `docs/infografia_patron.png`, `docs/infografia_patron.svg` | Infografía |
| `docs/resultado_pruebas.txt`, `docs/salida_demostracion.txt` | Salidas reales de pruebas y demostración |
| `README.md`, `docs/flujo_agentico.md` | Documentación |

## 6. Límites conocidos del flujo (transparencia)

- **PlantUML no estaba disponible** en el entorno. Los `.puml` están escritos a mano y **no se renderizaron**; los PNG/SVG vienen de la versión Mermaid equivalente.
  Antes de entregar conviene abrir los `.puml` en PlantUML (<https://www.plantuml.com/plantuml>) para confirmar que se ven bien y, si el profesor lo exige, exportar desde ahí.
- **No se usó JUnit** porque no había acceso a internet para descargarlo. Si la materia exige JUnit, las pruebas se pueden migrar casi uno a uno.
- El repositorio **no está subido a ningún servidor Git**: eso lo hace el equipo (ver README del proyecto y pasos de entrega abajo).
- La infografía usa **ilustraciones vectoriales dibujadas**, no fotografías (el entorno no tenía internet para descargar imágenes). Si el equipo quiere fotos o logos propios, se pueden agregar al `.svg` o rehacer en una herramienta de diseño.
- La infografía es una **propuesta base**. La actividad pide que sea elaborada por el equipo: deben revisarla, ajustar textos o diseño y hacerla suya (el `.svg` es editable).

## 7. Validación humana

La IA no puede validar por el equipo. Esta lista debe completarla una persona del equipo antes de entregar.

| ✔ | Verificación humana | Responsable | Fecha |
|---|---|---|---|
| ☐ | Leí el código y puedo explicar cada clase y por qué `Evaluacion` y `Horario` se clonan en profundidad y los records se comparten | | |
| ☐ | Ejecuté `scripts/probar.sh` (o `.bat`) en mi equipo y vi el resultado `39 pruebas, 39 exitosas` | | |
| ☐ | Ejecuté la demostración y entiendo cada línea de su salida | | |
| ☐ | Confirmé que el dominio (apertura de semestre en la plataforma universitaria) corresponde a mi proyecto personal | | |
| ☐ | Abrí los `.puml` en PlantUML y coinciden con las imágenes de `docs/uml/` | | |
| ☐ | Revisé y adapté la infografía como equipo | | |
| ☐ | Leí el README y los comandos funcionan en mi sistema operativo | | |
| ☐ | Subí el repositorio, comprobé en el navegador que se ven README, imágenes y carpetas, y copié la URL a Classroom | | |

Preguntas para defender el trabajo (el profesor puede hacerlas):

1. ¿Qué pasaría si `PlantillaCurso.clonar()` compartiera la lista de evaluaciones? ¿Qué prueba lo detectaría?
2. ¿Por qué `UnidadTematica` se comparte y `Evaluacion` no?
3. ¿Qué papel cumple `RegistroPrototipos` y por qué guarda su propia copia del modelo?
4. ¿Por qué se eligió una interfaz `Prototipo` en lugar de `Cloneable`?
