# ADR-004: Concurrencia en Cupos — Bloqueo Optimista
**Estado:** Aprobado | **Fecha:** Abril 2026

## Contexto
DA-001/DA-002: 5,000 inscripciones concurrentes en apertura de evento masivo. Los cupos nunca pueden quedar negativos.

## Decisión
Bloqueo optimista con campo `@Version` en la entidad Evento (Hibernate). Si dos transacciones compiten por el mismo cupo, la segunda recibe `OptimisticLockException` y reintenta hasta 3 veces.

## Alternativas Rechazadas
- **Cola de inscripciones (Queue):** Más robusto a escala extrema pero requiere infraestructura adicional no justificada en esta fase.
- **Bloqueo pesimista (SELECT FOR UPDATE):** Reduce throughput significativamente en alta concurrencia.

## Consecuencias
- (+) Mayor throughput que bloqueo pesimista
- (+) Cero cupos negativos garantizado
- (-) Reintentos en casos de colisión (overhead bajo en casos normales)
