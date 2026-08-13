package com.safedriving.websocket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Lưu trữ 2 loại WebSocket session:
 * - WEB : trình duyệt của Admin/Manager
 * - APP : app Android của tài xế
 *
 * Kết nối phân biệt bằng query param trong URL:
 * Web → ws://host:8080/ws/realtime?type=WEB
 * App → ws://host:8080/ws/realtime?type=APP&driverId=1
 */
@Component
public class SessionRegistry {

    private static final Logger log = LoggerFactory.getLogger(SessionRegistry.class);

    // Web sessions: sessionId → WebSocketSession
    private final Map<String, WebSocketSession> webSessions = new ConcurrentHashMap<>();

    // App sessions: driverId → WebSocketSession
    private final Map<Long, WebSocketSession> appSessions = new ConcurrentHashMap<>();

    public void registerWebSession(WebSocketSession session) {
        webSessions.put(session.getId(), session);
        log.info("[Registry] Web Admin đăng ký: {}", session.getId());
    }

    public void removeWebSession(String sessionId) {
        webSessions.remove(sessionId);
    }

    public void registerAppSession(Long driverId, WebSocketSession session) {
        appSessions.put(driverId, session);
        log.info("[Registry] App Android đăng ký: driverId={}", driverId);
    }

    public void removeAppSession(Long driverId) {
        appSessions.remove(driverId);
    }

    public WebSocketSession getAppSession(Long driverId) {
        return appSessions.get(driverId);
    }

    public Collection<WebSocketSession> getAllWebSessions() {
        return webSessions.values();
    }
}
