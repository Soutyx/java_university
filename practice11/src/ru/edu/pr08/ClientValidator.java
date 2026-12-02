package ru.edu.pr08;

public class ClientValidator {
    private static final int MAX_EMAIL_LENGTH = 30;
    public void validate(ClientRecord record, int lineNumber) {
        String prefix = "строка " + lineNumber + ": ";
        String inn = record.inn();
        if (inn == null || (inn.length() != 10 && inn.length() != 12)) {
            throw new IllegalArgumentException(prefix + "ИНН должен содержать 10 или 12 цифр");
        }
        if (!inn.matches("[0-9]+")) throw new IllegalArgumentException(prefix + "ИНН должен содержать только цифры");
        String email = record.email();
        int at = email == null ? -1 : email.indexOf('@');
        if (at < 0) throw new IllegalArgumentException(prefix + "email должен содержать @");
        if (email.length() > MAX_EMAIL_LENGTH) {
            throw new IllegalArgumentException(prefix + "email длиннее " + MAX_EMAIL_LENGTH + " символов");
        }
        if (email.lastIndexOf('@') != at) throw new IllegalArgumentException(prefix + "email должен содержать один @");
        if (email.substring(0, at).isBlank()) throw new IllegalArgumentException(prefix + "email: пустая левая часть");
        if (email.substring(at + 1).isBlank()) throw new IllegalArgumentException(prefix + "email: пустая правая часть");
    }
}
