package Commands;
import LabWorks.*;
import Managers.*;


/**
 * Команда {@code clear} очищает коллекцию {@link LabWork}.
 *
 * <p>Удаляет все элементы из коллекции, управляемой {@link CollectionManager}.</p>
 */

public class ClearCommand  implements Command {

    private DatabaseManager db;
    private CollectionManager cm;

    public ClearCommand(CollectionManager cm, DatabaseManager db) {
        this.cm = cm;
        this.db = db;
    }

    public String getName() {
        return "clear";
    }

    public String getDescription() {
        return "очищает коллекцию созданную вами";
    }

    /**
     * Выполняет команду.
     *
     * <p>Если коллекция пуста — выводит сообщение.
     * Иначе очищает коллекцию.</p>
     *
     * @param arg аргумент команды (должен быть {@code null})
     */
    public String execute(Object arg, String user) {

        boolean hasUserElements = cm.getCollection()
                .stream()
                .anyMatch(lw -> lw.getOwner().equals(user));

        if (!hasUserElements) {
            return "У вас нет элементов\n";
        }

        if (!db.clear(user)) {
            return "Ошибка БД";
        }

        cm.removeByUser(user);

        return "Ваши элементы удалены\n";
    }
}
