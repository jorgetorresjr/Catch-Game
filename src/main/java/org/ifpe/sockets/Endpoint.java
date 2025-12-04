package org.ifpe.sockets;

import java.io.IOException;

import org.ifpe.model.Catch;
import org.ifpe.model.Player;
import org.ifpe.model.Winner;

import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.ServerEndpoint;

@ServerEndpoint(value="/catch")
public class Endpoint {

    private static Session s1;
    private static Session s2;
    private static Catch game;

    @OnOpen
    public void onOpen(Session session) throws IOException {
        if(s1==null){
            s1=session;
            game=new Catch(8,8);
            session.getBasicRemote().sendText("{\"type\":\"OPEN\",\"player\":\"PLAYER1\"}");
            session.getBasicRemote().sendText("{\"type\":\"MESSAGE\",\"message\":\"Waiting for Player 2...\",\"turn\":\"PLAYER1\",\"board\":"+boardJson()+",\"score\":"+scoreJson()+"}");
        } else if(s2==null){
            s2=session;
            session.getBasicRemote().sendText("{\"type\":\"OPEN\",\"player\":\"PLAYER2\"}");
            sendMessageToBoth("{\"type\":\"MESSAGE\",\"message\":\"Game started!\",\"turn\":\"PLAYER1\",\"board\":"+boardJson()+",\"score\":"+scoreJson()+"}");
        } else {
            session.close();
        }
    }

    @OnMessage
    public void onMessage(Session session, String msg) throws IOException {
        try {
            // parse JSON simples
            String[] parts = msg.replaceAll("[{}\"]","").split(",");
            int x=0,y=0;
            for(String p: parts){
                String[] kv = p.split(":");
                if(kv[0].trim().equals("x")) x=Integer.parseInt(kv[1]);
                if(kv[0].trim().equals("y")) y=Integer.parseInt(kv[1]);
            }

            Player player = session==s1 ? Player.PLAYER1 : Player.PLAYER2;
            Winner winner = game.move(player,x,y);

            String json;
            if(winner==Winner.NONE){
                json="{\"type\":\"MESSAGE\",\"turn\":\""+game.getTurn()+"\",\"board\":"+boardJson()+",\"score\":"+scoreJson()+"}";
            } else {
                String winnerStr = winner==Winner.PLAYER1?"PLAYER1":winner==Winner.PLAYER2?"PLAYER2":"DRAW";
                json="{\"type\":\"ENDGAME\",\"winner\":\""+winnerStr+"\",\"board\":"+boardJson()+",\"score\":"+scoreJson()+"}";
                if(s1!=null) s1.close();
                if(s2!=null) s2.close();
                s1=s2= null;
                game=null;
            }

            sendMessageToBoth(json);

        } catch(Exception e){
            session.getBasicRemote().sendText("{\"type\":\"ERROR\",\"message\":\""+e.getMessage()+"\"}");
        }
    }

    private void sendMessageToBoth(String msg) throws IOException {
        if(s1!=null) s1.getBasicRemote().sendText(msg);
        if(s2!=null) s2.getBasicRemote().sendText(msg);
    }

    private String boardJson(){
        StringBuilder sb=new StringBuilder();
        sb.append("[");
        for(int i=0;i<game.getBoard().length;i++){
            sb.append("[");
            for(int j=0;j<game.getBoard()[i].length;j++){
                sb.append("\"").append(game.getBoard()[i][j].name()).append("\"");
                if(j<game.getBoard()[i].length-1) sb.append(",");
            }
            sb.append("]");
            if(i<game.getBoard().length-1) sb.append(",");
        }
        sb.append("]");
        return sb.toString();
    }

    private String scoreJson(){
        return "{\"PLAYER1\":"+game.countPieces(Player.PLAYER1)+",\"PLAYER2\":"+game.countPieces(Player.PLAYER2)+"}";
    }
}
