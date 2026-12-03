package cloudstorage.model;

import cloudstorage.visitor.NodeVisitor;

import java.util.Objects;

/** Composite pattern: the Leaf role. Has a simulated size but no real bytes. */
public final class FileNode implements Node {

    private final String name;
    private final long size;
    FolderNode parent;
    private boolean locked;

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

    /** Goes through AccessControlProxy, then LazyContentProxy (Elif's proxy package). */
    public String open() {
        // TODO(Elif): replace with the proxy chain, e.g.
        //   return new AccessControlProxy(this, new LazyContentProxy(this)).read();
        // keeping the proxy as a field so content is only loaded once.
        throw new UnsupportedOperationException("open() is wired up in the proxy package");
    }
}
