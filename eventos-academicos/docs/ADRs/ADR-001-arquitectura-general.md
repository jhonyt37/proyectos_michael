# ADR-001: Estilo Arquitectónico — Monolito Modular
**Estado:** Aprobado | **Fecha:** Abril 2026

## Contexto
Equipo de 1 persona, 16 semanas, presupuesto $200 USD/mes. El sistema debe ser demostrable y bien estructurado.

## Decisión
Monolito Modular: un único proceso deployable dividido en módulos internamente desacoplados.

## Alternativas Rechazadas
- **Microservicios:** Overhead de infraestructura insostenible para 1 persona.
- **Monolito tradicional:** No cumple modificabilidad ni aplicación de patrones.

## Consecuencias
- (+) Transacciones locales para consistencia de cupos (RF-005)
- (+) Despliegue simple con Docker
- (-) Escalamiento de toda la app, no por módulo
- (Mitigación) Módulos bien delimitados facilitan extracción futura a microservicios
