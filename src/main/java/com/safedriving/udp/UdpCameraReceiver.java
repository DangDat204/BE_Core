package com.safedriving.udp;

import com.safedriving.websocket.RealTimeBroadcaster;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.util.Base64;

/**
 * UDP Server chạy background.
 * Lắng nghe trên port được cấu hình (mặc định 9090).
 *
 * Thiết bị camera trên xe gửi dữ liệu theo định dạng:
 * [8 byte: driverId (long)] + [N byte: raw JPEG frame]
 *
 * Receiver nhận xong:
 * 1. Tách driverId từ 8 byte đầu
 * 2. Encode phần còn lại thành Base64
 * 3. Gọi broadcaster để push lên WebSocket → web hiển thị ảnh
 */
public class UdpCameraReceiver {

    private static final Logger log = LoggerFactory.getLogger(UdpCameraReceiver.class);

    private final int port;
    private final int bufferSize;
    private final RealTimeBroadcaster broadcaster;

    private DatagramSocket socket;
    private Thread listenerThread;
    private volatile boolean running = false;

    public UdpCameraReceiver(int port, int bufferSize, RealTimeBroadcaster broadcaster) {
        this.port = port;
        this.bufferSize = bufferSize;
        this.broadcaster = broadcaster;
        start();
    }

    /**
     * Khởi động UDP server trên một thread riêng.
     * Không block main thread của Spring Boot.
     */
    private void start() {
        try {
            socket = new DatagramSocket(port);
            running = true;
            log.info("[UDP] Camera receiver đang lắng nghe trên port {}", port);

            listenerThread = new Thread(this::listenLoop, "udp-camera-listener");
            listenerThread.setDaemon(true); // Tự tắt khi app tắt
            listenerThread.start();

        } catch (Exception e) {
            log.error("[UDP] Không thể khởi động UDP server trên port {}: {}", port, e.getMessage());
        }
    }

    /**
     * Vòng lặp lắng nghe liên tục.
     * Mỗi packet nhận được sẽ được xử lý.
     */
    private void listenLoop() {
        byte[] buffer = new byte[bufferSize];
        DatagramPacket packet = new DatagramPacket(buffer, buffer.length);

        while (running) {
            try {
                socket.receive(packet); // Block đến khi có dữ liệu
                processPacket(packet.getData(), packet.getLength());

            } catch (Exception e) {
                if (running) {
                    log.error("[UDP] Lỗi nhận packet: {}", e.getMessage());
                }
            }
        }
    }

    /**
     * Xử lý từng UDP packet nhận được.
     *
     * Định dạng packet mà thiết bị cần gửi:
     * ┌──────────────────┬──────────────────────────────┐
     * │ 8 byte (driverId)│ N byte (JPEG frame bytes) │
     * └──────────────────┴──────────────────────────────┘
     *
     * @param data   toàn bộ bytes của packet
     * @param length số byte thực sự nhận được
     */
    private void processPacket(byte[] data, int length) {
        // Cần tối thiểu 8 byte cho driverId + ít nhất 1 byte data ảnh
        if (length < 9) {
            log.warn("[UDP] Packet quá ngắn, bỏ qua ({} bytes)", length);
            return;
        }

        // Tách 8 byte đầu → driverId
        long driverId = bytesToLong(data, 0);

        // Phần còn lại là bytes của frame ảnh JPEG
        byte[] frameBytes = new byte[length - 8];
        System.arraycopy(data, 8, frameBytes, 0, frameBytes.length);

        // Encode ảnh sang Base64 để truyền qua WebSocket (text-based)
        String base64Frame = Base64.getEncoder().encodeToString(frameBytes);

        log.debug("[UDP] Nhận frame từ driver {} ({} bytes)", driverId, frameBytes.length);

        // Push lên WebSocket để web hiển thị ngay lập tức
        broadcaster.sendCameraFrame(driverId, base64Frame);
    }

    /**
     * Chuyển 8 byte tại vị trí offset thành kiểu long (big-endian).
     */
    private long bytesToLong(byte[] data, int offset) {
        long value = 0;
        for (int i = 0; i < 8; i++) {
            value = (value << 8) | (data[offset + i] & 0xFF);
        }
        return value;
    }

    /**
     * Tắt UDP server khi Spring Boot shutdown.
     */
    @PreDestroy
    public void stop() {
        running = false;
        if (socket != null && !socket.isClosed()) {
            socket.close();
        }
        log.info("[UDP] Camera receiver đã dừng.");
    }
}
