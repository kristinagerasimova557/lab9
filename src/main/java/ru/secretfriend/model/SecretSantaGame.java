package ru.secretfriend.model;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class SecretSantaGame {
    private Map<String, User> users;
    private Map<String, Queue<Message>> pendingMessages;
    private boolean isAssigningComplete;
    private Random random;

    public SecretSantaGame() {
        this.users = new ConcurrentHashMap<>();
        this.pendingMessages = new ConcurrentHashMap<>();
        this.isAssigningComplete = false;
        this.random = new Random();
    }

    public synchronized String register(String username) {
        if (users.containsKey(username)) {
            return "ERROR|Имя уже занято";
        }
        users.put(username, new User(username));
        pendingMessages.put(username, new LinkedList<>());
        return "OK|" + username + " зарегистрирован";
    }

    public synchronized String assignSecretFriends() {
        if (users.size() < 2) {
            return "ERROR|Нужно минимум 2 участника";
        }

        List<String> names = new ArrayList<>(users.keySet());
        Collections.shuffle(names);

        for (int i = 0; i < names.size(); i++) {
            String giver = names.get(i);
            String receiver = names.get((i + 1) % names.size());
            users.get(giver).setSecretFriend(receiver);
            users.get(receiver).setSecretAdmirer(giver);
        }

        isAssigningComplete = true;
        return "OK|Тайные друзья назначены";
    }

    public synchronized String sendMessage(String from, String to, String content, boolean anonymous) {
        if (!users.containsKey(to)) {
            return "ERROR|Получатель не найден";
        }

        String sender = anonymous ? null : from;
        Message msg = new Message(sender, to, content);
        pendingMessages.get(to).add(msg);

        return "OK|Сообщение отправлено " + (anonymous ? "анонимно" : "от " + from);
    }

    public synchronized String addHint(String from, String to, String hint) {
        if (!users.containsKey(to)) {
            return "ERROR|Получатель не найден";
        }

        users.get(to).addHint(hint);

        // Отправляем подсказку как сообщение
        Message msg = new Message(null, to, "💡 ПОДСКАЗКА: " + hint);
        pendingMessages.get(to).add(msg);

        return "OK|Подсказка добавлена для " + to;
    }

    public synchronized String getHints(String username) {
        if (!users.containsKey(username)) {
            return "ERROR|Пользователь не найден";
        }

        User user = users.get(username);
        List<String> hints = user.getHints();

        if (hints.isEmpty()) {
            return "HINTS_EMPTY|Нет подсказок";
        }

        StringBuilder response = new StringBuilder("HINTS");
        for (String hint : hints) {
            response.append("|").append(hint);
        }

        return response.toString();
    }

    public synchronized String getInbox(String username) {
        if (!users.containsKey(username)) {
            return "ERROR|Пользователь не найден";
        }

        Queue<Message> inbox = pendingMessages.get(username);
        if (inbox.isEmpty()) {
            return "INBOX_EMPTY|Нет сообщений";
        }

        StringBuilder response = new StringBuilder("INBOX");
        while (!inbox.isEmpty()) {
            Message msg = inbox.poll();
            response.append("|").append(msg.getContent());
        }

        return response.toString();
    }

    public synchronized String guessSecretFriend(String username, String guess) {
        if (!users.containsKey(username)) {
            return "ERROR|Пользователь не найден";
        }

        User user = users.get(username);
        if (user.isHasGuessed()) {
            return "ERROR|Вы уже угадывали";
        }

        user.setHasGuessed(true);

        // Получаем имя тайного друга этого пользователя (кто дарит ему подарок)
        String actualSecretFriend = user.getSecretAdmirer();

        System.out.println("🔍 Угадывание: " + username + " думает, что его тайный друг - " + guess);
        System.out.println("🎯 Правильный ответ: " + actualSecretFriend);

        if (actualSecretFriend != null && actualSecretFriend.equals(guess)) {
            return "OK|Правильно! Ваш тайный друг - " + guess;
        } else {
            return "ERROR|Неправильно. Попробуйте еще раз. Подсказка: ваш тайный друг - " + actualSecretFriend;
        }
    }

    public synchronized String getGameStatus() {
        StringBuilder sb = new StringBuilder("STATUS");
        for (User user : users.values()) {
            sb.append("|").append(user.getUsername())
                    .append(":").append(user.isHasGuessed() ? "угадал" : "не угадал");
        }
        return sb.toString();
    }

    public Map<String, User> getUsers() { return users; }
    public boolean isAssigningComplete() { return isAssigningComplete; }
}