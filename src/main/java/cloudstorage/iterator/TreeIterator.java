package cloudstorage.iterator;

import cloudstorage.model.FolderNode;
import cloudstorage.model.Node;

import java.util.Iterator;

/** Iterator pattern: walks the tree in depth-first or breadth-first order. */
public class TreeIterator implements Iterator<Node> {

    public TreeIterator(FolderNode start, Order order) {
        // TODO(Elif): set up a stack (DEPTH_FIRST) or queue (BREADTH_FIRST) starting at `start`.
    }

    @Override
    public boolean hasNext() {
        throw new UnsupportedOperationException("TODO(Elif)");
    }

    @Override
    public Node next() {
        throw new UnsupportedOperationException("TODO(Elif)");
    }
}
