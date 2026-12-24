package org.ifpe.sockets;

import java.io.IOException;
import org.ifpe.model.Catch;
import org.ifpe.model.Cell;
import org.ifpe.model.CellState;
import org.ifpe.model.Player;
import org.ifpe.model.Winner;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.ServerEndpoint;

@ServerEndpoint(value = "/catch", decoders = MoveMessageDecoder.class)
public class Endpoint {
    private static final Object LOCK = new Object();
    private static Session s1;
    private static Session s2;
    private static Catch game;

    @OnOpen
    public void onOpen(Session session) throws IOException {
        synchronized (LOCK) {
            if (s1 == null) {
                s1 = session;
                game = new Catch(8, 8);
                session.getBasicRemote().sendText(openJson(Player.PLAYER1));
                send(session, messageJson("MESSAGE", "Waiting for Player 2...", Player.PLAYER1, null));
            } else if (s2 == null) {
                s2 = session;
                session.getBasicRemote().sendText(openJson(Player.PLAYER2));
                broadcast(messageJson("MESSAGE", "Game started!", Player.PLAYER1, null));
            } else {
                session.close();
            }
        }
    }

    @OnMessage
    public void onMessage(Session session, Cell move) throws IOException {
        synchronized (LOCK) {
            if (session != s1 && session != s2 || game == null) {
                send(session, errorJson("This game is no longer active."));
                return;
            }
            if (move == null) {
                send(session, errorJson("Move must include x and y coordinates."));
                return;
            }

            try {
                Player player = session == s1 ? Player.PLAYER1 : Player.PLAYER2;
                Winner winner = game.move(player, move.x(), move.y());
                if (winner == Winner.NONE) {
                    broadcast(messageJson("MESSAGE", null, game.getTurn(), null));
                    return;
                }

                String winnerName = winner == Winner.DRAW ? "DRAW" : winner.name();
                broadcast(messageJson("ENDGAME", null, null, winnerName));
                closeGameSessions();
            } catch (IllegalArgumentException e) {
                send(session, errorJson(e.getMessage()));
            }
        }
    }

    @OnClose
    public void onClose(Session session) throws IOException {
        synchronized (LOCK) {
            boolean wasPlayer = session == s1 || session == s2;
            if (!wasPlayer) return;
            Session opponent = session == s1 ? s2 : s1;
            s1 = null;
            s2 = null;
            game = null;
            if (opponent != null && opponent.isOpen()) {
                send(opponent, errorJson("Opponent disconnected. Start a new game to play again."));
                opponent.close();
            }
        }
    }

    private static String openJson(Player player) {
        return "{\"connectionType\":\"OPEN\",\"turn\":\"" + player.name() + "\"}";
    }

    private static String errorJson(String message) {
        String safe = message == null ? "Invalid move." : message.replace("\\", "\\\\").replace("\"", "\\\"");
        return "{\"connectionType\":\"ERROR\",\"message\":\"" + safe + "\"}";
    }

    private static String messageJson(String type, String message, Player turn, String winner) {
        StringBuilder json = new StringBuilder("{\"connectionType\":\"").append(type).append('\"');
        if (message != null) json.append(",\"message\":\"").append(message).append('\"');
        if (turn != null) json.append(",\"turn\":\"").append(turn.name()).append('\"');
        if (winner != null) json.append(",\"winner\":\"").append(winner).append('\"');
        if (game != null) json.append(",\"board\":").append(boardJson()).append(",\"score\":").append(scoreJson());
        return json.append('}').toString();
    }

    private static String boardJson() {
        StringBuilder json = new StringBuilder("[");
        CellState[][] board = game.getBoard();
        for (int i = 0; i < board.length; i++) {
            if (i > 0) json.append(',');
            json.append('[');
            for (int j = 0; j < board[i].length; j++) {
                if (j > 0) json.append(',');
                json.append('\"').append(board[i][j].name()).append('\"');
            }
            json.append(']');
        }
        return json.append(']').toString();
    }

    private static String scoreJson() {
        return "{\"PLAYER1\":" + game.countPieces(Player.PLAYER1)
                + ",\"PLAYER2\":" + game.countPieces(Player.PLAYER2) + "}";
    }

    private static void send(Session session, String json) throws IOException {
        if (session != null && session.isOpen()) session.getBasicRemote().sendText(json);
    }

    private static void broadcast(String json) throws IOException {
        send(s1, json);
        send(s2, json);
    }

    private static void closeGameSessions() throws IOException {
        Session first = s1;
        Session second = s2;
        s1 = null;
        s2 = null;
        game = null;
        if (first != null && first.isOpen()) first.close();
        if (second != null && second.isOpen()) second.close();
    }
}
