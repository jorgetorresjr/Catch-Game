package org.ifpe.sockets;

import jakarta.json.bind.JsonbBuilder;
import jakarta.websocket.DecodeException;
import jakarta.websocket.Decoder;
import jakarta.websocket.EndpointConfig;
import org.ifpe.model.Cell;

public class MoveMessageDecoder implements Decoder.Text<Cell> {
    @Override
    public void init(EndpointConfig endpointConfig) {

    }

    @Override
    public void destroy() {
    }

    @Override
    public Cell decode(final String textMessage) throws DecodeException {
        return JsonbBuilder.create().fromJson(textMessage, Cell.class);
    }

    @Override
    public boolean willDecode(String s) {
        return true;
    }
}
