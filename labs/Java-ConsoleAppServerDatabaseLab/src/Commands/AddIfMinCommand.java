package Commands;
import LabWorks.*;
import Managers.*;

import java.math.BigDecimal;
import java.util.Scanner;
import java.util.Arrays;

/**
 * Команда {@code add_if_min} добавляет новый элемент {@link LabWork}
 * в коллекцию, если он меньше минимального элемента в коллекции.
 *
 * <p>Сравнение выполняется через {@link LabWork#compareTo(LabWork)}.</p>
 *
 * <p>Если коллекция пуста — элемент добавляется без сравнения.</p>
 */

public class AddIfMinCommand implements Command {

    private CollectionManager cm;
    private DatabaseManager db;

    public String getName() {
        return "add_if_min";
    }

    public String getDescription() {
        return "Возвращает минимальный элемент коллекции";
    }

    public AddIfMinCommand(CollectionManager cm, DatabaseManager db) {
        this.cm = cm;
        this.db = db;
    }

    public String execute(Object arg, String user) {

        if (!(arg instanceof LabWork)) {
            return "Неверные данные для add_if_min";
        }

        LabWork lw = (LabWork) arg;

        if (lw == null) {
            return "Объект не передан";
        }

        LabWork min = cm.getCollection().stream()
                .min(LabWork::compareTo)
                .orElse(null);

        if (min == null || lw.compareTo(min) < 0) {

            lw.setOwner(user);

            if (!db.insert(lw, user)) {
                return "Ошибка БД";
            }

            cm.add(lw);

            return "Элемент добавлен";
        }

        return "Элемент не меньше минимального";
    }
}