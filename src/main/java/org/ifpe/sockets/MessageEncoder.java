package org.ifpe.sockets;

import jakarta.json.bind.JsonbBuilder;
import jakarta.websocket.EncodeException;
import jakarta.websocket.Encoder;
import jakarta.websocket.EndpointConfig;

public class MessageEncoder implements Encoder.Text<Message> {

    @Override
    public String encode(Message message) throws EncodeException {
        return JsonbBuilder.create().toJson(message);
    }

    @Override
    public void init(EndpointConfig config) { }

    @Override
    public void destroy() { }
}
