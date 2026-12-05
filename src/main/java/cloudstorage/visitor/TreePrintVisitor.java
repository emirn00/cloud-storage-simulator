package cloudstorage.visitor;

import cloudstorage.model.FileNode;
import cloudstorage.model.FolderNode;

import java.io.PrintStream;

/** Prints a node subtree in an indented, depth-first format. */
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
        printLine(file.getName());
    }

    @Override
    public void visitFolder(FolderNode folder) {
        printLine(folder.getName());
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
