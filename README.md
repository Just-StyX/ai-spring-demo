# Ollama Chat

A standalone, 100% offline-capable local AI chat web application built with **Spring Boot WebFlux**, **Thymeleaf**, and **Tailwind CSS**, connecting directly to a local **Ollama** instance with Apple Silicon GPU acceleration.

## Features

- **Real-Time Token Streaming:** Streams responses token-by-token over Server-Sent Events (`text/event-stream`) with an `AbortController` **Stop** button to cancel generation mid-reply.
- **100% Offline Frontend:** Bundles Tailwind CSS v4, `marked.js`, `highlight.js`, and `KaTeX` locally under `src/main/resources/static/vendor/`—no internet connection or external CDNs required at runtime.
- **Rich Markdown, Code & Math:** Renders headings, lists, blockquotes, tables, syntax-highlighted code blocks with one-click **Copy**, and inline/block LaTeX math (`$...$` / `$$...$$`).
- **Raw & Rendered Views:** Toggle individual responses or the entire chat (**Raw Mode**) between formatted HTML and raw Markdown, plus one-click response copying.
- **Live Model Selector:** Automatically discovers locally installed Ollama models via `/api/tags`.
- **System Prompt Editor & Presets:** Customize system instructions on the fly, pick from built-in presets (*Default*, *Clean Markdown*, *Java Architect*, *Code Review*, *SQL Expert*, *Study Notes*), or save custom presets to `localStorage`.
- **Multi-Session Sidebar:** Automatically saves multiple named conversations in `localStorage` with instant search filtering, rename/delete actions, a storage usage meter, and `.md` export.
- **Multimodal Image Support:** Attach, paste (`Cmd+V`), or drag-and-drop images (automatically resized via `<canvas>`), preview thumbnails, click to enlarge in a lightbox, or strip images from individual chats to free browser storage.
- **Customizable App Title:** Configure the default title in `application.yml` or click the header title in the browser to rename it on the fly.

---

## Tech Stack

- **Backend:** Java, Spring Boot (`spring-boot-starter-webflux`, `spring-boot-starter-thymeleaf`)
- **Frontend:** Thymeleaf, Vanilla JavaScript, Tailwind CSS v4 (browser runtime), Marked.js, Highlight.js, KaTeX
- **LLM Runtime:** Local [Ollama](https://ollama.com) (`http://localhost:11434/api`)

---

## Prerequisites

1. **Java 21+** (or your configured JDK version)
2. **Ollama** installed locally on macOS (via Homebrew so it runs on demand without a background daemon):
   ```bash
   brew install ollama
   ```
3. **At least one pulled model** (e.g., `gemma4:e4b` for text + vision on a 16 GB Mac):
   ```bash
   ollama pull gemma4:e4b
   ```

---

## Getting Started

### 1. Start Ollama On Demand
In a terminal tab, start the local Ollama server (uses Apple Silicon Metal GPU automatically):
```bash
ollama serve
```
*(Press `Ctrl + C` in that terminal when you are done to stop it completely.)*

### 2. Run the Spring Boot Application
In another terminal tab, start the web app:
```bash
./gradlew bootRun
```

### 3. Open the Chat UI
Visit **`http://localhost:8080`** in your browser.

---

## Configuration

Customize defaults in `src/main/resources/application.yml`:

```yaml
spring:
  application:
    name: ollama-demo

app:
  ollama:
    title: "Ollama Local Chat"
    base-url: http://localhost:11434/api
    model-name: gemma4:e4b
    temperature: 0.7
    system-prompt: "You are a helpful, concise assistant."
```

| Property | Default | Description |
| :--- | :--- | :--- |
| `app.ollama.title` | `Ollama Local Chat` | Default page and header title (overridable in browser UI) |
| `app.ollama.base-url` | `http://localhost:11434/api` | Base URL for your local Ollama REST API |
| `app.ollama.model-name` | `gemma4:e4b` | Default fallback model if none is selected in the UI |
| `app.ollama.temperature` | `0.7` | Sampling temperature passed to Ollama |
| `app.ollama.system-prompt` | `You are a helpful assistant.` | Default system prompt when no custom prompt is set |

---

## Project Structure

```text
src/main/
├── java/.../
│   ├── OllamaDemoApplication.java   # Entry point with @ConfigurationPropertiesScan
│   ├── OllamaProperties.java        # Binds app.ollama.* properties
│   ├── OllamaClient.java            # WebClient wrapper for /api/chat and /api/tags
│   ├── ChatController.java          # REST & SSE streaming endpoints (/api/ai/*)
│   └── PageController.java          # Renders the Thymeleaf chat view (/)
└── resources/
    ├── application.yml              # App & Ollama configuration
    ├── static/vendor/               # Offline JS, CSS, and KaTeX WOFF2 fonts
    └── templates/
        └── chat.html                # Single-page Thymeleaf + Tailwind chat UI
```

---

## API Endpoints

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/` | Renders the Thymeleaf chat UI |
| `GET` | `/api/ai/models` | Lists locally installed models from Ollama (`/api/tags`) |
| `POST` | `/api/ai/chat` | Non-streaming multi-turn chat completion |
| `POST` | `/api/ai/chat/stream?model=<name>` | Streams JSON token events (`{"token": "..."}`) via SSE |

---

## Managing Local Models

- **List downloaded models:** `ollama list`
- **Check active memory / GPU usage:** `ollama ps`
- **Delete a model to free disk space:** `ollama rm <model-name>`
- **Storage location (macOS):** `~/.ollama/models`
