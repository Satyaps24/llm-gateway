# LLM Gateway

A Java and Spring Boot project that demonstrates how an API can try a primary chat service and fall back to a backup when the primary fails.

> This is currently a learning demo. Both services return simulated replies; it does not connect to a real AI model yet.

## What it can do

- Check whether the API is running with `GET /hello`
- Send a chat message with `POST /chat`
- Simulate a primary service failure and see the backup reply.

## Technology

- Java 21
- Spring Boot 4.2.0
- Maven

## Run the application

From the project folder in PowerShell:

```powershell
.\mvnw.cmd spring-boot:run