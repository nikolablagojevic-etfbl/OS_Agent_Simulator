package src.vfs.exceptions;

public class ReadOnlyException extends Exception {
    public ReadOnlyException() {
        super("File is read only!");
    }
}
