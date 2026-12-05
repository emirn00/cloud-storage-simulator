package cloudstorage.proxy;

import cloudstorage.model.FileNode;
import cloudstorage.service.StorageException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class ProxyTest {

    private final ByteArrayOutputStream console = new ByteArrayOutputStream();
    private PrintStream originalOut;

    // RealContent prints "Loading ..." when it is created, so we capture the console to count loads.
    @BeforeEach
    void captureConsole() {
        originalOut = System.out;
        System.setOut(new PrintStream(console, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void restoreConsole() {
        System.setOut(originalOut);
    }

    private int loadCount() {
        return console.toString(StandardCharsets.UTF_8).split("Loading", -1).length - 1;
    }

    @Test
    void lazyProxyDoesNotLoadUntilFirstRead() {
        LazyContentProxy lazy = new LazyContentProxy(new FileNode("report.pdf", 2048));

        assertFalse(lazy.isLoaded());
        assertEquals(0, loadCount());
    }

    @Test
    void lazyProxyLoadsOnceAndReusesTheContent() {
        LazyContentProxy lazy = new LazyContentProxy(new FileNode("report.pdf", 2048));

        String first = lazy.read();
        String second = lazy.read();

        assertTrue(lazy.isLoaded());
        assertEquals(1, loadCount());
        assertEquals(first, second);
        assertTrue(first.contains("report.pdf"));
    }

    @Test
    void lockedFileIsDeniedAndNotLoaded() {
        FileNode file = new FileNode("secret.txt", 10);
        LazyContentProxy lazy = new LazyContentProxy(file);
        Content content = new AccessControlProxy(file, lazy);

        file.lock();

        assertThrows(AccessDeniedException.class, content::read);
        assertFalse(lazy.isLoaded(), "access is checked before loading");
    }

    @Test
    void unlockedFileCanBeReadAgain() {
        FileNode file = new FileNode("secret.txt", 10);
        Content content = new AccessControlProxy(file, new LazyContentProxy(file));

        file.lock();
        assertThrows(AccessDeniedException.class, content::read);
        file.unlock();

        assertTrue(content.read().contains("secret.txt"));
    }

    @Test
    void accessDeniedIsAStorageExceptionSoTheCliCanPrintIt() {
        assertInstanceOf(StorageException.class, new AccessDeniedException("x"));
    }

    @Test
    void fileNodeOpenGoesThroughTheProxyChain() {
        FileNode file = new FileNode("report.pdf", 2048);

        file.lock();
        assertThrows(AccessDeniedException.class, file::open);
        assertEquals(0, loadCount());

        file.unlock();
        file.open();
        file.open();
        assertEquals(1, loadCount(), "second open must not load again");
    }
}
