package ge.app.service;

public class MessageIsValid {
    private static MessageIsValid instance;
    private MessageIsValid() {}

    public static MessageIsValid getInstance() {
        if (instance == null) instance = new MessageIsValid();
        return instance;
    }

    public boolean isValid(String field1, String field2) {
        if (field1 == null || field1.trim().isEmpty()) {
            return false;
        }
        if (field2 == null || field2.trim().isEmpty()) {
            return false;
        }
        return true;
    }
}
