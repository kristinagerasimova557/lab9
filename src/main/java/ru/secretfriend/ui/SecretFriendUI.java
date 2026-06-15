package ru.secretfriend.ui;

import ru.secretfriend.network.CryptoUtils;
import ru.secretfriend.network.ProtectionLevel;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.io.*;
import java.net.Socket;

public class SecretFriendUI extends JFrame {
    private JTextArea chatArea;
    private JTextField messageField;
    private JTextField usernameField;
    private JTextField targetField;
    private JComboBox<ProtectionLevel> protectionCombo;
    private JLabel statusLabel;
    private JLabel ipLabel;

    private Socket currentSocket;
    private PrintWriter out;
    private BufferedReader in;
    private String currentUser;
    private ProtectionLevel currentLevel;

    public SecretFriendUI() {
        setTitle("Тайный Друг - Анонимные сообщения");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout(10, 10));

        add(createTopPanel(), BorderLayout.NORTH);

        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        add(new JScrollPane(chatArea), BorderLayout.CENTER);

        add(createBottomPanel(), BorderLayout.SOUTH);

        addLog("═══════════════════════════════════════════════════════════");
        addLog("🎮 ДОБРО ПОЖАЛОВАТЬ В ИГРУ 'ТАЙНЫЙ ДРУГ'");
        addLog("═══════════════════════════════════════════════════════════");
        addLog("");
        addLog("📌 Инструкция:");
        addLog("   1. Введите ваше имя");
        addLog("   2. Введите IP и порт сервера (спросите у того, кто запустил сервер)");
        addLog("   3. Нажмите 'Подключиться к серверу'");
        addLog("   4. После подключения нажмите 'Назначить Тайных Друзей'");
        addLog("   5. Отправляйте анонимные сообщения и подсказки!");
        addLog("");
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Строка 1: Ваше имя
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Ваше имя:"), gbc);
        gbc.gridx = 1;
        usernameField = new JTextField(15);
        panel.add(usernameField, gbc);

        gbc.gridx = 2;
        panel.add(new JLabel("Уровень защиты:"), gbc);
        gbc.gridx = 3;
        protectionCombo = new JComboBox<>(ProtectionLevel.values());
        panel.add(protectionCombo, gbc);

        // Строка 2: IP и порт сервера (ВАЖНО ДЛЯ ДВУХ КОМПЬЮТЕРОВ!)
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("🌐 IP сервера:"), gbc);
        gbc.gridx = 1;
        JTextField serverIpField = new JTextField("localhost", 15);
        serverIpField.setToolTipText("Введите IP компьютера, где запущен сервер");
        panel.add(serverIpField, gbc);

        gbc.gridx = 2;
        panel.add(new JLabel("🔌 Порт сервера:"), gbc);
        gbc.gridx = 3;
        JTextField serverPortField = new JTextField("8888", 8);
        panel.add(serverPortField, gbc);

        // Строка 3: Кнопки подключения
        gbc.gridx = 0; gbc.gridy = 2;
        JButton connectBtn = new JButton("🔌 Подключиться к серверу");
        connectBtn.setBackground(new Color(76, 175, 80));
        panel.add(connectBtn, gbc);
        gbc.gridx = 1;
        JButton disconnectBtn = new JButton("❌ Отключиться");
        disconnectBtn.setBackground(new Color(244, 67, 54));
        panel.add(disconnectBtn, gbc);
        gbc.gridx = 2;
        statusLabel = new JLabel("● Отключен");
        statusLabel.setForeground(Color.RED);
        panel.add(statusLabel, gbc);
        gbc.gridx = 3;
        ipLabel = new JLabel("IP: не определен");
        panel.add(ipLabel, gbc);

        // Строка 4: Игровые кнопки
        gbc.gridx = 0; gbc.gridy = 3;
        JButton assignBtn = new JButton("🎁 Назначить Тайных Друзей");
        assignBtn.setBackground(new Color(33, 150, 243));
        panel.add(assignBtn, gbc);
        gbc.gridx = 1;
        JButton statusBtn = new JButton("📊 Статус игры");
        panel.add(statusBtn, gbc);
        gbc.gridx = 2;
        JButton inboxBtn = new JButton("📬 Проверить сообщения");
        panel.add(inboxBtn, gbc);

        // Строка 5: Отправка сообщения
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("📝 Отправить:"), gbc);
        gbc.gridx = 1;
        targetField = new JTextField(10);
        targetField.setToolTipText("Кому");
        panel.add(targetField, gbc);
        gbc.gridx = 2;
        messageField = new JTextField(20);
        messageField.setToolTipText("Сообщение");
        panel.add(messageField, gbc);
        gbc.gridx = 3;
        JCheckBox anonymousCheck = new JCheckBox("Анонимно", true);
        panel.add(anonymousCheck, gbc);
        gbc.gridx = 4;
        JButton sendBtn = new JButton("📤 Отправить");
        panel.add(sendBtn, gbc);

        // Строка 6: Угадывание
        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(new JLabel("🔍 Угадать:"), gbc);
        gbc.gridx = 1;
        JTextField guessField = new JTextField(15);
        guessField.setToolTipText("Кто ваш Тайный Друг?");
        panel.add(guessField, gbc);
        gbc.gridx = 2;
        JButton guessBtn = new JButton("❓ Угадать");
        panel.add(guessBtn, gbc);

        // Сохраняем поля для использования
        JTextField finalServerIpField = serverIpField;
        JTextField finalServerPortField = serverPortField;

        // Обработчики
        connectBtn.addActionListener(e -> {
            String serverIp = finalServerIpField.getText().trim();
            int serverPort = Integer.parseInt(finalServerPortField.getText().trim());
            connectToServer(serverIp, serverPort);
        });

        disconnectBtn.addActionListener(e -> disconnectFromServer());
        assignBtn.addActionListener(e -> sendCommand("ASSIGN"));
        statusBtn.addActionListener(e -> sendCommand("STATUS"));
        inboxBtn.addActionListener(e -> {
            if (currentUser != null) {
                sendCommand("INBOX|" + currentUser);
            } else {
                addLog("❌ Сначала подключитесь к серверу!");
            }
        });

        sendBtn.addActionListener(e -> {
            if (currentUser == null) {
                addLog("❌ Сначала подключитесь к серверу!");
                return;
            }
            if (!targetField.getText().isEmpty() && !messageField.getText().isEmpty()) {
                sendCommand(String.format("SEND|%s|%s|%b",
                        targetField.getText().trim(), messageField.getText().trim(), anonymousCheck.isSelected()));
                messageField.setText("");
            }
        });

        guessBtn.addActionListener(e -> {
            if (currentUser == null) {
                addLog("❌ Сначала подключитесь к серверу!");
                return;
            }
            if (!guessField.getText().isEmpty()) {
                sendCommand("GUESS|" + currentUser + "|" + guessField.getText().trim());
                guessField.setText("");
            }
        });

        return panel;
    }

    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                "💡 ПОДСКАЗКИ",
                TitledBorder.LEFT,
                TitledBorder.TOP
        ));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Строка 1: Отправка подсказки
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Отправить подсказку:"), gbc);

        gbc.gridx = 1;
        JTextField hintTarget = new JTextField(10);
        hintTarget.setToolTipText("Кому");
        panel.add(hintTarget, gbc);

        gbc.gridx = 2;
        JTextField hintField = new JTextField(20);
        hintField.setToolTipText("Текст подсказки");
        panel.add(hintField, gbc);

        gbc.gridx = 3;
        JButton sendHintBtn = new JButton("📤 Отправить подсказку");
        sendHintBtn.addActionListener(e -> {
            if (currentUser == null) {
                addLog("❌ Сначала подключитесь к серверу!");
                return;
            }
            if (!hintTarget.getText().trim().isEmpty() && !hintField.getText().trim().isEmpty()) {
                sendCommand("HINT|" + hintTarget.getText().trim() + "|" + hintField.getText().trim());
                addLog("💡 Отправлена подсказка для " + hintTarget.getText().trim());
                hintField.setText("");
            } else {
                addLog("❌ Заполните оба поля для подсказки");
            }
        });
        panel.add(sendHintBtn, gbc);

        // Строка 2: Получение подсказок
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Мои подсказки:"), gbc);

        gbc.gridx = 1;
        JButton getHintsBtn = new JButton("🔍 Показать подсказки");
        getHintsBtn.addActionListener(e -> {
            if (currentUser != null) {
                sendCommand("GET_HINTS|" + currentUser);
            } else {
                addLog("❌ Сначала подключитесь к серверу!");
            }
        });
        panel.add(getHintsBtn, gbc);

        gbc.gridx = 2;
        gbc.gridwidth = 2;
        JTextArea hintsArea = new JTextArea(2, 30);
        hintsArea.setEditable(false);
        hintsArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        JScrollPane hintsScroll = new JScrollPane(hintsArea);
        panel.add(hintsScroll, gbc);

        return panel;
    }

    private void connectToServer(String serverIp, int serverPort) {
        String username = usernameField.getText().trim();
        if (username.isEmpty()) {
            addLog("❌ Введите имя пользователя!");
            return;
        }

        currentUser = username;
        currentLevel = (ProtectionLevel) protectionCombo.getSelectedItem();

        addLog("═══════════════════════════════════════════════════════════");
        addLog("🔄 Подключение к серверу " + serverIp + ":" + serverPort);
        addLog("🔐 Уровень защиты: " + currentLevel.getName());

        if (currentLevel.isUseTunnel()) {
            addLog("🔒 Туннель активен (AES-256 шифрование)");
            addLog("   Все команды будут шифроваться перед отправкой");
        }
        if (currentLevel.isUseProxy()) {
            addLog("🔄 Прокси активен (скрытие IP)");
        }
        addLog("═══════════════════════════════════════════════════════════");

        new Thread(() -> {
            try {
                String host = serverIp;
                int port = serverPort;

                if (currentLevel.isUseProxy()) {
                    host = serverIp;
                    port = 9999;
                    addLog("🔄 Подключение через прокси: порт " + port);
                }

                currentSocket = new Socket(host, port);
                out = new PrintWriter(new OutputStreamWriter(currentSocket.getOutputStream(), "UTF-8"), true);
                in = new BufferedReader(new InputStreamReader(currentSocket.getInputStream(), "UTF-8"));

                String registerCommand = "REGISTER|" + username;

                if (currentLevel.isUseTunnel()) {
                    String encryptedCommand = CryptoUtils.encrypt(registerCommand);
                    addLog("🔒 [ШИФРОВАНИЕ] REGISTER|" + username);
                    addLog("🔐 [ЗАШИФРОВАНО] " + encryptedCommand);
                    out.println(encryptedCommand);
                } else {
                    addLog("📤 [ОТКРЫТЫЙ ТЕКСТ] REGISTER|" + username);
                    out.println(registerCommand);
                }

                String response = in.readLine();

                if (currentLevel.isUseTunnel() && response != null && CryptoUtils.isEncrypted(response)) {
                    addLog("🔐 [ПОЛУЧЕНО ЗАШИФРОВАННОЕ] " + response);
                    response = CryptoUtils.decrypt(response);
                    addLog("🔓 [РАСШИФРОВАНО] " + response);
                } else if (response != null) {
                    addLog("📥 [ПОЛУЧЕНО ОТКРЫТОЕ] " + response);
                }

                final String finalResponse = response;
                SwingUtilities.invokeLater(() -> {
                    if (finalResponse != null && finalResponse.startsWith("OK")) {
                        statusLabel.setText("● Подключен");
                        statusLabel.setForeground(Color.GREEN);
                        ipLabel.setText("IP: " + currentSocket.getLocalAddress().getHostAddress());
                        addLog("✅ " + finalResponse);
                        startReceiving();
                    } else {
                        addLog("❌ Ошибка: " + finalResponse);
                    }
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> addLog("❌ Ошибка: " + e.getMessage()));
            }
        }).start();
    }

    private void startReceiving() {
        new Thread(() -> {
            try {
                String line;
                while ((line = in.readLine()) != null) {
                    String response = line;
                    boolean wasEncrypted = false;

                    if (currentLevel != null && currentLevel.isUseTunnel() && CryptoUtils.isEncrypted(line)) {
                        // ВЫВОДИМ РЕАЛЬНЫЙ ЗАШИФРОВАННЫЙ ТЕКСТ
                        addLog("🔐 [ПОЛУЧЕНО ЗАШИФРОВАННОЕ] " + line);
                        response = CryptoUtils.decrypt(line);
                        addLog("🔓 [РАСШИФРОВАНО] " + response);
                        wasEncrypted = true;
                    } else {
                        addLog("📥 [ПОЛУЧЕНО ОТКРЫТОЕ] " + line);
                    }

                    final String finalResponse = response;
                    final boolean encrypted = wasEncrypted;
                    SwingUtilities.invokeLater(() -> {
                        handleResponse(finalResponse);
                    });
                }
            } catch (IOException e) {
                SwingUtilities.invokeLater(() -> addLog("🔌 Соединение разорвано"));
            }
        }).start();
    }

    private void sendCommand(String command) {
        if (out == null) {
            addLog("❌ Нет подключения к серверу!");
            return;
        }

        String commandToSend = command;

        if (currentLevel != null && currentLevel.isUseTunnel()) {
            String originalCommand = command;
            commandToSend = CryptoUtils.encrypt(command);
            // ВЫВОДИМ РЕАЛЬНЫЙ ЗАШИФРОВАННЫЙ ТЕКСТ
            addLog("🔒 [ШИФРОВАНИЕ] Оригинал: " + originalCommand);
            addLog("🔐 [ЗАШИФРОВАНО] " + commandToSend);
        } else {
            addLog("📤 [ОТКРЫТЫЙ ТЕКСТ] " + command);
        }

        out.println(commandToSend);
    }

    private void handleResponse(String response) {
        if (response.startsWith("INBOX")) {
            String[] parts = response.split("\\|");
            if (parts.length > 1 && !parts[1].equals("Нет сообщений")) {
                addLog("📬 ВАШИ СООБЩЕНИЯ:");
                for (int i = 1; i < parts.length; i++) {
                    addLog("  📩 " + parts[i]);
                }
            } else {
                addLog("📭 Нет новых сообщений");
            }
        }
        else if (response.startsWith("HINTS")) {
            String[] parts = response.split("\\|");
            if (parts.length > 1 && !parts[1].equals("Нет подсказок")) {
                addLog("💡 ВАШИ ПОДСКАЗКИ:");
                for (int i = 1; i < parts.length; i++) {
                    addLog("  🔍 " + parts[i]);
                }
            } else {
                addLog("💡 Нет подсказок");
            }
        }
        else if (response.startsWith("HINTS_EMPTY")) {
            addLog("💡 Нет подсказок");
        }
        else if (response.startsWith("INBOX_EMPTY")) {
            addLog("📭 Нет новых сообщений");
        }
        else if (response.startsWith("STATUS")) {
            addLog("📊 СТАТУС ИГРЫ:");
            String[] parts = response.split("\\|");
            for (int i = 1; i < parts.length; i++) {
                addLog("  👤 " + parts[i].replace(":", ": "));
            }
        }
        else if (response.startsWith("OK")) {
            addLog("✅ " + response.substring(3));
        }
        else if (response.startsWith("ERROR")) {
            addLog("❌ " + response.substring(6));
        }
        else {
            addLog("📥 Ответ: " + response);
        }
    }

    private void disconnectFromServer() {
        try {
            if (out != null) {
                out.println("EXIT");
                out.close();
            }
            if (in != null) in.close();
            if (currentSocket != null) currentSocket.close();
            statusLabel.setText("● Отключен");
            statusLabel.setForeground(Color.RED);
            ipLabel.setText("IP: не определен");
            addLog("👋 Отключено от сервера");
        } catch (IOException e) {
            addLog("Ошибка: " + e.getMessage());
        }
    }

    private void addLog(String message) {
        SwingUtilities.invokeLater(() -> {
            chatArea.append(message + "\n");
            chatArea.setCaretPosition(chatArea.getDocument().getLength());
        });
    }

    public static void main(String[] args) {
        // Устанавливаем UTF-8 для всего приложения
        System.setProperty("file.encoding", "UTF-8");
        SwingUtilities.invokeLater(() -> {
            new SecretFriendUI().setVisible(true);
        });
    }
}