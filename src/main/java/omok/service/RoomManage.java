package omok.service;

import omok.model.RoomState;
import jakarta.websocket.Session;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class RoomManage {
    // RoomManage 클래스 구현
    private static final RoomManage instance = new RoomManage();

    public static RoomManage getInstance() {
        return instance;
    }

    // roomID -> Room 객체 매핑
    private final Map<String, RoomState> rooms = new ConcurrentHashMap<>();

    public RoomState getOrCreateRoom(String roomId) {
        return rooms.computeIfAbsent(roomId, RoomState::new);
    }

    public void joinRoom(Session session, String roomId, String nickname) {
        RoomState room = getOrCreateRoom(roomId);
        room.join(session, nickname);
        romm.broadcastRoomState();
        room.broadcastGameState();
    }

    public void placeStone(Session session, String roomId, int x, int y) {
        RoomState room = rooms.get(roomId);
        if (room != null) {
            room.placeStone(session, x, y);
            room.broadcastGameState();
        } else {
            sendError(session, "Room not found: " + roomId);
        }

        var result = room.getGameService().placeStone(session, x, y);
        if (!result.success) {
            sendError(session, result.message());
            return;
        }
        
        room.broadcastGameState();
        if (result.gameOver()) room.broadcastGameOver(result.winner(), result.winline());
    }

    public void leaveRoom(Session session, String roomId) {
        RoomState room = rooms.get(roomId);
        if (room == null) return;
        room.leave(session);
        room.broadcastRoomState();
        room.broadcastGameState();
    }

    public void handleDisconnect(Session session) {
        // 모든 방에서 session 제거
        rooms.values().forEach(r -> r.leave(session));
    }

    public void sendError(Session session, String message) {
        try {
            session.getBasicRemote().sendText("{\"type\":\"ERROR\",\"message\":\"" + escape(message) + "\"}");
        } catch (IOException ignored) {}
    }

    private String escape(String s) { return s.replace("\"", "\\\""); }
}