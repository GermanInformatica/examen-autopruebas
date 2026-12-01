# Taller de Automatización de Pruebas (CI/CD con GitFlow, Maven y GitHub Actions)

Proyecto Java gestionado con **Apache Maven** y flujo de ramas **GitFlow** que implementa una estrategia completa de pruebas automatizadas (unitarias, de integración y de aceptación BDD), integrada en un pipeline de Integración y Entrega Continua (**CI/CD**) en **GitHub Actions**.

---

## 1. Descripción del proyecto y estrategia de pruebas

La aplicación simula un módulo de **procesamiento de pedidos e inventario** (`com.examen.pedidos`) que calcula descuentos, determina si aplica envío gratis y valida la disponibilidad de stock antes de confirmar una orden.

### Estrategia de versionado (GitFlow)
- **`main`:** rama estable reservada para versiones liberadas y despliegue a producción.
- **`develop`:** rama de integración donde convergen las funcionalidades validadas.
- **`feature/*`:** ramas dedicadas por actividad (`feature/configuracion-maven`, `feature/suite-pruebas-ci`, `feature/aceptacion-cd`) con commits pequeños, atómicos y prefijos estándar (`chore:`, `feat:`, `test:`, `ci:`, `docs:`).

### Estrategia de pruebas automatizadas
Se aplica una estrategia escalonada basada en la pirámide de pruebas (13 pruebas automatizadas en total):

| Nivel | Herramientas | Plugin Maven | Archivo(s) | Qué valida |
| :--- | :--- | :--- | :--- | :--- |
| **Unitarias (6 pruebas)** | JUnit 5 y Mockito | Surefire (`*Test.java`) | `CalculadoraDescuentoTest.java`, `ServicioPedidoTest.java` | Reglas de descuento, envío gratis y lógica de `ServicioPedido` aislada con mocks. |
| **Integración (3 pruebas)** | JUnit 5 | Failsafe (`*IT.java`) | `ServicioPedidoIT.java` | Interacción real entre `ServicioPedido`, `CalculadoraDescuento` y `RepositorioInventarioMemoria`. |
| **Aceptación BDD (4 escenarios)** | Cucumber 7 + Gherkin | Failsafe (`*IT.java`) | `procesamiento_pedidos.feature`, `PedidosSteps.java`, `EjecutorAceptacionIT.java` | Criterios de negocio (*Three Amigos*) sobre `MOUSE-02`, `TECLADO-03` y `LAPTOP-01` (descuento, envío gratis y rechazo por falta de stock). |

### Estructura del proyecto

```text
examen-autopruebas/
├── .github/workflows/ci.yml                  # Pipeline CI/CD de 4 etapas en GitHub Actions
├── docs/evidencias/                          # Capturas de ejecución, despliegue y rollback
├── src/
│   ├── main/java/com/examen/pedidos/
│   │   ├── CalculadoraDescuento.java         # Cálculo de descuentos y envío gratis
│   │   ├── RepositorioInventario.java        # Interfaz de inventario
│   │   ├── RepositorioInventarioMemoria.java # Implementación en memoria
│   │   └── ServicioPedido.java               # Orquestación de pedidos
│   └── test/
│       ├── java/com/examen/pedidos/
│       │   ├── CalculadoraDescuentoTest.java # Unitarias (JUnit 5)
│       │   ├── ServicioPedidoTest.java       # Unitarias aisladas (Mockito)
│       │   ├── ServicioPedidoIT.java         # Integración
│       │   └── bdd/
│       │       ├── EjecutorAceptacionIT.java # Runner Cucumber + reporte HTML
│       │       └── PedidosSteps.java         # Step Definitions BDD
│       └── resources/features/
│           └── procesamiento_pedidos.feature # Escenarios Gherkin en español
├── .gitignore
├── pom.xml                                   # Dependencias Java 21, JUnit 5, Mockito y Cucumber
└── README.md
```

---

## 2. Cómo ejecutar las pruebas y el pipeline

### Ejecución local

**Requisitos:** Java JDK 21, Apache Maven 3.9+ y Git.

```bash
git clone https://github.com/GermanInformatica/examen-autopruebas.git
cd examen-autopruebas

# Ejecutar solo pruebas unitarias (Surefire: 6 pruebas)
mvn clean test

# Ejecutar suite completa: unitarias, integración y aceptación BDD (13 pruebas)
mvn clean verify
```

El reporte HTML navegable de Cucumber se genera en `target/cucumber-reports/aceptacion.html`.

### Ejecución del pipeline CI/CD (GitHub Actions)

Definido en `.github/workflows/ci.yml`, se ejecuta automáticamente en cada `push` a `main`, `develop` y `feature/**`, en cada `pull_request` hacia `main` o `develop`, y de forma manual mediante `workflow_dispatch` (con opción para simular un fallo en producción y validar el rollback).

1. **Commit (`commit-y-pruebas`, *Fail-Fast*):** compila con Java 21, corre pruebas unitarias e integración, empaqueta el `.jar` y publica los artefactos `artefacto-aplicacion` y `reportes-pruebas-maven`.
2. **Staging y *Acceptance Test Gate* (`staging-y-aceptacion`):** descarga el `.jar` hacia Staging, ejecuta los 4 escenarios BDD de Cucumber y publica `reporte-aceptacion-cucumber`. Si algún escenario falla, bloquea el avance a producción.
3. **Despliegue a Producción (`despliegue-produccion`):** se activa únicamente en la rama `main` tras aprobar el *Acceptance Test Gate*, desplegando el artefacto validado y ejecutando un *smoke test* de integridad del `.jar`.
4. **Rollback Automático (`rollback-produccion`):** configurado con `if: failure()`, se dispara automáticamente si falla el despliegue a producción para restaurar la última versión estable.

**Justificación técnica (omisión de Docker):** al ser un proyecto Java autocontenido sin servicios externos, la reproducibilidad y el aislamiento del entorno se garantizan mediante el runner efímero de GitHub Actions (`ubuntu-latest`), Java 21 fijado en `ci.yml` y el control de versiones en `pom.xml`.

---

## 3. Evidencias de funcionamiento

### Ejecución local de pruebas (`mvn clean verify`)
![Ejecución local de pruebas Maven](docs/evidencias/pruebas_locales.png)

### Reporte HTML de pruebas de aceptación BDD (Cucumber)
![Reporte HTML de Cucumber](docs/evidencias/reporte_cucumber.png)

### Pipeline CI/CD en Staging y Acceptance Test Gate
![Pipeline CI/CD en rama feature](docs/evidencias/pipeline_staging.png)

### Despliegue a Producción en rama `main`
![Despliegue exitoso a Producción](docs/evidencias/despliegue_produccion.png)

### Validación del mecanismo de Rollback automático
![Rollback automático ante fallo en Producción](docs/evidencias/rollback_produccion.png)