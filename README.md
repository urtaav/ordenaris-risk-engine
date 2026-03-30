# Ordenaris Risk 

Motor de evaluación de riesgo crediticio empresarial para **Ordenaris**.

---

## Requisitos

| Herramienta | Versión mínima |
|-------------|----------------|
| Java        | 11             |
| Maven       | 3.6            |

---

## Cómo ejecutar

### 1. Compilar y correr los escenarios de demostración

```bash
cd ordenaris-risk-engine
mvn compile
mvn exec:java -Dexec.mainClass="com.ordenaris.risk.Main"
```

### 2. Ejecutar los tests unitarios

```bash
mvn test
```

### 3. Generar el JAR ejecutable

```bash
mvn package
java -jar target/ordenaris-risk-engine.jar
```

---

## Estructura del proyecto

```
ordenaris-risk-engine/
├── pom.xml
└── src/
    ├── main/java/com/ordenaris/risk/
    │   ├── Main.java                          # Punto de entrada con 4 escenarios de prueba
    │   ├── model/
    │   │   ├── SolicitudCredito.java          # Datos de entrada al motor
    │   │   ├── ContextoEvaluacion.java        # Agrupación de solicitud + datos de proveedores
    │   │   ├── NivelRiesgo.java               # Enum BAJO/MEDIO/ALTO/RECHAZADO con helpers
    │   │   ├── ProductoFinanciero.java        # Enum de tipos de producto
    │   │   ├── DatosContables.java            # DTO: ventas, pasivos, activos, constitución
    │   │   ├── HistorialPagos.java            # DTO: días de deuda y flag de 12 pagos OK
    │   │   └── VerificacionLegal.java         # DTO: juicios y embargos activos
    │   ├── provider/
    │   │   ├── DatosContablesProvider.java    # Interfaz: fuente de datos contables
    │   │   ├── HistorialPagosProvider.java    # Interfaz: fuente de historial de pagos
    │   │   └── VerificacionLegalProvider.java # Interfaz: fuente de situación legal
    │   ├── rules/
    │   │   ├── ReglaRiesgo.java               # Interfaz base para todas las reglas
    │   │   ├── ReglaDeudaActiva.java          # Regla 1: deuda >90 días -> RECHAZADO
    │   │   ├── ReglaAltaSolicitudVsVentas.java# Regla 2: monto >8x ventas -> ALTO
    │   │   ├── ReglaEmpresaNueva.java         # Regla 3: <18 meses -> mínimo MEDIO
    │   │   ├── ReglaDemandaLegalAbierta.java  # Regla 4: juicio mercantil -> ALTO
    │   │   ├── ReglaHistorialExcelente.java   # Regla 5: 12 pagos OK -> baja un nivel
    │   │   └── ReglaProductoEstricto.java     # Regla 6: arrendamiento -> sube un nivel
    │   ├── engine/
    │   │   ├── OrdenarisRiskEngine.java       # Núcleo: orquesta proveedores y reglas
    │   │   └── RiskEngineFactory.java         # Ensambla el motor con configuración estándar
    │   ├── result/
    │   │   ├── ResultadoRegla.java            # Resultado individual de cada regla
    │   │   └── ResultadoEvaluacion.java       # Respuesta final al cliente
    │   └── impl/
    │       ├── MockDatosContablesProvider.java    # Implementación en memoria para pruebas
    │       ├── MockHistorialPagosProvider.java    # Implementación en memoria para pruebas
    │       └── MockVerificacionLegalProvider.java # Implementación en memoria para pruebas
    └── test/java/com/ordenaris/risk/
        └── OrdenarisRiskEngineTest.java       # 8 tests de integración con JUnit 5
```

---

## Diseño y principios aplicados

### SOLID

| Principio | Aplicación |
|-----------|-----------|
| **S** – Single Responsibility | Cada regla es una clase independiente con una sola responsabilidad |
| **O** – Open/Closed | Agregar una regla nueva no requiere modificar `OrdenarisRiskEngine` |
| **L** – Liskov Substitution | Cualquier implementación de `ReglaRiesgo` es intercambiable |
| **I** – Interface Segregation | Tres interfaces de proveedor separadas; cada una con un único método |
| **D** – Dependency Inversion | El motor depende de abstracciones, no de implementaciones concretas |

### Flujo de evaluación

```
SolicitudCredito
      │
      ▼
OrdenarisRiskEngine.evaluar()
      │
      ├── DatosContablesProvider.obtenerDatos()
      ├── HistorialPagosProvider.obtenerHistorial()
      ├── VerificacionLegalProvider.verificar()
      │
      ▼
ContextoEvaluacion
      │
      ├── ReglaDeudaActiva        ──► nivel acumulado
      ├── ReglaAltaSolicitudVsVentas ──► nivel acumulado
      ├── ReglaEmpresaNueva       ──► nivel acumulado
      ├── ReglaDemandaLegalAbierta ──► nivel acumulado
      ├── ReglaHistorialExcelente ──► nivel acumulado (modificadora ↓)
      └── ReglaProductoEstricto   ──► nivel acumulado (modificadora ↑)
                                         │
                                         ▼
                                 ResultadoEvaluacion
                          (NivelRiesgo + reglas + motivo)
```

### Cortocircuito en RECHAZADO

Una vez que la deuda vencida activa el estado RECHAZADO, el motor detiene la evaluación de reglas posteriores para evitar procesamiento innecesario.

---

## Las 6 reglas en resumen

| # | Nombre | Condición | Efecto |
|---|--------|-----------|--------|
| 1 | Deuda Activa | Deuda vencida > 90 días | → RECHAZADO (veto absoluto) |
| 2 | Alta Solicitud vs Ventas | Monto > 8× ventas mensuales | → ALTO |
| 3 | Empresa Nueva | Antigüedad < 18 meses | Mínimo MEDIO |
| 4 | Demanda Legal Abierta | Juicio mercantil activo | → ALTO |
| 5 | Historial Excelente | 12 pagos a tiempo sin refinanciamiento | Baja un nivel |
| 6 | Producto Estricto | Producto = ARRENDAMIENTO_FINANCIERO | Sube un nivel |

---

## Supuestos y limitaciones

- **Orden de reglas**: El orden importa para las reglas modificadoras (5 y 6). La `RiskEngineFactory` encapsula el orden recomendado.
- **Regla 3 vs Regla 5**: Si una empresa tiene menos de 18 meses (→ MEDIO) pero historial excelente (↓ un nivel), el resultado final puede ser BAJO. Esto es intencional: el historial compensa la antigüedad limitada.
- **Proveedores mock**: Las implementaciones `Mock*` son exclusivas para pruebas y demostración local. En producción se deben reemplazar con clientes reales (REST, JDBC, etc.) sin cambiar el motor.
- **Thread safety**: El motor es stateless y puede instanciarse como singleton; los proveedores deben gestionar su propia concurrencia.
- **Ventas cero**: Si las ventas promedio son cero, la Regla 2 asigna ALTO por defecto al no poder determinar capacidad de pago.
- **Sin persistencia**: El motor no almacena resultados. La capa de persistencia es responsabilidad del sistema que lo llame.

---

## Cómo agregar una nueva regla

1. Crear una clase que implemente `ReglaRiesgo`.
2. Implementar `getNombre()` y `evaluar()`.
3. Agregar la instancia a la lista en `RiskEngineFactory` (o inyectarla directamente al constructor del motor).

No se modifica ninguna clase existente.

```java
// Ejemplo: nueva regla que marca ALTO si los pasivos superan los activos
public class ReglaPasivosExcesivosy implements ReglaRiesgo {
    @Override
    public String getNombre() { return "Pasivos > Activos"; }

    @Override
    public ResultadoRegla evaluar(ContextoEvaluacion ctx, NivelRiesgo actual) {
        DatosContables dc = ctx.getDatosContables();
        if (dc.getPasivos().compareTo(dc.getActivos()) > 0) {
            return new ResultadoRegla(getNombre(), true, NivelRiesgo.ALTO,
                    "Pasivos superan a los activos; empresa insolvente.");
        }
        return ResultadoRegla.noAplicada(getNombre(), "Activos superiores a pasivos.");
    }
}
```
