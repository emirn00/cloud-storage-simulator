package cloudstorage.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FolderNodeTest {

    @Test
    void addChildSetsParentAndRemoveChildClearsIt() {
        FolderNode root = new FolderNode("/");
        FileNode file = new FileNode("a.txt", 10);

        root.addChild(file);
        assertSame(root, file.getParent());
        assertSame(file, root.getChild("a.txt"));

        root.removeChild(file);
        assertNull(file.getParent());
        assertTrue(root.getChildren().isEmpty());
    }

    @Test
    void rejectsDuplicateNames() {
        FolderNode root = new FolderNode("/");
        root.addChild(new FileNode("a", 1));
        assertThrows(IllegalArgumentException.class, () -> root.addChild(new FolderNode("a")));
    }

    @Test
    void rejectsNodeThatAlreadyHasAParent() {
        FolderNode a = new FolderNode("a");
        FolderNode b = new FolderNode("b");
        FileNode file = new FileNode("f", 1);
        a.addChild(file);
        assertThrows(IllegalArgumentException.class, () -> b.addChild(file));
    }

    @Test
    void rejectsCycles() {
        FolderNode outer = new FolderNode("outer");
        FolderNode inner = new FolderNode("inner");
        outer.addChild(inner);
        assertThrows(IllegalArgumentException.class, () -> inner.addChild(outer));
        assertThrows(IllegalArgumentException.class, () -> outer.addChild(outer));
    }

    @Test
    void childrenViewIsReadOnly() {
        FolderNode root = new FolderNode("/");
        assertThrows(UnsupportedOperationException.class,
                () -> root.getChildren().add(new FileNode("x", 1)));
    }

    @Test
    void getPathFollowsTheParentChain() {
        FolderNode root = new FolderNode("/");
        FolderNode projects = new FolderNode("projects");
        FileNode report = new FileNode("report.pdf", 1);
        root.addChild(projects);
        projects.addChild(report);

        assertEquals("/", root.getPath());
        assertEquals("/projects", projects.getPath());
        assertEquals("/projects/report.pdf", report.getPath());

        projects.removeChild(report);
        assertEquals("/report.pdf", report.getPath(), "a detached node is shown from its own name");
    }

    @Test
    void fileLockAndNegativeSize() {
        FileNode file = new FileNode("f", 5);
        file.lock();
        assertTrue(file.isLocked());
        file.unlock();
        assertFalse(file.isLocked());
        assertThrows(IllegalArgumentException.class, () -> new FileNode("bad", -1));
    }
}
