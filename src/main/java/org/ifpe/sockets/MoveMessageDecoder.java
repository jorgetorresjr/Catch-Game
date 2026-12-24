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
        try (var jsonb = JsonbBuilder.create()) {
            Cell cell = jsonb.fromJson(textMessage, Cell.class);
            if (cell == null) throw new DecodeException(textMessage, "Move cannot be null");
            return cell;
        } catch (DecodeException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new DecodeException(textMessage, "Move must be a JSON object with integer x and y coordinates", e);
        } catch (Exception e) {
            throw new DecodeException(textMessage, "Could not decode move", e);
        }
    }

    @Override
    public boolean willDecode(String s) {
        return s != null && !s.isBlank();
    }
}
