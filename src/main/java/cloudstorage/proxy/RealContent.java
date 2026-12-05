package cloudstorage.proxy;

import cloudstorage.model.FileNode;

/**
 * Proxy pattern: the RealSubject role.
 * Stands for the "expensive" object: in a real cloud, creating it would mean downloading the file.
 * Here the download is simulated, and the constructor prints a message so the load is visible in the demo.
 */
public class RealContent implements Content {

    private final String text;

    public RealContent(FileNode file) {
        System.out.println("Loading " + file.getName() + " ...");
        this.text = "Simulated content of " + file.getName() + " (" + file.getSize() + " bytes)";
    }

    @Override
    public String read() {
        return text;
    }
}
