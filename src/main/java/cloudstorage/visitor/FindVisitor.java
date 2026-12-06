package cloudstorage.visitor;

import cloudstorage.model.FileNode;
import cloudstorage.model.FolderNode;
import cloudstorage.model.Node;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Finds nodes whose names contain the requested text, ignoring case. */
public class FindVisitor implements NodeVisitor {

    private final String text;
    private final List<String> paths = new ArrayList<>();

    public FindVisitor(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Search text cannot be null");
        }
        this.text = text.toLowerCase(Locale.ROOT);
    }

    @Override
    public void visitFile(FileNode file) {
        visitNode(file);
    }

    @Override
    public void visitFolder(FolderNode folder) {
        visitNode(folder);
        for (Node child : folder.getChildren()) {
            child.accept(this);
        }
    }

    private void visitNode(Node node) {
        if (node.getName().toLowerCase(Locale.ROOT).contains(text)) {
            paths.add(node.getPath());
        }
    }

    /** Absolute paths of every matching node, in depth-first order. */
    public List<String> getMatches() {
        return Collections.unmodifiableList(paths);
    }
}
