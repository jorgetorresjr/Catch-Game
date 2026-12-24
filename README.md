# 🎮 Catch-Game — Multiplayer Strategy Game

Catch-Game is a browser-based, two-player strategy game built with Java and JavaScript. Players take turns placing pieces on an 8×8 board and capturing small enclosed regions. The browser and server communicate in real time over WebSockets.

## 🎯 Game Features

- Two-player gameplay in a shared game session.
- Interactive 8×8 board.
- Real-time updates over WebSockets.
- Turn and move validation on the server.
- Detection and scoring of captured regions.
- Win and draw outcomes.
- Browser-based interface with live score updates.

## 🎲 How to Play

Click **Start** to connect to the game server. The first player waits for an opponent; when a second player connects, the match begins.

On their turn, each player selects the first cell of a two-cell placement:

- **Player 1** places two vertically adjacent cells.
- **Player 2** places two horizontally adjacent cells.

After each move, the game checks connected groups of empty cells. A group is captured when it contains between one and three cells and does not touch the board boundary. Captured cells count toward the score of the player who made the move.

The game ends when the board has no empty cells or the next player has no valid move. When the board is full, the player with more captured cells wins; equal scores result in a draw. If a player has no valid move, the other player wins.

## 🏗️ Architecture

### Backend

- **`Catch`** contains the board state, move rules, turn handling, region detection, and winner calculation.
- **`Endpoint`** assigns WebSocket sessions to players, validates incoming moves, and broadcasts game updates.
- **Model classes** represent cells, cell states, players, and winners.
- **`MoveMessageDecoder`** decodes incoming JSON moves. **`MessageEncoder`** and **`Message`** provide message serialization support.

### Frontend

- **`GUI.js`** connects to the WebSocket endpoint, renders the board, handles moves, and updates the score and status.
- **`Cell.js`** represents board coordinates sent to the server.
- **`index.html`** provides the game page.
- **`style.css`** styles the board and score display.

## 🛠️ Technologies & Tools

- **Backend:** Java 17, Jakarta WebSocket API, JSON-B with Eclipse Yasson.
- **Frontend:** HTML, CSS, and JavaScript ES modules.
- **Build:** Apache Maven, packaged as a WAR.
- **Runtime:** Jakarta WebSocket-compatible servlet container, such as Apache Tomcat 10.1 or later.

## 📁 Project Structure

```text
Catch-Game/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/org/ifpe/
    │   │   ├── model/
    │   │   │   ├── Catch.java
    │   │   │   ├── Cell.java
    │   │   │   ├── CellState.java
    │   │   │   ├── Player.java
    │   │   │   └── Winner.java
    │   │   └── sockets/
    │   │       ├── ConnectionType.java
    │   │       ├── Endpoint.java
    │   │       ├── Message.java
    │   │       ├── MessageEncoder.java
    │   │       └── MoveMessageDecoder.java
    │   └── webapp/
    │       ├── Cell.js
    │       ├── GUI.js
    │       ├── index.html
    │       └── style.css
    └── test/
```

## 🚀 Getting Started

### Prerequisites

- Java 17 or later.
- Apache Maven.
- Apache Tomcat 10.1 or another Jakarta WebSocket-compatible servlet container.

### 1. Clone the repository

```bash
git clone https://github.com/jorgetorresjr/Catch-Game.git
cd Catch-Game
```

### 2. Build the WAR

```bash
mvn clean package
```

The generated application archive is:

```text
target/catch-game.war
```

### 3. Deploy and open the game

Copy `target/catch-game.war` to the Tomcat `webapps` directory and start Tomcat. With the default `catch-game` context path, open:

```text
http://localhost:8080/catch-game/
```

The WebSocket endpoint is:

```text
ws://localhost:8080/catch-game/catch
```

The browser selects `ws` or `wss` to match the page's HTTP or HTTPS connection.

## 📚 Concepts & Learning Outcomes

- Object-oriented programming and game-state management in Java.
- Grid-based algorithms and two-dimensional arrays.
- Connected-component detection with graph traversal.
- Turn-based rules and server-side validation.
- WebSocket messaging and session lifecycle management.
- JavaScript DOM updates and event handling.

---

**Developed by Jorge Luís Torres**

[GitHub](https://github.com/jorgetorresjr) · [LinkedIn](https://www.linkedin.com/in/jorge-lu%C3%ADs-t/)
