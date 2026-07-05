package Commands;

import Managers.CommandManager;

/**
 * Команда {@code help} выводит список всех доступных команд.
 */
public class HelpCommand implements Command {

    CommandManager commandManager;

    public HelpCommand(CommandManager commandManager) {
        this.commandManager = commandManager;
    }

    public String getDescription() {
        return "Вывести список команд";
    }

    public String getName(){
        return "help";
    }

    public String execute(Object arg,  String user) {
        StringBuilder sb = new StringBuilder();
        sb.append("Имеющиеся команды:");

        for (Command command : commandManager.getCommands().values()) {
            sb.append(command.getName() + " : " + command.getDescription()).append("\n");
        }

        sb.append("\n");
        return sb.toString();
    }
}
