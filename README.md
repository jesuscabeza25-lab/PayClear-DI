# PayClear - Desarrollo de Interfaces (DI)

Prototipo interactivo y especificacion tecnica del gestor de gastos compartidos y liquidacion multilateral en local (Local-First), desarrollado para el modulo de Desarrollo de Interfaces (2º DAM).

## Equipo de Desarrollo

* Guillermo Eugui 
* Jesus Cabeza
* Jose Luis Segura

---

## 1. Descripcion General

PayClear es una solucion orientada a simplificar la division de gastos grupales y la optimizacion de balances en comunidades cerradas (pisos compartidos, viajes y colectivos). Funciona de forma 100% local, sin muros de pago, sin publicidad y sin requerir registro de cuentas.

---

## 2. Alcance del Sprint 1

* Prototipado interactivo de alta fidelidad en Figma de la ventana principal y de la calculadora modal de tickets.
* Sistema de componentes reutilizables con variantes de estado para representar los saldos individuales (acreedor, deudor y neutral).
* Simulacion funcional de eventos y transiciones entre pantallas.
* Definicion formal de la arquitectura Modelo-Vista-Presentador (MVP) y el catalogo de clases para su implementacion en Java Swing durante el Sprint 2.

---

### 2.1 Entregables del Sprint 1

* **Prototipo Interactivo en Figma:** [Acceso al prototipo navegable](https://www.figma.com/make/tw427B0LEsxsFf9xkGl7hG/Maquetacion-Vista-Principal-PI?t=nwGOOxNGUa5cHgF6-1)
* **Gestion del Proyecto:** [Tablero en GitHub Projects](https://github.com/users/jesuscabeza25-lab/projects/2/views/1)
* **Memoria Tecnica Detallada:** Consultar [SPRINT1.md](SPRINTS/Sprint1.md) para la evaluacion formal de los criterios RA1 (arquitectura MVC, comparativa de librerias graficas, componente reutilizable y caso de prueba del algoritmo).

---

## 3. Alcance del Sprint 2

- Definicion de criterios de usabilidad (ISO 9241-11, heuristicas de Nielsen), accesibilidad (WCAG 2.1 Nivel AA) y metricas de auditoria.
- Refinamiento de wireframes y mockups en Figma y maquetacion de las vistas y cuadros de dialogo en Java Swing con FlatLaf.
- Especificacion del diseno estructural (menus, ventanas, modales y atajos de teclado) y pautas de aspecto visual con paleta accesible, tipografias (`Manrope` y `DM Sans`) e iconos SVG.
- Documentacion de la secuencia de control (flujo de vistas `P1` a `P3.x`, validacion de errores inline, repintado reactivo en el EDT y bloqueo seguro de boveda) junto con el cronograma de ejecucion y diagrama de Gantt.

---

### 3.1 Entregables del Sprint 2

- **Implementacion Visual en Java Swing / FlatLaf:** Codigo fuente y formularios de las vistas en [PayClear-DI/PayClear/](PayClear/)
- **Prototipo Interactivo Actualizado en Figma:** [Acceso al prototipo navegable](https://www.figma.com/make/tw427B0LEsxsFf9xkGl7hG/Maquetacion-Vista-Principal-PI?t=nwGOOxNGUa5cHgF6-1)
- **Gestion y Seguimiento del Sprint:** [Tablero Kanban en GitHub Projects](https://github.com/users/jesuscabeza25-lab/projects/2/views/8)
- **Memoria Tecnica del Sprint 2:** Consultar [SPRINT2.md](SPRINTS/Sprint2.md) para la evaluacion de los criterios de usabilidad, accesibilidad (WCAG 2.1 AA), aspecto visual, secuencia de control y cronograma.
  
---

## 4. Alcance del Sprint 3 

- Desarrollo del JavaBean visual reutilizable `TarjetaSaldoParticipante` dentro del proyecto aislado `PayClearComponentes`, con cambio automatico de estado visual segun saldo (acreedor en verde, deudor en rojo y saldado en gris), propiedades ligadas (`PropertyChangeEvent`), emision de `ActionEvent` y soporte completo de accesibilidad (navegacion por teclado con `Tab`, `Intro` y `Espacio`, y descripciones para lectores de pantalla).
- Creacion y ejecucion de la bateria de pruebas unitarias aisladas (`TarjetaSaldoParticipanteTest`) mediante JUnit 4.13.2 + Hamcrest sobre el EDT de Swing (6/6 pruebas superadas sin depender de `VistaPrincipal`), validando valores por defecto, setters, colores por estado, control de nulos y disparo de eventos.
- Documentacion integral del componente y del paquete (`package-info.java`) con Javadoc cumpliendo las reglas estrictas de DocLint y codificacion UTF-8, junto con el empaquetado distribuible en `PayClearComponentes/dist/PayClearComponentes.jar` y la generacion de `dist/javadoc/index.html`.
- Integracion del `.jar` en las librerias de `PayClear` y en la paleta de NetBeans Matisse, sustituyendo las tarjetas estaticas de `VistaPrincipal` por instancias de `TarjetaSaldoParticipante` conectadas al filtrado de movimientos por participante, verificando el flujo completo con raton y teclado.

---

### 4.1. Entregables del Sprint 3

- **Libreria del Componente Reutilizable:** Proyecto independiente con el JavaBean `TarjetaSaldoParticipante`, pruebas unitarias, empaquetado `.jar` y documentacion HTML en [PayClearComponentes/](PayClearComponentes/)
- **Integracion en la Aplicacion Principal:** Vistas actualizadas con el componente en la paleta de NetBeans Matisse y Look & Feel FlatLaf en [PayClear/](PayClear/)
- **Gestion y Seguimiento del Sprint:** [Tablero Kanban en GitHub Projects](https://github.com/users/jesuscabeza25-lab/projects/2/views/11)
- **Memoria Tecnica del Sprint 3:** Consultar [Sprint3.md](SPRINTS/Sprint3.md) para el detalle del desarrollo del componente, bateria de pruebas aisladas, generacion de Javadoc y empaquetado.

---

## 5. Alcance del Sprint 4

- Implementacion de `ServicioInformes` en Java con soporte para colecciones de objetos (`JRBeanCollectionDataSource`) y fuentes JSON (`JsonDataSource`, tanto desde recursos internos como desde archivos externos), carga/compilacion de plantillas `.jrxml`/`.jasper` y exportacion a PDF.
- Filtrado dinamico de gastos por participante, categoria, estado (`Pendiente` / `Saldado`) y grupo mediante parametros de JasperReports (`P_PARTICIPANTE`, `P_CATEGORIA`, `P_ESTADO`, `P_NOMBRE_GRUPO`), ejecutado en hilo secundario con `EjecutorAsincrono` para mantener fluida la interfaz Swing.
- Preparacion del dataset agregado por categoria en Java mediante `ResumenCategoriaDTO` (`categoria` y `totalImporte` en `BigDecimal`), inyectado como `P_DS_GRAFICO_CATEGORIAS` junto a la bandera `P_TIENE_DATOS_GRAFICO` para evitar excepciones de JFreeChart cuando el filtro devuelve 0 resultados.
- Diseno visual de las plantillas y bandas del informe (*Title*, *Page Header*, *Column Header*, *Detail*, *Summary*, *Page Footer*), pantallas de filtrado y graficos estadisticos en Jaspersoft Studio aplicando la identidad corporativa de PayClear.
- Validacion de exactitud matematica, escenarios sin datos y bateria de pruebas unitarias con JUnit 5 (`ServicioInformesGraficoTest`) ejecutadas con Maven (`mvn test`).

---

### 5.1 Entregables del Sprint 4

- **Modulo de Reporting y Analitica (JasperReports):** Servicio de generacion de informes en Java (`ServicioInformes`, `EjecutorAsincrono` y `ResumenCategoriaDTO`), plantillas `.jrxml`/`.jasper` y pruebas unitarias en [PayClear/](PayClear/)
- **Gestion y Seguimiento del Sprint:** [Tablero Kanban en GitHub Projects](https://github.com/users/jesuscabeza25-lab/projects/2/views/12)
- **Memoria Tecnica del Sprint 4:** Consultar [Sprint4.md](SPRINTS/Sprint4.md) para el detalle de las fuentes de datos, filtros dinamicos, dataset agregado para graficos estadisticos, integracion en Swing y validacion de pruebas.
  
---

## 9  Arquitectura del Proyecto

El repositorio está dividido en dos módulos principales:

| Módulo / Paquete | Responsabilidad |
| :--- | :--- |
| **`PayClearComponentes`** | Librería independiente con componentes visuales personalizados (`TarjetaSaldoParticipante`). |
| **`com.payclear.controlador`** | Coordinación entre las vistas Swing y la capa de servicios. |
| **`com.payclear.modelo`** | Modelos de dominio (`Gasto`, `Participante`, `Expense`) y `ResumenCategoriaDTO`. |
| **`com.payclear.servicio`** | Ejecución en segundo plano (`EjecutorAsincrono`) y motor de informes (`ServicioInformes`). |
| **`com.payclear.vista`** | Interfaces gráficas (`VistaPrincipal`, `DialogoDivisionRapida`). |
| **`resources/informes`** | Plantillas de reportes JasperReports (`.jrxml`, `.jasper`) y datos de prueba (`.json`). |


```text
PayClear-DI/
├── PayClearComponentes/
│   ├── src/com/payclear/componente/TarjetaSaldoParticipante.java
│   └── test/com/payclear/componente/TarjetaSaldoParticipanteTest.java
└── PayClear/
    └── src/
        ├── main/
        │   ├── java/com/payclear/
        │   │   ├── AplicacionPayClear.java
        │   │   ├── controlador/ControladorPrincipal.java
        │   │   ├── modelo/
        │   │   │   ├── Expense.java
        │   │   │   ├── Gasto.java
        │   │   │   ├── Participante.java
        │   │   │   └── ResumenCategoriaDTO.java
        │   │   ├── servicio/
        │   │   │   ├── EjecutorAsincrono.java
        │   │   │   └── ServicioInformes.java
        │   │   └── vista/
        │   │       ├── DialogoDivisionRapida.{java,form}
        │   │       └── VistaPrincipal.{java,form}
        │   └── resources/informes/
        │       ├── *.jrxml / *.jasper
        │       └── *.json
        └── test/java/com/payclear/servicio/
            └── ServicioInformesGraficoTest.java
```


---

