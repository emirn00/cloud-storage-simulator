package cloudstorage.proxy;

import cloudstorage.model.FileNode;

import java.util.Objects;

/**
 * Proxy pattern: a virtual proxy.
 * Creates the {@link RealContent} only on the first {@link #read()} and reuses it afterwards,
 * so a file that is never opened is never loaded, and an opened file is loaded only once.
 */
public class LazyContentProxy implements Content {

    private final FileNode file;
    private RealContent real; // stays null until the first read

    public LazyContentProxy(FileNode file) {
        this.file = Objects.requireNonNull(file, "file");
    }

    @Override
    public String read() {
        if (real == null) {
            real = new RealContent(file);
        }
        return real.read();
    }

    /** True once the real content has been created. Used by tests to check the load happened exactly when expected. */
    public boolean isLoaded() {
        return real != null;
    }
}
