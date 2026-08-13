package com.safedriving.websocket;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

/**
 * Cấu hình WebSocket endpoint.
 * Client (web browser) kết nối vào ws://localhost:8080/ws/realtime
 * để nhận dữ liệu real-time (frame ảnh camera + vị trí GPS).
 */
@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final RealTimeHandler realTimeHandler;

    public WebSocketConfig(RealTimeHandler realTimeHandler) {
        this.realTimeHandler = realTimeHandler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry
                .addHandler(realTimeHandler, "/ws/realtime")
                // Cho phép tất cả origin kết nối (dev môi trường local)
                // Nếu lên production thì đổi thành domain cụ thể
                .setAllowedOrigins("*");
    }
}
