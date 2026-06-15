package ru.secretfriend.network;

import java.io.*;
import java.net.*;

public class ProxyServer {
    private static final int PROXY_PORT = 9999;
    private ServerSocket proxySocket;
    private String targetHost;
    private int targetPort;
    private boolean running;
    private boolean useEncryption = false;

    public ProxyServer(String targetHost, int targetPort) {
        this.targetHost = targetHost;
        this.targetPort = targetPort;
    }

    public void setUseEncryption(boolean use) {
        this.useEncryption = use;
    }

    public void start() {
        try {
            proxySocket = new ServerSocket(PROXY_PORT, 50, InetAddress.getByName("0.0.0.0"));
            running = true;
            System.out.println("═══════════════════════════════════════════════════════════");
            System.out.println("🔄 ПРОКСИ СЕРВЕР ЗАПУЩЕН");
            System.out.println("═══════════════════════════════════════════════════════════");
            System.out.println("📡 Порт: " + PROXY_PORT);
            System.out.println("🎯 Перенаправление на: " + targetHost + ":" + targetPort);
            System.out.println("🔐 Шифрование: " + (useEncryption ? "ВКЛЮЧЕНО" : "ВЫКЛЮЧЕНО"));
            System.out.println("═══════════════════════════════════════════════════════════");

            while (running) {
                Socket clientSocket = proxySocket.accept();
                System.out.println("🔗 КЛИЕНТ ЧЕРЕЗ ПРОКСИ: " + clientSocket.getInetAddress());
                new Thread(() -> forwardConnection(clientSocket)).start();
            }
        } catch (IOException e) {
            System.err.println("Ошибка прокси: " + e.getMessage());
        }
    }

    private void forwardConnection(Socket clientSocket) {
        try (clientSocket;
             Socket serverSocket = new Socket(targetHost, targetPort);
             BufferedReader clientIn = new BufferedReader(new InputStreamReader(clientSocket.getInputStream(), "UTF-8"));
             PrintWriter clientOut = new PrintWriter(new OutputStreamWriter(clientSocket.getOutputStream(), "UTF-8"), true);
             BufferedReader serverIn = new BufferedReader(new InputStreamReader(serverSocket.getInputStream(), "UTF-8"));
             PrintWriter serverOut = new PrintWriter(new OutputStreamWriter(serverSocket.getOutputStream(), "UTF-8"), true)) {

            System.out.println("   ├─ Прокси: установлено соединение с сервером");

            // Пересылка от клиента к серверу
            Thread forwardToServer = new Thread(() -> {
                try {
                    String line;
                    while ((line = clientIn.readLine()) != null) {
                        if (useEncryption) {
                            System.out.println("   ├─ [ПРОКСИ] Зашифрованные данные от клиента → серверу");
                        } else {
                            System.out.println("   ├─ [ПРОКСИ] Пересылка: " + line);
                        }
                        serverOut.println(line);
                    }
                } catch (IOException e) {}
            });

            // Пересылка от сервера к клиенту
            Thread forwardToClient = new Thread(() -> {
                try {
                    String line;
                    while ((line = serverIn.readLine()) != null) {
                        if (useEncryption) {
                            System.out.println("   ├─ [ПРОКСИ] Зашифрованные данные от сервера → клиенту");
                        } else {
                            System.out.println("   ├─ [ПРОКСИ] Пересылка: " + line);
                        }
                        clientOut.println(line);
                    }
                } catch (IOException e) {}
            });

            forwardToServer.start();
            forwardToClient.start();
            forwardToServer.join();
            forwardToClient.join();

            System.out.println("   └─ Прокси: соединение закрыто");

        } catch (Exception e) {
            System.err.println("Ошибка пересылки: " + e.getMessage());
        }
    }

    public void stop() {
        running = false;
        try {
            if (proxySocket != null) proxySocket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        ProxyServer proxy = new ProxyServer("localhost", 8888);
        proxy.setUseEncryption(true); // Включаем шифрование для уровня 3
        proxy.start();
    }
}