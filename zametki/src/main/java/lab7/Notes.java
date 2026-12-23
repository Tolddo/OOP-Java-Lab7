package lab7;

import java.util.ArrayList;
import java.util.List;

public class Notes {
    private final List<String> notes = new ArrayList<>();

    public String answer(String text) {
        String[] parts = text.strip().split("\\s+", 2);
        String command = parts[0];
        String value = parts.length == 2 ? parts[1] : "";

        switch (command) {
            case "/start":
                return "Бот для заметок\n/add текст - добавить\n/list - показать список\n/delete номер - удалить";
            case "/add":
                if (value.isBlank()) {
                    return "Введите текст после /add";
                }
                notes.add(value);
                return "Заметка добавлена";
            case "/list":
                if (notes.isEmpty()) {
                    return "Список пуст";
                }
                StringBuilder list = new StringBuilder();
                for (int i = 0; i < notes.size(); i++) {
                    list.append(i + 1).append(". ").append(notes.get(i)).append("\n");
                }
                return list.toString().strip();
            case "/delete":
                try {
                    int number = Integer.parseInt(value);
                    if (number < 1 || number > notes.size()) {
                        return "Такой заметки нет";
                    }
                    notes.remove(number - 1);
                    return "Заметка удалена";
                } catch (NumberFormatException e) {
                    return "Пример удаления: /delete 1";
                }
            default:
                return "Введите /start для просмотра команд";
        }
    }
}
