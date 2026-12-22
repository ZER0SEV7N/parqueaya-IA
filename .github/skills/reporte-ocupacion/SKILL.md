---
name: reporte-ocupacion
description: 'Genera el reporte de ocupación de las sedes de ParqueaYa. Usar cuando pidan reporte de ocupación, espacios libres o estado de las sedes.'
metadata:
  version: '1.0.0'
---

# Reporte de ocupación

## Procedimiento

1. Llama a la tool `consultar_disponibilidad` para las sedes `LIMA-CENTRO` y `MIRAFLORES`.
2. Para cada sede, calcula la ocupación como `ocupados * 100 / capacidad` y los espacios libres según los datos consultados.
3. Marca el estado como `ALERTA` si quedan menos de 5 espacios libres; en caso contrario, marca `OK`.
4. Completa la [plantilla](./plantilla-reporte.md) con los datos consultados y los cálculos.
5. Guarda el resultado en `reportes/ocupacion.md`.

## Límites

- La consulta es solo de lectura.
- Nunca llames a `registrar_salida`.
- Nunca inventes datos; si falta información, indícalo en el reporte.
