package cloudstorage.service;

public class QuotaExceededException extends StorageException {

    public QuotaExceededException(long requested, long used, long quota) {
        super("Quota exceeded: adding " + requested + " bytes would use "
                + (used + requested) + " of " + quota + " bytes");
    }
}
