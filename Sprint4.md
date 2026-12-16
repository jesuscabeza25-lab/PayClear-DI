# PayClear - Documentación Técnica - SPRINT 3
 
* **Módulo:** Desarrollo de Interfaces (DII)
* **Equipo:** Jesús, José Luis, Guillermo
* **Sprint:** 4 – Reporting y Analítica Visual
* **Fecha de entrega Sprint 4:** 18/12/2026

### Coevaluación
 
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



---

 
## 4.1.1 Configuración de JasperReports en Ant y `ServicioInformes` base

- **Responsable:** Guillermo Eugui (`Scrum Master / Backend`)

Antes de ponernos a maquetar el informe definitivo, hemos montado la tubería básica en `PayClear` (NetBeans con Ant) para asegurar que JasperReports `6.21.5` compila y exporta bien sin conflictos de `.jar` ni rutas locales.

#### Qué se ha hecho

- **Librerías en Ant:** Hemos metido en `PayClear/lib/jasperreports/` el motor de JasperReports `6.21.5` junto con sus dependencias de PDF y gráficos, enlazando todo en `nbproject/project.properties` con **rutas relativas** para que compile en cualquier ordenador.
- **Recursos portables:** Creamos `src/resources/reports/` con una plantilla de prueba (`prueba_pipeline.jrxml`) y su `.jasper` compilado con Jaspersoft Studio `6.21.5`. La carga se hace siempre con `getResourceAsStream()`, sin rutas absolutas (`C:\...`).
- **Servicio de informes (`ServicioInformes.java`):** Creado en `com.payclear.servicio` para cargar `.jasper`/`.jrxml`, conectar listas de PayClear mediante `JRBeanCollectionDataSource` y exportar a PDF. Usa `try-with-resources` para no dejar flujos abiertos y captura `JRException` e `IOException` devolviendo avisos claros a la UI.
- **Ejecución en segundo plano:** Tanto el rellenado como la exportación a PDF se lanzan mediante `EjecutorAsincrono` (`SwingWorker`) para que no se congele Swing.

#### Validación

Tras hacer *Clean and Build* en NetBeans, ejecutamos la prueba completa (`PruebaInformes`) y comprobamos tres puntos clave:

1. Carga directa de `/resources/reports/prueba_pipeline.jasper` desde el classpath.
2. Renderizado incrustado en `JRViewer` dentro de un `JDialog`, pintando bien tildes, la `ñ` y el símbolo `€`.
3. Exportación limpia a PDF en segundo plano sin fallos de librerías ni cierres al cerrar el visor.

![Prueba caracteres jaspersoft](img/pdf_jaspersoft.png)
