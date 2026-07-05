package Network;
import java.io.Serializable;

public class Request implements Serializable {
    private String login;
    private String password;
    private String commandName;
    private Object argument;

    public Request(String commandName, Object argument, String login, String password) {
        this.commandName = commandName;
        this.argument = argument;
        this.login = login;
        this.password = password;
    }

    public String getCommandName() {
        return commandName;
    }
    public Object getArgument() {
        return argument;
    }
    public String getLogin() { return login; }
    public String getPassword() { return password; }
}
