# PayClear - Documentación Técnica - SPRINT 4
 
* **Módulo:** Desarrollo de Interfaces (DII)
* **Equipo:** Jesús, José Luis, Guillermo
* **Sprint:** 4 – Reporting y Analítica Visual
* **Fecha de entrega Sprint 4:** 18/12/2026

## Coevaluación
 
| Integrante | Nota (%) |
| :--- | :--- |
| Guillermo Eugui | 90% |
| Jesús Cabeza | 60% |
| JoseLuís Segura | 40% |

| Apartado | Responsable |
| :--- | :--- |
| Scrum Master / Lead Developer | Guillermo Eugui |
| Desarrollador de Lógica y Datos | Guillermo Eugui  |
|Frontend (UI/UX) y Diseño de Informes | Jesús Cabeza |
| QA Tester / Release Manager | JoseLuis Segura |

---
 
## Índice

- [Coevaluación](#coevaluación)
- [Historias de Usuario (DI)](#historias-de-usuario-di)
- [4.1.1 Configuración de JasperReports en Maven y `ServicioInformes` base](#411-configuración-de-jasperreports-en-maven-y-servicioinformes-base)
  - [Qué se ha hecho](#qué-se-ha-hecho)
  - [Validación](#validación)
- [4.1.2 Diseño de la plantilla base `.jrxml` y compilación `.jasper`](#412-diseño-de-la-plantilla-base-jrxml-y-compilación-jasper)
  - [Qué se ha hecho](#qué-se-ha-hecho-1)
  - [Validación](#validación-1)
- [4.1.3 Integración del visor de informes (`JRViewer`) y exportación a PDF](#413-integración-del-visor-de-informes-jrviewer-y-exportación-a-pdf)
  - [Qué se ha hecho](#qué-se-ha-hecho-2)
  - [Validación](#validación-2)
- [4.1.4 QA de portabilidad del informe base](#414-qa-de-portabilidad-del-informe-base)
  - [Equipo de prueba](#equipo-de-prueba)
  - [Resultados](#resultados)
  - [Incidencias](#incidencias)
  - [Conclusión](#conclusión)
- [4.2.1 Parámetros dinámicos (`P{...}`) y segunda fuente de datos en Java](#421-parámetros-dinámicos-p-y-segunda-fuente-de-datos-en-java)
  - [Parámetros tipados y filtrado seguro (`CE c`, `CE g`)](#parámetros-tipados-y-filtrado-seguro-ce-c-ce-g)
  - [Soporte para segunda fuente de datos (`CE b`)](#soporte-para-segunda-fuente-de-datos-ce-b)
  - [Pruebas unitarias con JUnit 5 y Maven](#pruebas-unitarias-con-junit-5-y-maven)
  - [Integración y coordinación](#integración-y-coordinación)
- [4.2.2 Parametrización, variables calculadas y control de estado vacío en informes](#422-parametrización-variables-calculadas-y-control-de-estado-vacío-en-informes)
  - [Qué se ha hecho](#qué-se-ha-hecho-3)
  - [Validación](#validación-3)
- [4.2.3 Auditoría de totales y pruebas de casos límite](#423-auditoría-de-totales-y-pruebas-de-casos-límite)
  - [Equipo y versión probada](#equipo-y-versión-probada)
  - [Combinaciones de filtros y totales](#combinaciones-de-filtros-y-totales)
  - [Casos límite](#casos-límite)
  - [Incidencias](#incidencias-1)
  - [Conclusión](#conclusión-1)
- [4.3.1 Dataset agregado para el gráfico estadístico en Java](#431-dataset-agregado-para-el-gráfico-estadístico-en-java)
  - [DTO de resumen y agregación sobre gastos filtrados](#dto-de-resumen-y-agregación-sobre-gastos-filtrados)
  - [Parámetros del `subDataset` y control ante 0 resultados](#parámetros-del-subdataset-y-control-ante-0-resultados)
  - [Pruebas unitarias con JUnit 5 y Maven](#pruebas-unitarias-con-junit-5-y-maven-1)
  - [Integración y coordinación](#integración-y-coordinación-1)
- [4.3.2 Diseño e integración del gráfico estadístico en la banda `Summary`](#432-diseño-e-integración-del-gráfico-estadístico-en-la-banda-summary)
  - [Qué se ha hecho](#qué-se-ha-hecho-4)
  - [Validación](#validación-4)
- [4.3.3 Validación del gráfico en otro equipo](#433-validación-del-gráfico-en-otro-equipo)
  - [Equipo y versión probada](#equipo-y-versión-probada-1)
  - [Resultados](#resultados-1)
  - [Incidencias](#incidencias-2)
  - [Conclusión](#conclusión-2)
- [Fuentes](#fuentes)

---

## Historias de Usuario (DI)

### HU-4.1 · Informe base portable y exportación a PDF
* **Prioridad MoSCoW:** Must Have
* **Descripción:** Como usuario de PayClear, quiero generar y exportar el estado de cuentas del grupo en PDF desde la propia aplicación, para poder consultarlo o compartirlo en cualquier equipo sin instalar programas ni librerías externas.
* **Escenario positivo:** Al pulsar *Generar informe* o *Exportar a PDF*, la aplicación carga la plantilla `.jasper` empaquetada en el classpath de Maven mediante `SwingWorker`, muestra el informe incrustado en `JRViewer` sin congelar la ventana y genera el PDF con las fuentes DejaVu incrustadas (tildes, `ñ` y `€` correctos).
* **Escenario negativo (Error de escritura / E/S):** Si el archivo PDF de destino está abierto en otro visor o la carpeta no tiene permisos de escritura, `ServicioInformes` lo detecta con `Files.isWritable` y `getCause()` (`FileNotFoundException` / `AccessDeniedException`), muestra un aviso claro al usuario y vuelve a activar los controles sin colgar la aplicación.

---

### HU-4.2 · Filtros dinámicos, totales y doble fuente de datos
* **Prioridad MoSCoW:** Must Have
* **Descripción:** Como usuario, quiero filtrar los gastos por participante, categoría o estado (tanto desde los datos en memoria como desde un respaldo JSON) y ver el resumen de totales, para revisar movimientos concretos sin hacer cuentas a mano.
* **Escenario positivo:** Al seleccionar cualquier combinación de filtros en la interfaz, el servicio normaliza los parámetros `$P{...}`, filtra la fuente de datos activa (`JRBeanCollectionDataSource` o `JsonDataSource`) y JasperReports recalcula en el resumen el número de registros, la suma total y la media (`$V{...}`).
* **Escenario negativo (0 resultados o filtros vacíos):** Si llegan filtros nulos, vacíos o una combinación que no tiene gastos registrados, el servicio evita cualquier `NullPointerException` y JasperReports activa la banda `No Data`, mostrando un aviso informativo con los filtros aplicados en lugar de una hoja en blanco.

---

### HU-4.3 · Gráfico estadístico de gastos por categoría
* **Prioridad MoSCoW:** Should Have
* **Descripción:** Como usuario, quiero ver un gráfico circular con el reparto de gastos por categoría según los filtros que tenga activos, para entender de un vistazo en qué se va el dinero del grupo.
* **Escenario positivo:** Cuando hay gastos filtrados, Java agrupa los importes por categoría usando `BigDecimal` (`HALF_UP`), inyecta `P_DS_GRAFICO_CATEGORIAS` y `P_TIENE_DATOS_GRAFICO = true`, y la banda `Summary` renderiza el gráfico vectorial (JFreeChart) totalmente nítido en el PDF.
* **Escenario negativo (Sin datos o categoría vacía):** Si algún gasto viene sin categoría, se agrupa automáticamente bajo `"GENERAL"`. Si el filtro devuelve cero resultados, se pasa un dataset vacío (nunca `null`) con `P_TIENE_DATOS_GRAFICO = false` para ocultar el gráfico de forma segura y evitar errores en JFreeChart.

---
 
## 4.1.1 Configuración de JasperReports en Maven y `ServicioInformes` base

- **Responsable:** Guillermo Eugui (`Scrum Master / Backend`)

Antes de maquetar el informe definitivo, hemos estructurado el proyecto como un **proyecto multimódulo en Apache Maven** (`PayClear-DI`, con empaquetado `pom` que agrupa los módulos `PayClearComponentes`, `PayClearUI` y `PayClear`) configurado sobre **Java 17** (`maven.compiler.release` en `17`) y codificación `UTF-8`. Sobre esa base se ha montado la tubería de JasperReports `6.21.5` para asegurar que la compilación y exportación a PDF funcionan en cualquier equipo sin arrastrar `.jar` locales ni rutas absolutas.

### Qué se ha hecho

- **Gestión de dependencias en Maven (`PayClear/pom.xml`):** En lugar de gestionar archivos `.jar` manualmente en carpetas locales, se declaran en `PayClear/pom.xml` las dependencias `net.sf.jasperreports:jasperreports:6.21.5` y `net.sf.jasperreports:jasperreports-fonts:6.21.5`, junto con los módulos internos `com.payclear:PayClearComponentes` y `com.payclear:PayClearUI`. Maven descarga y resuelve automáticamente desde Maven Central todas las dependencias transitivas (exportación PDF, JFreeChart para gráficos, soporte JSON y fuentes DejaVu incrustables), evitando conflictos de librerías entre equipos.
  
- **Recursos portables bajo convención Maven (`src/main/resources`):** Las plantillas y archivos de apoyo (`prueba_pipeline.jrxml`, `prueba_pipeline.jasper` y posteriormente `informe_gastos_payclear.jrxml`/`.jasper`) se alojan en `PayClear/src/main/resources/resources/reports/`. Durante la fase de construcción (`mvn compile` / `mvn package`), `maven-resources-plugin` copia estos ficheros a `target/classes` y los empaqueta dentro de `PayClear-1.0-SNAPSHOT.jar`. La carga en Java se realiza siempre desde el classpath mediante `getResourceAsStream("/resources/reports/...")`, sin rutas absolutas (`C:\...`).
  
- **Servicio de informes (`ServicioInformes.java`):** Creado en `PayClear/src/main/java/com/payclear/servicio/` para cargar `.jasper`/`.jrxml`, conectar listas de PayClear mediante `JRBeanCollectionDataSource` y exportar a PDF. Emplea `try-with-resources` para garantizar el cierre de flujos y recorre la cadena de causas (`getCause()`) para capturar `JRException`, `IOException`, `FileNotFoundException` y `AccessDeniedException`, devolviendo avisos claros a la interfaz.
  
- **Ejecución en segundo plano:** Tanto el rellenado del informe como la exportación a PDF se ejecutan mediante `EjecutorAsincrono` (`SwingWorker`) para mantener libre el hilo EDT y evitar que la interfaz Swing se congele.

### Validación

Al tratarse de un proyecto multimódulo Maven, primero se ejecuta *Clean and Build* (`mvn clean install`) sobre el proyecto padre `PayClear-DI` para compilar e instalar `PayClearComponentes` y `PayClearUI` en el repositorio local (`.m2`), y a continuación se compila el módulo `PayClear` con `maven-compiler-plugin:3.13.0` (release 17). Tras la compilación, se validan tres puntos clave:

1. Carga directa de `/resources/reports/prueba_pipeline.jasper` desde el classpath empaquetado por Maven.
2. Renderizado incrustado en `JRViewer` dentro de la aplicación, mostrando correctamente tildes, la `ñ` y el símbolo `€` gracias a `jasperreports-fonts`.
3. Exportación limpia a PDF en segundo plano sin errores de dependencias ni cierres inesperados al cerrar el visor.

![Prueba caracteres jaspersoft](../img/pdf_jaspersoft.png)
---
## 4.1.2 Diseño de la plantilla base `.jrxml` y compilación `.jasper`

- **Responsable:** Jesús Cabeza Carballar (`UI/UX & Diseño de Informes`)

Sobre la estructura multimódulo en Maven y la tubería de **JasperReports 6.21.5** configuradas en la `4.1.1`, en esta tarea he diseñado y compilado la plantilla principal de estado de cuentas y listado de gastos de PayClear, dejándola ubicada dentro de los recursos portables del proyecto para su carga desde Java sin rutas locales.

### Qué se ha hecho

- **Estructura completa por bandas (CE a):** Creada la plantilla `PayClear/src/main/resources/resources/reports/informe_gastos_payclear.jrxml` en **Jaspersoft Studio 6.21.5** utilizando de forma coherente las 6 bandas del informe (`Title`, `Page Header`, `Column Header`, `Detail`, `Summary` y `Page Footer`), dejando reservado el espacio inferior para los totales (`4.2.2`) y el gráfico estadístico (`4.3.2`).
- **Mapeo de campos y edición XML (CE b, CE f, CE g):** Declarados los campos (`$F{title}`, `$F{category}`, `$F{payerName}`, `$F{dateText}`, `$F{settled}`, `$F{amount}`) alineados con los atributos del modelo de datos de PayClear (`JRBeanCollectionDataSource`), ajustando manualmente el `.jrxml` para garantizar alineación exacta entre cabeceras y columnas de detalle.
- **Identidad visual y tipografía portable:** Aplicada la paleta corporativa verde de PayClear (`#1B4332`, `#2D6A4F`, `#E8F5E9`), pie de página con fecha/hora de generación y numeración dinámica (`Página X de Y`), y tipografía **DejaVu Sans** para asegurar la correcta renderización de tildes, la `ñ` y el símbolo `€` tanto en el visor como al exportar a PDF (aprovechando la dependencia `jasperreports-fonts` configurada en `4.1.1`).
- **Compilación y ubicación en recursos:** Compilado el binario `PayClear/src/main/resources/resources/reports/informe_gastos_payclear.jasper` con **0 errores y 0 warnings**, accesible desde el classpath mediante `getResourceAsStream("/resources/reports/informe_gastos_payclear.jasper")`.

### Validación

1. Compilación limpia en **Jaspersoft Studio 6.21.5** sin advertencias de solapamiento ni desbordamiento de texto.
2. Verificación de renderizado de caracteres especiales (`áéíóú`, `ñ`, `€`) y formato numérico monetario (`#,##0.00 €`).
3. Archivos `.jrxml` y `.jasper` versionados en `PayClear/src/main/resources/resources/reports/` e integrados mediante Pull Request hacia `main`.

---

## 4.1.3 Integración del visor de informes (`JRViewer`) y exportación a PDF

- **Responsable:** Jesús Cabeza Carballar (`UI/UX & Diseño de Informes`)

Una vez diseñada y compilada la plantilla `informe_gastos_payclear.jasper` en la `4.1.2`, el siguiente paso ha sido integrarla en la aplicación de escritorio de PayClear para que el usuario pueda previsualizar el informe directamente en pantalla y exportarlo a PDF, dejando listo el flujo completo para la auditoría de portabilidad en otro equipo (`4.1.4`).

### Qué se ha hecho

- **Carga y renderizado desde la aplicación:** Conexión entre la vista de informes (`PanelInformes`) y `ServicioInformes` para cargar la plantilla compilada `.jasper` desde el classpath del proyecto y rellenarla con la fuente de datos correspondiente (`JRBeanCollectionDataSource` / `JsonDataSource`).
- **Ejecución asíncrona sin bloqueos:** Invocación de la generación y exportación en segundo plano mediante `EjecutorAsincrono` (`SwingWorker`) para mantener libre el hilo EDT y evitar que la interfaz Swing se congele.
- **Previsualización integrada (`JRViewer`):** Incrustación del visor `JRViewer` dentro de la propia pantalla de **Informes** (sin abrir ventanas externas) para consultar el documento completo con navegación por páginas, zoom y diseño fiel a la plantilla.
- **Exportación a PDF:** Integración de la exportación del `JasperPrint` generado a archivo `.pdf` mediante `JasperExportManager.exportReportToPdfFile`, respetando la maquetación, la tipografía portable (`DejaVu Sans`) y los saltos de página.

### Validación

1. Previsualización fluida del informe dentro de `PanelInformes` sin congelar la interfaz ni cerrar la aplicación al cambiar de sección.
2. Exportación a PDF mediante selector de archivos verificando que mantiene el diseño, los colores y las fuentes incrustadas.

---

## 4.1.4 QA de portabilidad del informe base

- **Responsable:** José Luis Segura (`QA Tester / Release Manager`)

He probado el informe de gastos en mi portátil, que no es el ordenador de Guillermo ni el de Jesús, para ver si funciona solo con lo que hay en el repositorio, sin instalar nada más. Es la validación cruzada que pide el sprint [1], o sea, una prueba de portabilidad: que el programa funcione en un equipo distinto del que se hizo [2].

### Equipo de prueba

| Dato | Valor |
|---|---|
| Fecha | 13/12/2026 |
| Equipo | Mi portátil (HP 250 G9) |
| Sistema operativo | Windows 11 Pro, pantalla 1920×1080 con la escala de Windows al 125 % |
| JDK | Temurin 17.0.21 |
| NetBeans | Apache NetBeans 30 (con su Maven 3.9.15) |
| Rama y commit probados | `main` · `b74163a` |

### Resultados

| ID | Qué pruebo | Resultado esperado | Resultado |
|---|---|---|---|
| QA-01 | Hacer pull de `main` y abrir el proyecto en NetBeans | Abre sin "Resolve Problems" ni librerías en rojo | OK. Como el proyecto ha pasado de Ant a Maven, hay que cerrar el proyecto viejo y abrir la carpeta `PayClear-DI`. Después abre sin errores |
| QA-02 | Compilar con Java 17 | `BUILD SUCCESS` sin configurar nada fuera del repo | OK. Los tres módulos compilan con Java 17 |
| QA-03 | Buscar rutas absolutas en el código, en los `pom.xml` y en `nbproject` | Ninguna ruta `C:\...` ni `/home/...` | OK. Solo aparecen en `nbproject/private`, que es la configuración de cada ordenador y está en el `.gitignore` |
| QA-04 | Comprobar cómo se carga la plantilla | Todo carga con `getResourceAsStream()` y el `.jasper` está dentro del jar | OK. `informe_gastos_payclear.jasper` va dentro de `PayClear-1.0-SNAPSHOT.jar` |
| QA-05 | Generar el informe con el botón | Sale el indicador de carga y la ventana no se congela | OK. Sale la barra de carga, los botones se desactivan mientras tanto y la ventana sigue respondiendo |
| QA-06 | Ver el informe en `JRViewer` | Está incrustado, las bandas no se solapan y los textos no se cortan | OK. El visor está dentro de la pantalla de Informes y se lee todo bien |
| QA-07 | Cerrar el visor | La aplicación sigue abierta | OK. El visor no abre una ventana aparte: va dentro de la app. Al cambiar de sección y volver, la app sigue funcionando |
| QA-08 | Exportar a PDF y abrirlo en un visor externo | Tildes, eñes y € se ven bien | OK. Lo he guardado con el selector de archivos y en Acrobat se ve todo bien |
| QA-09 | Ver en Acrobat (Propiedades → Fuentes) si las fuentes van incrustadas | Las fuentes salen como "Incrustada" | OK. DejaVuSans y DejaVuSans-Bold salen como "Subconjunto incrustado". También aparece Helvetica sin incrustar, pero no se usa en ningún texto del informe |
| QA-10 | Ejecutar `java -jar` desde la terminal, fuera de NetBeans | La app arranca y el informe se genera igual | Falla. Sale "no hay ningún atributo de manifiesto principal". El jar no dice qué clase arrancar y tampoco lleva dentro las librerías |
| QA-11 | Generar el informe sin datos (participante "Pablo", que no tiene gastos) | Sale un mensaje o el informe sin filas, no una hoja en blanco ni un error | OK. Sale el informe con la cabecera y las columnas, sin filas y sin error |
| QA-12 | Exportar con el PDF abierto en Acrobat | Sale un aviso de error, la app no se congela y los botones se vuelven a activar | OK, con una observación. Sale el aviso, la app no se congela y los botones vuelven a estar activos, pero el mensaje es poco claro |
| QA-13 | Escala al 125 % y al 150 % (y 1366×768) | Ni botones ni textos cortados | OK, con una observación. Al 125 % se ve bien. Al 150 % los botones y el informe se ven bien, pero la ventana es más alta que la pantalla y se corta la parte de abajo del menú. No he probado 1366×768 |

Además he comprobado que los filtros devuelven lo que tienen que devolver: con "José Luis" salen solo sus dos gastos, con "Pendiente" salen solo los gastos pendientes y con "Pablo" no sale ninguno.

Con Java 17 los tres módulos compilan sin errores. En la misma consola se ve el fallo de `java -jar` (QA-10).

![Compilación con Java 17 y prueba de java -jar](../img/QA-02_QA-10_consola.png)

Al pulsar "Generar informe" sale la barra de carga y los botones se desactivan hasta que termina. El informe se genera en segundo plano con un `SwingWorker`, así que el hilo que pinta la ventana queda libre y no se congela [3], [4], [5].

![Barra de carga mientras se genera el informe](../img/QA-05_cargando.png)

El informe se ve dentro de la pantalla de Informes, sin abrir otra ventana, porque se usa `JRViewer`, que es un panel que va dentro de la app [3], [6].

![Informe dentro de la app](../img/QA-06_visor.png)

Con el participante "Pablo", que no tiene gastos, sale el informe con sus columnas y sin filas.

![Informe sin datos](../img/QA-11_sin_datos.png)

Al exportar, el PDF se guarda donde elijo y en Acrobat se ve igual que en la app, con las tildes, la ñ y el €.

![PDF exportado](../img/QA-08_exportado.png)

![PDF abierto en Acrobat](../img/QA-08_pdf_acrobat.png)

En las propiedades del PDF, las fuentes DejaVu salen como incrustadas. Así el PDF se ve igual en cualquier ordenador, aunque no tenga esas fuentes instaladas [7], [8].

![Fuentes del PDF en Acrobat](../img/QA-09_fuentes.png)

Con el PDF abierto en Acrobat, al volver a exportar sale un aviso y, después de cerrarlo, los botones siguen activos.

![Aviso al exportar con el PDF abierto](../img/QA-12_error_pdf_abierto.png)

![Botones activos después del aviso](../img/QA-12_botones_activos.png)

Con la escala al 125 % se ve todo bien. Al 150 % el informe y los botones caben, pero la ventana se sale por abajo.

![Escala al 125 %](../img/QA-13_escala_125.png)

![Escala al 150 %](../img/QA-13_escala_150.png)

### Incidencias

- **QA-10, el jar no arranca fuera de NetBeans:** al pasar el proyecto a Maven, el `pom.xml` de PayClear no indica la clase principal [9], [10] y no mete las librerías (Jasper, FlatLaf…) dentro del jar. Desde NetBeans funciona, pero el jar no se puede repartir tal cual. No bloquea este sprint, pero habrá que arreglarlo antes de preparar el instalador.
- **QA-12, el mensaje de error no es claro:** con el PDF abierto, el aviso pone "Error inesperado al generar el informe: java.io.FileNotFoundException…". Dice "generar" cuando lo que falla es exportar, y enseña el nombre técnico del error. Sería mejor algo como "No se puede guardar el PDF porque está abierto en otro programa. Ciérralo y vuelve a intentarlo."
- **El informe no tiene totales:** muestra la lista de gastos, pero no el total gastado ni cuántos gastos hay. Por eso no he podido comprobar ningún total, y los cálculos y totales son uno de los puntos del RA5.
- **El informe usa los gastos de ejemplo:** la pantalla de Informes carga tres gastos fijos, que son los mismos que salen en Inicio. Cuando la app trabaje con los gastos reales del grupo, habrá que pasárselos al panel de Informes.
- **Escala al 150 %:** la ventana no cabe en la pantalla y se corta la parte de abajo del menú.

### Conclusión

El informe es portable. En mi portátil, con Java 17, compila sin tocar nada fuera del repositorio. La plantilla y el `.jasper` se cargan desde dentro del programa [11], se ve bien en el visor y el PDF sale con tildes, eñes, € y las fuentes incrustadas. Lo que falta es que la app se pueda arrancar con `java -jar` fuera de NetBeans, y hay tres mejoras que dejo apuntadas: el mensaje de error al exportar, los totales del informe y la escala al 150 %.

---

## 4.2.1 Parámetros dinámicos (`P{...}`) y segunda fuente de datos en Java

- **Responsable:** Guillermo Eugui (`Scrum Master / Backend`)

Hasta este punto, `ServicioInformes` generaba el informe volcando siempre el listado completo de gastos del grupo sin aplicar criterios de búsqueda. En esta tarea amplío la capa de servicio en Java para aceptar filtros dinámicos desde la interfaz, mejorar el control de errores de escritura y añadir una segunda fuente de datos real.

### Parámetros tipados y filtrado seguro (`CE c`, `CE g`)

Adapto `ServicioInformes` para construir un `Map<String, Object>` con los parámetros que consume la plantilla `.jrxml` de JasperReports:

- `P_PARTICIPANTE`
- `P_CATEGORIA`
- `P_ESTADO`
- `P_NOMBRE_GRUPO`

Antes de lanzar el relleno del informe, el servicio normaliza los valores recibidos: si algún filtro llega como `null`, vacío, solo con espacios o con el valor `"Todos"`, se trata como filtro inactivo y no se descarta ningún registro. Así se evita cualquier `NullPointerException` en tiempo de ejecución y se garantiza que la lista filtrada enviada al informe coincide con la selección del usuario en pantalla.

Además, `exportarAPdf` valida previamente los permisos de escritura con `Files.isWritable(...)` y `obtenerMensajeControlado` recorre la cadena completa de causas (`getCause()`) para interceptar `FileNotFoundException` y `AccessDeniedException`, mostrando un mensaje claro si el PDF destino es de solo lectura o está abierto en otro programa.

### Soporte para segunda fuente de datos (`CE b`)

Además de la colección en memoria (`JRBeanCollectionDataSource`) construida a partir de los objetos `Expense` filtrados, incorporo soporte para **`JsonDataSource`** (cuyas dependencias de procesamiento JSON gestiona automáticamente Maven junto a JasperReports `6.21.5`), leyendo el formato JSON de exportación/backup de PayClear (`PayClear/src/main/resources/resources/reports/backup_gastos_ejemplo.json` o un fichero externo mediante `Path`).

De esta forma, el motor de informes no depende únicamente del estado vivo de la aplicación en memoria y permite generar reportes desde dos fuentes de datos distintas dentro del mismo servicio.

### Pruebas unitarias con JUnit 5 y Maven

Siguiendo la separación estándar de Maven entre código de producción (`src/main/java`) y código de pruebas (`src/test/java`), en `PayClear/pom.xml` se configura `org.junit.jupiter:junit-jupiter:5.11.4` con `<scope>test</scope>` —evitando que las librerías de testing se empaqueten en el `.jar` final— junto con `maven-surefire-plugin:3.5.2`.

Las pruebas unitarias se implementan en `PayClear/src/test/java/com/payclear/servicio/ServicioInformesTest.java` (eliminando las clases temporales con `main` de `src/main/java`) y se ejecutan de forma automatizada mediante `mvn test`, validando:

- Filtrado individual y combinado sobre los gastos (por participante, categoría y estado).
- Normalización segura cuando los filtros llegan como `null`, cadena vacía `""`, espacios o `"Todos"`.
- Comportamiento controlado cuando el filtro devuelve cero resultados.
- Mensajes controlados ante excepciones envueltas (`FileNotFoundException`, `AccessDeniedException`, `IOException` y `JRException`).

### Integración y coordinación

Los cambios se integran mediante Pull Request tras verificar la ejecución completa en verde con `mvn test` (`Tests run: 7, Failures: 0, Errors: 0`). Se comparten con Jesús los nombres exactos de los parámetros (`P_PARTICIPANTE`, `P_CATEGORIA`, `P_ESTADO` y `P_NOMBRE_GRUPO`) y la firma de los métodos del servicio para conectar los desplegables de Swing y las variables del `.jrxml` en la tarea `[4.2.2]`.

---
## 4.2.2 Parametrización, variables calculadas y control de estado vacío en informes

- **Responsable:** Jesús Cabeza Carballar (`UI/UX & Diseño de Informes`)

Partiendo de los parámetros tipados y la lógica de filtrado seguro definidos por Guillermo en `ServicioInformes` durante la `4.2.1`, en esta tarea he completado la integración dinámica en la plantilla `.jrxml` y en la interfaz Swing (`PanelInformes`), dejando listos los totales y el manejo de resultados vacíos para la auditoría de QA (`4.2.3`).

### Qué se ha hecho

- **Parámetros dinámicos (`$P{...}`):** Declarados los parámetros `P_NOMBRE_GRUPO`, `P_PARTICIPANTE`, `P_CATEGORIA` y `P_ESTADO` en `informe_gastos_payclear.jrxml`. Los valores seleccionados en los `JComboBox` de `PanelInformes` se envían a través de `ServicioInformes` y se muestran en la cabecera del documento (`Title` y `Page Header`) para dejar constancia del contexto filtrado.
- **Variables de agregación y recálculo (`$V{...}`):**
  - *Numeración de filas:* Uso de la variable integrada `$V{REPORT_COUNT}` en la banda `Detail`.
  - *Resumen estadístico (`Summary`):* Creación de tres variables calculadas (`V_TOTAL_GASTOS` con `Count`, `V_SUMA_IMPORTE` con `Sum` y `V_MEDIA_GASTO` con `Average`) que se recalculan automáticamente según el subconjunto de gastos filtrados.
- **Gestión de consultas sin resultados (`NoDataSection`):** Configurada la propiedad `whenNoDataType="NoDataSection"` junto con la banda `<noData>`. Si una combinación de filtros no devuelve registros, el visor y el PDF exportado muestran un aviso claro indicando los filtros activos en lugar de un documento en blanco.
- **Concurrencia y experiencia de usuario en Swing:** Durante la generación en segundo plano (`SwingWorker` vía `EjecutorAsincrono`), `PanelInformes` deshabilita los desplegables y botones mediante `setControlesActivos(false)` y muestra el `JProgressBar`, reactivándolos al finalizar la renderización en `JRViewer` o al producirse un error controlado.

### Validación

1. **Renderizado completo:** Verificación del listado completo, los formatos monetarios (`#,##0.00 €`) y los totales globales.
2. **Filtrado multicriterio:** Comprobación del recálculo dinámico de conteo, suma y media al combinar filtros de participante, categoría y estado.
3. **Estado vacío (`No Data`):** Validación del renderizado de la banda alternativa ante listas vacías o filtros sin coincidencias.
4. **Exportación PDF:** Verificación de la integridad visual y la codificación de caracteres en el archivo `.pdf` exportado (integrado mediante Pull Request `#43` / `#59`).

---

## 4.2.3 Auditoría de totales y pruebas de casos límite

- **Responsable:** José Luis Segura (`QA Tester / Release Manager`)

En el SOW, una de mis tareas como QA es comprobar que los totales y los recuentos del informe son exactos [1]. Para eso he probado en mi portátil la versión del PR #59, que es la que lleva las variables de la 4.2.2 (recuento, suma y media) y la banda de "sin datos". He mirado que los totales cuadren con los gastos y que el informe aguante filtros raros y listas vacías.

Para comparar los totales con algo que no dependa de JasperReports he hecho las cuentas aparte con `BigDecimal`, redondeando al céntimo como se hace con la calculadora. Las pruebas de la interfaz las he hecho a mano en la pantalla de Informes.

### Equipo y versión probada

| Dato | Valor |
|---|---|
| Fecha | 16/12/2026 |
| Equipo | Mi portátil (HP 250 G9), distinto del de Guillermo y el de Jesús |
| Sistema operativo | Windows 11 Pro, 1920×1080 con la escala al 125 % |
| JDK | Temurin 17.0.21 |
| Versión probada | Rama `feature/4.2.2-filtros-variables-nodata` (PR #59), commit `43db59f` |

### Combinaciones de filtros y totales

Para estas pruebas he usado 8 gastos con céntimos (45,00 €, 60,00 €, 25,00 €, 23,45 €, 12,30 €, 17,99 €, 0,10 € y 0,20 €) repartidos entre tres personas, cinco categorías y los dos estados.

| ID | Filtros | Esperado (registros / suma / media) | Informe | Resultado |
|---|---|---|---|---|
| QA-01 | Todos | 8 / 184,04 € / 23,01 € | 8 / 184,04 € / 23,00 € | Falla la media por 1 céntimo |
| QA-02 | Filtros vacíos, con espacios o `null` | Igual que "Todos" | Igual que "Todos" | OK, sin `NullPointerException` |
| QA-03 | Solo José Luis | 4 / 83,75 € / 20,94 € | 4 / 83,75 € / 20,94 € | OK |
| QA-04 | Solo COMIDA | 3 / 68,55 € / 22,85 € | 3 / 68,55 € / 22,85 € | OK |
| QA-05 | Solo saldados | 4 / 57,60 € / 14,40 € | 4 / 57,60 € / 14,40 € | OK |
| QA-06 | Solo pendientes | 4 / 126,44 € / 31,61 € | 4 / 126,44 € / 31,61 € | OK |
| QA-07 | José Luis + COMIDA + Pendiente | 1 / 23,45 € / 23,45 € | 1 / 23,45 € / 23,45 € | OK |
| QA-08 | Dos gastos de 10,00 € y 10,25 € | 2 / 20,25 € / 10,13 € | 2 / 20,25 € / 10,12 € | Falla la media por 1 céntimo |
| QA-09 | Lista de gastos con un gasto `null` dentro | Se ignora el `null` | Se ignora | OK |

Los dos fallos son casos en los que la media acaba justo en medio céntimo (184,04 / 8 = 23,005 y 20,25 / 2 = 10,125). Con la calculadora se redondea hacia arriba y el informe redondea hacia abajo. Pasa porque los importes son `Double` y el patrón `#,##0.00` redondea al par más cercano (`HALF_EVEN`) [12], [13]. El recuento y la suma salen bien en todas las pruebas. Lo de la media es solo un céntimo, pero la tarea pide que cuadre al céntimo, y con dinero el redondeo cuenta: en los bancos está regulado cómo se redondea [14], [15], y ha habido fallos de cálculo en programas que costaron mucho dinero [16].

En la app, con los tres gastos de ejemplo, salen 3 registros, 130,00 € y una media de 43,33 €, que es lo correcto.

![Informe con todos los gastos y sus totales](../img/Sprint4_4.2.3_QA-01_todos_totales.png)

Con José Luis y Pendiente sale solo la factura de la luz, y el resumen se recalcula: 1 registro, 60,00 € y 60,00 € de media.

![Filtro combinado con los totales recalculados](../img/Sprint4_4.2.3_QA-03_filtro_combinado.png)

### Casos límite

| ID | Qué pruebo | Esperado | Resultado |
|---|---|---|---|
| QA-10 | Participante sin gastos ("Pablo") | Aviso de "sin datos", no una hoja en blanco ni un error | OK. Sale el aviso con los filtros activos |
| QA-11 | OCIO + Saldado, que no tiene ningún gasto | Aviso de "sin datos" | OK |
| QA-12 | Lista de gastos `null` | Aviso de "sin datos" sin excepción | OK |
| QA-13 | Exportar a PDF un informe filtrado | Cabecera de filtros, totales, € y tildes bien | OK. Abierto fuera de la app se ve igual que en el visor |
| QA-14 | Exportar encima de un PDF de solo lectura | Aviso de error, la app no se cuelga y los controles vuelven a estar activos | OK, con una observación sobre el mensaje |
| QA-15 | Generar el informe desde la pantalla de Informes | Sale la barra de carga, los controles se desactivan y la ventana responde | OK. Con los 3 gastos de ejemplo el informe sale en menos de un segundo, así que la barra apenas se ve |
| QA-16 | Generar y exportar con un volumen alto de gastos | La ventana no se congela y la barra sigue respondiendo | No se ha podido probar. La pantalla de Informes solo usa los 3 gastos de ejemplo fijos y desde la interfaz no hay forma de cargar más |
| QA-17 | Informe desde la segunda fuente (JSON) con el filtro "Guillermo" | Solo los gastos de Guillermo | Falla. La cabecera pone "Participante: Guillermo", pero salen los 3 gastos del JSON y los totales son de los 3 |

Con un filtro sin resultados sale el aviso en lugar de una hoja en blanco, y los botones vuelven a estar activos. Es la sección de "sin datos" que JasperReports pinta cuando no hay ningún registro [17].

![Aviso cuando no hay gastos con esos filtros](../img/Sprint4_4.2.3_QA-02_cero_resultados.png)

El PDF exportado tiene la cabecera de filtros, la tabla, el resumen y el €.

![PDF exportado con el filtro combinado](../img/Sprint4_4.2.3_QA-04_pdf_exportado.png)

Al intentar guardar encima de un PDF de solo lectura sale un aviso y, al cerrarlo, los desplegables y los botones vuelven a funcionar.

![Aviso de error al exportar](../img/Sprint4_4.2.3_QA-05_error_escritura.png)

### Incidencias

- **QA-01 y QA-08, media con un céntimo de diferencia:** cuando la media acaba en medio céntimo, el informe redondea hacia abajo. Se arregla calculando la media con `BigDecimal` y `RoundingMode.HALF_UP` [18], [19], o pasando los importes en céntimos, como ya hace la base de datos de PI.
- **QA-17, el JSON no se filtra:** `generarDesdeJsonRecurso` pone los filtros en la cabecera, pero `JsonDataSource` lee todos los gastos del fichero [20]. Con la colección en memoria sí se filtra, porque pasa por `filtrarGastos`.
- **QA-16, volumen alto sin probar:** `VistaPrincipal` llama a `setDatosInforme(null, …)`, así que Informes siempre usa los 3 gastos de ejemplo y no los gastos reales del grupo. Mientras sea así no se puede probar el rendimiento con muchos gastos. Lo dejo pendiente para cuando Informes use los gastos reales, o para un test JUnit que genere el informe con muchos gastos simulados.
- **QA-14, mensaje de error al exportar:** sigue diciendo "Error inesperado al generar el informe: java.io.FileNotFoundException…". Es lo mismo que apunté en la 4.1.4 (QA-12).
- **Controles durante la exportación:** en `PanelInformes`, mientras se exporta solo se desactiva el botón de exportar, y los desplegables y "Generar informe" siguen activos. Al generar sí se desactiva todo con `setControlesActivos(false)`.
- **Pruebas JUnit:** en la versión que probé no había pruebas JUnit de `ServicioInformes` en `PayClear/src/test/java`, ni en `main` ni en la rama del PR. Solo estaba `PruebaFiltrosInformes.java`, un `main` para probarlo a mano. Las pruebas JUnit se lanzan solas con `mvn test` y avisan si algo se rompe [21], [22]. Después Guillermo las ha añadido en `ServicioInformesTest.java`.

### Conclusión

El recuento y la suma cuadran en todas las combinaciones de filtros. Los filtros vacíos o en "Todos" no dan errores, con 0 resultados sale el aviso en vez de una hoja en blanco y la ventana responde mientras se genera el informe. La prueba con muchos gastos queda pendiente, porque desde la interfaz no se pueden cargar más que los 3 de ejemplo. Antes de mover la HU-4.2 a Terminado, recomiendo arreglar el redondeo de la media y el filtro del JSON, que son los dos fallos que afectan a los números. El mensaje de error es un detalle visual.

---

## 4.3.1 Dataset agregado para el gráfico estadístico en Java

- **Responsable:** Guillermo Eugui (`Scrum Master / Backend`)

Si se alimenta el gráfico de JasperReports directamente con la lista de gastos sin agrupar, el motor acaba pintando entradas repetidas por cada movimiento en lugar de mostrar el reparto real del presupuesto. En esta tarea preparo en Java los datos ya agregados por categoría a partir de la misma lista filtrada que elige el usuario en pantalla, dejando lista la base del gráfico del informe sin necesidad de añadir librerías externas en Maven (ya que `net.sf.jasperreports:jasperreports:6.21.5` incorpora JFreeChart como dependencia transitiva).

### DTO de resumen y agregación sobre gastos filtrados

Creo el DTO inmutable `ResumenCategoriaDTO` en `PayClear/src/main/java/com/payclear/informes/ResumenCategoriaDTO.java` (`com.payclear.informes`) con dos propiedades pensadas para el mapeo directo en el `subDataset` de JasperReports:

- `categoria` (`String`)
- `totalImporte` (`BigDecimal`)

Dentro de `ServicioInformes` implemento el método `agruparPorCategoria(List<Expense> gastosFiltrados)`, que trabaja sobre los gastos ya filtrados en `#42`. El método suma los importes por categoría usando `BigDecimal` con precisión de dos decimales (`RoundingMode.HALF_UP`), normaliza a `"GENERAL"` (`CATEGORIA_GENERAL`) cualquier categoría nula o en blanco y ordena el resultado de mayor a menor importe para facilitar la lectura del gráfico.

### Parámetros del `subDataset` y control ante 0 resultados

En `generarInformeFiltrado` invoco `cargarParametrosGrafico(...)` antes de rellenar la plantilla, inyectando dos parámetros nuevos en el mapa de JasperReports:

- `P_DS_GRAFICO_CATEGORIAS`: un `JRBeanCollectionDataSource` construido con la lista de `ResumenCategoriaDTO`.
- `P_TIENE_DATOS_GRAFICO`: un `Boolean` que indica si existen datos para pintar el gráfico.

Además, `rellenarConDataSource` inicializa por defecto un `JRBeanCollectionDataSource` vacío (nunca `null`) y `P_TIENE_DATOS_GRAFICO` a `false`. Así, cuando un filtro devuelve cero resultados, el gráfico se oculta de forma segura mediante su expresión de impresión y se evitan errores de división por cero o excepciones internas de JFreeChart.

### Pruebas unitarias con JUnit 5 y Maven

La lógica de agregación y protección ante listas vacías se valida dentro de la batería unificada `PayClear/src/test/java/com/payclear/servicio/ServicioInformesTest.java`, ejecutada automáticamente por `maven-surefire-plugin:3.5.2` con `mvn test` (`7/7` pruebas superadas sin depender de la interfaz Swing ni del `.jrxml`).

Las pruebas comprueban:

- La suma acumulada por categoría en `BigDecimal` y el orden descendente de importes en `ResumenCategoriaDTO`.
- La coherencia de la agregación al encadenarla con `filtrarGastos(...)`.
- La normalización a `"GENERAL"` cuando llegan categorías nulas o en blanco.
- El control seguro ante listas vacías o nulas, verificando que `P_DS_GRAFICO_CATEGORIAS` nunca es `null` y que `P_TIENE_DATOS_GRAFICO` toma el valor booleano correcto.

### Integración y coordinación

Con los 7 tests pasando en verde en local mediante Maven, abro Pull Request y comparto con Jesús el contrato exacto para configurar el gráfico en Jaspersoft Studio (`[4.3.2]`): parámetro de dataset `P_DS_GRAFICO_CATEGORIAS` (`JRBeanCollectionDataSource`), bandera de visibilidad `P_TIENE_DATOS_GRAFICO` (`Boolean`) y campos del `subDataset` llamados `categoria` (`String`) y `totalImporte` (`BigDecimal`).

---
## 4.3.2 Diseño e integración del gráfico estadístico en la banda `Summary`

- **Responsable:** Jesús Cabeza Carballar (`UI/UX & Diseño de Informes`)

Con el dataset agregado por categoría preparado en Java durante la `4.3.1` (`ResumenCategoriaDTO` y los parámetros `P_DS_GRAFICO_CATEGORIAS` y `P_TIENE_DATOS_GRAFICO`), en esta tarea he incorporado la capa de analítica visual integrando un gráfico circular dinámico (`pieChart`) en la banda `Summary` de `informe_gastos_payclear.jrxml`, listo para su validación cruzada en la `4.3.3`.

### Qué se ha hecho

- **Conexión con el `subDataset` agregado (`4.3.1`):** Declarado `<subDataset name="DatasetCategorias">` en `informe_gastos_payclear.jrxml` vinculado a los campos `categoria` (`String`) y `totalImporte` (`BigDecimal`) de `ResumenCategoriaDTO`. Se alimenta dinámicamente mediante el parámetro `P_DS_GRAFICO_CATEGORIAS` (`JRBeanCollectionDataSource`) y su visibilidad condicional se controla con `P_TIENE_DATOS_GRAFICO`.
- **Gráfico de sectores (`pieChart`):** Configurado para mostrar el reparto porcentual sobre cada porción (`{2}`) y el importe acumulado por categoría en la leyenda lateral (`{0} ({1} €)`), aplicando la paleta verde corporativa de PayClear (`#1B4332`, `#2D6A4F`, `#40916C`, `#52B788`, `#74C69D`, `#95D5B2`).
- **Tipografía portable (`DejaVu Sans`):** Configurada en título, subtítulo, leyenda y etiquetas del gráfico para evitar sustituciones tipográficas o recortes al exportar a PDF.
- **Integridad de página:** Ajustada la altura de la banda `Summary` (`height="314"`) con `splitType="Prevent"` para impedir que el gráfico se divida entre dos páginas y asegurar una compilación limpia sin warnings de `informe_gastos_payclear.jasper`.

### Validación

1. Renderizado completo del gráfico con todos los gastos y recálculo dinámico al aplicar filtros de participante, categoría o estado.
2. Comprobación visual de ausencia de solapamientos de etiquetas y mantenimiento íntegro en una sola página (`splitType="Prevent"`).
3. Exportación a PDF y verificación de nitidez vectorial bajo escalado HiDPI (integrado mediante Pull Request hacia `main`).

<img width="1153" height="743" alt="Gráfico estadístico en la banda Summary" src="https://github.com/user-attachments/assets/3a183234-41dd-413b-98d5-12d263b37723" />

---


## 4.3.3 Validación del gráfico en otro equipo

- **Responsable:** José Luis Segura (`QA Tester / Release Manager`)

He probado el informe con el gráfico de la 4.3.2 en mi portátil, que es distinto del de Jesús y del de Guillermo. Quería ver dos cosas: que se ve bien sin instalar nada aparte del proyecto, y que los porcentajes y los importes del gráfico cuadran con el listado al cambiar los filtros.

### Equipo y versión probada

| Dato | Valor |
|---|---|
| Fecha | 17/12/2026 |
| Equipo | Mi portátil (HP 250 G9), distinto del de Guillermo y el de Jesús |
| Sistema operativo | Windows 11 Pro, 1920×1080 con la escala al 125 % |
| JDK | Temurin 17.0.21 |
| Versión probada | Rama `main`, commit `23d5b14` (merge del PR #61 con el gráfico) |

### Resultados

| ID | Qué pruebo | Esperado | Resultado |
|---|---|---|---|
| QA-01 | Compilar `main` con Java 17 y abrir el informe | Compila y el gráfico sale sin librerías que falten | OK. Los tres módulos compilan y JFreeChart viene con JasperReports, no hace falta añadir nada |
| QA-02 | Compilar el `.jrxml` desde cero | Sin errores ni avisos | OK |
| QA-03 | Subtotales del gráfico frente al listado | Cada categoría suma lo mismo que sus filas | OK en todas las pruebas |
| QA-04 | El gráfico cambia con los filtros | Solo salen las categorías filtradas | OK. Con "Pendiente" salen SUMINISTROS y CASA (71 % y 29 %) |
| QA-05 | Porcentajes de cada porción | Que sumen 100 % | Falla en algunos casos. Salen redondeados a enteros y pueden sumar 99 % o 101 % |
| QA-06 | Categorías muy pequeñas | Que se vean | Observación. Una categoría con muy poco importe sale como "0 %" |
| QA-07 | Importes de la leyenda | Mismo formato que el listado (dos decimales) | Falla. La leyenda pone "60,2 €" o "25 €", y el listado "60,20 €" y "25,00 €" |
| QA-08 | Filtro con 0 resultados | Ni gráfico vacío ni error | OK. Sale el aviso de "sin datos" y no se pinta el gráfico |
| QA-09 | Gastos sin categoría | Se agrupan en una sola | OK. Salen juntos como "GENERAL" |
| QA-10 | Archivos `.java` y `.form` de NetBeans | Cada `.form` con su `.java` y los mismos componentes | OK. Los 5 formularios tienen su `.java` y todos sus componentes [23], [24] |
| QA-11 | PDF exportado: nitidez, fuentes y colores | Nítido, con DejaVu incrustada y buen contraste | OK. El gráfico va en vectores y al 400 % sigue nítido. Las fuentes DejaVu van incrustadas [7] |

Para comprobar los números he hecho las cuentas aparte con `BigDecimal`. Estos son algunos casos:

| Filtro | Categoría | Listado | Gráfico | % exacto | % en el gráfico |
|---|---|---|---|---|---|
| Todos (3 gastos de la app) | SUMINISTROS | 60,00 € | 60 € | 46,15 % | 46 % |
| | COMIDA | 45,00 € | 45 € | 34,62 % | 35 % |
| | CASA | 25,00 € | 25 € | 19,23 % | 19 % |
| Todos (8 gastos con céntimos) | COMIDA | 68,55 € | 68,55 € | 37,25 % | 37 % |
| | SUMINISTROS | 60,20 € | 60,2 € | 32,71 % | 33 % |
| | CASA | 25,00 € | 25 € | 13,58 % | 14 % |
| | OCIO | 17,99 € | 17,99 € | 9,78 % | 10 % |
| | TRANSPORTE | 12,30 € | 12,3 € | 6,68 % | 7 % (suman 101 %) |
| Solo saldados | COMIDA | 45,10 € | 45,1 € | 78,30 % | 78 % |
| | TRANSPORTE | 12,30 € | 12,3 € | 21,35 % | 21 % |
| | SUMINISTROS | 0,20 € | 0,2 € | 0,35 % | 0 % (suman 99 %) |

Los importes coinciden siempre. El problema está en cómo se muestran: los porcentajes van sin decimales y la leyenda quita los ceros del final.

Con todos los filtros en "Todos", el gráfico reparte los 130,00 € del resumen entre las tres categorías.

![Gráfico con todos los gastos](../img/Sprint4_4.3.3_QA-01_grafico_todos.png)

Con el estado en "Pendiente" desaparece COMIDA, porque su único gasto está saldado, y los porcentajes se recalculan sobre 85,00 €.

![Gráfico con el filtro Pendiente](../img/Sprint4_4.3.3_QA-02_grafico_pendientes.png)

Con "Pablo", que no tiene gastos, sale el aviso y no se pinta ningún gráfico vacío.

![0 resultados sin gráfico](../img/Sprint4_4.3.3_QA-03_cero_resultados.png)

El PDF exportado tiene el listado, el resumen y el gráfico en la misma página.

![PDF exportado con el gráfico](../img/Sprint4_4.3.3_QA-04_pdf_exportado.png)

Ampliado al 400 %, el gráfico del PDF sigue nítido, porque se guarda en vectores y no como imagen.

![Gráfico del PDF al 400 %](../img/Sprint4_4.3.3_QA-05_pdf_zoom_400.png)

Con los 8 gastos con céntimos, los porcentajes suman 101 % y la leyenda pone "60,2 €" y "12,3 €".

![Porcentajes que suman 101 %](../img/Sprint4_4.3.3_QA-06_porcentajes_101.png)

Con solo los saldados, SUMINISTROS (0,20 €) sale como "0 %" y los porcentajes suman 99 %.

![Porción del 0 %](../img/Sprint4_4.3.3_QA-07_porcentaje_0.png)

### Incidencias

- **QA-05 y QA-06, porcentajes sin decimales:** el `labelFormat="{2}"` del `pieChart` usa el formato de porcentaje por defecto, que no tiene decimales [25]. Como cada porción se redondea por separado [13], la suma puede dar 99 % o 101 %, y una categoría pequeña sale como "0 %". Se podría mostrar un decimal (46,2 %) o calcular el porcentaje en Java y pasarlo ya formateado en el DTO.
- **QA-07, formato de la leyenda:** el `{1}` de `legendLabelFormat` no usa el patrón `#,##0.00`. El listado y el resumen ponen "60,20 €" y la leyenda "60,2 €". Lo más sencillo es pasar el importe ya formateado desde Java.
- **Pruebas JUnit de la 4.3.1:** cuando lo probé, el texto de la 4.3.1 hablaba de `ServicioInformesGraficoTest.java`, pero el fichero que había era `ServicioInformesTest.java`, y solo estaba en `develop`, no en `main`. En `develop` pasan los 7 tests con `mvn test`. Guillermo ya ha corregido el nombre en su apartado.
- **Fallos pendientes de la 4.2.3:** en `main` sigue sin arreglar lo que apunté en la 4.2.3. Por ejemplo, la media de los 8 gastos sigue saliendo 23,00 € en vez de 23,01 €. En `develop` ya está arreglado el mensaje de error al exportar, pero todavía no ha llegado a `main`.

### Conclusión

El gráfico funciona en otro equipo sin instalar nada más. Los importes de cada categoría cuadran con el listado en todos los filtros, con 0 resultados no se rompe nada y en el PDF se ve nítido y con las fuentes incrustadas. Lo que queda por arreglar es de formato: los porcentajes van sin decimales y a veces no suman 100 %, y la leyenda pone los importes sin los dos decimales. No bloquea, pero estaría bien arreglarlo para que el gráfico y el listado enseñen los números igual.

---

## Fuentes

[1] Desarrollo de Interfaces, "Statement of Work (SOW) & Sprint Backlog – Sprint 4: Reporting y Analítica Visual," documento del sprint, Campus Cámara Comercio Sevilla, Sevilla, España, 2026.

[2] Guru99 Editorial Team, "Tipos de pruebas de software (100 ejemplos)," *Guru99*. [En línea]. Disponible en: https://www.guru99.com/es/types-of-software-testing.html (consultado: 17 dic. 2026)

[3] W. Acosta Lugo, "Teoría de la Generación de Informes y su Aplicación Práctica con JasperReports, Jaspersoft Studio y Java Swing en NetBeans," artículo del módulo Desarrollo de Interfaces, Campus Cámara Comercio Sevilla, Sevilla, España, 2026.

[4] Oracle, "The Event Dispatch Thread," *The Java Tutorials*. [En línea]. Disponible en: https://docs.oracle.com/javase/tutorial/uiswing/concurrency/dispatch.html (consultado: 17 dic. 2026)

[5] Oracle, "Worker Threads and SwingWorker," *The Java Tutorials*. [En línea]. Disponible en: https://docs.oracle.com/javase/tutorial/uiswing/concurrency/worker.html (consultado: 17 dic. 2026)

[6] JasperReports Library, "JRViewer," *JasperReports Library API*. [En línea]. Disponible en: https://jasperreports.sourceforge.net/api/net/sf/jasperreports/swing/JRViewer.html (consultado: 17 dic. 2026)

[7] JasperReports Library, "Fonts Sample," *JasperReports Library Samples*. [En línea]. Disponible en: https://jasperreports.sourceforge.net/sample.reference/fonts/index.html (consultado: 17 dic. 2026)

[8] D. Beníček, "Cómo incrustar fuentes en un documento PDF," *Smallpdf*, 9 oct. 2023. [En línea]. Disponible en: https://smallpdf.com/es/blog/incrustar-fuentes-en-un-pdf (consultado: 17 dic. 2026)

[9] Oracle, "Setting an Application's Entry Point," *The Java Tutorials*. [En línea]. Disponible en: https://docs.oracle.com/javase/tutorial/deployment/jar/appman.html (consultado: 17 dic. 2026)

[10] The Apache Software Foundation, "Guide to Working with Manifests," *Apache Maven*. [En línea]. Disponible en: https://maven.apache.org/shared/maven-archiver/examples/classpath.html (consultado: 17 dic. 2026)

[11] Guru99 Editorial Team, "Tutorial de JasperReports: ¿Para qué sirve JasperReports?," *Guru99*. [En línea]. Disponible en: https://www.guru99.com/es/jasperreports-tutorial.html (consultado: 17 dic. 2026)

[12] Oracle, "Class DecimalFormat," *Java SE 17 & JDK 17 API Specification*. [En línea]. Disponible en: https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/text/DecimalFormat.html (consultado: 17 dic. 2026)

[13] M. Mucha, "Calculadora de redondeo de números," *Omni Calculator*. [En línea]. Disponible en: https://www.omnicalculator.com/es/matematicas/redondeo (consultado: 17 dic. 2026)

[14] EROSKI Consumer, "Redondeo bancario," *Consumer*, 14 nov. 2002. [En línea]. Disponible en: https://www.consumer.es/economia-domestica/finanzas/redondeo-bancario.html (consultado: 17 dic. 2026)

[15] Banco de España, "Redondeo," *Portal del Cliente Bancario*, 30 abr. 2018. [En línea]. Disponible en: https://clientebancario.bde.es/pcb/es/blog/Redondeo.html (consultado: 17 dic. 2026)

[16] J. Rubira, "Bugs en el software I: Accidentes y pérdidas graves por fallos en el software," *Genbeta*, 14 jun. 2011. [En línea]. Disponible en: https://www.genbeta.com/desarrollo/bugs-en-el-software-i-accidentes-epicos-por-fallos-en-el-software (consultado: 17 dic. 2026)

[17] JasperReports Library, "WhenNoDataTypeEnum," *JasperReports Library API*. [En línea]. Disponible en: https://jasperreports.sourceforge.net/api/net/sf/jasperreports/engine/type/WhenNoDataTypeEnum.html (consultado: 17 dic. 2026)

[18] Oracle, "Class BigDecimal," *Java SE 17 & JDK 17 API Specification*. [En línea]. Disponible en: https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/math/BigDecimal.html (consultado: 17 dic. 2026)

[19] Oracle, "Enum Class RoundingMode," *Java SE 17 & JDK 17 API Specification*. [En línea]. Disponible en: https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/math/RoundingMode.html (consultado: 17 dic. 2026)

[20] JasperReports Library, "JSON Data Source Sample," *JasperReports Library Samples*. [En línea]. Disponible en: https://jasperreports.sourceforge.net/sample.reference/jsondatasource/index.html (consultado: 17 dic. 2026)

[21] W. Acosta Lugo, "JUnit: guía de utilización," guía del módulo Desarrollo de Interfaces, Campus Cámara Comercio Sevilla, Sevilla, España, 2026.

[22] The JUnit Team, "JUnit 5 User Guide," *JUnit*. [En línea]. Disponible en: https://junit.org/junit5/docs/current/user-guide/ (consultado: 17 dic. 2026)

[23] W. Acosta Lugo, "Arquitectura y creación de componentes visuales reutilizables bajo el estándar JavaBeans. Implementación y valoración didáctica con Apache NetBeans, Swing y Matisse," artículo del módulo Desarrollo de Interfaces, Campus Cámara Comercio Sevilla, Sevilla, España, 2026.

[24] The Apache Software Foundation, "Designing a Swing GUI in NetBeans IDE," *Apache NetBeans*. [En línea]. Disponible en: https://netbeans.apache.org/tutorial/main/kb/docs/java/quickstart-gui/ (consultado: 17 dic. 2026)

[25] JFree, "StandardPieSectionLabelGenerator," *JFreeChart 1.5.0 API*. [En línea]. Disponible en: https://www.jfree.org/jfreechart/api/javadoc/org/jfree/chart/labels/StandardPieSectionLabelGenerator.html (consultado: 17 dic. 2026)
