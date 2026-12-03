package cloudstorage.model;

import cloudstorage.visitor.NodeVisitor;

/**
 * Composite pattern: the Component role.
 * Files and folders share this type so the rest of the code can treat them the same way.
 * Sealed so the tree can only contain the two node kinds we model.
 */
public sealed interface Node permits FolderNode, FileNode {

    String getName();

    /** The folder that contains this node, or {@code null} for the root and for detached nodes. */
    FolderNode getParent();

    void accept(NodeVisitor visitor);
}
