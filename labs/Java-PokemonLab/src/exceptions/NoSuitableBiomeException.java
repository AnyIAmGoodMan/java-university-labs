package exceptions;

public class NoSuitableBiomeException extends Exception {
    private final String details;

    public NoSuitableBiomeException(String details) {
        super(details);
        this.details = details;
    }
    public String getMessage(){
        return "NoSuitubleBiomeException" + details;
    }
}
