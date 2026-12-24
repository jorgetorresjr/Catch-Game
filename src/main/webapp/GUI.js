import Cell from "./Cell.js";

class GUI {
    constructor() {
        this.ws = null;
        this.player = null;
        this.currentTurn = null;
        this.gameEnded = false;
        this.color = {
            PLAYER1: "black",
            PLAYER2: "red",
            P1_MARKED: "rgba(0,0,0,0.2)",
            P2_MARKED: "rgba(255,0,0,0.2)",
        };
    }

    coordinates(cell) {
        const x = cell.parentNode.rowIndex;
        const y = cell.cellIndex;
        return new Cell(x, y);
    }

    setMessage(msg) {
        document.getElementById("message").textContent = msg;
    }

    updateScore(player1Score, player2Score) {
        const score1 = document.getElementById("score1");
        const score2 = document.getElementById("score2");

        if (score1.textContent != player1Score) {
            score1.textContent = player1Score;
            score1.classList.add("score-updated");
            setTimeout(() => score1.classList.remove("score-updated"), 500);
        }

        if (score2.textContent != player2Score) {
            score2.textContent = player2Score;
            score2.classList.add("score-updated");
            setTimeout(() => score2.classList.remove("score-updated"), 500);
        }
    }

    play(event) {
        if (!this.ws || this.ws.readyState !== WebSocket.OPEN) {
            this.setMessage("Connect to a game first.");
            return;
        }
        if (this.player !== this.currentTurn) {
            this.setMessage("It's not your turn!");
            return;
        }

        const cellDestino = event.currentTarget;
        const cell = this.coordinates(cellDestino);

        this.ws.send(JSON.stringify(cell));
    }

    printBoard(matrix) {
        const table = document.querySelector("#board tbody");
        if (!Array.isArray(matrix) || matrix.length !== table.rows.length) return;
        for (let i = 0; i < matrix.length; i++) {
            if (!Array.isArray(matrix[i]) || matrix[i].length !== table.rows[i].cells.length) return;
            for (let j = 0; j < matrix[i].length; j++) {
                const td = table.rows[i].cells[j];
                td.innerHTML = "";
                td.className = "";
                td.onclick = this.play.bind(this);
                td.style.backgroundColor = "";

                const state = matrix[i][j];
                if (state === "PLAYER1" || state === "PLAYER2") {
                    td.innerHTML = `<div class="piece" style="background-color: ${this.color[state]}"></div>`;
                }
                if (state === "P1_MARKED" || state === "P2_MARKED") {
                    td.classList.add("marked");
                    td.textContent = "X";
                    td.style.backgroundColor = this.color[state];
                }
            }
        }
    }

    unsetEvents() {
        document.querySelectorAll("td").forEach((td) => (td.onclick = undefined));
    }

    readData(evt) {
        let data;
        try {
            data = JSON.parse(evt.data);
        } catch {
            this.setMessage("Received an invalid message from the server.");
            return;
        }

        let player1Score = 0;
        let player2Score = 0;

        if (data.score) {
            if (data.score.PLAYER1 !== undefined && data.score.PLAYER2 !== undefined) {
                player1Score = data.score.PLAYER1;
                player2Score = data.score.PLAYER2;
            } else if (data.score.player1 !== undefined && data.score.player2 !== undefined) {
                player1Score = data.score.player1;
                player2Score = data.score.player2;
            } else if (Array.isArray(data.score) && data.score.length >= 2) {
                player1Score = data.score[0];
                player2Score = data.score[1];
            }

            this.updateScore(player1Score, player2Score);
        }

        switch (data.connectionType || data.type) {
            case "OPEN":
                this.player = data.turn || data.player;
                document.getElementById("playerPiece").textContent = this.player;
                this.setMessage("Waiting for opponent...");
                break;

            case "MESSAGE":
                if (data.board) this.printBoard(data.board);
                if (data.turn) {
                    this.currentTurn = data.turn;
                    const msg = data.turn === this.player ? "Your turn." : "Opponent's turn.";
                    this.setMessage(msg + (data.message ? " " + data.message : ""));
                }
                break;

            case "ENDGAME":
                if (data.board) this.printBoard(data.board);
                if (data.winner === "DRAW") this.setMessage("Draw!");
                else if (data.winner === this.player) this.setMessage("You win!");
                else this.setMessage("You lose!");
                this.unsetEvents();
                if (this.ws) {
                    this.gameEnded = true;
                    this.ws.close();
                }
                break;

            case "ERROR":
                alert(data.message || "Illegal move!");
                break;
        }
    }

    startGame() {
        if (!this.ws || this.ws.readyState === WebSocket.CLOSED) {
            this.gameEnded = false;
            this.player = null;
            this.currentTurn = null;
            const protocol = window.location.protocol === "https:" ? "wss:" : "ws:";
            const contextPath = new URL(".", window.location.href).pathname.replace(/\/$/, "");
            const endpoint = `${protocol}//${window.location.host}${contextPath}/catch`;
            this.ws = new WebSocket(endpoint);
            this.ws.onopen = () => console.log("Connected to WebSocket");
            this.ws.onerror = () => this.setMessage("Could not connect to the game server.");
            this.ws.onmessage = this.readData.bind(this);
            this.ws.onclose = () => {
                if (!this.gameEnded) this.setMessage("Connection closed.");
                this.ws = null;
            };
        }
    }

    init() {
        const button = document.querySelector("input[type='button']");
        button.onclick = this.startGame.bind(this);

        const tbody = document.querySelector("#board tbody");
        tbody.innerHTML = "";
        for (let i = 0; i < 8; i++) {
            const tr = document.createElement("tr");
            tbody.appendChild(tr);
            for (let j = 0; j < 8; j++) {
                const td = document.createElement("td");
                tr.appendChild(td);
            }
        }
    }
}

document.addEventListener("DOMContentLoaded", () => {
    const gui = new GUI();
    gui.init();
});
