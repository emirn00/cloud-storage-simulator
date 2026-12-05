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
import java.util.Scanner;

/** Entry point for the terminal cloud storage simulator. */
public final class Main {

    private Main() {}

    public static void main(String[] args) {
        java.util.Objects.requireNonNull(args, "args");
        CloudStorage storage = new CloudStorage(1_000_000);

        try (Scanner scanner = new Scanner(System.in)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }

                String[] parts = line.split("\\s+");
                String command = parts[0].toLowerCase(java.util.Locale.ROOT);

                try {
                    switch (command) {
                        case "mkdir" -> requireArgs(parts, 2, "Usage: mkdir <path>");
                        case "add" -> requireArgs(parts, 3, "Usage: add <path> <size>");
                        case "tree" -> requireArgs(parts, 1, "Usage: tree");
                        case "size" -> requireArgs(parts, 2, "Usage: size <path>");
                        case "find" -> requireArgs(parts, 2, "Usage: find <name>");
                        case "walk" -> requireArgs(parts, 2, "Usage: walk <dfs|bfs>");
                        case "open" -> requireArgs(parts, 2, "Usage: open <file>");
                        case "lock" -> requireArgs(parts, 2, "Usage: lock <file>");
                        case "unlock" -> requireArgs(parts, 2, "Usage: unlock <file>");
                        case "rm" -> requireArgs(parts, 2, "Usage: rm <path>");
                        case "quota" -> requireArgs(parts, 2, "Usage: quota <bytes>");
                        case "exit" -> requireArgs(parts, 1, "Usage: exit");
                        default -> throw new StorageException("Unknown command: " + parts[0]);
                    }

                    switch (command) {
                        case "mkdir" -> storage.mkdir(parts[1]);
                        case "add" -> storage.add(parts[1], parseLong(parts[2], "size"));
                        case "tree" -> storage.getRoot().accept(new TreePrintVisitor(System.out));
                        case "size" -> printSize(storage, parts[1]);
                        case "find" -> printFind(storage, parts[1]);
                        case "walk" -> printWalk(storage, parts[1]);
                        case "open" -> printOpen(storage, parts[1]);
                        case "lock" -> getFile(storage, parts[1]).lock();
                        case "unlock" -> getFile(storage, parts[1]).unlock();
                        case "rm" -> storage.remove(parts[1]);
                        case "quota" -> storage.setQuota(parseLong(parts[1], "quota"));
                        case "exit" -> { return; }
                        default -> {
                            // Unknown commands are handled before this switch.
                        }
                    }
                } catch (StorageException | IllegalArgumentException e) {
                    System.out.println(e.getMessage());
                }
            }
        }
    }

    private static void printSize(CloudStorage storage, String argument) {
        Node node = storage.getNode(argument);
        SizeVisitor visitor = new SizeVisitor();
        node.accept(visitor);
        System.out.println(visitor.getSize());
    }

    private static void printFind(CloudStorage storage, String text) {
        FindVisitor visitor = new FindVisitor(text);
        storage.getRoot().accept(visitor);
        for (String path : visitor.getMatches()) {
            System.out.println(path);
        }
    }

    /** Lists every node in depth-first or breadth-first order using TreeIterator. */
    private static void printWalk(CloudStorage storage, String argument) {
        Order order = switch (argument.toLowerCase(java.util.Locale.ROOT)) {
            case "dfs" -> Order.DEPTH_FIRST;
            case "bfs" -> Order.BREADTH_FIRST;
            default -> throw new StorageException("Usage: walk <dfs|bfs>");
        };
        TreeIterator it = new TreeIterator(storage.getRoot(), order);
        while (it.hasNext()) {
            System.out.println(pathOf(it.next()));
        }
    }

    private static String pathOf(Node node) {
        if (node.getParent() == null) {
            return "/";
        }
        String parent = pathOf(node.getParent());
        return (parent.equals("/") ? "" : parent) + "/" + node.getName();
    }

    private static void printOpen(CloudStorage storage, String argument) {
        System.out.println(getFile(storage, argument).open());
    }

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
                throw new StorageException("Ambiguous file name: " + argument);
            }
            node = storage.getNode(exactMatches.get(0));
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
            throw new StorageException(usage);
        }
    }
}
