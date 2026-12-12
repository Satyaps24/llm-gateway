# LLM Gateway

A Java and Spring Boot REST API that sends chat requests to Gemini and falls back to Groq when the primary provider fails.

This learning project demonstrates a common AI application pattern: connect to a primary model, detect its failure, and route the request to a second provider.

## Features

- Check whether the API is running with `GET /hello`
- Send a chat message to Gemini with `POST /chat`
- Fall back to Groq if Gemini fails
- Simulate a Gemini failure to try the Groq fallback
- Apply time limits to requests made to both AI providers
- Validate incoming chat messages
- Return the provider name with each response

## How it works

1. `HelloController` receives a request at `POST /chat`.
2. `ChatService` asks the primary provider to generate a reply.
3. `DemoPrimaryChatProvider` sends the message to Gemini.
4. If Gemini fails, `ChatService` logs the failure and asks `GroqChatProvider` for a reply.
5. The API returns the reply and the provider name in `modelUsed`.

Set `simulatePrimaryFailure` to `true` to deliberately skip the Gemini call and exercise the Groq fallback. Set it to `false` for the normal Gemini path.

## Provider timeouts

- Gemini has a 30-second request timeout and one attempt. If it fails or times out, the gateway moves to Groq.
- Groq has a 5-second connection timeout and a 30-second response timeout.
- If Groq also fails or times out, the API returns `502 Bad Gateway` with a clear error message.

A timeout is like a timer: the gateway stops waiting after the limit, so a slow provider does not hold the request open indefinitely.

## Providers

| Role | Provider | Model | Environment variable |
| --- | --- | --- | --- |
| Primary | Google Gemini | `gemini-3.8-flash` | `GOOGLE_API_KEY` |
| Backup | Groq | `openai/gpt-oss-20b` | `GROQ_API_KEY` |

Both providers call hosted APIs and need their own API key. Keep keys in environment variables; never commit real keys to GitHub.

## Technology

- Java 21
- Spring Boot 4.2.0
- Maven
- Google Gen AI Java SDK
- Spring `RestClient` for the Groq API

## Requirements and configuration

Install Java 21. Set these environment variables on your computer:

- `GOOGLE_API_KEY`: your Google AI Studio API key
- `GROQ_API_KEY`: your Groq API key

Restart IntelliJ after adding or changing environment variables so the application can read them.

## Run the application

From the project folder, run this in PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

The API starts at `http://localhost:8080`.

## Try the API

Check that the application is running:

```http
GET http://localhost:8080/hello
```

Send a message to Gemini:

```http
POST http://localhost:8080/chat
Content-Type: application/json

{
  "message": "Explain vector search simply",
  "simulatePrimaryFailure": false
}
```

Try the Groq fallback path:

```http
POST http://localhost:8080/chat
Content-Type: application/json

{
  "message": "Explain vector search simply",
  "simulatePrimaryFailure": true
}
```

The response contains `reply` and `modelUsed`. For the normal request, `modelUsed` should name the Gemini model. For the simulated failure, it should be `groq/openai/gpt-oss-20b`.

## Run tests

```powershell
.\mvnw.cmd test
```

The GitHub Actions workflow runs the Maven tests on each push. It uses placeholder environment-variable values for CI; the tests do not need real provider keys or make live model calls.

