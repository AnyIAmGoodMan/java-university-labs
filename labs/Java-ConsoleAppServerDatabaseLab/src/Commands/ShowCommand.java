package Commands;
import LabWorks.*;
import Managers.*;

import Managers.CollectionManager;

import java.util.Comparator;

/**
 * Команда {@code show} выводит все элементы коллекции {@link LabWork}.
 */
public class ShowCommand implements Command {

    CollectionManager manager;

    public String getName(){
        return "show";
    }

    public String getDescription(){
        return "Показывает все LabWork-и в коллекции";
    }

    public String execute(Object arg,  String user) {
        return manager.getCollection().stream()
                .sorted(Comparator.comparing(LabWork::getName))
                .map(lw -> {
                    String mark = lw.getOwner().equals(user) ? "[MY] " : "[OTHER] ";
                    return mark + lw.toString();
                })
                .reduce("", (a, b) -> a + b + "\n");
    }

    public ShowCommand(CollectionManager cm){
        this.manager = cm;
    }
}
