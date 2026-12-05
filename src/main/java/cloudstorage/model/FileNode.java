package cloudstorage.model;

import cloudstorage.proxy.AccessControlProxy;
import cloudstorage.proxy.Content;
import cloudstorage.proxy.LazyContentProxy;
import cloudstorage.visitor.NodeVisitor;

import java.util.Objects;

/** Composite pattern: the Leaf role. Has a simulated size but no real bytes. */
public final class FileNode implements Node {

    private final String name;
    private final long size;
    FolderNode parent;
    private boolean locked;
    // Kept as a field so the lazy proxy, and the content it loads, live as long as the file.
    private final Content content = new AccessControlProxy(this, new LazyContentProxy(this));

    public FileNode(String name, long size) {
        if (size < 0) {
            throw new IllegalArgumentException("Size cannot be negative");
        }
        this.name = Objects.requireNonNull(name, "name");
        this.size = size;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public FolderNode getParent() {
        return parent;
    }

    @Override
    public void accept(NodeVisitor visitor) {
        visitor.visitFile(this);
    }

    public long getSize() {
        return size;
    }

    public void lock() {
        locked = true;
    }

    public void unlock() {
        locked = false;
    }

    /** Read by AccessControlProxy to decide whether {@link #open()} is allowed. */
    public boolean isLocked() {
        return locked;
    }

    /**
     * Goes through AccessControlProxy, then LazyContentProxy.
     * Throws AccessDeniedException (a StorageException) if the file is locked.
     */
    public String open() {
        return content.read();
    }
}
