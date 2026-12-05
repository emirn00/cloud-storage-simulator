package cloudstorage.proxy;

import cloudstorage.service.StorageException;

/** Thrown when a locked file is opened. Extends StorageException so the CLI prints the message instead of crashing. */
public class AccessDeniedException extends StorageException {

    public AccessDeniedException(String fileName) {
        super("Access denied: " + fileName + " is locked");
    }
}
