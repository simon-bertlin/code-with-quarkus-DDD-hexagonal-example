# Demo: Sealed Interfaces for Player Type Dispatch

This project is a small DDD / hexagonal demo. The thing it actually shows off is how to dispatch on a closed family of `Player` subtypes cleanly, using modern Java.

## The shape

A `Player` is one of four sports:

```java
public sealed interface Player
        permits SoccerPlayer, BasketballPlayer, TennisPlayer, GolfPlayer {
    PlayerId id();
    PlayerName name();
    Sport sport();
    void assertEligibleToCompete();
}
```

Each variant is a `record` carrying its sport-specific fields (a soccer player has goals, a golfer has a handicap, etc.).

## Why sealed (Java 17)

`sealed` lets the domain declare a **closed** set of subtypes. Two things follow:

1. **No surprise variants.** A new sport cannot be added by a downstream module — the domain owns the list.
2. **Exhaustive `switch`** (see below). The compiler knows every branch.

Combined with `record` (Java 16), each variant is a single line of structural data plus its own behavior.

## Polymorphism first — no switch when you don't need one

The domain prefers polymorphism over type checks. Every variant overrides:

- `Sport sport()` — identity, returns a typed enum.
- `assertEligibleToCompete()` — each sport has its own rule and its own exception subtype, declared on the variant. `CheckPlayerEligibilityUseCase` just calls `player.assertEligibleToCompete()` — no `instanceof`, no `switch`.

When a behavior is genuinely per-type, this is the cleanest answer. The use case stays one line.

## The assembler pattern (where the switch lives)

Some behaviors don't belong on the domain — formatting display strings, building wire DTOs, picking a "headline stat". Those are *outside concerns* for the application or adapter layer. The demo handles them with one component per concern: a **read model** (record) plus an **assembler** that produces it from a `Player`.

The summary endpoints (`/summary`, `/sport`, `/headline-stat`) are all backed by this single triad:

```
PlayerRepository ──► GetPlayerSummaryUseCase ──► PlayerSummaryAssembler ──► PlayerSummary (view)
                                                       │
                                                       │  one exhaustive switch
                                                       ▼
                                          SoccerPlayer  → "FWD, 573 goals"
                                          BasketballPlayer → "#23, 30.1 PPG"
                                          TennisPlayer  → "ATP #1, 24 grand slams"
                                          GolfPlayer    → "handicap 0.0, 82 tournaments won"
```

**1. The view** is a flat record — strings only, the application's output contract:

```java
public record PlayerSummary(
        String playerId,
        String playerName,
        String sport,
        String headlineStat) {}
```

**2. The assembler** is the one place per-type rendering lives. A single exhaustive `switch` over the sealed `Player`:

```java
@ApplicationScoped
public class PlayerSummaryAssembler {

    public PlayerSummary assemble(Player player) {
        String headlineStat = switch (player) {
            case SoccerPlayer s     -> "%s, %d goals".formatted(displayPosition(s.position()), s.goals().value());
            case BasketballPlayer b -> "#%d, %.1f PPG".formatted(b.number().value(), b.ppg().value());
            case TennisPlayer t     -> "ATP #%d, %d grand slams".formatted(t.ranking().value(), t.titles().value());
            case GolfPlayer g       -> "handicap %.1f, %d tournaments won".formatted(g.handicap().value(), g.tournamentsWon().value());
        };
        return new PlayerSummary(
                player.id().value(),
                player.name().value(),
                displaySport(player.sport()),
                headlineStat);
    }

    private static String displaySport(Sport s)    { /* SOCCER → "soccer", … */ }
    private static String displayPosition(Position p) { /* FWD → "FWD", … */ }
}
```

Notes:

- **No `default`.** Sealed + exhaustive `switch` = adding a fifth sport produces a compile error here. You can't forget a case.
- **`displaySport` / `displayPosition` are private switches** inside the assembler. They exist so the *wire format* is decoupled from the *enum name* — renaming `Sport.SOCCER` to `Sport.FOOTBALL_EU` does **not** silently change the API response.
- **The assembler is `@ApplicationScoped`** and injected. That makes it trivially mockable in tests, and Quarkus handles its lifecycle.

**3. The use case** is one line — fetch and assemble:

```java
@Override
public PlayerSummary execute(PlayerId id) {
    return assembler.assemble(
            repository.findById(id).orElseThrow(() -> new PlayerNotFoundException(id)));
}
```

**4. The resource** is also dumb — it just projects fields of the view:

```java
@GET @Path("/{id}/sport") @Produces(TEXT_PLAIN)
public String sport(@PathParam("id") String id) {
    return getPlayerSummary.execute(new PlayerId(id)).sport();
}
```

Three endpoints, one use case, one switch. Adding a fourth or fifth projection (e.g. `/players/{id}/name`) costs one resource method — no domain or assembler changes.

## Where each technique lives

| Concern                          | Technique                   | Location                                |
| -------------------------------- | --------------------------- | --------------------------------------- |
| "What sport is this?"            | Polymorphic `sport()`       | `Player` + each variant                 |
| "Is this player eligible?"       | Polymorphic + own exception | `Player.assertEligibleToCompete()`      |
| Build the `PlayerSummary` view   | Exhaustive `switch`         | `PlayerSummaryAssembler` (application)  |
| Wire DTO ← domain (`toDto`)      | Exhaustive `switch`         | `PlayerDtoMapper` (adapter)             |
| Wire DTO → domain (`toDomain`)   | Polymorphism on `PlayerDto` | each `*PlayerDto.toDomain()`            |

Rule of thumb: **if the behavior belongs to the variant, put it on the variant. If the behavior belongs to an outside concern (rendering, persistence mapping), keep the variant as data and use one exhaustive `switch` from that outside concern.** Both stay safe because the type is sealed.

## Adding a new per-type endpoint

Say you want `/players/{id}/scouting-report` — a paragraph describing strengths/weaknesses per sport. Walk this decision tree:

**1. Does the endpoint need anything sport-specific?**
   - No → just call a domain method polymorphically. Done.
   - Yes → keep reading.

**2. Does an existing read model already carry the field?**
   - Yes → add a resource method that picks the field from `PlayerSummary`. No new use case, no new switch. (This is how `/sport` and `/headline-stat` were added on top of `/summary`.)
   - No → create a new read model + assembler. Keep reading.

**3. Build the triad, same shape as `PlayerSummary`:**

   a. **View** in `application/views/`:
   ```java
   public record ScoutingReport(String playerId, String summary, String strengths, String weaknesses) {}
   ```

   b. **Assembler** in `application/`:
   ```java
   @ApplicationScoped
   public class ScoutingReportAssembler {
       public ScoutingReport assemble(Player player) {
           return switch (player) {
               case SoccerPlayer s     -> new ScoutingReport(...);
               case BasketballPlayer b -> new ScoutingReport(...);
               case TennisPlayer t     -> new ScoutingReport(...);
               case GolfPlayer g       -> new ScoutingReport(...);
           };
       }
   }
   ```

   c. **Port + use case** in `application/ports/` and `application/usecases/` — one line each, mirroring `GetPlayerSummary`.

   d. **Resource method** that calls the use case and returns/serializes the view.

**Key rules to keep the design coherent:**

- The switch **always** lives in an assembler, never in the resource or the domain. The resource is dumb. The domain is data + invariants.
- The view is **strings** (the application's output contract). Anything that smells like display formatting (`"FWD"`, `"soccer"`, `"%.1f PPG"`) belongs in the assembler — never in the domain.
- One read model = one assembler. If a new endpoint needs a fundamentally different shape, build a new triad rather than overloading `PlayerSummary` with optional fields.
- Re-use is welcome: a `ScoutingReportAssembler` is free to call `playerSummaryAssembler.assemble(...)` if it wants a `PlayerSummary` as part of its report.

## Adding a new sport

The codebase is sealed in three places that all need to know about a new variant. The compiler will walk you through each one:

1. **Domain** — new record + `permits` clause on `Player` and (if it has an eligibility rule) on `PlayerEligibilityException`. Also a new constant in the `Sport` enum.
2. **Wire** — new `*PlayerDto` record, added to `PlayerDto`'s `permits` clause and to its `@JsonSubTypes`.
3. **Switches** — the compiler now fails in every exhaustive `switch` (the assembler, `PlayerDtoMapper.toDto`, any future assembler). Fix each one and you're done.

That last step is the whole reason sealed types are worth it: **the compiler is your checklist.** No runtime surprises, no forgotten branches.
