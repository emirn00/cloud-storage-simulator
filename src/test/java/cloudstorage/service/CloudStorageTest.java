package cloudstorage.service;

import cloudstorage.model.FileNode;
import cloudstorage.model.FolderNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CloudStorageTest {

    private CloudStorage storage;

    @BeforeEach
    void setUp() {
        storage = new CloudStorage(10_000);
        storage.mkdir("/projects");
        storage.mkdir("/projects/thesis");
    }

    @Test
    void mkdirAndAddBuildTheTree() {
        storage.add("/projects/thesis/report.pdf", 2048);

        FolderNode thesis = (FolderNode) storage.getNode("/projects/thesis");
        FileNode report = (FileNode) storage.getNode("/projects/thesis/report.pdf");
        assertSame(thesis, report.getParent());
        assertEquals(2048, report.getSize());
        assertEquals(2048, storage.getUsedBytes());
        assertSame(storage.getRoot(), storage.getNode("/"));
    }

    @Test
    void trailingSlashIsAccepted() {
        storage.mkdir("/projects/thesis/drafts/");
        assertInstanceOf(FolderNode.class, storage.getNode("/projects/thesis/drafts"));
    }

    @Test
    void addOverQuotaIsRejectedAndNothingChanges() {
        storage.add("/projects/a.bin", 9_000);
        assertThrows(QuotaExceededException.class, () -> storage.add("/projects/b.bin", 1_001));
        assertEquals(9_000, storage.getUsedBytes());
        assertThrows(StorageException.class, () -> storage.getNode("/projects/b.bin"));

        storage.add("/projects/c.bin", 1_000); // exactly at the limit is fine
        assertEquals(10_000, storage.getUsedBytes());
    }

    @Test
    void badPathsAreRejected() {
        assertThrows(StorageException.class, () -> storage.mkdir("projects"));      // not absolute
        assertThrows(StorageException.class, () -> storage.mkdir("/missing/x"));    // no parent
        assertThrows(StorageException.class, () -> storage.mkdir("/projects"));     // exists
        assertThrows(StorageException.class, () -> storage.mkdir("/"));             // root
        assertThrows(StorageException.class, () -> storage.add("/projects/x", -1)); // negative
        storage.add("/projects/file", 1);
        assertThrows(StorageException.class, () -> storage.add("/projects/file/inner", 1)); // file as parent
    }

    @Test
    void removeFileFreesItsBytes() {
        storage.add("/projects/thesis/old.txt", 500);
        storage.add("/projects/thesis/report.pdf", 2048);

        storage.remove("/projects/thesis/old.txt");

        assertEquals(2048, storage.getUsedBytes());
        assertThrows(StorageException.class, () -> storage.getNode("/projects/thesis/old.txt"));
    }

    @Test
    void removeFolderRemovesWholeSubtree() {
        storage.add("/projects/thesis/report.pdf", 2048);
        storage.add("/projects/notes.txt", 100);
        storage.add("/top.txt", 7);

        storage.remove("/projects");

        assertEquals(7, storage.getUsedBytes());
        assertEquals(1, storage.getRoot().getChildren().size());
        assertThrows(StorageException.class, () -> storage.remove("/"));
        assertThrows(StorageException.class, () -> storage.remove("/projects"));
    }

    @Test
    void setQuotaChangesTheLimitForLaterAdds() {
        storage.add("/a", 100);
        storage.setQuota(50); // below current usage: allowed, blocks further adds
        assertThrows(QuotaExceededException.class, () -> storage.add("/b", 1));
        storage.setQuota(200);
        storage.add("/b", 100);
        assertEquals(200, storage.getUsedBytes());
        assertThrows(StorageException.class, () -> storage.setQuota(-1));
    }
}
