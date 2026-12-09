# Cloud Storage Simulator

A command-line cloud storage simulator, built as the CSE351 Design Patterns term project.

You build a folder tree in the terminal, add files with a simulated size, check sizes, search by name, walk the tree, lock files and open them. File content is "downloaded" only on the first open, and a storage quota keeps total usage under a limit. Everything lives in memory, so each run starts empty.

The point of the project is to show four design patterns, each solving a real problem in this domain, working together in one small program.

## Design Patterns

| Pattern | Category | Problem it solves | Where |
|---|---|---|---|
| Composite | Structural | Files and folders form one tree and are handled through one type | `Node`, `FolderNode`, `FileNode` |
| Visitor | Behavioral | Size, search and printing run over the tree without changing the node classes | `NodeVisitor`, `SizeVisitor`, `FindVisitor`, `TreePrintVisitor` |
| Proxy | Structural | Locked files are rejected, and content is loaded only on the first open | `Content`, `AccessControlProxy`, `LazyContentProxy`, `RealContent` |
| Iterator | Behavioral | The tree can be walked depth-first or breadth-first without exposing its structure | `TreeIterator`, `Order` |

How they connect:

- **Composite** is the base. Every other pattern works on the `Node` tree.
- `tree`, `size` and `find` use **Visitor**. `CloudStorage` also uses `SizeVisitor` to know how much space a removed folder frees.
- `open` goes through the **Proxy** chain: access check first, then lazy load.
- `walk` uses **Iterator**.

## Requirements

- JDK 25
- Maven 3.9+

On macOS with Homebrew:

```bash
brew install openjdk@25 maven
export JAVA_HOME=$(brew --prefix openjdk@25)
```

## Build and Run

Run the tests:

```bash
mvn test
```

Start the program:

```bash
mvn -q compile exec:java
```

## Commands

| Command | What it does |
|---|---|
| `mkdir <path>` | Creates a folder. The parent folder must exist. |
| `add <path> <size>` | Adds a file with a simulated size in bytes |
| `tree` | Prints the hierarchy with file sizes and lock state |
| `size <path>` | Prints the total size of a file or folder |
| `find <name>` | Lists every path whose name contains the text (case-insensitive) |
| `walk <dfs\|bfs>` | Lists every path depth-first or breadth-first |
| `open <file>` | Shows the file content, loading it on the first open |
| `lock <file>` / `unlock <file>` | Blocks or allows opening a file |
| `rm <path>` | Removes a file, or a folder with everything inside it |
| `quota [bytes]` | Shows used space, or sets the storage limit (default 1,000,000 B) |
| `help` | Lists the commands |
| `exit` | Quits |

Paths are absolute, such as `/projects/thesis/report.pdf`. For `open`, `lock` and `unlock`, a bare file name like `report.pdf` also works if only one file has that name.

Errors (missing path, locked file, full quota, unknown command) print a line starting with `Error:` and the program keeps running.

## Example Session

```text
Cloud Storage Simulator. Type 'help' for commands.
> mkdir /projects
Created folder /projects
> mkdir /projects/thesis
Created folder /projects/thesis
> add /projects/thesis/report.pdf 2048
Added /projects/thesis/report.pdf (2048 B). Used 2048 of 1000000 B
> add /projects/notes.txt 100
Added /projects/notes.txt (100 B). Used 2148 of 1000000 B
> tree
/
  projects/
    thesis/
      report.pdf (2048 B)
    notes.txt (100 B)
> size /projects
/projects: 2148 B
> lock report.pdf
Locked /projects/thesis/report.pdf
> open report.pdf
Error: Access denied: report.pdf is locked
> unlock report.pdf
Unlocked /projects/thesis/report.pdf
> open report.pdf
Loading report.pdf ...
Simulated content of report.pdf (2048 bytes)
> open report.pdf
Simulated content of report.pdf (2048 bytes)
```

`Loading report.pdf ...` appears only on the first open. That is the lazy-loading proxy at work.

## Project Structure

```text
src/main/java/cloudstorage/
  model/     Composite: Node, FolderNode, FileNode
  visitor/   Visitor: NodeVisitor, SizeVisitor, FindVisitor, TreePrintVisitor
  proxy/     Proxy: Content, AccessControlProxy, LazyContentProxy, RealContent
  iterator/  Iterator: TreeIterator, Order
  service/   CloudStorage (paths, quota, used space) and its exceptions
  cli/       Main (reads commands and prints results)
src/test/java/cloudstorage/   JUnit 5 tests, one class per part
```

## Team

- **Emir:** project setup, Composite model, `CloudStorage` service, final CLI
- **Burçin:** Visitor pattern, first version of the CLI, and their tests
- **Elif:** Proxy and Iterator patterns, the `walk` command, and their tests
