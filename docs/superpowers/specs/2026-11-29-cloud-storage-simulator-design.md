# Cloud Storage Simulator: Design

**Status:** Draft, pending team approval
**Course:** CSE351 Design Patterns term project
**Language:** Java 17+, built with Maven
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
6. `lock report.pdf`, then `open report.pdf` is denied
7. `unlock report.pdf`, then `open report.pdf` prints "Loading ..." and shows the content. A second `open` does not load again.
8. `rm /projects/thesis/old.txt`, then `size /projects` shows the new total
9. `exit`

## 7. Architecture

| Package | Responsibility | Owner |
|---|---|---|
| `model` | Node hierarchy: `Node`, `FolderNode`, `FileNode` | Emir |
| `service` | `CloudStorage` facade, quota, exceptions | Emir |
| `cli` | Command parsing and `Main` | Emir |
| `visitor` | `NodeVisitor` and the size, find, and tree-print visitors | Burçin |
| `iterator` | `TreeIterator` with depth-first and breadth-first order | Burçin |
| `proxy` | `Content`, `RealContent`, `LazyContentProxy`, `AccessControlProxy` | Elif |

Each package has its own tests under the matching `src/test/java` path.

## 8. Agreed Interfaces

These signatures are the contract between packages. Changing one requires agreement from all three members.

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

## 9. Design Patterns

| Pattern | Problem it solves | Roles | Classes | Owner |
|---|---|---|---|---|
| Composite | Files and folders must be handled the same way | Component, Composite, Leaf | `Node`, `FolderNode`, `FileNode` | Emir |
| Visitor | Size, search, and printing must be added without changing the node classes | Visitor, ConcreteVisitor, Element | `NodeVisitor`, `SizeVisitor`, `FindVisitor`, `TreePrintVisitor` | Burçin |
| Iterator | The tree must be traversed in two orders without exposing its structure | Iterator, ConcreteIterator, Aggregate | `TreeIterator`, `Order`, `FolderNode` | Burçin |
| Proxy | Content must be loaded lazily and access checked before reading | Subject, RealSubject, Proxy | `Content`, `RealContent`, `LazyContentProxy`, `AccessControlProxy` | Elif |

Each owner writes their pattern's section for the design documentation. That section covers the problem, the alternatives considered, why the pattern was chosen, its cost (extra classes, indirection, complexity), and a sequence diagram.

The documentation also needs one class diagram and the pattern mapping table. Emir produces both.

## 10. Work Plan

### Phase 0: Skeleton (Emir, first)

Everyone branches from this, so it goes to `main` before any other work starts.

- [ ] Add `pom.xml` (Java 17, JUnit 5 for tests)
- [ ] Create the package folders
- [ ] Add the interfaces from section 8 as stubs that compile
- [ ] Push to `main`

### Emir

- [ ] `FolderNode` and `FileNode`: parent links, add and remove children, size
- [ ] `CloudStorage`: mkdir, add, remove, quota check, used-bytes tracking
- [ ] `cli`: parse the commands from section 6 and call the service
- [ ] Wire Burçin's visitors and iterator into `tree`, `size`, and `find`
- [ ] Wire Elif's proxies into `open`, `lock`, and `unlock`
- [ ] Composite section, class diagram, Composite sequence diagram
- [ ] Pattern mapping table
- [ ] Overview and goals section of the design doc
- [ ] `README.md`: build and run instructions, team section
- [ ] Final integration and a full run of the demo sequence

### Burçin

- [ ] `NodeVisitor` implementation details agreed with Emir
- [ ] `SizeVisitor`: total size of a subtree
- [ ] `FindVisitor`: name matching, case-insensitive
- [ ] `TreePrintVisitor`: indented output
- [ ] `TreeIterator` with depth-first and breadth-first order
- [ ] Unit tests for the visitors and the iterator
- [ ] Visitor and Iterator sections of the design doc, with sequence diagrams

### Elif

- [ ] `Content` and `RealContent`: simulated content, prints "Loading <name> ..." when loaded
- [ ] `LazyContentProxy`: loads `RealContent` on first read, caches it afterwards
- [ ] `AccessControlProxy`: denies `read` when the file is locked
- [ ] Unit tests: content loads once, locked files are denied
- [ ] Proxy section of the design doc, with a sequence diagram

## 11. Git Workflow and Conflict Rules

**Ownership.** Each person works only in their own package. Shared files belong to Emir: `pom.xml`, the `cli` package, `README.md`, and this design doc. Anyone who needs a change in a shared file asks Emir in a pull request comment.

**Branches.** One branch per task, named `<name>/<task>`, for example `burcin/visitors` or `elif/proxy`. Nobody pushes directly to `main` after Phase 0.

**Pull requests.**
- Keep PRs small: one feature or one class group per PR.
- Each PR needs an approval from one other member before merge.
- Describe any interface change in the PR and get all three members to agree before merging.

**Staying in sync.** Before starting work and at the end of each session, run `git pull origin main` and merge `main` into your branch. Short, frequent merges produce small conflicts that are easy to fix.

**Avoiding conflicts.**
- Do not reformat or rename code in files you do not own.
- Do not edit a file in another person's package. Ask for the change instead.
- Interface changes are never made silently.

**Commits.** Each person commits with their own git identity. No AI co-author trailers.

## 12. Video Plan (10 minutes max, English, unlisted)

| Section | Time | Speaker |
|---|---|---|
| Problem and goal | ~1 min | Emir |
| Structure and hierarchy | ~2 min | Emir |
| Demo, part 1: hierarchy, size, find | ~2 min | Emir |
| Visitors and Iterator: why and how | ~2 min | Burçin |
| Demo, part 2: lock and lazy loading | ~1.5 min | Elif |
| Proxy: why and how | ~1.5 min | Elif |
| Closing | ~0.5 min | Emir |

Every member speaks and presents their own part.

## 13. Calls Made in This Design

These were my decisions, not agreed with the team. Change them if needed.

- **Build tool:** Maven. Java 17. JUnit 5 for tests.
- **Content:** Simulated text. The file size only sets the metadata, and no real bytes are stored.
- **Quota:** Enforced on `add` only. Used bytes are tracked by `CloudStorage`.
- **Lock:** Checked on `open` only. Listing and searching still show locked files.
- **Remove:** `rm` deletes the whole subtree and updates used bytes.
- **Sizes:** Integers in bytes, passed on the command line.
- **Error handling:** Bad paths and locked files print a short message. The program does not crash.
