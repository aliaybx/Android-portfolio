# Simple Chatbot (Kotlin Script)

![Kotlin](https://img.shields.io/badge/Kotlin-2.x-blueviolet?logo=kotlin)
![Script](https://img.shields.io/badge/Type-Kotlin%20Script-lightgrey)
![CLI](https://img.shields.io/badge/Platform-Console-lightgrey)
![Status](https://img.shields.io/badge/Status-Completed-brightgreen)

A minimal command-line chatbot written as a **Kotlin script** (`.kts`) that demonstrates basic user interaction, input parsing, and loop-based control flow. This is a lightweight prototype exploring conversational patterns.

---

## Overview

This is a simple Kotlin script that runs a REPL (Read-Eval-Print-Loop) in the terminal. The chatbot understands three commands: `hide`, `show`, and `exit`. It serves as a foundational exercise in **Kotlin scripting**, **user input handling**, and **console application structure**.

---

## Features

- **Interactive REPL** — Continuous prompt-response cycle
- **Three Commands** — `hide`, `show`, and `exit`
- **Input Validation** — Gracefully handles unknown commands
- **Exit Handling** — Clean program termination with "Bye!" message
- **Lightweight** — Single file, zero dependencies

---

## Tech Stack

| Technology | Purpose |
|---|---|
| **Kotlin Script (.kts)** | Runtime script execution without compilation |
| **Kotlin Standard Library** | `readln()`, `println()` |

---

## What I Learned

- **Kotlin Scripting** — Writing and executing `.kts` files without a build system
- **REPL Architecture** — Infinite loop pattern for interactive command processing
- **Input Parsing** — Using `when` expressions for command dispatch
- **Control Flow** — `while(true)` with `break` for exit conditions
- **Console I/O** — Reading user input and printing formatted output

---

## How to Run

### Prerequisites
- [Kotlin Compiler](https://kotlinlang.org/docs/command-line.html)

### Run

```bash
# Navigate to the project
cd "Simple Chatbot kotlin"

# Run the script
kotlin test/test.kts
```

### Usage Example

```
Task (hide, show, exit):
hide
Hiding message in image.
Task (hide, show, exit):
show
Obtaining message from image.
Task (hide, show, exit):
exit
Bye!
```

---

## Future Improvements

- [ ] **Natural Language Processing** — Parse and respond to free-form text
- [ ] **Conversation History** — Remember context across messages
- [ ] **Multiple Users** — Support different conversation threads
- [ ] **Web API Integration** — Connect to external services for responses
- [ ] **Persistent Memory** — Save conversation state to disk
- [ ] **GUI Version** — Build a Compose-based interface

---

## License

This project is available under the MIT License. See [LICENSE](LICENSE) for details.

---

## Author

**Ali Aybx** — Junior Android/Kotlin Developer  
[GitHub](https://github.com/aliaybx) • [LinkedIn](https://www.linkedin.com/in/ali-ayoub-233632369/)