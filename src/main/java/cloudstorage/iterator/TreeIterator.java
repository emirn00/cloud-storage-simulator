package cloudstorage.iterator;

import cloudstorage.model.FolderNode;
import cloudstorage.model.Node;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * Iterator pattern: the ConcreteIterator role.
 * Walks the tree starting at {@code start} (included) in depth-first or breadth-first order.
 * Callers get one node at a time and never touch the folders' child lists themselves.
 *
 * Both orders use the same deque: depth-first takes from the front and pushes children to the front (a stack),
 * breadth-first takes from the front and adds children to the back (a queue).
 * Folders are expanded when they are returned, so the walk sees the tree as it is at that moment.
 */
public class TreeIterator implements Iterator<Node> {

    private final Order order;
    private final Deque<Node> pending = new ArrayDeque<>();

    public TreeIterator(FolderNode start, Order order) {
        this.order = Objects.requireNonNull(order, "order");
        pending.add(Objects.requireNonNull(start, "start"));
    }

    @Override
    public boolean hasNext() {
        return !pending.isEmpty();
    }

    @Override
    public Node next() {
        if (pending.isEmpty()) {
            throw new NoSuchElementException();
        }
        Node node = pending.removeFirst();
        if (node instanceof FolderNode folder) {
            List<Node> children = folder.getChildren();
            if (order == Order.DEPTH_FIRST) {
                // Push in reverse so the first child is taken next, keeping the folder's own order.
                for (int i = children.size() - 1; i >= 0; i--) {
                    pending.addFirst(children.get(i));
                }
            } else {
                pending.addAll(children);
            }
        }
        return node;
    }
}
