package ru.secretfriend.server;

import ru.secretfriend.model.SecretSantaGame;
import ru.secretfriend.network.CryptoUtils;

import java.io.*;
import java.net.*;
import java.util.Enumeration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GameServer {
    private static final int PORT = 8888;
    private SecretSantaGame game;
    private ServerSocket serverSocket;
    private ExecutorService threadPool;
    private boolean running;

    public GameServer() {
        this.game = new SecretSantaGame();
        this.threadPool = Executors.newCachedThreadPool();
    }

    public void start() {
        try {
            serverSocket = new ServerSocket(PORT, 50, InetAddress.getByName("0.0.0.0"));
            running = true;

            System.out.println("═══════════════════════════════════════════════════════════");
            System.out.println("🎮 СЕРВЕР ТАЙНОГО ДРУГА ЗАПУЩЕН");
            System.out.println("═══════════════════════════════════════════════════════════");
            System.out.println("📡 Порт: " + PORT);
            System.out.println("🌐 Доступен по IP-адресам:");

            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();
                Enumeration<InetAddress> addresses = ni.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();
                    if (!addr.isLoopbackAddress() && addr.isSiteLocalAddress()) {
                        System.out.println("   → " + addr.getHostAddress());
                    }
                }
            }
            System.out.println("═══════════════════════════════════════════════════════════");
            System.out.println("💡 ЭТИМ IP-АДРЕСОМ ПОДЕЛИТЕСЬ С НАПАРНИКОМ!");
            System.out.println("═══════════════════════════════════════════════════════════");
            System.out.println("Ожидание подключений...\n");

            while (running) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("📱 ПОДКЛЮЧИЛСЯ КЛИЕНТ: " + clientSocket.getInetAddress());
                threadPool.submit(() -> handleClient(clientSocket));
            }
        } catch (IOException e) {
            System.err.println("Ошибка сервера: " + e.getMessage());
        }
    }

    private void handleClient(Socket socket) {
        try (socket;
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
             PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true)) {

            String line;
            while ((line = in.readLine()) != null) {

                // ========== ВЫВОДИМ ТО, ЧТО ПРИШЛО (В ТОМ ЧИСЛЕ ЗАШИФРОВАННОЕ) ==========
                System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
                System.out.println("📨 [RAW] Получено от клиента: " + line);

                String decryptedLine = line;
                boolean wasEncrypted = false;

                // Проверяем, выглядит ли как зашифрованное (Base64 строка)
                if (line != null && line.length() > 20 && line.matches("^[A-Za-z0-9+/]+=*$")) {
                    System.out.println("🔐 [ОБНАРУЖЕНО] Данные ВЫГЛЯДЯТ как зашифрованные (Base64)");
                    try {
                        decryptedLine = CryptoUtils.decrypt(line);
                        wasEncrypted = true;
                        System.out.println("🔓 [РАСШИФРОВАНО] " + decryptedLine);
                    } catch (Exception e) {
                        System.out.println("⚠️ Ошибка расшифровки: " + e.getMessage());
                        decryptedLine = line;
                    }
                } else {
                    System.out.println("📄 [ОТКРЫТЫЙ ТЕКСТ] Данные не зашифрованы");
                }

                System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");

                String response = processCommand(decryptedLine);

                String responseToSend = response;
                if (wasEncrypted) {
                    responseToSend = CryptoUtils.encrypt(response);
                    System.out.println("🔒 [ОТВЕТ ЗАШИФРОВАН] " + responseToSend);
                    System.out.println("   Оригинал ответа: " + response);
                } else {
                    System.out.println("📤 [ОТВЕТ ОТКРЫТЫЙ] " + responseToSend);
                }

                out.println(responseToSend);

                if (decryptedLine.startsWith("EXIT")) break;
            }
        } catch (IOException e) {
            System.err.println("Ошибка клиента: " + e.getMessage());
        }
    }

    private String processCommand(String command) {
        String[] parts = command.split("\\|");
        if (parts.length == 0) return "ERROR|Неизвестная команда";

        System.out.println("⚙️ [ОБРАБОТКА] Команда: " + parts[0]);

        switch (parts[0]) {
            case "REGISTER":
                if (parts.length < 2) return "ERROR|Укажите имя";
                return game.register(parts[1]);

            case "ASSIGN":
                return game.assignSecretFriends();

            case "SEND":
                if (parts.length < 4) return "ERROR|Формат: SEND|получатель|сообщение|анонимно";
                boolean anonymous = parts.length > 3 ? Boolean.parseBoolean(parts[3]) : true;
                return game.sendMessage("client", parts[1], parts[2], anonymous);

            case "HINT":
                if (parts.length < 3) return "ERROR|Формат: HINT|получатель|подсказка";
                return game.addHint("client", parts[1], parts[2]);

            case "GET_HINTS":
                if (parts.length < 2) return "ERROR|Укажите имя";
                return game.getHints(parts[1]);

            case "INBOX":
                if (parts.length < 2) return "ERROR|Укажите имя";
                return game.getInbox(parts[1]);

            case "GUESS":
                if (parts.length < 3) return "ERROR|Формат: GUESS|имя|предположение";
                return game.guessSecretFriend(parts[1], parts[2]);

            case "STATUS":
                return game.getGameStatus();

            case "EXIT":
                return "OK|До свидания!";

            default:
                return "ERROR|Неизвестная команда: " + parts[0];
        }
    }

    public void stop() {
        running = false;
        try {
            if (serverSocket != null) serverSocket.close();
            threadPool.shutdown();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        GameServer server = new GameServer();
        server.start();
    }
}