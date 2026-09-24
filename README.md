# 📊 Java Data Structures & Algorithms Visualizer

An interactive, multithreaded desktop visualizer engineered in Java Swing that animates core sorting algorithms, linear memory buffers, and hierarchical data structures with real-time asymptotic telemetry.

---

## ⚡ Key Modules & Features

### 1. Sorting Algorithms (`sortArray.java`)
- **Algorithms:** Bubble Sort, Selection Sort, Insertion Sort, and Quick Sort.
- **Asymptotic Telemetry:** Real-time counters tracking comparisons, swaps/memory shifts, and a post-sort completion sweep.
- **Dynamic Controls:** Array resizing (up to 200 elements), Fisher-Yates array shuffling, and variable delay throttling (1 ms – 1000 ms).

### 2. Hierarchical Trees (`BinarySearchTree.java`)
- **Binary Search Tree (BST):** Geometric node layout dynamically centered to the viewport width.
- **Operations:** Step-by-step animated insertions, searches, and deletions (supporting 0, 1, and 2-child cases using in-order successors).
- **Traversals:** Inorder, Preorder, Postorder (DFS), and Level-order (BFS utilizing an internal `Queue`).

### 3. Separate Chaining Hash Table (`HashTable.java`)
- **Storage Model:** 10-bucket array utilizing `CopyOnWriteArrayList` linked collision chains.
- **Distribution:** `Math.floorMod` hashing logic supporting negative keys.
- **Diagnostics:** Real-time tracking of bucket search indices, collisions, and load factor ($\lambda$).

### 4. Linear Structures (`StackQueueManager.java`)
- **Stack (LIFO):** Bounded element stack with visual overflow/underflow detection.
- **Queue (FIFO):** Continuous buffer utilizing an $O(1)$ amortized `ArrayDeque` to eliminate $O(n)$ array shift penalties.

---

## 🛠️ Architecture & Concurrency Model

The application isolates computational workloads from the user interface using a multithreaded architecture:
