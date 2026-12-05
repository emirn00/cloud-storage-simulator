# Cloud Storage Simulator: Design

**Status:** Draft, pending team approval
**Course:** CSE351 Design Patterns term project
**Language:** Java 25, built with Maven
**Interface:** Command line (terminal)
**Team:** Emir, Burçin, Elif

---

## 1. Intent

Simulate a cloud storage system in memory. Users create folders and files, view the hierarchy, compute sizes, search, lock files, and load file content only when it is needed.

The project shows that design patterns solve concrete problems in this domain. It is not a production storage system.

## 2. Goals

- Model folders and files as one hierarchy that is handled uniformly.
- Run operations over the whole hierarchy (size, search, print) without changing node classes.
- Control access to files (lock) and delay loading file content until first use.
- Enforce a total storage quota.
- Provide a demo that fits a 10-minute video.

## 3. Non-goals

- Persistence. State lives in memory and is lost when the program exits.
- Real file bytes, networking, authentication, or multiple users.
- A graphical interface.

## 4. Anti-goals

- Adding a pattern only to meet the count. Each pattern must remove a real coupling or duplication in the code.
- Features that do not appear in the demo.

## 5. Approaches Considered

| Decision | Option | Trade-off | Chosen |
|---|---|---|---|
| Interface | Command line | Fast to build, easy to demo live, pattern code stays visible | Yes |
| Interface | Swing GUI | Looks better, costs time, pulls focus from the patterns | No, the CLI core could be wrapped later |
| Storage | In-memory | Simple and repeatable for the demo | Yes |
| Storage | Real file system | Realistic, but adds I/O and failure handling | No |

## 6. User Flow

The program starts with an empty root folder `/`.

| Command | Effect |
|---|---|
| `mkdir <path>` | Creates a folder |
| `add <path> <size>` | Adds a file with a simulated size in bytes |
| `tree` | Prints the full hierarchy |
| `size <path>` | Prints the total size of a folder, including its subfolders |
| `find <name>` | Lists files and folders whose name contains the text |
| `walk <dfs\|bfs>` | Lists every path in depth-first or breadth-first order |
| `open <file>` | Loads and shows the file content |
| `lock <file>` / `unlock <file>` | Closes or opens access to a file |
| `rm <path>` | Removes a file or folder and its contents |
| `quota <bytes>` | Sets the total storage limit |
| `exit` | Quits |

**Quota rule:** an `add` that would push total usage over the quota is rejected with a message.

**Demo sequence (used for the video):**
1. `mkdir /projects`, `mkdir /projects/thesis`
2. `add /projects/thesis/report.pdf 2048` and a few more files
3. `tree`
4. `size /projects`
5. `find .pdf`
6. `walk dfs`, then `walk bfs` shows the same nodes in a different order
7. `lock report.pdf`, then `open report.pdf` is denied
8. `unlock report.pdf`, then `open report.pdf` prints "Loading ..." and shows the content. A second `open` does not load again.
9. `rm /projects/thesis/old.txt`, then `size /projects` shows the new total
10. `exit`

## 7. Architecture

| Package | Responsibility | Owner |
|---|---|---|
| `model` | Node hierarchy: `Node`, `FolderNode`, `FileNode` | Emir |
| `service` | `CloudStorage` facade, quota, exceptions | Emir |
| `cli` | Command parsing and `Main` | Burçin |
| `visitor` | `NodeVisitor` and the size, find, and tree-print visitors | Burçin |
| `iterator` | `TreeIterator` with depth-first and breadth-first order | Elif |
| `proxy` | `Content`, `RealContent`, `LazyContentProxy`, `AccessControlProxy` | Elif |

Each package has its own tests under the matching `src/test/java` path.

## 8. Agreed Interfaces

These signatures are the contract between packages. Changing one is announced to the team before it is pushed.

```java
public interface Node {
    String getName();
    FolderNode getParent();
    void accept(NodeVisitor visitor);
}

public interface NodeVisitor {
    void visitFile(FileNode file);
    void visitFolder(FolderNode folder);
}

public interface Content {
    String read();
}

public class FolderNode implements Node {
    public java.util.List<Node> getChildren();   // unmodifiable view
    public void addChild(Node child);
    public void removeChild(Node child);
}

public class FileNode implements Node {
    public long getSize();
    public void lock();
    public void unlock();
    public String open();                         // goes through AccessControlProxy, then LazyContentProxy
}

public enum Order { DEPTH_FIRST, BREADTH_FIRST }

public class TreeIterator implements java.util.Iterator<Node> {
    public TreeIterator(FolderNode start, Order order);
}

public class CloudStorage {
    public CloudStorage(long quotaBytes);
    public FolderNode getRoot();
    public void mkdir(String path);
    public void add(String path, long sizeBytes);  // throws QuotaExceededException
    public void remove(String path);
    public void setQuota(long quotaBytes);
    public long getUsedBytes();
}
```

**Added during implementation** (additions only, nothing above changed):

- `Node` is `sealed`: only `FolderNode` and `FileNode` can implement it.
- `FolderNode.getChild(String name)`: returns the direct child with that name, or `null`.
- `FileNode.isLocked()`: `AccessControlProxy` reads this before allowing `read`.
- `CloudStorage.getNode(String path)`: returns the node at an absolute path. The CLI uses it for `size`, `open`, `lock` and `unlock`.
- `CloudStorage.getQuota()`.
- `StorageException`: every rejected operation (bad path, name taken, quota) throws it or its subclass `QuotaExceededException`. The CLI catches `StorageException` and prints its message.
- Paths are absolute (`/projects/thesis`). `mkdir` needs the parent folder to exist.

## 9. Design Patterns

| Pattern | Problem it solves | Roles | Classes | Owner |
|---|---|---|---|---|
| Composite | Files and folders must be handled the same way | Component, Composite, Leaf | `Node`, `FolderNode`, `FileNode` | Emir |
| Visitor | Size, search, and printing must be added without changing the node classes | Visitor, ConcreteVisitor, Element | `NodeVisitor`, `SizeVisitor`, `FindVisitor`, `TreePrintVisitor` | Burçin |
| Iterator | The tree must be traversed in two orders without exposing its structure | Iterator, ConcreteIterator, Aggregate, Client | `java.util.Iterator<Node>`, `TreeIterator` (with `Order`), `FolderNode`, `Main` (`walk`) | Elif |
| Proxy | Content must be loaded lazily and access checked before reading | Subject, RealSubject, Proxy (virtual), Proxy (protection), Client | `Content`, `RealContent`, `LazyContentProxy`, `AccessControlProxy`, `FileNode` | Elif |

Each owner writes their pattern's section for the design documentation. That section covers the problem, the alternatives considered, why the pattern was chosen, its cost (extra classes, indirection, complexity), and a sequence diagram.

The documentation also needs one class diagram and the pattern mapping table. Emir produces both.

## 10. Work Plan

### Phase 0: Skeleton (Emir, first)

Everyone branches from this, so it goes to `main` before any other work starts.

- [x] Add `pom.xml` (Java 25, JUnit 5 for tests)
- [x] Create the package folders
- [x] Add the interfaces from section 8 as stubs that compile
- [x] Push to `main`

### Emir

- [x] `FolderNode` and `FileNode`: parent links, add and remove children, size
- [x] `CloudStorage`: mkdir, add, remove, quota check, used-bytes tracking
- [ ] Composite section, class diagram, Composite sequence diagram
- [ ] Pattern mapping table
- [ ] Overview and goals section of the design doc
- [ ] `README.md`: build and run instructions, team section
- [ ] Final integration and a full run of the demo sequence

### Burçin

- [x] `cli`: parse the commands from section 6 and call the service, visitors, and proxies
- [x] `SizeVisitor`: total size of a subtree
- [x] `FindVisitor`: name matching, case-insensitive
- [x] `TreePrintVisitor`: indented output
- [x] Unit tests for the visitors
- [x] Visitor section of the design doc, with a sequence diagram

### Elif

- [x] `Content` and `RealContent`: simulated content, prints "Loading <name> ..." when loaded
- [x] `LazyContentProxy`: loads `RealContent` on first read, caches it afterwards
- [x] `AccessControlProxy`: denies `read` when the file is locked
- [x] `TreeIterator` with depth-first and breadth-first order, shown by the `walk` command
- [x] Unit tests: content loads once, locked files are denied, iterator visits every node
- [x] Proxy and Iterator sections of the design doc, with sequence diagrams

## 11. Git Workflow and Conflict Rules

**Ownership.** Each person mainly works in their own package. Shared files belong to Emir: `pom.xml`, `README.md`, and this design doc. Anyone can edit a shared file when needed, but tells Emir first so changes don't collide.

**Branches and pushes.** Work directly on `main` or on a branch of your own, whichever you prefer. No approval is needed before pushing.

**Staying in sync.** Run `git pull origin main` before you start work and before you push. Small, frequent pushes produce small conflicts that are easy to fix.

**Avoiding conflicts.**
- Do not reformat or rename code in files you do not own.
- Do not edit another person's package without telling them first.
- Interface changes are announced to the team before they are pushed.

**Commits.** Each person commits with their own git identity. No AI co-author trailers.

## 12. Video Plan (10 minutes max, English, unlisted)

| Section | Time | Speaker |
|---|---|---|
| Problem and goal | ~1 min | Emir |
| Structure and hierarchy (Composite) | ~2 min | Emir |
| Demo, part 1: tree, size, find | ~2 min | Burçin |
| Visitor: why and how | ~2 min | Burçin |
| Demo, part 2: lock and lazy loading | ~1.5 min | Elif |
| Proxy and Iterator: why and how | ~1.5 min | Elif |
| Closing | ~0.5 min | Emir |

Every member speaks and presents their own part.

## 13. Calls Made in This Design

These were my decisions, not agreed with the team. Change them if needed.

- **Build tool:** Maven. Java 25. JUnit 5 for tests.
- **Content:** Simulated text. The file size only sets the metadata, and no real bytes are stored.
- **Quota:** Enforced on `add` only. Used bytes are tracked by `CloudStorage`.
- **Lock:** Checked on `open` only. Listing and searching still show locked files.
- **Remove:** `rm` deletes the whole subtree and updates used bytes.
- **Sizes:** Integers in bytes, passed on the command line.
- **Error handling:** Bad paths and locked files print a short message. The program does not crash.

## Visitor Pattern

### Problem

The composite hierarchy is made up of `FileNode` and `FolderNode`, but operations such as size calculation, case-insensitive search, and indented printing are different from one another. Adding all of these methods directly to the node classes would increase their responsibilities and would require editing `Node`, `FileNode`, and `FolderNode` whenever a new tree operation is introduced.

The Visitor pattern keeps these operations outside the node classes. `Node.accept(NodeVisitor)` performs double dispatch, calling `visitFile` or `visitFolder` according to the concrete node type.

### Alternatives Considered

- **Methods in each node:** simple at first, but all operations become mixed into the model and node classes change for every feature.
- **Recursive helper methods in `CloudStorage`:** centralizes a few operations, but requires repeated type checks and duplicates traversal logic.
- **Iterator-based traversal:** useful for walking the tree, but it would not carry operation-specific state as naturally as separate visitors.

Visitor was chosen because the hierarchy is stable (it contains only files and folders), while operations may be added independently.

### Visitors

- `SizeVisitor` adds `FileNode.getSize()` and recursively visits folder children.
- `FindVisitor` matches names without case sensitivity and collects absolute paths.
- `TreePrintVisitor` tracks the current depth and prints folders and files with indentation.

### Cost

The pattern adds `NodeVisitor` and three concrete visitor classes, plus recursive traversal in each visitor. Adding a new concrete node to the sealed hierarchy would require updating the visitor interface and every existing visitor. This cost is acceptable for this project because new operations are more likely than new node types.

### Sequence Diagram

```mermaid
sequenceDiagram
    participant Main
    participant CloudStorage
    participant Node as FolderNode / FileNode
    participant Visitor as SizeVisitor / FindVisitor / TreePrintVisitor

    Main->>CloudStorage: getRoot() or getNode(path)
    CloudStorage-->>Main: Node
    Main->>Visitor: create visitor
    Main->>Node: accept(visitor)
    alt FileNode
        Node->>Visitor: visitFile(file)
        Visitor->>Visitor: update size/search/output
    else FolderNode
        Node->>Visitor: visitFolder(folder)
        loop Each direct child
            Visitor->>Node: accept(visitor)
        end
    end
    Main->>Visitor: getSize() / getMatches() / getOutput()
```

## Proxy Pattern

### Problem

A file in a real cloud storage system is cheap to list but expensive to read: its content has to be downloaded. Listing, searching, and printing the tree should not pay that cost, so content should be loaded only when a file is opened, and only once. A locked file must not be readable, and a locked file should not be downloaded at all.

Putting both rules inside `FileNode` would mix three concerns into the leaf class: holding metadata (name, size), deciding who may read, and loading content. Every caller of `open()` would also depend on how loading works.

The Proxy pattern puts objects with the same interface (`Content`) in front of the real content. Each proxy adds one rule and then passes the call on:

- `AccessControlProxy` is a **protection proxy**. It reads `FileNode.isLocked()` and throws `AccessDeniedException` when the file is locked.
- `LazyContentProxy` is a **virtual proxy**. It creates `RealContent` on the first `read()` and reuses the same object afterwards.
- `RealContent` is the real subject. Its constructor simulates the download and prints `Loading <name> ...`.

`FileNode` builds the chain once and keeps it in a field, so the loaded content lives as long as the file does:

```java
private final Content content = new AccessControlProxy(this, new LazyContentProxy(this));

public String open() { return content.read(); }
```

The order of the chain matters. Because the access check comes first, a locked file is rejected before anything is loaded. `ProxyTest.lockedFileIsDeniedAndNotLoaded` checks this.

`AccessDeniedException` extends `StorageException`, so the CLI handles it like any other rejected operation: it prints `Access denied: report.pdf is locked` and keeps running.

### Alternatives Considered

- **Load content in the `FileNode` constructor:** simplest, but every file is "downloaded" when it is added, even if it is never opened.
- **`if (locked)` and `if (content == null)` checks inside `FileNode.open()`:** works for two rules, but the leaf class grows with every new rule (logging, caching policy, permissions per user) and the rules cannot be tested on their own.
- **One proxy that does both checks:** fewer classes, but access control and lazy loading would change for different reasons and could not be reordered or reused separately.
- **Decorator:** structurally the same (wrappers with a shared interface). Proxy describes the intent better here: the wrappers control *access to* and *creation of* one real object rather than adding new behaviour to it.

Proxy was chosen because callers keep using one method (`open()` / `read()`), while each rule lives in its own small class that can be tested alone.

### Cost

- Four extra classes (`RealContent`, `LazyContentProxy`, `AccessControlProxy`, `AccessDeniedException`) for what could be two `if` statements.
- Every read goes through two extra calls. This is negligible here, but it makes stack traces and debugging one level deeper.
- `model` and `proxy` now depend on each other: `FileNode` creates the proxies, and the proxies read `FileNode`. This is acceptable because the two packages are small and change together, but it would be the first thing to split if the project grew (for example, by passing the chain in from `CloudStorage`).
- `LazyContentProxy` is not thread-safe. Two threads opening the same file at once could load it twice. The simulator is single-threaded, so this was left out on purpose.

### Sequence Diagram

```mermaid
sequenceDiagram
    participant Main
    participant File as FileNode
    participant Access as AccessControlProxy
    participant Lazy as LazyContentProxy
    participant Real as RealContent

    Main->>File: open()
    File->>Access: read()
    Access->>File: isLocked()
    alt file is locked
        File-->>Access: true
        Access-->>Main: throws AccessDeniedException
        Note over Main: CLI prints the access denied message
    else file is unlocked
        File-->>Access: false
        Access->>Lazy: read()
        opt first read only
            Lazy->>Real: new RealContent(file)
            Note over Real: prints "Loading report.pdf ..."
        end
        Lazy->>Real: read()
        Real-->>Lazy: content
        Lazy-->>Access: content
        Access-->>File: content
        File-->>Main: content
    end
```

## Iterator Pattern

### Problem

Some features need to go through every node in the tree one at a time, in a chosen order: depth-first (go down one branch before the next) or breadth-first (level by level). If each caller did this itself, it would have to know that folders keep a `List<Node>` of children, use `instanceof` to tell folders from files, and manage its own stack or queue. The same traversal code would be copied into every caller, and the tree's internal structure would leak out of the `model` package.

`TreeIterator` implements `java.util.Iterator<Node>`. Callers only use `hasNext()` and `next()`, and pick the order with the `Order` enum:

```java
TreeIterator it = new TreeIterator(storage.getRoot(), Order.BREADTH_FIRST);
while (it.hasNext()) {
    System.out.println(pathOf(it.next()));
}
```

Both orders share one `ArrayDeque`. `next()` always takes the node at the front. If that node is a folder, its children are added to the **front** for depth-first (the deque acts as a stack) or to the **back** for breadth-first (the deque acts as a queue). Children are pushed in reverse for depth-first so they come out in their original order.

The CLI command `walk dfs` / `walk bfs` uses the iterator to list every path in the chosen order, so the difference is visible in the demo:

| `walk dfs` | `walk bfs` |
|---|---|
| `/` | `/` |
| `/projects` | `/projects` |
| `/projects/thesis` | `/top.txt` |
| `/projects/thesis/report.pdf` | `/projects/thesis` |
| `/projects/notes.txt` | `/projects/notes.txt` |
| `/top.txt` | `/projects/thesis/report.pdf` |

### Alternatives Considered

- **Expose `getChildren()` and let callers recurse:** no new classes, but every caller repeats the traversal and depends on the tree's structure.
- **Visitor:** already used for operations that need per-node logic and results (size, search, printing). Visitor drives the walk itself and always in one order. Iterator hands control to the caller, who can stop early, and supports two orders with no change to the nodes. The two patterns complement each other.
- **Two classes, `DepthFirstIterator` and `BreadthFirstIterator`:** clearer names, but they would duplicate almost all their code. One class with an `Order` parameter keeps the difference to one line.
- **Collect all nodes into a `List` first:** simple, but builds the whole list up front. The iterator produces one node at a time.

### Cost

- One extra class and one enum.
- The iterator is not fail-fast. If the tree changes during a walk, folders already expanded are not revisited and folders expanded later show their new children. The CLI never changes the tree while walking, so this is acceptable.
- `remove()` is not supported (Java's default throws `UnsupportedOperationException`). Removal stays in `CloudStorage`, which also keeps the quota correct.

### Sequence Diagram

```mermaid
sequenceDiagram
    participant Main
    participant CloudStorage
    participant It as TreeIterator
    participant Deque as ArrayDeque
    participant Folder as FolderNode

    Main->>CloudStorage: getRoot()
    CloudStorage-->>Main: root
    Main->>It: new TreeIterator(root, order)
    It->>Deque: add(root)
    loop while hasNext()
        Main->>It: hasNext()
        It->>Deque: isEmpty()
        Deque-->>It: false
        Main->>It: next()
        It->>Deque: removeFirst()
        Deque-->>It: node
        opt node is a FolderNode
            It->>Folder: getChildren()
            Folder-->>It: children
            alt DEPTH_FIRST
                It->>Deque: addFirst(each child, in reverse)
            else BREADTH_FIRST
                It->>Deque: addAll(children)
            end
        end
        It-->>Main: node
        Main->>Main: print path of node
    end
```
