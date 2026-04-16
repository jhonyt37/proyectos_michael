# ADR-002: Base de Datos — Relacional (PostgreSQL)
**Estado:** Aprobado | **Fecha:** Abril 2026

## Contexto
RF-005 exige consistencia transaccional en inscripciones concurrentes. Presupuesto limitado.

## Decisión
PostgreSQL 16 con separación lógica de esquemas por módulo.

## Alternativas Rechazadas
- **MongoDB:** No tiene ACID nativo para transacciones multi-documento (versiones recientes lo agregan pero con overhead).
- **MySQL:** Menor soporte para tipos avanzados (JSONB, UUID nativo).

## Consecuencias
- (+) ACID nativo para control de cupos
- (+) Bloqueo optimista via Hibernate
- (+) Open source, sin costo de licencia
- (-) Esquema menos flexible que NoSQL (mitigado con JSONB para campos dinámicos como tags)
