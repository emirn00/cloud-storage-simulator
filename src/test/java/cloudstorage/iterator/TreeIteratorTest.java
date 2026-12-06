package cloudstorage.iterator;

import cloudstorage.model.FileNode;
import cloudstorage.model.FolderNode;
import cloudstorage.model.Node;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class TreeIteratorTest {

    private FolderNode root;

    /*
     * /
     * ├── projects
     * │   ├── thesis
     * │   │   └── report.pdf
     * │   └── notes.txt
     * └── top.txt
     */
    @BeforeEach
    void buildTree() {
        root = new FolderNode("/");
        FolderNode projects = new FolderNode("projects");
        FolderNode thesis = new FolderNode("thesis");
        thesis.addChild(new FileNode("report.pdf", 2048));
        projects.addChild(thesis);
        projects.addChild(new FileNode("notes.txt", 100));
        root.addChild(projects);
        root.addChild(new FileNode("top.txt", 7));
    }

    private static List<String> names(FolderNode start, Order order) {
        List<String> names = new ArrayList<>();
        TreeIterator it = new TreeIterator(start, order);
        while (it.hasNext()) {
            names.add(it.next().getName());
        }
        return names;
    }

    @Test
    void depthFirstGoesDownEachBranchBeforeTheNext() {
        assertEquals(List.of("/", "projects", "thesis", "report.pdf", "notes.txt", "top.txt"),
                names(root, Order.DEPTH_FIRST));
    }

    @Test
    void breadthFirstVisitsLevelByLevel() {
        assertEquals(List.of("/", "projects", "top.txt", "thesis", "notes.txt", "report.pdf"),
                names(root, Order.BREADTH_FIRST));
    }

    @Test
    void bothOrdersVisitEveryNodeExactlyOnce() {
        List<String> dfs = names(root, Order.DEPTH_FIRST);
        List<String> bfs = names(root, Order.BREADTH_FIRST);

        assertEquals(6, dfs.size());
        assertEquals(dfs.stream().sorted().toList(), bfs.stream().sorted().toList());
    }

    @Test
    void canStartFromASubfolder() {
        FolderNode projects = (FolderNode) root.getChild("projects");
        assertEquals(List.of("projects", "thesis", "report.pdf", "notes.txt"),
                names(projects, Order.DEPTH_FIRST));
    }

    @Test
    void emptyFolderReturnsOnlyItself() {
        FolderNode empty = new FolderNode("empty");
        assertEquals(List.of("empty"), names(empty, Order.BREADTH_FIRST));
    }

    @Test
    void nextAfterTheEndThrows() {
        TreeIterator it = new TreeIterator(new FolderNode("empty"), Order.DEPTH_FIRST);
        Node only = it.next();
        assertEquals("empty", only.getName());
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next);
    }

    @Test
    void rejectsNullArguments() {
        assertThrows(NullPointerException.class, () -> new TreeIterator(null, Order.DEPTH_FIRST));
        assertThrows(NullPointerException.class, () -> new TreeIterator(root, null));
    }
}
