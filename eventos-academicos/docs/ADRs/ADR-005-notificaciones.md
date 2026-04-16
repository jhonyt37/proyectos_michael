# ADR-005: Notificaciones — Procesamiento Asíncrono (Observer)
**Estado:** Aprobado | **Fecha:** Abril 2026

## Contexto
RF-017: envío masivo de hasta 10,000 correos sin bloquear el servidor. SendGrid tiene límite de 100 emails/segundo.

## Decisión
Patrón Observer: los módulos de dominio publican eventos (`InscripcionConfirmada`, `EventoCancelado`). El módulo de Notificaciones se suscribe y procesa asincrónicamente con rate limiting.

## Alternativas Rechazadas
- **Envío síncrono:** Bloquea el thread del servidor; 10,000 emails = ~100 segundos de bloqueo.
- **RabbitMQ/Kafka:** Infraestructura adicional no justificada en esta fase. Spring Events internos son suficientes.

## Consecuencias
- (+) El organizador recibe respuesta inmediata
- (+) Rate limiting respeta límites del proveedor de correo
- (-) Consistencia eventual en notificaciones (aceptable: un correo puede tardar minutos, no segundos)
