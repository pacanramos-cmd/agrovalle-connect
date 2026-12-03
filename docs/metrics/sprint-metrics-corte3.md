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
| 3 | 21 (HU-03: 8, HU-08: 8, HU-12: 5) | 21 | `docs/sprints/sprint-3-review.md` |

Velocidad promedio = suma de puntos completados ÷ número de sprints = (0 + 8 + 21) ÷ 3 = **9,7 Story Points por sprint**.
El script, que lee `velocity.csv` con los mismos valores, muestra 9,7 al redondear.

![Velocity Chart](img/velocity.png)

*La gráfica se regenera con `scripts/metricas_github.py`. Los 10 puntos de HU-01 y HU-13 se cerraron durante el Sprint 2 como deuda
técnica del Sprint 1 y, como dice `sprint-2-planning.md`, no se acreditaron a ningún sprint; el criterio es que un punto cuenta
solo si la historia completa cumple la Definition of Done dentro de su sprint.*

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
| Lead time | creación → cierre de la issue | Promedio 50,9 días, mediana 64,1 (33 issues cerradas). Ver nota abajo. |
| Cycle time | apertura → fusión del Pull Request | Promedio 0,1 días, mediana 0,0 (23 PR fusionados) |
| Throughput | issues cerradas | 33 cerradas de 41 creadas; 8 quedan en el backlog (HU-05, 06, 07, 09, 10, 11, 14 y 15) |
| Diagrama de flujo acumulado | script y captura de Insights | ![CFD](img/cfd.png) y ![CFD de Insights](img/cfd-insights.png) |
| Cumplimiento de WIP | In progress ≤ 3, In review ≤ 2 | **[COMPLETAR]** |

Nota sobre el lead time: 25 de las 33 issues cerradas se cerraron el 2 de diciembre de 2026 en un cierre administrativo del tablero,
porque su trabajo ya estaba integrado en `main` pero las tarjetas no se habían cerrado a tiempo. Antes de ese cierre, el promedio de
las 8 issues cerradas a tiempo era de 9,1 días (mediana 0,1). Por eso el lead time de 50,9 días refleja el retraso en actualizar el
tablero y no el tiempo real de desarrollo; el indicador del desarrollo es el cycle time.

![Lead y Cycle time](img/lead_cycle.png)

## 4. Avance del Sprint 3 (Burn up de GitHub Insights)
![Burndown de Insights](img/burndown-insights.png)

GitHub Projects ofrece el gráfico Burn up, equivalente al Burndown (trabajo restante = total − completado).

## 5. Análisis
**[REVISAR EQUIPO: borrador a validar y ajustar con sus palabras]**

- La velocidad pasó de 0 puntos (Sprint 1, con las historias terminadas en el Sprint 2) a 8 en el Sprint 2 y 21 en el Sprint 3, con promedio de 9,7. El Sprint 3 incluyó HU-03, HU-08 y HU-12 con el servicio en producción.
- El cycle time de 0,1 días indica Pull Requests pequeños que se integran en horas con el CI en verde.
- El lead time alto muestra que las tarjetas no se cerraban al terminar el trabajo; el tablero se puso al día el 2 de diciembre.
- Mejora para el siguiente ciclo: cerrar la issue y mover la tarjeta a Done en el mismo Pull Request que integra el trabajo, y respetar los límites WIP (In progress ≤ 3, In review ≤ 2).
