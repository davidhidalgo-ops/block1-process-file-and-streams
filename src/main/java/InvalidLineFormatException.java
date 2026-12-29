public class InvalidLineFormatException extends Exception {
    private final int lineNumber;

    public InvalidLineFormatException(int lineNumber, String message) {
        super(message);
        this.lineNumber = lineNumber;
    }

    public int getLineNumber() {
        return lineNumber;
    }

    @Override
    public String getMessage() {
        return "Línea " + lineNumber + ": " + super.getMessage();
    }
}