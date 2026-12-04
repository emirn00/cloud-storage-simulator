package cloudstorage.visitor;

import cloudstorage.model.FileNode;
import cloudstorage.model.FolderNode;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class VisitorTest {

    @Test
    void sizeVisitorTotalsSubtree() {
        FolderNode root = new FolderNode("/");
        FolderNode projects = new FolderNode("projects");
        projects.addChild(new FileNode("a.txt", 10));
        projects.addChild(new FileNode("b.pdf", 25));
        root.addChild(projects);
        root.addChild(new FileNode("root.txt", 5));

        SizeVisitor visitor = new SizeVisitor();
        projects.accept(visitor);

        assertEquals(35, visitor.getSize());
    }

    @Test
    void findVisitorIsCaseInsensitiveAndReturnsAbsolutePaths() {
        FolderNode root = new FolderNode("/");
        FolderNode docs = new FolderNode("DOCS");
        FileNode report = new FileNode("Report.PDF", 20);
        docs.addChild(report);
        root.addChild(docs);

        FindVisitor visitor = new FindVisitor("pdf");
        root.accept(visitor);

        assertEquals(List.of("/DOCS/Report.PDF"), visitor.getMatches());
    }

    @Test
    void treePrintVisitorIndentsByDepth() {
        FolderNode root = new FolderNode("/");
        FolderNode docs = new FolderNode("docs");
        docs.addChild(new FileNode("a.txt", 1));
        root.addChild(docs);

        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        TreePrintVisitor visitor = new TreePrintVisitor(
                new PrintStream(bytes, true, StandardCharsets.UTF_8));
        root.accept(visitor);

        assertEquals("/" + System.lineSeparator()
                + "  docs" + System.lineSeparator()
                + "    a.txt" + System.lineSeparator(), visitor.getOutput());
    }
}
