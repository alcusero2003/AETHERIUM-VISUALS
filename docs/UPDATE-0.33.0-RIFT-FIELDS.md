# AETHERIUM VISUALS 0.33.0 — Campos dimensionales de Grietas

## Integración
El cliente Fabric registra el payload S2C `aetherium:rift_field` y recibe las coordenadas, el radio y el estado de cada campo físico desde AETHERIUM-GRIETAS (Paper).

## Representación
- Anillo dimensional vertical con partículas de portal y destellos.
- Renderizado únicamente a 48 bloques del jugador.
- Máximo de ocho campos renderizados por ciclo.
- Emisión reducida: actualización cada cuatro ticks, tres partículas por campo más un destello central.
- Estado visual se limpia al desconectarse del servidor.

## Autoridad
Fabric no decide acceso, rango, participantes, duración ni destino. Esos datos siguen siendo validados por Paper. El payload únicamente controla la representación visual.
