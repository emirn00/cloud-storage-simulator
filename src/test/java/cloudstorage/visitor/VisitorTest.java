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
    void sizeVisitorReturnsZeroForEmptyFolder() {
        FolderNode empty = new FolderNode("empty");
        SizeVisitor visitor = new SizeVisitor();

        empty.accept(visitor);

        assertEquals(0, visitor.getSize());
    }

    @Test
    void sizeVisitorTotalsNestedFolders() {
        FolderNode root = new FolderNode("/");
        FolderNode outer = new FolderNode("outer");
        FolderNode inner = new FolderNode("inner");
        inner.addChild(new FileNode("deep.txt", 7));
        outer.addChild(inner);
        outer.addChild(new FileNode("small.txt", 3));
        root.addChild(outer);

        SizeVisitor visitor = new SizeVisitor();
        root.accept(visitor);

        assertEquals(10, visitor.getSize());
    }

    @Test
    void findVisitorReturnsNoMatches() {
        FolderNode root = new FolderNode("/");
        root.addChild(new FolderNode("documents"));
        root.addChild(new FileNode("photo.jpg", 10));

        FindVisitor visitor = new FindVisitor("pdf");
        root.accept(visitor);

        assertEquals(List.of(), visitor.getMatches());
    }

    @Test
    void findVisitorMatchesNestedFoldersIgnoringCase() {
        FolderNode root = new FolderNode("/");
        FolderNode archive = new FolderNode("Archive");
        archive.addChild(new FileNode("OldReport.PDF", 4));
        root.addChild(archive);

        FindVisitor visitor = new FindVisitor("report");
        root.accept(visitor);

        assertEquals(List.of("/Archive/OldReport.PDF"), visitor.getMatches());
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
                + "  docs/" + System.lineSeparator()
                + "    a.txt (1 B)" + System.lineSeparator(), visitor.getOutput());
    }

    @Test
    void treePrintVisitorMarksLockedFiles() {
        FolderNode root = new FolderNode("/");
        FileNode secret = new FileNode("secret.txt", 10);
        secret.lock();
        root.addChild(secret);

        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        TreePrintVisitor visitor = new TreePrintVisitor(
                new PrintStream(bytes, true, StandardCharsets.UTF_8));
        root.accept(visitor);

        assertEquals("/" + System.lineSeparator()
                + "  secret.txt (10 B) [locked]" + System.lineSeparator(), visitor.getOutput());
    }

    @Test
    void treePrintVisitorPrintsEmptyFolder() {
        FolderNode empty = new FolderNode("empty");
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        TreePrintVisitor visitor = new TreePrintVisitor(
                new PrintStream(bytes, true, StandardCharsets.UTF_8));

        empty.accept(visitor);

        assertEquals("empty/" + System.lineSeparator(), visitor.getOutput());
    }
}
