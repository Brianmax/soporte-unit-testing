# Examen práctico: pruebas unitarias

**Proyecto:** API de soporte técnico.  
**Duración sugerida:** 4 horas.  
**Puntaje:** 20 puntos.  
**Modalidad:** individual, sobre el código de producción entregado.

## 1. Objetivo

El equipo de soporte ya dispone de una API para registrar técnicos y gestionar sus tickets. Antes de continuar su desarrollo, necesita una suite que compruebe las reglas de negocio y detecte regresiones.

Tu trabajo es **implementar pruebas unitarias únicamente de la capa `service`: `TecnicoService` y `TicketService`**. La API está terminada y conserva la arquitectura por capas de `spring-introduccion`.

Se evaluarán las aserciones, los casos de éxito, error y borde, el aislamiento de dependencias y las interacciones con los repositorios.

## 2. Material entregado y alcance

El proyecto incluye Java 21, Spring Boot 4.1.2, Maven Wrapper 3.9.11, JPA, PostgreSQL, Lombok, controladores, DTO, entidades, excepciones y servicios. JUnit Jupiter y Mockito ya están disponibles mediante la dependencia de test.

**Únicas clases que debes cubrir:**

- `com.codigo.soporte.service.TecnicoService`.
- `com.codigo.soporte.service.TicketService`.

Los repositorios se simulan con Mockito. Los DTO y las entidades se utilizan como datos de entrada y salida para comprobar el comportamiento del servicio. No se piden pruebas propias de controladores, repositorios, DTO, entidades, excepciones, configuración ni de la clase principal.

Debes crear:

- `src/test/java/com/codigo/soporte/service/TecnicoServiceTest.java`.
- `src/test/java/com/codigo/soporte/service/TicketServiceTest.java`.
- `RESULTADOS.md` con la evidencia descrita al final.

Puedes agregar clases auxiliares dentro de `src/test/java`. Mantén el código de `src/main` tal como se entrega. Si encuentras una contradicción entre el enunciado y el código, comunícala al docente antes de cambiar la aplicación.

Las pruebas deben:

1. Ejecutarse con JUnit Jupiter y Mockito, instanciando servicios reales e inyectando repositorios simulados.
2. Funcionar sin arrancar Spring, un servidor HTTP o PostgreSQL. No uses `@SpringBootTest`, `@DataJpaTest`, `@WebMvcTest`, `@MockitoBean`, Testcontainers ni una base H2.
3. Organizar cada caso con Arrange, Act y Assert y nombres que expliquen el comportamiento.
4. Usar datos nuevos por caso y no depender del orden de ejecución.
5. Comprobar resultados y efectos: el DTO, las entidades guardadas, los contadores y las operaciones que no deben ocurrir ante un rechazo.

El objeto bajo prueba es el servicio real. No lo sustituyas por un mock ni invoques métodos privados mediante reflexión. Comprueba las reglas de negocio a través de los métodos públicos del servicio.

**Frontera del examen:** las anotaciones de validación de los DTO se ejecutan en la capa HTTP, no automáticamente al llamar al servicio desde una prueba unitaria. Salvo los títulos inválidos expresamente indicados, usa entradas no nulas y con tamaños y formatos válidos. No se evalúan validación HTTP, serialización JSON, ejecución de consultas SQL, transacciones ni solicitudes concurrentes.

## 3. Reglas implementadas

### A. Técnicos

`TecnicoService` recibe un `TecnicoRepository` por constructor.

#### `registrar(TecnicoRequest)`

1. Elimina espacios de los extremos de `username`, `email` y `nombre`.
2. Convierte el email a minúsculas. El username conserva mayúsculas y minúsculas.
3. Consulta primero el username normalizado y después el email normalizado.
4. Si el username existe, lanza `RecursoDuplicadoException` y no consulta el email ni guarda.
5. Si el email existe, lanza `RecursoDuplicadoException` y no guarda.
6. Guarda un técnico con cero tickets activos y devuelve un DTO construido a partir de la entidad **devuelta por `save`**, incluido su identificador.
7. Si `save` falla, propaga la excepción del repositorio.

#### `buscarPorId(UUID)`

- Devuelve todos los campos del técnico encontrado en un `TecnicoResponse`.
- Si no existe, lanza `RecursoNoEncontradoException`.
- Esta operación no guarda cambios.

### B. Tickets

`TicketService` recibe `TicketRepository`, `TecnicoRepository` y `Clock` por constructor.

#### `crear(TicketRequest)`

Las comprobaciones se realizan en este orden:

1. Recorta el título. Solo admite letras (incluidas letras acentuadas), números y espacios; no admite signos ni un título vacío tras recortarlo.
2. La fecha límite debe ser **hoy o posterior**. Hoy se obtiene con `LocalDate.now(clock)`.
3. El técnico debe existir.
4. El técnico debe tener **menos de 5 tickets activos**.

Un título o fecha inválidos producen `ReglaNegocioException` antes de consultar los repositorios. Un técnico inexistente produce `RecursoNoEncontradoException`. Un técnico con 5 o más tickets activos produce `ReglaNegocioException`. Ningún rechazo guarda entidades.

Si los datos son válidos:

- Guarda el título y la descripción sin espacios en los extremos.
- Asigna fecha de creación igual a hoy, conserva la fecha límite y asocia al técnico encontrado.
- Inicializa `resuelto = false`.
- Incrementa en uno los tickets activos del técnico.
- Guarda el ticket y el técnico una vez cada uno.
- Devuelve un `TicketResponse` construido a partir del ticket devuelto por `save`.

#### `resolver(UUID)`

1. Busca el ticket. Si no existe, lanza `RecursoNoEncontradoException`.
2. Si ya está resuelto, lanza `ReglaNegocioException`.
3. Si el técnico tiene un contador menor o igual a cero, lanza `ReglaNegocioException`.
4. Si pasa las validaciones, marca el ticket como resuelto, resta uno al contador y guarda ambas entidades.

En todos los rechazos se conservan el estado del ticket y el contador y no se guarda ninguna entidad. Resolver un ticket con contador 1 debe dejar el contador en 0. No se realiza una nueva búsqueda del técnico: se utiliza el asociado al ticket.

#### `cambiarTitulo(UUID, String)`

- Primero normaliza y valida el título con las mismas reglas de creación.
- Después busca el ticket; si no existe, lanza `RecursoNoEncontradoException`.
- Si está resuelto, lanza `ReglaNegocioException`.
- Si está abierto, cambia únicamente el título, guarda el ticket y devuelve su DTO.
- No modifica el estado, las fechas, la descripción, el técnico ni su contador; tampoco guarda al técnico.
- Un rechazo no modifica ni guarda entidades.

#### `listar()` y `listarPorTecnico(UUID)`

- Transforman las entidades devueltas por el repositorio en DTO, incluidos los identificadores y el estado.
- Devuelven una lista vacía cuando no hay tickets; no devuelven `null`.
- Incluyen tickets abiertos y resueltos.
- `listarPorTecnico` comprueba primero `existsById`. Si el técnico no existe, lanza `RecursoNoEncontradoException` sin consultar los tickets.
- Las consultas no guardan entidades. No se exige un orden de resultados distinto del recibido del repositorio.

## 4. Técnicas obligatorias

- Al menos una prueba parametrizada para un límite de negocio.
- `ArgumentCaptor` para comprobar el técnico registrado y el ticket creado, incluidos los cambios del contador asociado.
- Verificación de que `save` se invoca una vez en los caminos de éxito correspondientes.
- Verificación de ausencia de escrituras o de interacciones cuando lo exige el escenario. Una lectura permitida no es lo mismo que ninguna interacción.
- Aserciones específicas de las excepciones y de los campos relevantes. `assertNotNull` o comprobar el tamaño de una lista no basta para validar un mapeo.
- Al menos un caso por servicio en el que el repositorio devuelva desde `save` una entidad con un ID asignado conocido, y se compruebe ese ID en la respuesta. Los mocks no generan UUID automáticamente.
- Un reloj fijo para las pruebas de creación. Usa `Clock.fixed` con una zona explícita, por ejemplo UTC, y deriva ayer, hoy y mañana a partir de esa fecha. No dependas de la fecha de la computadora ni de esperas con `Thread.sleep`.

Puedes construir las entidades y los DTO con sus setters. Usa un servicio real, repositorios Mockito y un `Clock` fijo real. Las anotaciones de Spring y JPA no necesitan ejecutarse para probar estas reglas.

## 5. Ejecución y entrega

Desde la carpeta del proyecto:

```sh
./mvnw clean test
```

No uses `-DskipTests` en la evidencia del examen. Las pruebas deben funcionar sin variables de conexión, sin PostgreSQL y sin un servidor iniciado.

Entrega una carpeta comprimida o un repositorio con:

- El proyecto completo, conservando el código de producción.
- Las pruebas en `src/test/java` y el `pom.xml` del proyecto.
- Maven Wrapper, incluidos `.mvn/wrapper/maven-wrapper.properties`, `mvnw` y `mvnw.cmd`.
- `RESULTADOS.md` con:
  - Comandos utilizados y versiones de Java y Maven.
  - Resumen de Surefire: pruebas ejecutadas, fallos, errores y pruebas omitidas.
  - Explicación breve del caso de borde que consideres más importante y cómo lo comprueba tu prueba.
- `evidencia/test.txt` con la salida de la ejecución final.

No entregues `target/`, archivos del IDE, credenciales ni dependencias descargadas. El docente ejecutará la suite con `./mvnw clean test`.

## 6. Rúbrica — 20 puntos

| Criterio | Puntos | Distribución |
| --- | --- | --- |
| Pruebas de técnicos | 4 | Registro, normalización y mapeo: 1,5. Duplicados: 1. Búsqueda existente/inexistente: 1. Error del repositorio: 0,5 |
| Creación de tickets | 5 | Camino correcto, mapeo y capturas: 2. Límite 4/5/6: 1. Fechas y reloj: 1. Título y técnico inexistente: 1 |
| Resolución de tickets | 4 | Resolución correcta y contador: 2. Inexistente o ya resuelto: 1. Contador inválido y ausencia de efectos: 1 |
| Edición y consultas | 3 | Cambio de título y rechazos: 1,5. Listados, mapeos, vacíos y técnico inexistente: 1,5 |
| Calidad y aislamiento | 3 | Servicios reales, mocks y ejecución independiente de Spring/BD: 1,5. AAA, nombres claros, datos independientes y parametrización: 1,5 |
| Evidencia y explicación | 1 | Evidencia de ejecución reproducible y explicación de un caso de borde |
| **Total** | **20** | |

Se otorga puntaje parcial por comportamientos comprobados. Una prueba que solo ejecuta código, replica la implementación sin verificar sus resultados o comprueba únicamente un mock no acredita la regla de negocio.

## 7. Distribución sugerida del tiempo

| Actividad | Minutos |
| --- | --- |
| Leer el código y preparar los datos | 20 |
| Pruebas de técnicos | 35 |
| Creación de tickets y límites | 55 |
| Resolución, edición y consultas | 65 |
| Revisar aserciones y ejecutar la suite | 40 |
| Evidencia y revisión de entrega | 25 |
| **Total** | **240** |

Se permite consultar los apuntes, la documentación oficial y el proyecto de clase. La suite entregada debe ser trabajo del estudiante. No es necesario ejecutar la API para completar el examen.
