package SortVisualizer;

import DataStructures.BinarySearchTree;
import DataStructures.HashTable;
import DataStructures.StackQueueManager;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * One panel that knows how to draw every mode: sorting bars, stack, queue,
 * binary search tree and hash table.
 */
public class SortPanel extends JPanel {

    public enum Mode { SORT, STACK, QUEUE, TREE, HASH }

    // ---- colour palette ----
    private static final Color BG_TOP   = new Color(0x0D1117);
    private static final Color BG_BOT   = new Color(0x1B2340);
    private static final Color BAR      = new Color(0x4FC3F7);   // normal
    private static final Color ACTIVE   = new Color(0xFF5252);   // element being processed
    private static final Color COMPARE  = new Color(0xFFCA28);   // compared against / pivot / current node
    private static final Color DONE     = new Color(0x66BB6A);   // sorted / found / visited
    private static final Color TEXT     = new Color(0xE6EDF3);
    private static final Color MUTED    = new Color(0x8B98A9);
    private static final Color SLOT     = new Color(0x2A3352);
    private static final Color DARK_TXT = new Color(0x0D1117);

    private final sortArray sortArrays;
    private final StackQueueManager dsManager;
    private final BinarySearchTree tree;
    private final HashTable hashTable;

    private volatile Mode mode = Mode.SORT;
    private volatile String status = "Pick an algorithm and press Start.";

    public SortPanel(sortArray sortArrays, StackQueueManager dsManager,
                     BinarySearchTree tree, HashTable hashTable) {
        this.sortArrays = sortArrays;
        this.dsManager = dsManager;
        this.tree = tree;
        this.hashTable = hashTable;
        setBackground(Color.BLACK);
    }

    public void setMode(Mode m) { this.mode = m; repaint(); }

    /** Message shown at the bottom of the screen. Safe to call from any thread. */
    public void setStatus(String s) { this.status = s; repaint(); }

    // =====================================================================
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g2.setPaint(new GradientPaint(0, 0, BG_TOP, 0, getHeight(), BG_BOT));
        g2.fillRect(0, 0, getWidth(), getHeight());

        switch (mode) {
            case SORT:  drawSort(g2);  break;
            case STACK: drawStack(g2); break;
            case QUEUE: drawQueue(g2); break;
            case TREE:  drawTree(g2);  break;
            case HASH:  drawHash(g2);  break;
        }
        drawHeader(g2);
        drawStatus(g2);
        g2.dispose();
    }

    // ---------------------------------------------------------------- header / footer
    private void drawHeader(Graphics2D g) {
        String title, info;
        switch (mode) {
            case SORT:
                title = "Sorting - " + sortArrays.getAlgorithm();
                info = "Comparisons: " + sortArrays.getComparisons() + "   Swaps/shifts: " + sortArrays.getSwaps()
                        + "     " + sortArrays.getAlgorithmInfo();
                break;
            case STACK:
                title = "Stack  (LIFO - Last In, First Out)";
                info = "Size: " + dsManager.getStack().size() + " / " + StackQueueManager.MAX_STACK
                        + "     push and pop both happen at the TOP: O(1)";
                break;
            case QUEUE:
                title = "Queue  (FIFO - First In, First Out)";
                info = "Size: " + dsManager.getQueue().size() + " / " + StackQueueManager.MAX_QUEUE
                        + "     enqueue at the REAR, dequeue from the FRONT: O(1)";
                break;
            case TREE:
                title = "Binary Search Tree";
                info = "Nodes: " + tree.size() + "   Height: " + tree.height()
                        + "     insert / search / delete: O(h)  (O(log n) balanced, O(n) worst case)";
                break;
            default:
                title = "Hash Table  (separate chaining)";
                info = String.format("Items: %d   Load factor: %.2f   Collisions so far: %d     h(k) = k mod %d",
                        hashTable.size(), hashTable.getLoadFactor(), hashTable.getCollisions(), hashTable.getCapacity());
        }
        g.setColor(TEXT);
        g.setFont(new Font("SansSerif", Font.BOLD, 20));
        g.drawString(title, 20, 30);
        g.setColor(MUTED);
        g.setFont(new Font("SansSerif", Font.PLAIN, 13));
        g.drawString(info, 20, 54);
    }

    private void drawStatus(Graphics2D g) {
        int h = getHeight();
        g.setColor(new Color(0, 0, 0, 110));
        g.fillRect(0, h - 34, getWidth(), 34);
        g.setColor(TEXT);
        g.setFont(new Font("Monospaced", Font.BOLD, 14));
        g.drawString(status, 20, h - 12);
    }

    // ---------------------------------------------------------------- SORT
    private void drawSort(Graphics2D g) {
        int[] arr = sortArrays.getArray();
        int n = arr.length;
        int w = getWidth(), h = getHeight();
        int left = 20, top = 85, bottom = 45;
        int avail = h - top - bottom;
        double slot = (w - 2.0 * left) / n;
        int gap = slot > 6 ? 2 : 0;
        int maxVal = sortArrays.getMaxValue();
        int cur = sortArrays.getCurrentIndex();
        int cmp = sortArrays.getCompareIndex();
        int sweep = sortArrays.getSweepIndex();

        g.setFont(new Font("SansSerif", Font.PLAIN, 11));
        for (int i = 0; i < n; i++) {
            int bh = Math.max(3, (int) ((double) arr[i] / maxVal * avail));
            int x = left + (int) Math.round(i * slot);
            int bw = Math.max(1, (int) Math.round(slot) - gap);
            int y = h - bottom - bh;

            Color c = i < sweep ? DONE : i == cur ? ACTIVE : i == cmp ? COMPARE : BAR;
            g.setPaint(new GradientPaint(0, y, c.brighter(), 0, y + bh, c.darker()));
            g.fillRoundRect(x, y, bw, bh, gap > 0 ? 6 : 0, gap > 0 ? 6 : 0);

            if (n <= 25) {
                g.setColor(TEXT);
                drawCentered(g, String.valueOf(arr[i]), x + bw / 2, y - 9);
            }
        }
        g.setColor(MUTED);
        g.drawLine(left, h - bottom, w - left, h - bottom);

        // legend
        int lx = w - 470, ly = 24;
        legendItem(g, lx, ly, ACTIVE, "current");
        legendItem(g, lx + 100, ly, COMPARE, "compared / pivot");
        legendItem(g, lx + 270, ly, DONE, "sorted");
    }

    private void legendItem(Graphics2D g, int x, int y, Color c, String label) {
        g.setColor(c);
        g.fillRoundRect(x, y - 11, 14, 14, 4, 4);
        g.setColor(MUTED);
        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g.drawString(label, x + 20, y);
    }

    // ---------------------------------------------------------------- STACK
    private void drawStack(Graphics2D g) {
        List<Integer> s = dsManager.getStack();
        int max = StackQueueManager.MAX_STACK;
        int w = getWidth(), h = getHeight();
        int top = 85, bottom = 60;
        int slot = (h - top - bottom) / max;
        int boxH = Math.min(46, slot - 6);
        int boxW = 220;
        int x = w / 2 - boxW / 2;
        int baseY = h - bottom;

        // the "container" the stack lives in
        g.setColor(MUTED);
        g.setStroke(new BasicStroke(3f));
        g.drawLine(x - 14, top, x - 14, baseY + 6);
        g.drawLine(x - 14, baseY + 6, x + boxW + 14, baseY + 6);
        g.drawLine(x + boxW + 14, top, x + boxW + 14, baseY + 6);
        g.setStroke(new BasicStroke(1f));

        if (s.isEmpty()) {
            g.setFont(new Font("SansSerif", Font.ITALIC, 16));
            drawCentered(g, "(empty)", w / 2, baseY - 20);
        }
        for (int i = 0; i < s.size(); i++) {
            int y = baseY - (i + 1) * slot + (slot - boxH) / 2;
            boolean isTop = i == s.size() - 1;
            Color c = isTop ? COMPARE : BAR;
            g.setPaint(new GradientPaint(0, y, c.brighter(), 0, y + boxH, c.darker()));
            g.fillRoundRect(x, y, boxW, boxH, 12, 12);
            g.setColor(DARK_TXT);
            g.setFont(new Font("SansSerif", Font.BOLD, 20));
            drawCentered(g, String.valueOf(s.get(i)), x + boxW / 2, y + boxH / 2);

            if (isTop) {
                g.setColor(COMPARE);
                g.setFont(new Font("SansSerif", Font.BOLD, 16));
                g.drawString("TOP  ->", x - 90, y + boxH / 2 + 6);
            }
        }
        g.setColor(MUTED);
        g.setFont(new Font("SansSerif", Font.PLAIN, 13));
        g.drawString("BOTTOM", x + boxW / 2 - 25, baseY + 26);
    }

    // ---------------------------------------------------------------- QUEUE
    private void drawQueue(Graphics2D g) {
        java.util.Collection<Integer> q = dsManager.getQueue();
        int max = StackQueueManager.MAX_QUEUE;
        int w = getWidth(), h = getHeight();
        int margin = 50;
        int slot = Math.min(80, (w - 2 * margin) / max);
        int boxW = slot - 8, boxH = 64;
        int x0 = margin;
        int y = h / 2 - boxH / 2;

        // faint outlines show the capacity
        g.setColor(SLOT);
        for (int i = 0; i < max; i++) g.drawRoundRect(x0 + i * slot, y, boxW, boxH, 10, 10);

        int n = q.size();
        int i = 0;
        for (Integer v : q) {
            int x = x0 + i * slot;
            boolean front = i == 0, rear = i == n - 1;
            Color c = front ? COMPARE : rear ? DONE : BAR;
            g.setPaint(new GradientPaint(0, y, c.brighter(), 0, y + boxH, c.darker()));
            g.fillRoundRect(x, y, boxW, boxH, 12, 12);
            g.setColor(DARK_TXT);
            g.setFont(new Font("SansSerif", Font.BOLD, 20));
            drawCentered(g, String.valueOf(v), x + boxW / 2, y + boxH / 2);

            g.setColor(MUTED);
            g.setFont(new Font("SansSerif", Font.PLAIN, 12));
            drawCentered(g, String.valueOf(i), x + boxW / 2, y + boxH + 16);

            g.setFont(new Font("SansSerif", Font.BOLD, 14));
            if (front && rear) { g.setColor(COMPARE); drawCentered(g, "FRONT / REAR", x + boxW / 2, y - 18); }
            else if (front)    { g.setColor(COMPARE); drawCentered(g, "FRONT", x + boxW / 2, y - 18); }
            else if (rear)     { g.setColor(DONE);    drawCentered(g, "REAR",  x + boxW / 2, y - 18); }
            i++;
        }
        if (n == 0) {
            g.setColor(MUTED);
            g.setFont(new Font("SansSerif", Font.ITALIC, 16));
            drawCentered(g, "(empty)", w / 2, y - 30);
        }
        g.setColor(MUTED);
        g.setFont(new Font("SansSerif", Font.PLAIN, 14));
        g.drawString("<-  dequeue (remove from FRONT)", x0, y + boxH + 60);
        String r = "enqueue (add at REAR)  ->";
        g.drawString(r, x0 + max * slot - 8 - g.getFontMetrics().stringWidth(r), y + boxH + 60);
    }

    // ---------------------------------------------------------------- TREE
    // ---------------------------------------------------------------- TREE
    private void drawTree(Graphics2D g) {
        BinarySearchTree.Node root = tree.getRoot();
        int w = getWidth(), h = getHeight();
        if (root == null) {
            g.setColor(MUTED);
            g.setFont(new Font("SansSerif", Font.ITALIC, 18));
            drawCentered(g, "Tree is empty - insert a value, or press Random Fill", w / 2, h / 2);
            return;
        }

        int treeHeight = tree.height();
        int top = 105, bottom = 90;
        int levelH = treeHeight > 1 ? Math.min(85, (h - top - bottom) / Math.max(1, treeHeight)) : 80;
        int r = tree.size() > 20 ? 15 : 21;

        // Collect coordinates starting with root centered at w / 2
        Map<BinarySearchTree.Node, Point> pos = new IdentityHashMap<>();
        int initialOffset = Math.max(30, w / 4);
        computePositions(root, w / 2, top, initialOffset, levelH, pos);

        // edges first
        g.setColor(MUTED);
        g.setStroke(new BasicStroke(2f));
        for (Map.Entry<BinarySearchTree.Node, Point> entry : pos.entrySet()) {
            BinarySearchTree.Node node = entry.getKey();
            Point p = entry.getValue();
            if (node.left != null && pos.containsKey(node.left)) {
                g.drawLine(p.x, p.y, pos.get(node.left).x, pos.get(node.left).y);
            }
            if (node.right != null && pos.containsKey(node.right)) {
                g.drawLine(p.x, p.y, pos.get(node.right).x, pos.get(node.right).y);
            }
        }
        g.setStroke(new BasicStroke(1f));

        // render nodes
        BinarySearchTree.Node cur = tree.getCurrent();
        BinarySearchTree.Node found = tree.getFound();
        List<BinarySearchTree.Node> visited = tree.getVisited();
        g.setFont(new Font("SansSerif", Font.BOLD, tree.size() > 20 ? 12 : 15));

        for (Map.Entry<BinarySearchTree.Node, Point> entry : pos.entrySet()) {
            BinarySearchTree.Node node = entry.getKey();
            Point p = entry.getValue();
            Color c = node == cur ? COMPARE : (node == found || visited.contains(node)) ? DONE : BAR;
            g.setPaint(new GradientPaint(p.x, p.y - r, c.brighter(), p.x, p.y + r, c.darker()));
            g.fillOval(p.x - r, p.y - r, 2 * r, 2 * r);
            g.setColor(node == cur ? Color.WHITE : new Color(255, 255, 255, 90));
            g.setStroke(new BasicStroke(node == cur ? 3f : 1.5f));
            g.drawOval(p.x - r, p.y - r, 2 * r, 2 * r);
            g.setStroke(new BasicStroke(1f));
            g.setColor(DARK_TXT);
            drawCentered(g, String.valueOf(node.key), p.x, p.y);
        }

        // traversal output line
        g.setColor(DONE);
        g.setFont(new Font("Monospaced", Font.BOLD, 15));
        g.drawString(tree.getTraversalOutput(), 20, h - 48);
    }

    private void computePositions(BinarySearchTree.Node node, int x, int y, int xOffset, int levelH,
                                  Map<BinarySearchTree.Node, Point> pos) {
        if (node == null) return;
        pos.put(node, new Point(x, y));
        int nextOffset = Math.max(18, xOffset / 2);
        computePositions(node.left,  x - xOffset, y + levelH, nextOffset, levelH, pos);
        computePositions(node.right, x + xOffset, y + levelH, nextOffset, levelH, pos);
    }

    private void collect(BinarySearchTree.Node n, int d, List<BinarySearchTree.Node> order,
                         Map<BinarySearchTree.Node, Integer> depth) {
        if (n == null) return;
        collect(n.left, d + 1, order, depth);
        order.add(n);
        depth.put(n, d);
        collect(n.right, d + 1, order, depth);
    }

    // ---------------------------------------------------------------- HASH
    private void drawHash(Graphics2D g) {
        int cap = hashTable.getCapacity();
        int h = getHeight();
        int top = 85, bottom = 50;
        int rowH = Math.min(54, (h - top - bottom) / cap);
        int idxX = 40, idxW = 64;
        int boxW = 56, gap = 28;
        int chainX = idxX + idxW + 40;
        int activeB = hashTable.getActiveBucket(), activeP = hashTable.getActivePos();
        int foundB = hashTable.getFoundBucket(), foundP = hashTable.getFoundPos();

        for (int b = 0; b < cap; b++) {
            int y = top + b * rowH;
            int bh = rowH - 8;
            int cy = y + bh / 2;
            boolean active = b == activeB;

            g.setColor(active ? COMPARE : SLOT);
            g.fillRoundRect(idxX, y, idxW, bh, 10, 10);
            g.setColor(active ? DARK_TXT : TEXT);
            g.setFont(new Font("SansSerif", Font.BOLD, 16));
            drawCentered(g, String.valueOf(b), idxX + idxW / 2, cy);

            List<Integer> chain = hashTable.getChain(b);
            int prevEnd = idxX + idxW;
            int j = 0;
            for (Integer v : chain) {
                int x = chainX + j * (boxW + gap);
                g.setColor(MUTED);
                drawArrow(g, prevEnd, x, cy);

                Color c = (b == activeB && j == activeP) ? COMPARE
                        : (b == foundB && j == foundP) ? DONE : BAR;
                g.setPaint(new GradientPaint(0, y, c.brighter(), 0, y + bh, c.darker()));
                g.fillRoundRect(x, y, boxW, bh, 10, 10);
                g.setColor(DARK_TXT);
                g.setFont(new Font("SansSerif", Font.BOLD, 16));
                drawCentered(g, String.valueOf(v), x + boxW / 2, cy);
                prevEnd = x + boxW;
                j++;
            }
            // trailing null
            g.setColor(MUTED);
            drawArrow(g, prevEnd, prevEnd + 26, cy);
            g.setFont(new Font("Monospaced", Font.ITALIC, 13));
            g.drawString("null", prevEnd + 32, cy + 5);
        }
    }

    private void drawArrow(Graphics2D g, int x1, int x2, int y) {
        g.drawLine(x1, y, x2, y);
        Polygon head = new Polygon(new int[]{x2, x2 - 7, x2 - 7}, new int[]{y, y - 4, y + 4}, 3);
        g.fillPolygon(head);
    }

    // ---------------------------------------------------------------- util
    private void drawCentered(Graphics2D g, String s, int cx, int cy) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(s, cx - fm.stringWidth(s) / 2, cy + (fm.getAscent() - fm.getDescent()) / 2);
    }
}