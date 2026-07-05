package Commands;
import LabWorks.*;
import Managers.*;

import Managers.CollectionManager;

/**
 * Команда {@code remove_head} удаляет первый элемент коллекции.
 */
public class RemoveHeadCommand implements Command {

    private DatabaseManager db;
    CollectionManager cm;

    public RemoveHeadCommand(CollectionManager cm, DatabaseManager db) {
        this.cm = cm;
        this.db = db;
    }

    public String execute(Object arg, String user) {

        cm.getLock().lock();
        try {
            if (cm.size() == 0) {
                return "Коллекция пуста\n";
            }

            LabWork first = cm.getCollection().peek();

            if (first == null) {
                return "Ошибка";
            }

            if (!first.getOwner().equals(user)) {
                return "Это не ваш объект";
            }

            if (!db.delete(first.getId(), user)) {
                return "Ошибка БД";
            }

            cm.setModified(true);
            return "Элемент " + cm.removeHead() + " удален\n";

        } finally {
            cm.getLock().unlock();
        }
    }

    public String getName() {
        return "remove_head";
    }

    public String getDescription() {
        return "Удаляет первый элемент коллекции";
    }
}
