# Cloud Storage Simulator: Project Overview

A small cloud storage simulator written in Java for the CSE351 Design Patterns term project. It runs in the terminal and keeps everything in memory.

The goal is not to build real cloud storage. The goal is to show that design patterns solve real problems in a system like this.

For the full design (interfaces, decisions, and the detailed work plan), see [the design doc](superpowers/specs/2026-11-29-cloud-storage-simulator-design.md).

## What it does

You can:

- create folders and files (a file only has a simulated size, no real content)
- view the whole folder tree
- get the total size of any folder, including its subfolders
- search for files and folders by name
- lock a file so it cannot be opened, and unlock it later
- open a file. Its content is loaded only the first time it is opened
- remove a file or a whole folder
- set a total storage limit (quota). Adding a file that goes over the limit is rejected

Nothing is saved to disk. When the program exits, everything is gone.

## Commands

| Command | What it does |
|---|---|
| `mkdir <path>` | Creates a folder |
| `add <path> <size>` | Adds a file with a size in bytes |
| `tree` | Prints the whole hierarchy |
| `size <path>` | Prints the total size of a folder |
| `find <name>` | Lists files and folders whose name contains the text |
| `walk <dfs\|bfs>` | Lists every path, depth-first or breadth-first |
| `open <file>` | Shows the file content (loads it the first time) |
| `lock <file>` / `unlock <file>` | Blocks or allows opening a file |
| `rm <path>` | Removes a file or folder and everything inside it |
| `quota <bytes>` | Sets the storage limit |
| `exit` | Quits |

## How a session looks

This is also the order we will show in the video.

1. Start with an empty root folder `/`.
2. Create `/projects` and `/projects/thesis`.
3. Add `report.pdf` (2048 bytes) and a few other files.
4. Print the tree.
5. Check the size of `/projects`.
6. Search for `.pdf`.
7. Lock `report.pdf` and try to open it. It is denied.
8. Unlock it and open it. The content loads now. Open it again and nothing is loaded.
9. Remove an old file and check that the folder size went down.
10. Exit.

## How the code is organized

| Package | What is in it | Owner |
|---|---|---|
| `model` | Folders and files, forming one tree | Emir |
| `service` | `CloudStorage`, the main entry point. Handles quota and used space | Emir |
| `cli` | Reads commands from the terminal and calls the right part | Burçin |
| `visitor` | Size, search, and tree printing, kept outside the tree classes | Burçin |
| `proxy` | File content, lazy loading, and locking | Elif |
| `iterator` | Walking through the tree, depth-first or breadth-first | Elif |

## Who does what

**Emir**
- The folder and file model
- `CloudStorage`: create, add, remove, and the quota
- Composite part of the design doc, with its diagram
- Class diagram and the pattern mapping table
- `README.md` and the final check that the whole demo works

**Burçin**
- The command-line interface
- The visitors: size, search, and tree printing
- Visitor part of the design doc, with its diagram
- Tests for the visitors

**Elif**
- File content, lazy loading, and locking
- The tree iterator
- Proxy and Iterator parts of the design doc, with their diagrams
- Tests for the proxies and the iterator

Everyone can change files outside their own package when needed. Just let the others know first, so nobody is surprised by a change.

## Design patterns used

| Pattern | Where it is used | Why |
|---|---|---|
| Composite | `model` | Folders and files are handled the same way |
| Visitor | `visitor` | Size, search, and printing are added without changing the tree classes |
| Proxy | `proxy` | Content loads only when needed, and locked files are checked before reading |
| Iterator | `iterator` | The tree can be walked in two orders without exposing its structure |

## Getting started

1. Clone the repo.
2. Emir pushes the skeleton first: the Maven setup, the package folders, and the shared interfaces. Wait for it before you start coding.
3. Work in your own package. Pull before you start and before you push.

## Video and deadline

- Video: 10 minutes at most, in English, uploaded to YouTube as unlisted. Each person explains their own part.
- Final submission (code, design doc, and video link): **10 December 2026**
