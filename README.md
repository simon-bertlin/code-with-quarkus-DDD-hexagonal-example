# code-with-quarkus

A small Quarkus demo showing **DDD + hexagonal architecture** in Java 21, built around a closed family of `Player` types (soccer, basketball, tennis, golf).

The thing it actually demonstrates is how to dispatch on a polymorphic domain type cleanly:

- `sealed interface Player` (Java 17) — the domain owns the complete list of variants.
- `record` (Java 16) — each variant is structural data plus its own behavior.
- Pattern-matching `switch` over sealed types (Java 21) — exhaustive, no `default`, no `instanceof`.
- Polymorphism preferred when the behavior belongs to the variant (`assertEligibleToCompete()`, `sport()`); exhaustive `switch` reserved for outside-concerns like view assembly and DTO mapping.

See [`docs/demo.md`](docs/demo.md) for a walkthrough of which technique lives where and why.

## Layout

```
src/main/java/org/acme/players/
├── domain/                    # framework-free: aggregates, value objects, repository contract
├── application/               # use cases (ports + implementations), read-model views, assembler
└── framework/
    ├── input/                 # JAX-RS resources, wire DTOs, exception mappers
    └── output/persistence/    # in-memory PlayerRepository + startup seeder
```

Dependency direction points inward: `framework` → `application` → `domain`. The domain has zero Jakarta/Jackson/JAX-RS imports.

## REST endpoints

| Method | Path                          | Description                                          |
| ------ | ----------------------------- | ---------------------------------------------------- |
| GET    | `/players`                    | List all seeded players (polymorphic JSON via `type`) |
| POST   | `/players`                    | Register a player (polymorphic body via `type`)      |
| GET    | `/players/{id}/summary`       | `"Name — sport, headline stat"`                      |
| GET    | `/players/{id}/sport`         | Just the sport (`soccer`, `basketball`, …)           |
| GET    | `/players/{id}/headline-stat` | Just the marquee stat                                |
| GET    | `/players/{id}/eligibility`   | 200 if eligible; 422 with a sport-specific code if not |

Try them with the prepared requests in [`requests.http`](requests.http).

## Running

Dev mode (live reload, dev UI at <http://localhost:8080/q/dev/>):

```shell
./gradlew quarkusDev
```

Tests:

```shell
./gradlew test
```

Build a runnable jar:

```shell
./gradlew build
# → build/quarkus-app/quarkus-run.jar
java -jar build/quarkus-app/quarkus-run.jar
```

Über-jar:

```shell
./gradlew build -Dquarkus.package.jar.type=uber-jar
```

Native image (needs GraalVM, or `-Dquarkus.native.container-build=true`):

```shell
./gradlew build -Dquarkus.native.enabled=true
./build/code-with-quarkus-1.0.0-SNAPSHOT-runner
```

## Stack

Quarkus 3 · Java 21 · Gradle · REST + Jackson · JUnit 5 + RestAssured.
