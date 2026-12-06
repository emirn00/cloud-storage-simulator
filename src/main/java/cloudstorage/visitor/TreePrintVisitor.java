package cloudstorage.visitor;

import cloudstorage.model.FileNode;
import cloudstorage.model.FolderNode;

import java.io.PrintStream;

/**
 * Prints a node subtree in an indented, depth-first format.
 * Folders end with {@code /}; files show their size and {@code [locked]} when locked.
 */
public class TreePrintVisitor implements NodeVisitor {

    private final PrintStream out;
    private final StringBuilder output = new StringBuilder();
    private int depth;

    public TreePrintVisitor() {
        this(System.out);
    }

    public TreePrintVisitor(PrintStream out) {
        if (out == null) {
            throw new IllegalArgumentException("Print stream cannot be null");
        }
        this.out = out;
    }

    @Override
    public void visitFile(FileNode file) {
        printLine(file.getName() + " (" + file.getSize() + " B)" + (file.isLocked() ? " [locked]" : ""));
    }

    @Override
    public void visitFolder(FolderNode folder) {
        String name = folder.getName();
        printLine(name.endsWith("/") ? name : name + "/");
        depth++;
        for (var child : folder.getChildren()) {
            child.accept(this);
        }
        depth--;
    }

    private void printLine(String name) {
        String line = "  ".repeat(depth) + name;
        output.append(line).append(System.lineSeparator());
        out.println(line);
    }

    public String getOutput() {
        return output.toString();
    }

    @Override
    public String toString() {
        return getOutput();
    }
}
