package dev.bateu.importing.infrastructure.csv;


public class CsvParseException extends RuntimeException {
    public CsvParseException(String message, Throwable cause) {
        super(message, cause);
    }
}