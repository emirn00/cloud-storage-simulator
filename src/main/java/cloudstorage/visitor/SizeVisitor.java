package cloudstorage.visitor;

import cloudstorage.model.FileNode;
import cloudstorage.model.FolderNode;

/** Calculates the total simulated size of a file or folder subtree. */
public class SizeVisitor implements NodeVisitor {

    private long size;

    @Override
    public void visitFile(FileNode file) {
        size += file.getSize();
    }

    @Override
    public void visitFolder(FolderNode folder) {
        for (var child : folder.getChildren()) {
            child.accept(this);
        }
    }

    public long getSize() {
        return size;
    }
}
