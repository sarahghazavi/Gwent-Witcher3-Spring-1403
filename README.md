# Gwent: The Witcher 3

> Developed by *Sara Ghazavi, Zahra Ghassabi, and Pardis Moradi*
> Sharif University of Technology - Spring 1403

---

## 📝 Description

This project is a **Java-based implementation of Gwent**, the strategic card game from *The Witcher 3*.

It was developed as a group course project for *Advanced Programming* at **Sharif University of Technology**. The project implements a complete desktop game experience using **Java**, **JavaFX**, and a **client-server architecture**.

The system supports user registration, login, deck building, multiplayer gameplay, in-game chat, live game spectating, game history, score tracking, and several Gwent-specific card and leader abilities.

---

## ⚙️ Features

✅ **Client-Server Architecture** — Separate client and server modules communicating through socket-based connections.

✅ **JavaFX Graphical Interface** — Interactive desktop UI for registration, profile management, deck selection, gameplay, chat, and scoreboards.

✅ **Multiplayer Gameplay** — Players can start games, send game requests, join random matches, and play against other users.

✅ **Gwent Card Mechanics** — Implements unit cards, special cards, weather effects, leaders, factions, scoring, rounds, and card abilities.

✅ **Deck Building System** — Users can choose factions, select leaders, build decks, save decks, and load previously saved decks.

✅ **User Authentication** — Includes registration, login, password validation, password recovery, and email verification.

✅ **Chat System** — Players can send messages, reply to messages, and use emoji reactions during the game.

✅ **Live Game Spectating** — Public games can be viewed through a live stream mode.

✅ **Game History & Scoreboard** — Stores finished games, match results, scores, and player rankings.

✅ **UML-Based Design** — The project includes a UML diagram describing the main classes and their relationships.

---

## 🧩 Architecture Overview

The project is organized into three main modules:

```text
client/
├── controller/
├── model/
└── view/

server/
├── controller/
├── model/
└── model/Cards/

message/
```

### Client Side

The client side is responsible for:

* JavaFX user interface
* User interaction and input handling
* Game board rendering
* Deck and leader selection
* Chat and live stream views
* Sending requests to the server

### Server Side

The server side is responsible for:

* Managing users and authentication
* Handling socket connections
* Starting and controlling games
* Applying game rules and card effects
* Managing game history, scores, and rankings
* Processing chat and game requests

### Message Layer

The `message` package provides message objects used for communication between the client and server.

---

## 🃏 Game Logic

The game logic includes multiple Gwent-specific mechanics, such as:

* Round-based gameplay
* Player lives and round scores
* Close combat, ranged, and siege rows
* Weather cards
* Leader abilities
* Special cards
* Spy, Medic, Muster, Scorch, Tight Bond, Moral Boost, Berserker, and Mardroeme abilities
* Passing turns and ending rounds
* Score calculation and winner detection

---

## 🛠️ Technical Stack

* **Language:** Java
* **GUI Framework:** JavaFX
* **Build Tool:** Maven
* **Architecture:** Client-server
* **Networking:** Java sockets
* **Data Handling:** JSON, Gson, Jackson
* **Storage:** File-based persistence
* **Email Service:** JavaMail
* **Design:** Object-oriented programming and UML modeling

---

## 📁 Project Structure

```text
.
├── client
│   ├── controller
│   ├── model
│   └── view
├── server
│   ├── controller
│   └── model
├── message
├── UML.png
├── UML.drawio
├── pom.xml
└── README.md
```

---

## Build, test, and run

Requires **JDK 21** and Maven 3.9+. A graphical desktop is required for JavaFX;
headless CI runs the game and persistence tests without opening windows.
From the repository root:

```sh
mvn clean verify
mvn exec:java -Dexec.mainClass=server.Server
```

In another terminal, from the same directory:

```sh
mvn exec:java -Dexec.mainClass=client.Client
```

The server uses port `5000`; clients connect to `localhost:5000`. Keep this
educational application on a trusted local machine. The legacy protocol uses
reflection and the account store is not designed for Internet deployment.

Mutable accounts, saved decks, logs, matchmaking, and remembered login state
now live in ignored `data/`, never under `src/test/resources` or packaged assets.
Set `GWENT_DATA_DIR` to an absolute path, or pass `-Dgwent.dataDir=/absolute/path`
to Maven, to choose another location. Use the same setting in server and client
terminals. Required directories and empty state files are initialized on demand.
Static card definitions and GUI assets remain in `src/main/resources/`.
Run from the project root because some legacy JavaFX views still use file URLs.

For existing local data, back it up and copy `Players/`, `Games/`, `stay.json`,
`random.json`, and `champions.json` from your old resource directory into the new
data directory before launching. The repository no longer ships sample account
records or duplicates the game's assets under the test tree.

## Reproducible local demo

Use an empty, disposable data directory. In **each** terminal set:

```sh
export GWENT_DATA_DIR="$PWD/data/demo"
```

After `mvn clean verify`, create fictional, preverified users and 22-card decks:

```sh
mvn exec:java -Dexec.mainClass=server.DemoData
```

The command refuses an existing Players directory with any entries, preserving
existing users. It sends no email. Start the server, then two clients in separate
terminals using the commands above. Choose login and use `DemoAlice` and `DemoBob`
with the **public, demo-only** password `Demo1234@`. Inspect a deck, add the other
demo account as a friend, and use the game menu to invite that account to play.
These are local demonstration accounts, not credentials for any external service.

![Project UML](UML.png)

## Validation

`mvn clean verify` compiles the **production** source once and runs JUnit tests
from `src/test/java` against those classes. There are no copied client/server
implementations in the test tree. Surefire fails if no tests are discovered.
The suite checks account persistence and rename/removal, JSON updates, initial
state, matchmaking/champions lists, starter selection, rounds 1–3, card power,
weather/horn/hero rules, discard/log updates, hand drawing, resets, and demo decks.
Every test uses a temporary data directory. Tests do not send email or open
network listeners or a JavaFX window. GitHub Actions runs the suite on JDK 21 and
uploads JUnit reports. GUI and live multiplayer flows still require manual testing.

## Optional email configuration

SMTP credentials are read from `GWENT_SMTP_FROM` and `GWENT_SMTP_PASSWORD`; no
credentials are embedded in source. Export them in the shell or your IDE run
configuration (`.env` files are not loaded automatically). Both are required
before email is attempted. The existing transport uses Gmail's SMTP endpoint on
port 587 with STARTTLS. Use a dedicated test mailbox for manual verification.
Without configuration, email functions return failure without connecting; the
local demo above works without SMTP. Email verification links use localhost
port `2222` in the original implementation.

---

## 📌 Project Note

This project was originally developed as a **group project** for the Advanced Programming course.

Team members:

* Sara Ghazavi
* Zahra Ghassabi
* Pardis Moradi

This repository is published on my personal GitHub portfolio with permission. The README documents the team-based nature of the project and summarizes the technical implementation.

---

## 📘 Educational Objectives

* Practice object-oriented design in a medium-sized Java project
* Implement a GUI-based desktop application using JavaFX
* Design a client-server system using socket programming
* Model game rules, player states, and card behaviors
* Work with JSON-based data handling and persistent storage
* Collaborate on a multi-module team project using Git and GitHub

---

## 👩‍💻 Authors

**Sara Ghazavi**
**Zahra Ghassabi**
**Pardis Moradi**

Sharif University of Technology

Course: Advanced Programming - Spring 1403
