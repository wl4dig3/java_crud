# java_crud

A Java REST API for managing patient records. It is built with Maven and uses Javalin and PostgreSQL.

## Requirements

- Java Development Kit (JDK) 21
- Maven

## Build

From the project root, run:

```bash
mvn clean package
```

Maven downloads the dependencies declared in `pom.xml`, compiles the source code, and creates the package at:

```text
target/java_crud-1.0-SNAPSHOT.jar
```

To compile without packaging, run `mvn clean compile`.

## Runtime configuration

Building does not require a database. To run the API, PostgreSQL must be available and the database must contain the `pacientes` table used by the application. The application reads `db.url`, `db.user`, and `db.password` from a `config.properties` file on the classpath (normally `src/main/resources/config.properties`). This configuration file and the database schema are not included in the repository; supply them for your environment, and do not commit real credentials.

The API listens on port `8080` and binds to `127.0.0.1` by default. Set `API_HOST` only when it needs to listen on another interface; in that case, deploy it behind HTTPS and appropriate network controls.

## API security

The API requires a bearer token before it starts. Set `API_TOKEN` to a randomly generated value of at least 32 non-whitespace UTF-8 bytes, and keep it out of source control. For example, generate one locally with `export API_TOKEN="$(openssl rand -hex 32)"`. Clients must send it in the `Authorization: Bearer <token>` header for API requests. CORS is not authentication; do not expose the API over plain HTTP beyond the local machine.