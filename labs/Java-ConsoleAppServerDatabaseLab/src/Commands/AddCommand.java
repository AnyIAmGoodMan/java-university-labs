package Commands;
import LabWorks.*;
import Managers.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.Scanner;
import java.util.Arrays;

/**
 * Команда {@code add} добавляет новый элемент {@link LabWork} в коллекцию.
 *
 * <p>Реализует интерактивный ввод данных через консоль:
 * пользователь последовательно вводит все поля объекта.</p>
 *
 * <p>В процессе ввода выполняется валидация данных.</p>
 */

public class AddCommand implements Command, Serializable {

    CollectionManager cm;
    private DatabaseManager db;

    public AddCommand(CollectionManager cm, DatabaseManager db) {
        this.cm = cm;
        this.db = db;
    }

    public String getName() {
        return "add";
    }

    public String getDescription() {
        return "Добавляет новый элемент в коллекцию";
    }


    public String execute(Object arg, String user) {

        if (!(arg instanceof LabWork)) {
            return "Неверные данные для add";
        }

        LabWork lw = (LabWork) arg;
        lw.setOwner(user);

        if (!db.insert(lw, user)) {
            return "Ошибка БД";
        }

        cm.add(lw);

        return "Добавлено";
    }
}
