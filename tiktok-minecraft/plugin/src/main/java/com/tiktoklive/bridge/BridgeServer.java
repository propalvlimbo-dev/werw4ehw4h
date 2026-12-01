package com.tiktoklive.bridge;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.function.Consumer;
import java.util.logging.Logger;

/**
 * Простой TCP-сервер: принимает подключение от Node.js-слушателя и построчно
 * читает JSON-события (по одному объекту на строку), затем передаёт их выше
 * через колбэк onEvent.
 */
public class BridgeServer implements Runnable {

    private final int port;
    private final Consumer<Map<String, Object>> onEvent;
    private final Logger logger;
    private volatile boolean running = true;
    private ServerSocket serverSocket;

    public BridgeServer(int port, Consumer<Map<String, Object>> onEvent, Logger logger) {
        this.port = port;
        this.onEvent = onEvent;
        this.logger = logger;
    }

    @Override
    public void run() {
        try {
            serverSocket = new ServerSocket(port);
            logger.info("TikTokBridge: слушаю подключения на порту " + port);
            while (running) {
                try (Socket socket = serverSocket.accept()) {
                    logger.info("TikTokBridge: слушатель подключился (" + socket.getRemoteSocketAddress() + ")");
                    handleClient(socket);
                } catch (IOException ex) {
                    if (running) {
                        logger.warning("TikTokBridge: ошибка соединения: " + ex.getMessage());
                    }
                }
            }
        } catch (IOException ex) {
            logger.severe("TikTokBridge: не удалось открыть порт " + port + ": " + ex.getMessage());
        }
    }

    private void handleClient(Socket socket) throws IOException {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while (running && (line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                try {
                    Map<String, Object> event = MiniJson.parseObject(line);
                    onEvent.accept(event);
                } catch (Exception ex) {
                    logger.warning("TikTokBridge: не удалось разобрать сообщение \"" + line + "\": " + ex.getMessage());
                }
            }
        }
        logger.info("TikTokBridge: слушатель отключился");
    }

    public void shutdown() {
        running = false;
        try {
            if (serverSocket != null) {
                serverSocket.close();
            }
        } catch (IOException ignored) {
            // сокет уже закрывается, ошибку можно игнорировать
        }
    }
}
