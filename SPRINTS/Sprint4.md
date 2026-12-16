# PayClear - Documentación Técnica - SPRINT 3
 
* **Módulo:** Desarrollo de Interfaces (DII)
* **Equipo:** Jesús, José Luis, Guillermo
* **Sprint:** 4 – Reporting y Analítica Visual
* **Fecha de entrega Sprint 4:** 18/12/2026

## Coevaluación
 
| Integrante | Nota (%) |
| :--- | :--- |
| Guillermo Eugui | % |
| Jesús Cabeza | % |
| JoseLuís Segura | % |

| Apartado | Responsable |
| :--- | :--- |
| Scrum Master / Lead Developer | Guillermo Eugui |
| Desarrollador de Lógica y Datos | Guillermo Eugui  |
|Frontend (UI/UX) y Diseño de Informes | Jesús Cabeza |
| QA Tester / Release Manager | JoseLuis Segura |

---
 
### Índice

- [Coevaluación](#coevaluación)
- [4.1.1 Configuración de JasperReports en Ant y `ServicioInformes` base](#411-configuración-de-jasperreports-en-ant-y-servicioinformes-base)
  - [Qué se ha hecho](#qué-se-ha-hecho)
  - [Validación](#validación)
- [4.2.1 Parámetros dinámicos (`P{...}`) y segunda fuente de datos en Java](#421-parámetros-dinámicos-p-y-segunda-fuente-de-datos-en-java)
  - [Parámetros tipados y filtrado seguro (`CE c`, `CE g`)](#parámetros-tipados-y-filtrado-seguro-ce-c-ce-g)
  - [Soporte para segunda fuente de datos (`CE b`)](#soporte-para-segunda-fuente-de-datos-ce-b)
  - [Pruebas unitarias con JUnit 5 y Maven](#pruebas-unitarias-con-junit-5-y-maven)
- [4.3.1 Dataset agregado para el gráfico estadístico en Java](#431-dataset-agregado-para-el-gráfico-estadístico-en-java)
  - [DTO de resumen y agregación sobre gastos filtrados](#dto-de-resumen-y-agregación-sobre-gastos-filtrados)
  - [Parámetros del `subDataset` y control ante 0 resultados](#parámetros-del-subdataset-y-control-ante-0-resultados)
  - [Pruebas unitarias con JUnit 5 y Maven](#pruebas-unitarias-con-junit-5-y-maven-1)


---

 
## 4.1.1 Configuración de JasperReports en Ant y `ServicioInformes` base

- **Responsable:** Guillermo Eugui (`Scrum Master / Backend`)

Antes de ponernos a maquetar el informe definitivo, hemos montado la tubería básica en `PayClear` (NetBeans con Ant) para asegurar que JasperReports `6.21.5` compila y exporta bien sin conflictos de `.jar` ni rutas locales.

### Qué se ha hecho

- **Librerías en Ant:** He metido en `PayClear/lib/jasperreports/` el motor de JasperReports `6.21.5` junto con sus dependencias de PDF y gráficos, enlazando todo en `nbproject/project.properties` con **rutas relativas** para que compile en cualquier ordenador.
- **Recursos portables:** Creo `src/resources/reports/` con una plantilla de prueba (`prueba_pipeline.jrxml`) y su `.jasper` compilado con Jaspersoft Studio `6.21.5`. La carga se hace siempre con `getResourceAsStream()`, sin rutas absolutas (`C:\...`).
- **Servicio de informes (`ServicioInformes.java`):** Creado en `com.payclear.servicio` para cargar `.jasper`/`.jrxml`, conectar listas de PayClear mediante `JRBeanCollectionDataSource` y exportar a PDF. Usa `try-with-resources` para no dejar flujos abiertos y captura `JRException` e `IOException` devolviendo avisos claros a la UI.
- **Ejecución en segundo plano:** Tanto el rellenado como la exportación a PDF se lanzan mediante `EjecutorAsincrono` (`SwingWorker`) para que no se congele Swing.

### Validación

Tras hacer *Clean and Build* en NetBeans, ejecuto la prueba completa (`PruebaInformes`) y compruebo estos tres puntos clave:

1. Carga directa de `/resources/reports/prueba_pipeline.jasper` desde el classpath.
2. Renderizado incrustado en `JRViewer` dentro de un `JDialog`, pintando bien tildes, la `ñ` y el símbolo `€`.
3. Exportación limpia a PDF en segundo plano sin fallos de librerías ni cierres al cerrar el visor.

![Prueba caracteres jaspersoft](img/pdf_jaspersoft.png)

---

## 4.2.1 Parámetros dinámicos (`P{...}`) y segunda fuente de datos en Java 

- **Responsable:** Guillermo Eugui (`Scrum Master / Backend`)

Hasta este punto, `ServicioInformes` generaba el informe volcando siempre el listado completo de gastos del grupo sin aplicar criterios de búsqueda. En esta tarea meto la capa de servicio en Java para aceptar filtros dinámicos desde la interfaz y añadir una segunda fuente de datos real.

### Parámetros tipados y filtrado seguro (`CE c`, `CE g`)

Adapto `ServicioInformes` para construir un `Map<String, Object>` con los parámetros que necesita la plantilla `.jrxml` de JasperReports:

- `P_PARTICIPANTE`
- `P_CATEGORIA`
- `P_ESTADO`
- `P_NOMBRE_GRUPO`

Antes de lanzar el relleno del informe, el servicio normaliza los valores recibidos, si algún filtro llega como `null`, vacío, solo con espacios o con el valor `"Todos"`, se trata como filtro inactivo y no se descarta ningún registro. Así evito cualquier `NullPointerException` en tiempo de ejecución y aseguro que la lista filtrada de gastos enviada al informe coincide exactamente con lo que ha elegido la persona en pantalla.

### Soporte para segunda fuente de datos (`CE b`)

Además de la colección en memoria (`JRBeanCollectionDataSource`) cargada a partir de los objetos de gasto filtrados, he incorporado soporte para **`JsonDataSource`** leyendo directamente el formato JSON de exportación/backup de PayClear.

De esta forma, el motor de informes no depende únicamente del estado vivo de la aplicación en memoria y puede generar reportes a partir de un fichero JSON exportado, validando el funcionamiento con dos fuentes de datos distintas dentro del mismo servicio.

### Pruebas unitarias con JUnit 5 y Maven

Para verificar toda la lógica sin tener que levantar la interfaz Swing en cada cambio, añado una batería de pruebas unitarias con **JUnit 5** en `PayClear/src/test/java/`, ejecutables directamente mediante `mvn test`.

Las pruebas cubren:

- Filtrado individual y combinado sobre los gastos (por participante, categoría y estado).
- Normalización segura cuando los filtros llegan como `null`, cadena vacía `""` o `"Todos"`.
- Comportamiento controlado cuando el filtro devuelve cero resultados.
- Carga correcta tanto desde `JRBeanCollectionDataSource` como desde `JsonDataSource`.

### Integración y coordinación

Los cambios se han integrado mediante Pull Request tras pasar todos los tests de Maven en local. Además, se han compartido con Jesús los nombres exactos de los parámetros (`P_PARTICIPANTE`, `P_CATEGORIA`, `P_ESTADO` y `P_NOMBRE_GRUPO`) y la firma de los métodos del servicio para que pueda conectar los desplegables de Swing y las variables del `.jrxml` en la tarea `[4.2.2]`.

---

## 4.3.1 Dataset agregado para el gráfico estadístico en Java 

- **Responsable:** Guillermo Eugui (`Scrum Master / Backend`)

Si alineo el gráfico de JasperReports directamente con la lista de gastos sin agrupar, el motor acaba pintando barras repetidas por cada movimiento en lugar de mostrar el reparto real del presupuesto. En esta tarea he preparado en Java los datos ya agregados por categoría a partir de la misma lista filtrada que elige el usuario en pantalla, dejando lista la base para el gráfico del informe.

### DTO de resumen y agregación sobre gastos filtrados

He creado el DTO inmutable `ResumenCategoriaDTO` en `com.payclear.modelo` con dos propiedades pensadas para el mapeo directo en el `subDataset` de JasperReports:

- `categoria` (`String`)
- `totalImporte` (`BigDecimal`)

Dentro de `ServicioInformes` puse el método `agruparPorCategoria(List<Expense> gastosFiltrados)`, que trabaja sobre los gastos ya filtrados en `#42`. El método suma los importes por categoría usando `BigDecimal` con precisión de dos decimales (`HALF_UP`), normaliza a `"General"` cualquier categoría nula o vacía y ordena el resultado de mayor a menor importe para que el gráfico se lea mejor.

### Parámetros del `subDataset` y control ante 0 resultados

En `generarInformeFiltrado` llamo a `cargarParametrosGrafico(...)` antes de rellenar la plantilla, meto dos parámetros nuevos en el mapa de JasperReports:

- `P_DS_GRAFICO_CATEGORIAS`: un `JRBeanCollectionDataSource` construido con la lista de `ResumenCategoriaDTO`.
- `P_TIENE_DATOS_GRAFICO`: un `Boolean` que indica si existen datos para pintar el gráfico.

Además, `rellenarConDataSource` inicializa por defecto un `JRBeanCollectionDataSource` vacío (nunca `null`) y `P_TIENE_DATOS_GRAFICO` a `false`. Así, cuando un filtro devuelve cero resultados, el gráfico se oculta de forma segura mediante su expresión de impresión y evitamos errores de división por cero o excepciones internas de JFreeChart.

### Pruebas unitarias con JUnit 5 y Maven

Para validar toda la agregación sin depender de la interfaz Swing ni del `.jrxml`, añado la batería de tests en `src/test/java/com/payclear/servicio/ServicioInformesGraficoTest.java`, ejecutable con `mvn test`.

Las pruebas comprueban:

- La suma acumulada por categoría y el orden descendente de los importes en `ResumenCategoriaDTO`.
- La coherencia de la agregación al encadenarla con `filtrarGastos(...)`.
- La normalización a `"General"` cuando llegan categorías nulas o en blanco.
- El control seguro ante listas vacías o nulas, verificando que `P_DS_GRAFICO_CATEGORIAS` nunca es `null` y que `P_TIENE_DATOS_GRAFICO` toma el valor correcto.

### Integración y coordinación

Con todos los tests pasando en verde en local, Abro Pull Request hacia `main` y le envío a Jesús el contrato exacto para configurar el gráfico en Jaspersoft Studio (`[4.3.2]`): parámetro de dataset `P_DS_GRAFICO_CATEGORIAS` (`JRBeanCollectionDataSource`), bandera de visibilidad `P_TIENE_DATOS_GRAFICO` (`Boolean`) y campos del `subDataset` llamados `categoria` (`String`) y `totalImporte` (`BigDecimal`).
