# AETHERIUM VISUALS 0.32.0 — contrato de datos de Sistemas

Se incorpora `SystemsSnapshot`, un modelo inmutable y versionado para la futura vista agregada de los cinco sistemas.

El protocolo 1 define resúmenes de:
- Economía: saldo AC y comercios abiertos.
- Portales: portales permanentes y mundos alcanzables.
- Grietas: expediciones activas y próxima expiración.
- Divinidades: notificaciones no leídas y mensajes públicos autorizados.
- Civilizaciones: civilizaciones conocidas y mercados activos.

El modelo valida la versión y los valores no negativos. Es exclusivamente una estructura de presentación: no modifica estados ni ejecuta operaciones. El transporte Paper → Fabric y los receptores de payload siguen pendientes; hasta entonces el menú no debe presentar datos simulados como si fueran reales.
