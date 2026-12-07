# LLM Gateway

A Java and Spring Boot REST API that sends chat messages to Gemini and switches to a backup provider if the primary provider fails.

This is a learning project that demonstrates how an application can connect to a hosted AI model and handle provider failures.

## Features

- Check whether the API is running with `GET /hello`
- Send a chat message to Gemini with `POST /chat`
- Simulate a primary provider failure and receive a backup reply
- Automatically use the backup provider if the Gemini call fails
- Validate chat requests

## How it works

1. The API receives a chat request.
2. `HelloController` passes it to `ChatService`.
3. `ChatService` asks the primary provider, which calls Gemini.
4. If the primary fails, `ChatService` asks the backup provider.
5. The API returns the reply and the name of the provider used.

The backup provider currently returns a demo reply; it does not call another hosted AI model.

## Technology

- Java 21
- Spring Boot 4.2.0
- Maven
- Google Gen AI Java SDK
- Gemini API

## Run the application

Requirements: Java 21 and a Gemini API key.

Store your key in a Windows environment variable named `GOOGLE_API_KEY`. Do not put the key in this repository or commit it to GitHub. Restart IntelliJ after setting the variable.

From the project folder, run this in PowerShell:

```powershell
.\mvnw.cmd spring-boot:run