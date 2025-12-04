package org.ifpe.sockets;

import java.util.Map;
import org.ifpe.model.Player;

public class Message {

    private ConnectionType type;
    private String turn;
    private String[][] board;
    private String winner;
    private String message;
    private Map<String, Integer> score;

    public Message() { }

    public Message(ConnectionType type, Player turn) {
        this.type = type;
        this.turn = turn.name();
    }

    public Message(ConnectionType type, Player turn, String[][] board, String message, Map<String,Integer> score) {
        this.type = type;
        this.turn = turn.name();
        this.board = board;
        this.message = message;
        this.score = score;
    }

    public Message(ConnectionType type, Player winner, String[][] board, Map<String,Integer> score) {
        this.type = type;
        this.winner = (winner != null) ? winner.name() : "DRAW";
        this.board = board;
        this.score = score;
    }

    public Message(ConnectionType type, String message) {
        this.type = type;
        this.message = message;
    }

    public ConnectionType getType() { return type; }
    public void setType(ConnectionType type) { this.type = type; }

    public String getTurn() { return turn; }
    public void setTurn(String turn) { this.turn = turn; }

    public String[][] getBoard() { return board; }
    public void setBoard(String[][] board) { this.board = board; }

    public String getWinner() { return winner; }
    public void setWinner(String winner) { this.winner = winner; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Map<String, Integer> getScore() { return score; }
    public void setScore(Map<String, Integer> score) { this.score = score; }
}
