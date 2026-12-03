package cloudstorage.model;

import cloudstorage.visitor.NodeVisitor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Composite pattern: the Composite role. Holds files and other folders. */
public final class FolderNode implements Node {

    private final String name;
    FolderNode parent;
    private final List<Node> children = new ArrayList<>();

    public FolderNode(String name) {
        this.name = Objects.requireNonNull(name, "name");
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
        visitor.visitFolder(this);
    }

    /** Read-only view, so callers cannot change the tree without going through add/remove. */
    public List<Node> getChildren() {
        return Collections.unmodifiableList(children);
    }

    /** Returns the direct child with this name, or {@code null} if there is none. */
    public Node getChild(String name) {
        for (Node child : children) {
            if (child.getName().equals(name)) {
                return child;
            }
        }
        return null;
    }

    public void addChild(Node child) {
        Objects.requireNonNull(child, "child");
        if (child.getParent() != null) {
            throw new IllegalArgumentException(child.getName() + " already belongs to a folder");
        }
        if (child == this || isDescendantOf(child)) {
            throw new IllegalArgumentException("A folder cannot contain itself");
        }
        if (getChild(child.getName()) != null) {
            throw new IllegalArgumentException(child.getName() + " already exists in " + name);
        }
        children.add(child);
        setParent(child, this);
    }

    public void removeChild(Node child) {
        if (children.remove(child)) {
            setParent(child, null);
        }
    }

    private boolean isDescendantOf(Node node) {
        for (FolderNode f = parent; f != null; f = f.parent) {
            if (f == node) {
                return true;
            }
        }
        return false;
    }

    // Parent is package-private so only the tree itself can rewire links.
    private static void setParent(Node child, FolderNode parent) {
        switch (child) {
            case FolderNode folder -> folder.parent = parent;
            case FileNode file -> file.parent = parent;
        }
    }
}
