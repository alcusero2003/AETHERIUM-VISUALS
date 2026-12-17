# AETHERIUM VISUALS 0.31.0 — panel de sistemas

El cliente Fabric conserva una única entrada «Sistemas» para Economía AC, Portales, Grietas, Divinidades y Civilizaciones.

Contrato de autoridad:
- El cliente no calcula saldos, precios, permisos, rangos, recompensas ni decisiones de NPC.
- El servidor Paper valida cada acción y es propietario del estado persistente.
- El cliente presenta los datos recibidos y envía solicitudes tipadas; nunca debe aceptar una respuesta visual como confirmación de una operación económica o de acceso.

Estado de esta entrega: se actualiza la versión del cliente y se conserva el panel unificado. El transporte de datos en vivo entre los cinco plugins Paper y el mod Fabric todavía no está implementado; requiere acordar un canal de red compartido y payloads versionados antes de mostrar estados reales. No se simulan datos para rellenar el panel.
