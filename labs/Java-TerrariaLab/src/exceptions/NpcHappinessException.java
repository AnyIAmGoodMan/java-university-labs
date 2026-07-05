package exceptions;

public class NpcHappinessException extends RuntimeException {
    private final String details;

    public NpcHappinessException(String details) {
        super(details);
        this.details = details;
    }

    public String getMessage() {
        return "NpcHappinessException" + details;
    }
}
