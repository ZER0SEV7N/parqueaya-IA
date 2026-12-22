---
applyTo: '**/*Test.java'
description: 'Reglas para las pruebas de ParqueaYa'
---
# Pruebas en ParqueaYa
- Usa JUnit 5 y AssertJ; compara montos BigDecimal con isEqualByComparingTo.
- Prueba cada regla de negocio con caso feliz, casos borde y caso de error.
- Prueba los servicios de dominio y aplicación sin levantar el contexto de Spring.