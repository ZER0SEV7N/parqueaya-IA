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