package com.safedriving.websocket;

import org.springframework.stereotype.Service;

@Service
public class RealTimeBroadcaster {

    private final RealTimeHandler realTimeHandler;

    public RealTimeBroadcaster(RealTimeHandler realTimeHandler) {
        this.realTimeHandler = realTimeHandler;
    }

    /** Gửi frame ảnh camera (Base64) đến Web Admin */
    public void sendCameraFrame(Long driverId, String base64Image) {
        String json = String.format(
                "{\"type\":\"CAMERA_FRAME\",\"driverId\":%d,\"data\":\"%s\"}",
                driverId, base64Image);
        realTimeHandler.broadcastToWeb(json); // ← chỉ gửi đến WEB, không gửi lại App
    }

    /** Gửi vị trí GPS lên bản đồ */
    public void sendGpsLocation(Long vehicleId, double lat, double lng) {
        String json = String.format(
                "{\"type\":\"GPS_LOCATION\",\"vehicleId\":%d,\"lat\":%.6f,\"lng\":%.6f}",
                vehicleId, lat, lng);
        realTimeHandler.broadcastToWeb(json);
    }

    /** Gửi cảnh báo (ngủ gật, nồng độ cồn...) */
    public void sendAlert(Long driverId, String alertMsg) {
        String json = String.format(
                "{\"type\":\"ALERT\",\"driverId\":%d,\"message\":\"%s\"}",
                driverId, alertMsg);
        realTimeHandler.broadcastToWeb(json);
    }
}
