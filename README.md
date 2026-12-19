# API de soporte técnico

Proyecto base para el [examen de pruebas unitarias](EXAMEN.md), inspirado en las capas y reglas de `spring-introduccion`. La aplicación de técnicos y tickets está implementada. Se entregan las dependencias de JUnit Jupiter y Mockito; los estudiantes deben implementar las pruebas unitarias.

El examen cubre **únicamente `TecnicoService` y `TicketService`**. Los estudiantes prueban los servicios reales y simulan los repositorios con Mockito.

## Requisitos y versiones

- JDK 21.
- Spring Boot 4.1.2 y Lombok 1.18.48, como en el proyecto de clase.
- Maven Wrapper incluido: Maven 3.9.11.
- PostgreSQL para ejecutar la API. **No se necesita PostgreSQL para compilar ni para las pruebas unitarias del examen.**

## Estructura

```text
soporte-unit-testing/
├── EXAMEN.md
├── README.md
├── pom.xml
├── mvnw
├── mvnw.cmd
├── .mvn/wrapper/maven-wrapper.properties
└── src/main/
    ├── java/com/codigo/soporte/
    │   ├── SoporteApplication.java
    │   ├── config/       # Reloj UTC inyectable
    │   ├── controller/   # Endpoints REST
    │   ├── dto/          # Entradas validadas y respuestas
    │   ├── entity/       # TecnicoEntity y TicketEntity
    │   ├── exception/    # Errores de negocio: 400, 404 y 409
    │   ├── repository/   # Repositorios Spring Data JPA
    │   └── service/      # TecnicoService y TicketService
    └── resources/application.properties
```

No se entrega carpeta `src/test`. Las entidades y los DTO usan getters y setters generados por Lombok. Los servicios reciben sus dependencias por constructor; `TicketService` recibe también un `java.time.Clock` para determinar la fecha actual.

## Compilar

Desde `projects/soporte-unit-testing`:

```sh
./mvnw -version
./mvnw -B -ntp clean package -DskipTests
```

Maven descarga las dependencias durante la primera compilación. El artefacto ejecutable es `target/soporte-unit-testing-1.0.0-SNAPSHOT.jar`.

En Windows, sustituye `./mvnw` por `.\mvnw.cmd`.

## Ejecutar las pruebas

Una vez escritas las pruebas del examen:

```sh
./mvnw clean test
```

El proyecto inicial no tiene pruebas: un resultado `BUILD SUCCESS` por sí solo no demuestra que se haya ejecutado ninguna. Una vez escritas, revisa el resumen de Maven Surefire para comprobar cuántas se ejecutaron y si hubo fallos o errores.

## Ejecutar la API con PostgreSQL

Usa una base local dedicada llamada `soporte_examen`, previamente creada. La aplicación crea o actualiza sus tablas mediante `ddl-auto=update`; no crea la base ni inserta datos iniciales.

| Variable | Valor local predeterminado | Uso |
| --- | --- | --- |
| `DB_URL` | `jdbc:postgresql://localhost:5432/soporte_examen` | Conexión a PostgreSQL |
| `DB_USERNAME` | `postgres` | Usuario de la base |
| `DB_PASSWORD` | `admin` | Contraseña local de ejemplo |
| `SERVER_PORT` | `8080` | Puerto HTTP |

Configura las variables con los valores de tu instalación en la terminal o en IntelliJ. Los valores predeterminados son de desarrollo; no incluyas credenciales reales en la entrega. El archivo `.env` no se carga automáticamente.

```sh
./mvnw spring-boot:run
```

También puedes ejecutar el JAR compilado:

```sh
java -jar target/soporte-unit-testing-1.0.0-SNAPSHOT.jar
```

La clase principal es `com.codigo.soporte.SoporteApplication`. La API escucha en `http://localhost:8080`; la ruta `/` devuelve 404. Una consulta inicial a `GET /api/v1/tickets` devuelve `[]`. Registra un técnico antes de crear un ticket y utiliza su identificador en `tecnicoId`.

### IntelliJ IDEA

1. Abre `pom.xml` como proyecto Maven.
2. Selecciona JDK 21 para el proyecto y para Maven.
3. Recarga Maven y comprueba que el procesamiento de anotaciones de Lombok esté habilitado.
4. Ejecuta `SoporteApplication` con las variables de conexión, o las pruebas directamente desde el IDE sin arrancar la API.

## Endpoints

| Método | Ruta | Resultado |
| --- | --- | --- |
| `POST` | `/api/v1/tecnicos` | Registra un técnico: 201; datos inválidos: 400; duplicado: 409 |
| `GET` | `/api/v1/tecnicos/{id}` | Consulta un técnico: 200 o 404 |
| `POST` | `/api/v1/tickets` | Crea un ticket: 201; regla incumplida: 400; técnico inexistente: 404 |
| `PATCH` | `/api/v1/tickets/{id}/resolver` | Resuelve un ticket: 200; regla incumplida: 400; inexistente: 404 |
| `PATCH` | `/api/v1/tickets/{id}/titulo` | Cambia el título: 200; regla incumplida: 400; inexistente: 404 |
| `GET` | `/api/v1/tickets` | Lista todos los tickets: 200 |
| `GET` | `/api/v1/tickets/tecnico/{tecnicoId}` | Lista tickets del técnico: 200; técnico inexistente: 404 |

### Cuerpos de ejemplo

Registrar un técnico:

```json
{
  "username": "ana.soporte",
  "email": "ANA@EJEMPLO.COM",
  "nombre": "Ana Torres"
}
```

Crear un ticket (sustituye el UUID por el del técnico registrado y usa hoy o una fecha futura en UTC):

```json
{
  "titulo": "Revisar impresora 2",
  "descripcion": "La impresora no responde",
  "fechaLimite": "2026-12-20",
  "tecnicoId": "ec773a69-7f88-42bf-9ab4-afd2fb31b688"
}
```

Cambiar el título:

```json
{
  "titulo": "Revisar conexión de impresora"
}
```

Los identificadores, la fecha de creación, el estado inicial y el contador de tickets se asignan en el servidor. Los listados incluyen tickets abiertos y resueltos y no garantizan un orden específico. Las reglas detalladas están en [EXAMEN.md](EXAMEN.md).

## Problemas frecuentes

- **Versión de Java incorrecta:** comprueba `./mvnw -version` y `JAVA_HOME`.
- **No se encuentran getters o setters:** recarga Maven y habilita el procesamiento de anotaciones; verifica con la compilación por terminal.
- **Error de conexión o base inexistente:** comprueba PostgreSQL, la existencia de `soporte_examen` y las variables `DB_*`. Esto afecta al arranque de la API, no a las pruebas unitarias aisladas.
- **Puerto ocupado:** establece, por ejemplo, `SERVER_PORT=8081`.
- **Pruebas que intentan conectarse a PostgreSQL:** revisa si están levantando el contexto de Spring en lugar de instanciar el servicio con repositorios simulados.
