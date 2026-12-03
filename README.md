# Cloud Storage Simulator

A command-line cloud storage simulator built as a Design Patterns term project (CSE351).
It models a folder/file hierarchy with size calculation, access control, and lazy loading of file contents.

> **Status:** In progress. The model and storage service are done; CLI, visitors, proxies and iterator are being added.

## Planned Design Patterns

| Pattern | Category | Problem it solves |
|---|---|---|
| Composite | Structural | Treat files and folders uniformly as nodes in one tree |
| Visitor | Behavioral | Add operations (size, search, print) without changing node classes |
| Proxy | Structural | Enforce access control and load file contents only on first access |
| Iterator | Behavioral | Traverse the hierarchy (DFS / BFS) without exposing its structure |

A final pattern mapping table, trade-off discussion, and UML diagrams will be in the design documentation.

For the project flow and who works on what, see [docs/PROJECT_OVERVIEW.md](docs/PROJECT_OVERVIEW.md).

## Setup, Build, and Run

Requirements: **JDK 25** and **Maven 3.9+**.

On macOS with Homebrew:

```bash
brew install openjdk@25
export JAVA_HOME=$(brew --prefix openjdk@25)
```

Build and run the tests:

```bash
mvn test
```

Run the program (once `cloudstorage.cli.Main` is added):

```bash
mvn -q compile exec:java
```

Source code is in `src/main/java/cloudstorage/`, one package per part: `model`, `service`, `cli`, `visitor`, `proxy`, `iterator`.

## Deadlines

- Final submission (source code, design documentation, YouTube video): **10 December 2026**

## AI Tool Usage

AI tools used during this project are documented in the design documentation, including which tool was used and for what purpose.
