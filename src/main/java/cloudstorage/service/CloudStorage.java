package cloudstorage.service;

import cloudstorage.model.FileNode;
import cloudstorage.model.FolderNode;
import cloudstorage.model.Node;

import java.util.Arrays;

/**
 * Single entry point for changing the tree. It turns paths like {@code /projects/report.pdf}
 * into nodes and keeps used bytes and the quota in one place.
 */
public class CloudStorage {

    private final FolderNode root = new FolderNode("/");
    private long quotaBytes;
    private long usedBytes;

    public CloudStorage(long quotaBytes) {
        setQuota(quotaBytes);
    }

    public FolderNode getRoot() {
        return root;
    }

    /** Creates a folder. The parent folder must already exist. */
    public void mkdir(String path) {
        Location loc = locateNew(path);
        loc.parent().addChild(new FolderNode(loc.name()));
    }

    /** Adds a file with a simulated size. Rejected if it would push usage over the quota. */
    public void add(String path, long sizeBytes) {
        if (sizeBytes < 0) {
            throw new StorageException("Size cannot be negative: " + sizeBytes);
        }
        Location loc = locateNew(path);
        if (usedBytes + sizeBytes > quotaBytes) {
            throw new QuotaExceededException(sizeBytes, usedBytes, quotaBytes);
        }
        loc.parent().addChild(new FileNode(loc.name(), sizeBytes));
        usedBytes += sizeBytes;
    }

    /** Removes a file or a folder with everything inside it, and frees its bytes. */
    public void remove(String path) {
        Node node = getNode(path);
        if (node == root) {
            throw new StorageException("Cannot remove the root folder");
        }
        node.getParent().removeChild(node);
        usedBytes -= sizeOf(node);
    }

    /** Returns the node at an absolute path, or throws if nothing is there. */
    public Node getNode(String path) {
        String[] parts = split(path);
        return walk(parts, parts.length, path);
    }

    public void setQuota(long quotaBytes) {
        if (quotaBytes < 0) {
            throw new StorageException("Quota cannot be negative: " + quotaBytes);
        }
        // Lowering the quota below current usage is allowed; it only blocks new adds.
        this.quotaBytes = quotaBytes;
    }

    public long getQuota() {
        return quotaBytes;
    }

    public long getUsedBytes() {
        return usedBytes;
    }

    // shortcut: duplicates SizeVisitor; switch to it once Burçin's visitor lands.
    private static long sizeOf(Node node) {
        return switch (node) {
            case FileNode file -> file.getSize();
            case FolderNode folder -> folder.getChildren().stream().mapToLong(CloudStorage::sizeOf).sum();
        };
    }

    private record Location(FolderNode parent, String name) {}

    /** Resolves the parent folder of a node that is about to be created and checks the name is free. */
    private Location locateNew(String path) {
        String[] parts = split(path);
        if (parts.length == 0) {
            throw new StorageException("The root folder already exists");
        }
        String name = parts[parts.length - 1];
        if (name.equals(".") || name.equals("..")) {
            throw new StorageException("Invalid name: " + name);
        }
        if (!(walk(parts, parts.length - 1, path) instanceof FolderNode parent)) {
            throw new StorageException("Not a folder: parent of " + path);
        }
        if (parent.getChild(name) != null) {
            throw new StorageException("Already exists: " + path);
        }
        return new Location(parent, name);
    }

    /** Follows the first {@code count} path parts from the root. */
    private Node walk(String[] parts, int count, String path) {
        Node current = root;
        for (int i = 0; i < count; i++) {
            if (!(current instanceof FolderNode folder) || (current = folder.getChild(parts[i])) == null) {
                throw new StorageException("No such file or folder: " + path);
            }
        }
        return current;
    }

    /** Splits "/a/b/" into ["a", "b"]. Paths must be absolute; "." and ".." are not supported. */
    private static String[] split(String path) {
        if (path == null || !path.startsWith("/")) {
            throw new StorageException("Path must start with '/': " + path);
        }
        return Arrays.stream(path.split("/")).filter(p -> !p.isEmpty()).toArray(String[]::new);
    }
}
