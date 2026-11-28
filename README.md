# Cloud Storage Simulator

A command-line cloud storage simulator built as a Design Patterns term project (CSE351).
It models a folder/file hierarchy with size calculation, access control, and lazy loading of file contents.

> **Status:** Project setup only. Source code has not been added yet.

## Team

| Member | Role |
|---|---|
| Member A | Core model (Composite: File / Folder), CLI |
| Member B | Visitors (size calculation, search, tree printing), export |
| Member C | Proxy (access control, lazy loading), Iterator, unit tests |

## Planned Design Patterns

| Pattern | Category | Problem it solves |
|---|---|---|
| Composite | Structural | Treat files and folders uniformly as nodes in one tree |
| Visitor | Behavioral | Add operations (size, search, print) without changing node classes |
| Proxy | Structural | Enforce access control and load file contents only on first access |
| Iterator | Behavioral | Traverse the hierarchy (DFS / BFS) without exposing its structure |

A final pattern mapping table, trade-off discussion, and UML diagrams will be in the design documentation.

## Setup, Build, and Run

To be filled in once the implementation starts (language, dependencies, and commands).

## Project Files

- `ROADMAP.md`: Team plan and deadlines
- `README.md`: This file

## Deadlines

- Final submission (source code, design documentation, YouTube video): **10 December 2026**

## AI Tool Usage

AI tools used during this project are documented in the design documentation, including which tool was used and for what purpose.
