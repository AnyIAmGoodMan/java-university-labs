package Commands;
import LabWorks.*;
import Managers.*;

import Managers.CollectionManager;

/**
 * Команда {@code remove_by_id} удаляет элемент коллекции
 * по заданному идентификатору.
 */
public class RemoveByIdCommand implements Command {

    CollectionManager cm;
    private DatabaseManager db;

    public RemoveByIdCommand(CollectionManager cm, DatabaseManager db) {
        this.cm  = cm;
        this.db = db;
    }

    /**
     * Выполняет удаление элемента по id.
     *
     * <p>Преобразует аргумент в {@link Long} и вызывает
     * {@link CollectionManager#removeById(long)}.</p>
     *
     * <p>Если аргумент отсутствует или некорректен — выводит сообщение.</p>
     *
     * @param arg строковое представление id (не может быть {@code null})
     */
    public String execute(Object arg, String user) {

        if (!(arg instanceof String) || ((String)arg).trim().isEmpty()) {
            return "Введите id";
        }

        try {
            Long id = Long.valueOf(((String) arg).trim());

            if (!db.delete(id, user)) {
                return "Не твой объект или не найден";
            }

            return cm.removeById(id);

        } catch (Exception e) {
            return "Неверный id";
        }
    }

    public String getDescription() {
        return "Удаляет элемент по айди";
    }

    public String getName(){
        return "remove_by_id";
    }
}
