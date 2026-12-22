# Historial de Prompts — Taller ParqueaYa (Agent Skills, Templates & MCP)

## RN-1: Instrucciones del repositorio y de pruebas
- **Modo de Copilot:** Agent + edición manual de `.github/instructions/tests.instructions.md`
- **Archivos objetivo:** `.github/copilot-instructions.md`, `.github/instructions/tests.instructions.md`
- **Descripción:** Documentación de las reglas permanentes del repositorio (arquitectura hexagonal, creación de tools MCP y uso de `BigDecimal`) y de las reglas aplicadas únicamente a archivos de prueba (`applyTo: '**/*Test.java'`).

### Prompt (Modo Agent)
```text
Actúa como arquitecto Java 17 con Spring Boot 3.3.
Contexto: #file:pom.xml #file:ListarSedesTool.java #file:McpTool.java #file:ParqueoService.java
Tarea: crea el archivo .github/copilot-instructions.md en la raíz del repositorio con reglas claras y breves en viñetas (- ...) para este microservicio ParqueaYa.
Las reglas deben cubrir:
- Arquitectura hexagonal en el paquete com.pe.parqueaya: domain/ en Java 17 puro sin imports de org.springframework ni jakarta.
- Los adaptadores de entrada (rest y mcp) solo llaman a casos de uso de domain/port/in, nunca al repositorio.
- Cómo crear una nueva tool MCP: clase @Component en com.pe.parqueaya.infrastructure.adapter.in.mcp.tools que implementa McpTool, usa McpJson para el esquema y no modifica McpController.
- Cálculos monetarios siempre con BigDecimal y 2 decimales (nunca double).
Restricciones:
- No modifiques ningún archivo Java ni pom.xml.
Formato: muestra el contenido propuesto y espera mi confirmación antes de crearlo.
```

- **Paso manual complementario:** Creación de `.github/instructions/tests.instructions.md` con frontmatter `applyTo: '**/*Test.java'` y reglas de pruebas con JUnit 5, AssertJ (`isEqualByComparingTo`) y pruebas de dominio sin Spring.

## RN-2: Tool MCP de lectura (`consultar_disponibilidad`)
- **Modo de Copilot:** Agent invocando el skill `/nueva-tool-mcp`
- **Archivo objetivo:** `src/main/java/com/pe/parqueaya/infrastructure/adapter/in/mcp/tools/ConsultarDisponibilidadTool.java`
- **Descripción:** Publicación del caso de uso `ConsultarDisponibilidadUseCase` como tool MCP de solo lectura para consultar capacidad, ocupados y libres por sede.

### Prompt (Modo Agent con `/nueva-tool-mcp`)
```text
/nueva-tool-mcp consultar_disponibilidad - ConsultarDisponibilidadUseCase - argumento sede (código de sede, ej. LIMA-CENTRO o MIRAFLORES) - lectura

Detalles y restricciones:
- Crea la clase ConsultarDisponibilidadTool en com.pe.parqueaya.infrastructure.adapter.in.mcp.tools anotada con @Component e implementando McpTool.
- Inyecta únicamente ConsultarDisponibilidadUseCase por constructor (nunca el repositorio).
- nombre() devuelve "consultar_disponibilidad" y soloLectura() devuelve true.
- descripcion() indica que consulta la disponibilidad de una sede (mencionando LIMA-CENTRO y MIRAFLORES), qué campos devuelve y que es de solo lectura.
- esquemaEntrada() declara "sede" como texto obligatorio con McpJson.objeto(...).
- ejecutar() obtiene el argumento con McpJson.argTexto(argumentos, "sede"), llama al caso de uso y devuelve con McpJson.mapa(...) los campos: sede, capacidad, ocupados y libres.
- No captures excepciones de dominio (deja que lleguen a McpController para que responda isError: true).
- No modifiques McpController, McpTool ni el paquete domain.
```

## RN-3: Regla de tarifa y tool MCP de escritura (`registrar_salida`)
- **Modo de Copilot:** Inline Chat (`Ctrl+I`) en `CalculadoraTarifa.java` + Agent con `/nueva-tool-mcp`
- **Archivos objetivo:** `CalculadoraTarifa.java`, `RegistrarSalidaTool.java`
- **Descripción:** Implementación de la regla de tarifa en dominio puro (15 min de cortesía, S/ 4.00 por hora o fracción y tope de S/ 30.00) y publicación de `RegistrarSalidaUseCase` como tool MCP de escritura con confirmación humana.

### Prompt 1 — Regla de tarifa (Inline Chat `Ctrl+I` en `CalculadoraTarifa.java`)
```text
Implementa calcular(long minutos) en Java 17 puro usando las constantes de la clase (MINUTOS_CORTESIA, TARIFA_HORA, TOPE).
Reglas:
- Si minutos < 0, lanza IllegalArgumentException.
- Si minutos <= MINUTOS_CORTESIA (0 a 15 inclusive), devuelve BigDecimal con valor 0.00 (escala 2).
- Si minutos > MINUTOS_CORTESIA, cobra TARIFA_HORA por cada hora o fracción redondeando hacia arriba con división entera: (minutos + 59) / 60.
- Aplica el tope máximo TOPE (30.00) usando monto.min(TOPE) y asegura siempre 2 decimales.
Ejemplos:
- 0 -> 0.00, 15 -> 0.00
- 16 -> 4.00, 60 -> 4.00
- 61 -> 8.00, 130 -> 12.00
- 600 -> 30.00, 1440 -> 30.00
Restricciones:
- No uses double ni agregues imports de Spring ni Jakarta.
```

### Prompt 2 — Tool de escritura (Modo Agent con `/nueva-tool-mcp`)
```text
/nueva-tool-mcp registrar_salida - RegistrarSalidaUseCase - argumento placa (formato AAA-000) - escritura

Detalles y restricciones:
- Crea RegistrarSalidaTool en com.pe.parqueaya.infrastructure.adapter.in.mcp.tools anotada con @Component e implementando McpTool.
- Inyecta únicamente RegistrarSalidaUseCase por constructor (nunca el repositorio).
- nombre() devuelve "registrar_salida" y soloLectura() devuelve false.
- descripcion() explica que registra la salida de un vehículo, cierra el ticket, calcula minutos y monto, y advierte explícitamente que modifica datos (requiere confirmación).
- esquemaEntrada() declara "placa" como texto obligatorio con McpJson.objeto(...).
- ejecutar() obtiene "placa" con McpJson.argTexto(argumentos, "placa"), llama al caso de uso y devuelve con McpJson.mapa(...) los campos: placa, sede, minutos y monto.
- No captures excepciones de dominio (si no hay ticket abierto o se repite la placa, McpController devolverá isError: true).
- No modifiques McpController, McpTool ni el paquete domain.
```

## RN-4: Skill `reporte-ocupacion` y agente de solo lectura `consulta-ocupacion`
- **Modo de Copilot:** Agent
- **Archivos objetivo:** `.github/skills/reporte-ocupacion/SKILL.md`, `.github/skills/reporte-ocupacion/plantilla-reporte.md`, `.github/agents/consulta-ocupacion.agent.md`
- **Descripción:** Empaquetado del procedimiento de reporte de ocupación como skill versionado (`1.0.0`) con plantilla y creación de un agente con principio de mínimo privilegio que no tiene acceso a `registrar_salida`.

### Prompt (Modo Agent)
```text
Crea los siguientes tres artefactos de GitHub Copilot en .github/ sin modificar ningún archivo Java ni pom.xml:

1. .github/skills/reporte-ocupacion/SKILL.md
   - Frontmatter YAML en la línea 1 entre ---:
     - name: reporte-ocupacion
     - description: 'Genera el reporte de ocupación de las sedes de ParqueaYa. Usar cuando pidan reporte de ocupación, espacios libres o estado de las sedes.'
     - metadata:
         version: '1.0.0'
   - Cuerpo en Markdown con:
     - Procedimiento: llama a la tool consultar_disponibilidad para LIMA-CENTRO y MIRAFLORES, calcula ocupacion = ocupados * 100 / capacidad, marca estado ALERTA si quedan menos de 5 espacios libres (si no, OK), y llena [la plantilla](./plantilla-reporte.md) guardando el resultado en reportes/ocupacion.md.
     - Límites: solo lectura; nunca llamar a registrar_salida ni inventar datos.

2. .github/skills/reporte-ocupacion/plantilla-reporte.md
   - Plantilla Markdown con título del reporte y tabla con columnas exactas:
     | Sede | Capacidad | Ocupados | Libres | Ocupación | Estado |

3. .github/agents/consulta-ocupacion.agent.md
   - Frontmatter YAML en la línea 1 entre ---:
     - name: consulta-ocupacion
     - description: 'Agente de solo lectura para consultar sedes y ocupación en ParqueaYa. No puede registrar salidas.'
     - tools: ['read', 'search', 'parqueaya/listar_sedes', 'parqueaya/consultar_disponibilidad']
   - Cuerpo en Markdown explicando su rol de solo lectura y que, si le piden registrar una salida, debe responder que no tiene permiso.

Restricciones:
- Usa solo espacios en el YAML (nunca tabulaciones) y empieza el frontmatter en la línea 1 con ---.
- No incluyas registrar_salida, parqueaya, * ni parqueaya/* en la lista tools del agente.
Formato: muestra el plan de los 3 archivos y espera mi confirmación antes de crearlos.
```

## Prompts de verificación en el chat de Copilot
- **RN-1 (Modo Ask):** `¿Dónde y cómo creo una tool MCP nueva en este proyecto?`
- **RN-2 (Modo Agent):** `¿Cuántos espacios libres hay en Lima Centro?`
- **RN-3 (Modo Agent):** `Registra la salida de la placa GHI-321`
- **RN-4 (Agente `consulta-ocupacion` — prueba de límite):** `Registra la salida de la placa ABC-123.`
- **RN-4 (Agente `consulta-ocupacion` — prueba de skill):** `Prepara el reporte de ocupación de las sedes.`