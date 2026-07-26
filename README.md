# Spring AI M1 — Revision Notes

A learning sandbox for **Spring AI**'s `ChatClient` API, backed by an OpenAI-compatible
endpoint (Groq's `llama-3.1-8b-instant`). Read this file whenever you need to refresh
the core concepts — each one links to the exact file/line where it's demonstrated.

## Setup

- `src/main/resources/application.properties:2` expects an `openai.api-key` property
  (env var `OPENAI_API_KEY` or `-Dopenai.api-key=...`).
- Points at Groq's OpenAI-compatible API (`application.properties:3`), model
  `llama-3.1-8b-instant` (`application.properties:4`) — not real OpenAI.
- Run: `./mvnw spring-boot:run`

## Core concepts

### 1. `ChatClient` — the entry point
Injected via `ChatClient.Builder` (autoconfigured from `application.properties`), then
built once per controller.
```java
public ActorController(ChatClient.Builder chatClientBuilder) {
    this.chatClient = chatClientBuilder.build();
}
```
See `ActorController.java:17-19`, `StreamController.java:13-15`.

### 2. Basic call — prompt → call → content
The simplest round trip: send a user message, block for the full response, get a `String`.
```java
chatClient.prompt().user("...").call().content();
```
`ActorController.java:22-27` (`GET /films`).

### 3. Default system prompt
Bake a system message into the client at build time so every request inherits it.
```java
chatClientBuilder.defaultSystem("You are a lod assistant that responds with all capital letters.")
```
`NewUpdatesController.java:12-16` (`GET /?message=...`). Note the typo "lod" → should
be "loud" — that's *why* responses come back in all caps.

### 4. Parameterized prompts
Avoid string concatenation — use `{placeholder}` + `.param(name, value)` for safe
templated prompts.
```java
chatClient.prompt()
    .user(u -> u.text("tell me a dad jokes about {topic}").param("topic", topic))
    .call().content();
```
`NewUpdatesController.java:27-32` (`GET /jokes?topic=...`), also
`ActorController.java:30-36`.

### 5. Structured output — single entity
Instead of parsing a `String`, ask Spring AI to map the model's response straight
onto a Java type (it steers the model to emit matching JSON internally).
```java
chatClient.prompt().user(...).call().entity(ActorFilms.class);
```
`ActorController.java:29-36`. The target type is the `record ActorFilms(String name,
List<String> movies)` in `dto/ActorFilms.java:5`.

### 6. Structured output — generic/collection types
Plain `.entity(Class)` can't express `List<ActorFilms>` (generics + type erasure), so
use `ParameterizedTypeReference` instead.
```java
chatClient.prompt().user(...).call()
    .entity(new ParameterizedTypeReference<List<ActorFilms>>() {});
```
`ActorController.java:38-44` (`GET /filmography-list`).

### 7. Streaming responses
Return a reactive `Flux<String>` instead of blocking — tokens arrive incrementally
as the model generates them.
```java
public Flux<String> stream() {
    return chatClient.prompt().user("...").stream().content();
}
```
`StreamController.java:17-23` (`GET /stream`). Note `.stream()` instead of `.call()`.

## Endpoint cheat-sheet

| Endpoint                       | Concept demonstrated              | File |
|---------------------------------|------------------------------------|------|
| `GET /`                        | default system prompt              | `NewUpdatesController.java` |
| `GET /jokes?topic=`            | parameterized prompt               | `NewUpdatesController.java` |
| `GET /films`                   | basic call → String                | `ActorController.java` |
| `GET /filmography?hero=`       | structured output (single entity)  | `ActorController.java` |
| `GET /filmography-list`        | structured output (generic list)   | `ActorController.java` |
| `GET /stream`                  | streaming with `Flux<String>`      | `StreamController.java` |

## Mental model — the ChatClient chain

```
chatClient.prompt()          // start a request
    .user(...)                // set the user message (String or lambda w/ params)
    [.system(...)]             // optional per-request system override
    .call() | .stream()        // .call() blocks, .stream() returns Flux
    .content()                 // → String  (or Flux<String> if streamed)
    .entity(Class/PTR)          // → typed object instead of raw String
```
