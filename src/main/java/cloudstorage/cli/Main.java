package cloudstorage.cli;

import cloudstorage.iterator.Order;
import cloudstorage.iterator.TreeIterator;
import cloudstorage.model.FileNode;
import cloudstorage.model.Node;
import cloudstorage.service.CloudStorage;
import cloudstorage.service.StorageException;
import cloudstorage.visitor.FindVisitor;
import cloudstorage.visitor.SizeVisitor;
import cloudstorage.visitor.TreePrintVisitor;

import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/** Entry point for the terminal cloud storage simulator. Reads one command per line. */
public final class Main {

    private static final long DEFAULT_QUOTA = 1_000_000;

    private static final String HELP = """
            Commands:
              mkdir <path>         create a folder
              add <path> <size>    add a file with a size in bytes
              tree                 show the whole hierarchy
              size <path>          total size of a file or folder
              find <name>          search by name (case-insensitive)
              walk <dfs|bfs>       list every path depth-first or breadth-first
              open <file>          show the file content (loaded on first open)
              lock <file>          block opening a file
              unlock <file>        allow opening a file again
              rm <path>            remove a file or folder with everything inside
              quota [bytes]        show used space, or set the storage limit
              help                 show this list
              exit                 quit""";

    private Main() {}

    public static void main(String[] args) {
        CloudStorage storage = new CloudStorage(DEFAULT_QUOTA);
        System.out.println("Cloud Storage Simulator. Type 'help' for commands.");

        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.print("> ");
                System.out.flush();
                if (!scanner.hasNextLine()) {
                    System.out.println();
                    return;
                }
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }
                try {
                    if (!run(storage, line.split("\\s+"))) {
                        return;
                    }
                } catch (StorageException | IllegalArgumentException e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }
        }
    }

    /** Runs one command. Returns {@code false} when the user asks to exit. */
    private static boolean run(CloudStorage storage, String[] parts) {
        switch (parts[0].toLowerCase(Locale.ROOT)) {
            case "mkdir" -> {
                requireArgs(parts, 2, "mkdir <path>");
                storage.mkdir(parts[1]);
                System.out.println("Created folder " + parts[1]);
            }
            case "add" -> {
                requireArgs(parts, 3, "add <path> <size>");
                long size = parseLong(parts[2], "size");
                storage.add(parts[1], size);
                System.out.println("Added " + parts[1] + " (" + size + " B). " + usage(storage));
            }
            case "tree" -> {
                requireArgs(parts, 1, "tree");
                storage.getRoot().accept(new TreePrintVisitor(System.out));
            }
            case "size" -> {
                requireArgs(parts, 2, "size <path>");
                printSize(storage, parts[1]);
            }
            case "find" -> {
                requireArgs(parts, 2, "find <name>");
                printFind(storage, parts[1]);
            }
            case "walk" -> {
                requireArgs(parts, 2, "walk <dfs|bfs>");
                printWalk(storage, parts[1]);
            }
            case "open" -> {
                requireArgs(parts, 2, "open <file>");
                System.out.println(getFile(storage, parts[1]).open());
            }
            case "lock" -> {
                requireArgs(parts, 2, "lock <file>");
                FileNode file = getFile(storage, parts[1]);
                file.lock();
                System.out.println("Locked " + file.getPath());
            }
            case "unlock" -> {
                requireArgs(parts, 2, "unlock <file>");
                FileNode file = getFile(storage, parts[1]);
                file.unlock();
                System.out.println("Unlocked " + file.getPath());
            }
            case "rm" -> {
                requireArgs(parts, 2, "rm <path>");
                long before = storage.getUsedBytes();
                storage.remove(parts[1]);
                System.out.println("Removed " + parts[1] + " (" + (before - storage.getUsedBytes())
                        + " B freed). " + usage(storage));
            }
            case "quota" -> {
                if (parts.length == 2) {
                    storage.setQuota(parseLong(parts[1], "quota"));
                    System.out.print("Quota set. ");
                } else {
                    requireArgs(parts, 1, "quota [bytes]");
                }
                System.out.println(usage(storage));
            }
            case "help" -> {
                requireArgs(parts, 1, "help");
                System.out.println(HELP);
            }
            case "exit" -> {
                requireArgs(parts, 1, "exit");
                System.out.println("Bye.");
                return false;
            }
            default -> throw new StorageException("Unknown command: " + parts[0] + ". Type 'help' for commands.");
        }
        return true;
    }

    private static String usage(CloudStorage storage) {
        return "Used " + storage.getUsedBytes() + " of " + storage.getQuota() + " B";
    }

    private static void printSize(CloudStorage storage, String path) {
        Node node = storage.getNode(path);
        SizeVisitor visitor = new SizeVisitor();
        node.accept(visitor);
        System.out.println(node.getPath() + ": " + visitor.getSize() + " B");
    }

    private static void printFind(CloudStorage storage, String text) {
        FindVisitor visitor = new FindVisitor(text);
        storage.getRoot().accept(visitor);
        if (visitor.getMatches().isEmpty()) {
            System.out.println("No matches for '" + text + "'");
        }
        for (String path : visitor.getMatches()) {
            System.out.println(path);
        }
    }

    /** Lists every node in depth-first or breadth-first order using TreeIterator. */
    private static void printWalk(CloudStorage storage, String argument) {
        Order order = switch (argument.toLowerCase(Locale.ROOT)) {
            case "dfs" -> Order.DEPTH_FIRST;
            case "bfs" -> Order.BREADTH_FIRST;
            default -> throw new StorageException("Usage: walk <dfs|bfs>");
        };
        TreeIterator it = new TreeIterator(storage.getRoot(), order);
        while (it.hasNext()) {
            System.out.println(it.next().getPath());
        }
    }

    /** Accepts an absolute path, or a bare file name if exactly one file in the tree has that name. */
    private static FileNode getFile(CloudStorage storage, String argument) {
        Node node;
        if (argument.startsWith("/")) {
            node = storage.getNode(argument);
        } else {
            FindVisitor find = new FindVisitor(argument);
            storage.getRoot().accept(find);

            List<String> exactMatches = find.getMatches().stream()
                    .filter(path -> path.substring(path.lastIndexOf('/') + 1)
                            .equalsIgnoreCase(argument))
                    .toList();

            if (exactMatches.isEmpty()) {
                throw new StorageException("No such file or folder: " + argument);
            }
            if (exactMatches.size() > 1) {
                throw new StorageException("Ambiguous file name: " + argument + " (use the full path)");
            }
            node = storage.getNode(exactMatches.getFirst());
        }

        if (!(node instanceof FileNode file)) {
            throw new StorageException("Not a file: " + argument);
        }
        return file;
    }

    private static long parseLong(String value, String name) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException _) {
            throw new StorageException("Invalid " + name + ": " + value);
        }
    }

    private static void requireArgs(String[] parts, int expected, String usage) {
        if (parts.length != expected) {
            throw new StorageException("Usage: " + usage);
        }
    }
}
