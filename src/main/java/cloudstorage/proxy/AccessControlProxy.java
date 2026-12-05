package cloudstorage.proxy;

import cloudstorage.model.FileNode;

import java.util.Objects;

/**
 * Proxy pattern: a protection proxy.
 * Checks whether the file is locked before passing the read on to the next {@link Content}.
 * It sits in front of {@link LazyContentProxy}, so a locked file is rejected without being loaded.
 */
public class AccessControlProxy implements Content {

    private final FileNode file;
    private final Content target;

    public AccessControlProxy(FileNode file, Content target) {
        this.file = Objects.requireNonNull(file, "file");
        this.target = Objects.requireNonNull(target, "target");
    }

    @Override
    public String read() {
        if (file.isLocked()) {
            throw new AccessDeniedException(file.getName());
        }
        return target.read();
    }
}
