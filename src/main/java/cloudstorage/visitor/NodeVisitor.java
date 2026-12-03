package cloudstorage.visitor;

import cloudstorage.model.FileNode;
import cloudstorage.model.FolderNode;

/** Visitor pattern: the Visitor role. Concrete visitors live in this package. */
public interface NodeVisitor {

    void visitFile(FileNode file);

    void visitFolder(FolderNode folder);
}
