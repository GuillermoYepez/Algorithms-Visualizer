package DataStructures;

import SortVisualizer.SortPanel;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Binary Search Tree with step-by-step animation.
 * Every operation highlights the node it is looking at, pauses, then moves on.
 * Operations are meant to run on a background thread (SortVisualizer does this).
 */
public class BinarySearchTree {
    public static final int MAX_NODES = 31;   // keeps the drawing readable

    public static class Node {
        public int key;
        public Node left, right;
        Node(int key) { this.key = key; }
    }

    private volatile Node root;
    private int size = 0;

    // ---- animation state (read by SortPanel when painting) ----
    private volatile Node current;                                   // node being examined
    private volatile Node found;                                     // search hit / newly inserted
    private final List<Node> visited = new CopyOnWriteArrayList<>(); // traversal progress
    private volatile String traversalOutput = "";
    private final StringBuilder outBuilder = new StringBuilder();
    private String traversalLabel = "";
    private volatile int delay = 400;
    private volatile boolean animate = true;
    private final Random rand = new Random();

    // =====================================================================
    //  INSERT  (recursive)
    // =====================================================================
    public void insert(int key, SortPanel panel) {
        resetHighlights();
        if (size >= MAX_NODES) {
            panel.setStatus("Tree is full (max " + MAX_NODES + " nodes so it fits on screen).");
            return;
        }
        int before = size;
        root = insert(root, key, panel);
        current = null;
        panel.setStatus(size > before
                ? "Inserted " + key + "."
                : key + " is already in the tree - BST keys are unique.");
    }

    private Node insert(Node node, int key, SortPanel panel) {
        if (node == null) {                       // base case: found the empty spot
            size++;
            Node n = new Node(key);
            found = n;
            return n;
        }
        show(node, panel, "Insert " + key + ": compare with " + node.key
                + (key < node.key ? "  ->  smaller, go left"
                : key > node.key ? "  ->  larger, go right"
                : "  ->  duplicate"));
        if (key < node.key) node.left = insert(node.left, key, panel);
        else if (key > node.key) node.right = insert(node.right, key, panel);
        return node;
    }

    // =====================================================================
    //  SEARCH  (iterative)
    // =====================================================================
    public void search(int key, SortPanel panel) {
        resetHighlights();
        Node n = root;
        while (n != null) {
            if (key == n.key) {
                current = null;
                found = n;
                panel.setStatus("Found " + key + "!");
                return;
            }
            show(n, panel, "Search " + key + ": at " + n.key
                    + (key < n.key ? "  ->  smaller, go left" : "  ->  larger, go right"));
            n = key < n.key ? n.left : n.right;
        }
        current = null;
        panel.setStatus(key + " is not in the tree (reached a null link).");
    }

    // =====================================================================
    //  DELETE  (recursive, handles 0 / 1 / 2 children)
    // =====================================================================
    public void delete(int key, SortPanel panel) {
        resetHighlights();
        int before = size;
        root = delete(root, key, panel);
        current = null;
        panel.setStatus(size < before ? "Deleted " + key + "." : key + " is not in the tree.");
    }

    private Node delete(Node node, int key, SortPanel panel) {
        if (node == null) return null;
        show(node, panel, "Delete " + key + ": at " + node.key);

        if (key < node.key) {
            node.left = delete(node.left, key, panel);
        } else if (key > node.key) {
            node.right = delete(node.right, key, panel);
        } else {
            // Case 1 & 2: zero or one child -> splice the node out
            if (node.left == null)  { size--; return node.right; }
            if (node.right == null) { size--; return node.left; }

            // Case 3: two children -> copy in-order successor, then delete that one
            Node succ = node.right;
            while (succ.left != null) {
                show(succ, panel, "Two children: looking for the in-order successor (smallest on the right)");
                succ = succ.left;
            }
            show(succ, panel, "Successor is " + succ.key + " - copy it up, then delete the original");
            node.key = succ.key;
            node.right = delete(node.right, succ.key, panel);
        }
        return node;
    }

    // =====================================================================
    //  TRAVERSALS
    // =====================================================================
    public void inorder(SortPanel panel) {
        beginTraversal("Inorder (Left, Root, Right)");
        inorder(root, panel);
        endTraversal(panel);
    }
    private void inorder(Node n, SortPanel panel) {
        if (n == null) return;
        inorder(n.left, panel);
        visit(n, panel);
        inorder(n.right, panel);
    }

    public void preorder(SortPanel panel) {
        beginTraversal("Preorder (Root, Left, Right)");
        preorder(root, panel);
        endTraversal(panel);
    }
    private void preorder(Node n, SortPanel panel) {
        if (n == null) return;
        visit(n, panel);
        preorder(n.left, panel);
        preorder(n.right, panel);
    }

    public void postorder(SortPanel panel) {
        beginTraversal("Postorder (Left, Right, Root)");
        postorder(root, panel);
        endTraversal(panel);
    }
    private void postorder(Node n, SortPanel panel) {
        if (n == null) return;
        postorder(n.left, panel);
        postorder(n.right, panel);
        visit(n, panel);
    }

    /** Breadth-first traversal - uses a QUEUE, so it ties in with the Queue mode. */
    public void levelOrder(SortPanel panel) {
        beginTraversal("Level-order (BFS with a Queue)");
        if (root != null) {
            Queue<Node> q = new ArrayDeque<>();
            q.add(root);
            while (!q.isEmpty()) {
                Node n = q.remove();
                visit(n, panel);
                if (n.left != null) q.add(n.left);
                if (n.right != null) q.add(n.right);
            }
        }
        endTraversal(panel);
    }

    private void beginTraversal(String label) {
        resetHighlights();
        traversalLabel = label;
        traversalOutput = label + ": ";
    }

    private void visit(Node n, SortPanel panel) {
        current = n;
        outBuilder.append(n.key).append("  ");
        traversalOutput = traversalLabel + ":  " + outBuilder;
        show(n, panel, "Visiting " + n.key);
        visited.add(n);
    }

    private void endTraversal(SortPanel panel) {
        current = null;
        panel.setStatus(root == null ? "Tree is empty." : "Traversal complete.");
    }

    // =====================================================================
    //  HELPERS
    // =====================================================================
    public void clear(SortPanel panel) {
        root = null;
        size = 0;
        resetHighlights();
        panel.setStatus("Tree cleared.");
    }

    /** Adds random values instantly (no animation) so you can test quickly. */
    public void randomFill(int count, SortPanel panel) {
        resetHighlights();
        animate = false;
        try {
            int target = Math.min(size + count, MAX_NODES);
            int tries = 0;
            while (size < target && tries++ < 500) {
                root = insert(root, rand.nextInt(99) + 1, panel);
            }
        } finally {
            animate = true;
            resetHighlights();
        }
        panel.setStatus("Added random values.");
    }

    private void resetHighlights() {
        current = null;
        found = null;
        visited.clear();
        outBuilder.setLength(0);
        traversalOutput = "";
    }

    private void show(Node n, SortPanel panel, String message) {
        if (!animate) return;
        current = n;
        panel.setStatus(message);   // also repaints
        try { Thread.sleep(delay); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    public int height() { return height(root); }
    private int height(Node n) { return n == null ? 0 : 1 + Math.max(height(n.left), height(n.right)); }

    // ---- getters used by SortPanel ----
    public Node getRoot() { return root; }
    public Node getCurrent() { return current; }
    public Node getFound() { return found; }
    public List<Node> getVisited() { return visited; }
    public String getTraversalOutput() { return traversalOutput; }
    public int size() { return size; }
    public void setDelay(int ms) { this.delay = ms; }
}