# Workshop Registration System – EX3 Spring Evolution

Maven multi-module project using Spring Core, Java 25 and UTF-8.

| Module | Role |
|---|---|
| `root` | Aggregator and parent of `core` and `app` |
| `core` | Aggregator and parent of the two implementation modules |
| `core/model-impl` | Implementations of the model interfaces |
| `core/logic-impl` | Facade, managers, in-memory repository, Spring configuration and tester bridge |
| `app` | Command-line application and executable uber jar |

All modules use groupId `patmal.workshops.student.impl` and version `1.0-SNAPSHOT`.
The submission tag is `EX3-Spring-Evolution`.

## 1. Requirements

- JDK 25 (`java -version` and `mvn -v` must both show Java 25)
- Maven 3.9+

## 2. One-time setup – install the API jars and the tester into the local repository

The API jars and the tester are not on Maven Central, so they are installed into `~/.m2` with
`install:install-file`, once on every computer. Place the three jars in `lib/` before running these commands.
If the EX2 API jars are already installed, only the tester needs updating.
Run all commands from the project root.

Linux / macOS / Windows cmd

```
mvn install:install-file -Dfile=lib/model-2.0.jar -DgroupId=patmal.workshops -DartifactId=model -Dversion=2.0 -Dpackaging=jar -DgeneratePom=true
mvn install:install-file -Dfile=lib/logic-2.0.jar -DgroupId=patmal.workshops -DartifactId=logic -Dversion=2.0 -Dpackaging=jar -DgeneratePom=true
mvn install:install-file -Dfile=lib/workshop-tester-3.0.jar -DgroupId=patmal.workshops -DartifactId=workshop-tester -Dversion=3.0 -Dpackaging=jar -DgeneratePom=true
```

Windows PowerShell (each `-D` argument must be quoted)

```
mvn install:install-file "-Dfile=lib/model-2.0.jar" "-DgroupId=patmal.workshops" "-DartifactId=model" "-Dversion=2.0" "-Dpackaging=jar" "-DgeneratePom=true"
mvn install:install-file "-Dfile=lib/logic-2.0.jar" "-DgroupId=patmal.workshops" "-DartifactId=logic" "-Dversion=2.0" "-Dpackaging=jar" "-DgeneratePom=true"
mvn install:install-file "-Dfile=lib/workshop-tester-3.0.jar" "-DgroupId=patmal.workshops" "-DartifactId=workshop-tester" "-Dversion=3.0" "-Dpackaging=jar" "-DgeneratePom=true"
```

The API jars stay at version 2.0. Install the tester under artifactId `workshop-tester`
even if its embedded Maven metadata uses a different name.

## 3. Build

```
mvn clean install
```

Maven builds the modules in dependency order and produces `app/target/workshop-cli.jar`.
The `exec-maven-plugin` runs tester 3.0 in a separate JVM during `verify`.
A successful run prints `RESULT: ALL OK` followed by `BUILD SUCCESS`.

I checked the failure path by temporarily changing `team.max-students` from 3 to 4.
The tester exited with code 1 and Maven failed the build. I then restored the value to 3.

## 4. Run

Use the demo students bundled in the jar

```
java -jar app/target/workshop-cli.jar
```

Or supply a UTF-8 CSV file with the header `id,name,email` and at least four students

```
java -jar app/target/workshop-cli.jar my-students.csv
```

The demo assigns the first three students to Alpha and the fourth to Beta.
With the bundled CSV, one student remains free. Each successful run overwrites
`instructors.json`, `students.json` and `teams.json` in the current folder.

To run the tester directly against the uber jar, use the command below on Windows.
On Linux / macOS replace the semicolon between the jar paths with a colon.

```
java -cp "lib/workshop-tester-3.0.jar;app/target/workshop-cli.jar" patmal.workshops.main.Main
```

## 5. Dependencies and why

The root pom manages dependency versions, including the Spring Framework,
Log4j and Jackson BOMs. The implementation modules inherit these settings through `core`.

| Library | Module / scope | Why |
|---|---|---|
| `org.springframework:spring-context` | logic-impl / compile | Spring container, component scanning and constructor injection. Available to app through logic-impl |
| `jakarta.annotation:jakarta.annotation-api` | logic-impl / compile | Repository shutdown callback with `@PreDestroy` |
| `org.apache.logging.log4j:log4j-api` | logic-impl, app / compile | Logging API |
| `org.apache.logging.log4j:log4j-core` | app / runtime | Logging implementation configured in `app/src/main/resources/log4j2.xml` |
| `commons-validator:commons-validator` | logic-impl / compile | Email validation for students and instructors |
| `com.fasterxml.jackson.core:jackson-databind` | logic-impl / compile | JSON tree model for exporting linked objects without cycles |
| `org.apache.commons:commons-csv` | logic-impl / compile | CSV parsing, including quoted fields |
| `patmal.workshops:workshop-tester` | app / test | Runs during verify and stays out of the uber jar |

The root pom also manages the compiler, shade and exec plugin versions.
The shade plugin sets the main class in the manifest and packages the runtime dependencies.

## 6. Spring configuration and bridge

`SpringConfig` scans `patmal.workshops.student.impl.logic` and its subpackages.
`WorkshopSystemImpl` delegates each call to the appropriate manager.
The managers apply the business rules and access data through `RepositoryManager`.
Within each container they share one `InMemoryRepositoryManager`, which stores the
data in insertion order and assigns workshop and team IDs.

`Main` starts an `AnnotationConfigApplicationContext` directly, gets the `WorkshopSystem`
bean and closes the context using try-with-resources.

The tester calls `patmal.workshops.student.impl.WorkshopSystemFactory.create()`.
Each call starts a new container and returns its `WorkshopSystem` bean, so each test
flow starts with an empty repository.

`TeamManager` receives the following settings through `@Value` from
`core/logic-impl/src/main/resources/application.properties`.

```properties
team.min-students=1
team.max-students=3
instructor.max-students=5
```

A team requires a workshop with an instructor. The instructor limit counts students
across all of that instructor's workshops. Validation runs before the team ID is allocated.

## 7. Bonus tasks

### 8.1 – Override a setting from the command line

The normal demo accepts Alpha with three students. Run the same jar with a limit of two.

```
java "-Dteam.max-students=2" -jar app/target/workshop-cli.jar
```

Alpha is rejected with `Maximum team size is 2`. The demo stops before exporting JSON.
Spring gives JVM system properties precedence over values loaded by `@PropertySource`.
When Spring creates `TeamManager`, `@Value` therefore resolves the limit to 2 for this
run only. The file still contains 3.

### 8.2 – Log the repository contents on shutdown

When `Main` closes the context, Spring calls the repository's `@PreDestroy` method.
The normal run with the bundled CSV ends with these log entries.

```text
INFO  [InMemoryRepositoryManager] Shutting down repository - Students: 5, Teams: 2, Workshops: 2
INFO  [Main] Spring container closed
INFO  [Main] workshop-cli finished
```

### 8.3 – CSV import

`CsvStudentImporter` checks the header and passes each record to
`StudentManager.createStudent()`. Imported students go through the same ID and
email checks as manually created students. Import stops at the first rejected record.
