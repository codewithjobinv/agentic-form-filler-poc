# Agentic Form Filler

An intelligent, autonomous form-filling agent built with **Spring Boot**, **Spring AI**, and **Playwright**.

This application acts as a smart assistant that takes a user profile (JSON), opens a web form in a browser, intelligently maps the profile data to the form fields using AI, and then fills the form—but only after the user confirms the plan.

## 🚀 Features

*   **🧠 AI-Powered Reasoning**: Uses Large Language Models (Gemini via OpenAI compatibility layer) to understand form fields and map them to user profile data. It doesn't just match strings; it understands context (e.g., mapping "Date of Birth" to a complex date picker).
*   **🤖 Browser Automation**: Uses **Playwright** to drive a real web browser (Chromium). It handles navigation, complex DOM selection, and JavaScript execution.
*   **🛡️ Human-in-the-Loop**: The agent never fills a form blindly. It generates a **Plan** (Field -> Value) and presents it to the user via a web UI for confirmation or correction.
*   **🔌 Separation of Concerns**:
    *   **Agent**: Orchestrates the workflow.
    *   **AI**: Only analyzes data; never touches the browser.
    *   **Automation**: Only executes commands; never makes value decisions.
*   **🧩 Complex Field Support**: Includes logic for standard inputs, select dropdowns, and complex JavaScript-based fields (like Ninja Forms date pickers).

## 🛠️ Technology Stack

*   **Java 17+**
*   **Spring Boot 3.3.5**
*   **Spring AI** (OpenAI Starter used for Gemini compatibility)
*   **Playwright (Java)**
*   **Thymeleaf** (Frontend for User Confirmation)
*   **Maven**

## 📋 Prerequisites

1.  **Java Development Kit (JDK) 17** or higher.
2.  **Maven** (or use the included `mvnw` wrapper).
3.  **Google AI Studio API Key** (for Gemini).

## ⚙️ Configuration

The application uses `application.yaml` for configuration.

### Environment Variables

You need to set the `GOOGLE_AI_API_KEY` environment variable. You can do this in your IDE run configuration or in a `src/main/resources/application-local.yml` file (which is git-ignored by default logic if you add it).

**Option 1: `application-local.yml` (Recommended for local dev)**
Create `src/main/resources/application-local.yml`:
```yaml
GOOGLE_AI_API_KEY: your_actual_api_key_here
```

**Option 2: Environment Variable**
```bash
export GOOGLE_AI_API_KEY=your_actual_api_key_here
```

### Application Settings (`application.yaml`)

*   **AI Model**: Configured to use `gemini-2.0-flash-exp` (or `gemini-1.5-flash`) via the OpenAI compatibility endpoint.
*   **Browser**: Headless mode is configurable (currently defaults to `false` for debugging visibility).

```yaml
spring:
  ai:
    openai:
      base-url: https://generativelanguage.googleapis.com/v1beta/openai/
      chat:
        options:
          model: gemini-2.5-flash
```

## 🏃‍♂️ How to Run

1.  **Clone the repository**.
2.  **Build the project**:
    ```bash
    ./mvnw clean install
    ```
3.  **Run the application**:
    ```bash
    ./mvnw spring-boot:run
    ```
    *Or run the `WebAgentApplication` class from your IDE.*

## 🎮 Usage Flow

1.  **Start the Agent**:
    Trigger the process via an API call (or eventually a UI button).
    ```bash
    curl -X POST http://localhost:8080/start
    ```
2.  **Browser Opens**:
    The application will launch a Chromium browser and navigate to the target form URL (configured in `FormAgent.java`).
3.  **AI Analysis**:
    *   The agent scans the page for fields.
    *   It sends the field list + user profile to the AI.
    *   The AI returns a mapping plan.
4.  **User Confirmation**:
    Open your browser to:
    👉 **http://localhost:8080/confirm**
    *   Review the proposed values.
    *   The UI shows friendly labels (e.g., "First Name") instead of technical selectors.
5.  **Execution**:
    Click **"Confirm & Fill"**. The agent will type the values into the browser form.

## 🏗️ Project Structure

```
src/main/java/com/jobin/poc
├── WebAgentApplication.java    # Main entry point
├── agent
│   ├── FormAgent.java          # Core logic: Orchestrates AI and Browser
│   ├── AiClient.java           # Interface for AI
│   └── GeminiAiClient.java     # Implementation (Spring AI)
├── automation
│   ├── BrowserTool.java        # Interface for Browser
│   ├── PlaywrightBrowserTool.java # Implementation (Playwright)
│   └── DebugInspector.java     # Diagnostic tool for analyzing DOM
├── controller
│   └── web
│       └── AgentController.java # Web endpoints for UI
└── model
    └── UserProfile.java        # POJO for user data
```

## 🐛 Troubleshooting

*   **Browser not opening?**
    Ensure Playwright dependencies are downloaded. The first run might take a moment to download browser binaries.
*   **AI Error (400 Invalid Key)?**
    Check that `GOOGLE_AI_API_KEY` is set correctly.
*   **Fields not matching?**
    Use `DebugInspector.java` to analyze the page structure. Some forms (like Ninja Forms) hide inputs or use complex DOM structures that require custom extractors.

## 📝 License

This project is a Proof of Concept (PoC).
