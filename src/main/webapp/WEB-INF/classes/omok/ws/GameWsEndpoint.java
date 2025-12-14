package omok.ws;

import omok.service.RoomManager;
import jakarta.websocket.*;
import jakarta.websocket.server.ServerEndpoint;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@ServerEndpoint("/ws")
public class GameWsEndpoint {
    // 웹소켓 엔드포인트 구현
    private static final RoomManager roomManager = RoomManager.getInstance();
    private static final Map<Session, String> sessionRoomMap = new ConcurrentHashMap<>();

    @OnOpen
    public void onOpen(Session session) {
        // 클라이언트가 연결될 때 호출
        System.out.println("New connection: " + session.getId());
    }

    @OnMessage
    public void onMessage(Session session, String message) {
        // 1. JSON 메시지를 파싱
        // 클라이언트로부터 메시지를 받을 때 호출
        wsMessage msg = WsMessage.parse(message);

        switch (msg.type) {
            case "JOIN_ROOM" -> roomManager.joinRoom(session, msg.roomId, msg.nickname);
            case "PLACE_STONE" -> roomManager.placeStone(session, msg.roomId, msg.x, msg.y);
            case "LEAVE_ROOM" -> roomManager.leaveRoom(session, msg.roomId);
            default -> roomManager.sendError(session, "Unknown type: " + msg.type);
        }
    }
    @OnClose
    public void onClose(Session session) {
        roomManager.handleDisconnect(session);
    }
    
    @OnError
    public void onError(Session session, Throwable t) {
        roomManager.handleDisconnect(session);
    }
}