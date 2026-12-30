# El Muro: Sistema de Cuervos Mensajeros

Práctica de Programación de Servicios y Procesos de 2.º DAM en Kotlin.

## Protocolo
- Las órdenes `CASA nombre` devuelven el lema correspondiente o un mensaje de error.
- `FIN` devuelve las estadísticas del maestre y finaliza con código 0.
- `TRAICION` finaliza con código 7 sin emitir una respuesta en stdout.
- Los registros de las órdenes se escriben en stderr.
