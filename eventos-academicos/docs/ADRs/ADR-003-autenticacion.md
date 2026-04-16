# ADR-003: Autenticación — OAuth2 con Google Workspace
**Estado:** Aprobado | **Fecha:** Abril 2026

## Contexto
RNF-011 exige autenticación institucional. La Javeriana usa Google Workspace (@javeriana.edu.co).

## Decisión
OAuth2 con Google como IdP. Backend valida tokens JWT via Spring Security OAuth2 Resource Server. Patrón Strategy con interfaz `IAuthProvider` para soportar otros IdPs en el futuro.

## Alternativas Rechazadas
- **Auth0:** Costo adicional innecesario cuando Google Workspace ya está disponible.
- **JWT propio con contraseñas:** El sistema no debe gestionar contraseñas (riesgo de seguridad, RNF-014).

## Consecuencias
- (+) Sin almacenamiento de contraseñas
- (+) SSO institucional out-of-the-box
- (-) Dependencia de disponibilidad de Google (riesgo bajo: si Google falla, el problema es institucional)
