# Métricas ágiles — Tercer corte

Los datos de este documento tienen dos orígenes: los que constan en los documentos de sprint del repositorio (con su fuente)
y los que solo salen de **GitHub Projects → Insights**, que quedan marcados **[COMPLETAR]**. No se estiman ni se inventan.

## 0. Cómo se generan los números
1. Completen `docs/metrics/velocity.csv` con los puntos comprometidos y completados del Sprint 3.
2. Con la CLI de GitHub autenticada (`gh auth login`) ejecuten en la raíz del repositorio:
   `pip install matplotlib` y luego `python scripts/metricas_github.py --repo pacanramos-cmd/agrovalle-connect`.
   El script lee las issues y los Pull Requests reales y escribe `docs/metrics/resultados-automaticos.md` y las gráficas
   `img/velocity.png`, `img/cfd.png` e `img/lead_cycle.png`. Peguen sus tablas en las secciones 2 y 3 de este documento.
3. Agreguen además las capturas oficiales de **GitHub Projects → Insights** (Burndown y CFD del tablero) en `img/`.

Definiciones: *Lead time* = creación → cierre de la issue. *Cycle time* = apertura → fusión del Pull Request (aproxima
«In progress → Done»). *CFD* = tarjetas acumuladas creadas frente a cerradas por día.

## 1. Velocidad por sprint (Story Points)
| Sprint | Comprometidos | Completados (cumplen DoD) | Fuente |
|---|---|---|---|
| 1 | 10 (HU-01: 5, HU-13: 5) | 0 al cierre del sprint; ambas historias se cerraron durante el Sprint 2 | `docs/sprints/sprint-2-planning.md` |
| 2 | 8 (HU-02: 5, HU-04: 3) | 8 | `docs/sprints/sprint-2-review.md` |
| 3 | **[COMPLETAR]** | **[COMPLETAR]** | `docs/sprints/sprint-3-review.md` |

Velocidad promedio = suma de puntos completados ÷ número de sprints. **[COMPLETAR tras llenar el Sprint 3]**

![Velocity Chart](img/velocity.png)

*La gráfica incluye solo los sprints con datos (1 y 2) y se regenera con el script. Nota para el equipo: los 10 puntos de HU-01 y
HU-13 se cerraron durante el Sprint 2; decidan y expliquen en el análisis si se acreditan al Sprint 1 o al 2.*

## 2. Calidad
| Métrica | Valor | Fuente |
|---|---|---|
| Cobertura de instrucciones (JaCoCo) | 95 % al cierre del Sprint 2; **[COMPLETAR al cierre del Sprint 3]** | `target/site/jacoco` tras `mvn verify` |
| Cobertura de ramas | 93 % al cierre del Sprint 2; **[COMPLETAR]** | ídem |
| Pruebas automatizadas | 74 al cierre del Sprint 2; **[COMPLETAR]** | salida de `mvn test` |
| Quality Gates del CI | Checkstyle, pruebas y JaCoCo (mínimo 60 %) | `.github/workflows/ci.yml` |

## 3. Flujo (de GitHub Projects → Insights)
| Métrica | Definición | Valor |
|---|---|---|
| Lead time | de «Backlog» a «Done» | **[COMPLETAR]** |
| Cycle time | de «In progress» a «Done» | **[COMPLETAR]** |
| Throughput | tarjetas en Done por sprint | **[COMPLETAR]** |
| Diagrama de flujo acumulado | captura de Insights | **[COMPLETAR: adjuntar imagen]** |
| Cumplimiento de WIP | In progress ≤ 3, In review ≤ 2 | **[COMPLETAR]** |

## 4. Burndown del Sprint 3
**[COMPLETAR: adjuntar captura del gráfico de Insights]**

## 5. Análisis
**[COMPLETAR: 3 a 5 líneas del equipo sobre qué dicen los números y qué cambiarán.]**
