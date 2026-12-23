package lab7;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import javax.swing.*;
import java.io.IOException;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

public class Bot {
    private final Map<Long, Notes> chats = new HashMap<>();
    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper json = new ObjectMapper();
    private final String url;

    public Bot(String token) {
        url = "https://api.telegram.org/bot" + token + "/";
    }

    private JsonNode request(String method, Map<String, Object> data)
            throws IOException, InterruptedException {
        String body = json.writeValueAsString(data);
        HttpRequest request = HttpRequest.newBuilder(URI.create(url + method))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(40))
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("Ошибка Telegram: " + response.statusCode());
        }
        return json.readTree(response.body()).get("result");
    }

    private void run() throws IOException, InterruptedException {
        JsonNode bot = request("getMe", Map.of());
        System.out.println("Бот запущен: @" + bot.get("username").asString());
        long offset = 0;

        while (true) {
            JsonNode updates = request("getUpdates", Map.of("offset", offset, "timeout", 25));
            for (JsonNode update : updates) {
                offset = update.get("update_id").asLong() + 1;
                JsonNode message = update.get("message");
                if (message == null || !message.has("text")) {
                    continue;
                }

                long chatId = message.get("chat").get("id").asLong();
                Notes notes = chats.computeIfAbsent(chatId, id -> new Notes());
                String reply = notes.answer(message.get("text").asString());
                send(chatId, reply);
            }
        }
    }

    private void send(long chatId, String text) throws IOException, InterruptedException {
        // длинный список отправляем частями
        while (text.length() > 4000) {
            int end = text.lastIndexOf('\n', 4000);
            if (end <= 0) {
                end = Character.isHighSurrogate(text.charAt(3999)) ? 3999 : 4000;
            }
            request("sendMessage", Map.of("chat_id", chatId, "text", text.substring(0, end)));
            text = text.substring(end).stripLeading();
        }
        if (!text.isEmpty()) {
            request("sendMessage", Map.of("chat_id", chatId, "text", text));
        }
    }

    public static void main(String[] args) throws InterruptedException {
        JPasswordField field = new JPasswordField(30);
        int result = JOptionPane.showConfirmDialog(null, field, "Введите токен бота",
                JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String token = new String(field.getPassword()).trim();
        field.setText("");
        if (!token.matches("[0-9]+:[A-Za-z0-9_-]+")) {
            System.out.println("Проверьте токен бота");
            return;
        }
        try {
            new Bot(token).run();
        } catch (IOException e) {
            System.out.println("Проверьте токен и подключение к Telegram");
        }
    }
}
