package cloudstorage.service;

/** Any rejected storage operation. The CLI catches this and prints the message. */
public class StorageException extends RuntimeException {

    public StorageException(String message) {
        super(message);
    }
}
