# Spring AI + MCP: Dog Adoption Assistant + Scheduler

This repository contains two Spring Boot applications that work together to demonstrate Spring AI with tools and vector search:

- assistant (Java): An AI-powered assistant that answers questions about adoptable dogs and can call a scheduling tool via MCP to book pickup/adoption times.
- scheduler (Kotlin): An MCP server exposing a schedule tool that the assistant can invoke to schedule a pickup time.

## How it works
- The assistant exposes an HTTP endpoint GET /ask?question=... that routes your question to a local LLM (via Ollama). It enhances answers with:
    - Chat memory stored in Postgres (JDBC chat memory repository).
    - A vector store (pgvector in Postgres) for question/answer grounding from dog descriptions.
    - A tool bridge to the scheduler MCP server, allowing the model to call schedule(dogId, dogName) to propose an appointment.
- The scheduler app registers the schedule tool and returns a timestamp ~3 days in the future.

## Prerequisites
- Java 21
- Maven 3.9+
- Docker (to run Postgres + pgvector)
- Ollama running locally with a chat model installed (defaults to qwen3). You can switch to another model supported by spring-ai-ollama.

## Quick start
1) Start the scheduler (port 8081 by default):
    - In the terminal:
      cd scheduler
      ./mvnw spring-boot:run

2) Start Postgres with pgvector for the assistant:
    - In another terminal:
      cd assistant
      docker compose -f postgres.yml up -d
      This creates a db mydatabase with user/pass sa/sa on localhost:5432.

3) Ensure Ollama is running and a model is available:
    - Install Ollama: https://ollama.com
    - Start service and pull a model, e.g.: ollama pull qwen3
    - The assistant expects Ollama on http://localhost:11434 (see assistant/src/main/resources/application.properties)

4) Start the assistant (port 8080 by default):
    - In the assistant terminal:
      ./mvnw spring-boot:run

## Test the system
- Ask a question:
  curl 'http://localhost:8080/ask?question=Suggest%20a%20dog%20for%20a%20family%20with%20kids%20and%20schedule%20a%20pickup.'

- Expected behavior:
    - The assistant will use the LLM to respond.
    - If there are dog records in the DB and vector store, it will ground answers from them; otherwise it will politely say no dogs available.
    - For scheduling requests, the assistant can call the scheduler tool; the scheduler logs a message like:
      scheduling <dogId>/<dogName> for <ISO_INSTANT>

## Seeding dog data (optional)
The AssistantApplication has a vectorize ApplicationRunner prepared to index Dog records into the vector store. You will need to:
- Insert dog records into the Postgres database (table managed by Spring Data JDBC for the Dog record). You can create a simple table and insert rows. Example SQL:

```
create table public.dog
(
id          serial
primary key,
name        varchar(255),
owner       varchar(255),
description text
);
```

```
INSERT INTO public.dog (id, name, owner, description) VALUES (1, 'Buddy', 'Pooch Palace Oslo', 'Gentle golden retriever, great with kids');
INSERT INTO public.dog (id, name, owner, description) VALUES (2, 'Luna', 'Pooch Palace Paris', 'Energetic border collie who loves to run');
INSERT INTO public.dog (id, name, owner, description) VALUES (3, 'Max', 'Pooch Palace Tokyo', 'Playful labrador mix, loves fetch and swimming');
INSERT INTO public.dog (id, name, owner, description) VALUES (4, 'Bella', 'Pooch Palace London', 'Calm and friendly beagle, perfect for apartments');
```
- Uncomment the vectorize ApplicationRunner bean in AssistantApplication (remove the // from @Bean) so that on startup the app indexes existing dog rows into the vector store.

## Configuration notes
- assistant/src/main/resources/application.properties controls:
    - spring.ai.ollama.base-url and model name (qwen3 by default).
    - spring.ai.vectorstore.pgvector.* and JDBC chat memory schema initialization.
    - spring.datasource.* to point at the Postgres in postgres.yml.
- The assistant connects to the scheduler MCP server at http://localhost:8081 (see scheduler() bean in AssistantApplication).


## Troubleshooting
- If the assistant fails at startup due to database/vector store: ensure docker compose is up (postgres) and Postgres is reachable at jdbc:postgresql://localhost:5432/mydatabase user sa password sa.
- If the assistant cannot call tools: ensure the scheduler service is up on port 8081 before starting assistant.
- If the LLM calls fail: ensure Ollama is running on localhost:11434 and the chosen model is pulled.

## What to change quickly
- To try a smaller or different LLM, edit assistant/src/main/resources/application.properties:
  spring.ai.ollama.chat.options.model=llama3.2
  and then run: ollama pull llama3.2
