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

## ▶️ How to Run

First, start the server:

```bash
mvn exec:java -Dexec.mainClass="server.Server"
```

Then, run the client:

```bash
mvn exec:java -Dexec.mainClass="client.Client"
```

The server runs on port `5000`, and the client connects to `localhost:5000`.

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
