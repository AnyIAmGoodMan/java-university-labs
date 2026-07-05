package Commands;
import LabWorks.*;
import Managers.*;
import Network.UpdateRequest;

import java.math.BigDecimal;
import java.util.Scanner;
import java.util.Arrays;

/**
 * Команда {@code update_id} обновляет элемент коллекции по указанному id.
 */
public class UpdateIdCommand implements Command {

    private DatabaseManager db;
    CollectionManager cm;

    public UpdateIdCommand(CollectionManager cm,  DatabaseManager db) {
        this.cm = cm;
        this.db = db;
    }

    public String getName() {
        return "update_id";
    }

    public String getDescription() {
        return "Обновляет элемент коллекции по id";
    }


    public String execute(Object arg, String user) {

        if (!(arg instanceof UpdateRequest)) {
            return "Неверные данные для update";
        }

        UpdateRequest req = (UpdateRequest) arg;

        Long id = req.getId();
        LabWork lw = req.getLabWork();

        LabWork existing = null;

        for (LabWork el : cm.getCollection()) {
            if (el.getId().equals(id)) {
                existing = el;
                break;
            }
        }
        if (lw == null) {

            if (existing == null) {
                return "Элемента с таким id нет";
            }

            if (!existing.getOwner().equals(user)) {
                return "Это не ваш объект";
            }

            return "OK";
        }

        if (existing == null) {
            return "Элемента с таким id нет";
        }

        if (!existing.getOwner().equals(user)) {
            return "Это не ваш объект";
        }

        if (!db.update(id, lw, user)) {
            return "Ошибка БД";
        }

        lw.setOwner(user);
        lw.setId(id);

        cm.removeById(id);
        cm.add(lw);

        return "Элемент обновлен";
    }
}
