package com.safedriving.udp;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Đọc cấu hình UDP từ application.yml và khởi động UdpCameraReceiver.
 */
@Configuration
public class UdpServerConfig {

    @Value("${udp.camera.port:9090}")
    private int udpPort;

    @Value("${udp.camera.buffer-size:65507}")
    private int bufferSize;

    /**
     * Tạo và trả về UdpCameraReceiver dưới dạng Spring Bean.
     * Spring sẽ gọi constructor → receiver tự động start server UDP.
     */
    @Bean
    public UdpCameraReceiver udpCameraReceiver(
            com.safedriving.websocket.RealTimeBroadcaster broadcaster) {
        return new UdpCameraReceiver(udpPort, bufferSize, broadcaster);
    }
}
