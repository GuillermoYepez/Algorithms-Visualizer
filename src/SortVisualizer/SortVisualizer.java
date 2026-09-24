package SortVisualizer;

import DataStructures.BinarySearchTree;
import DataStructures.HashTable;
import DataStructures.StackQueueManager;

import javax.swing.*;
import java.awt.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class SortVisualizer {
    public static final int WINDOW_WIDTH = 1280;
    public static final int WINDOW_HEIGHT = 720;

    private static final Color CONTROL_BG = new Color(0x232A40);

    private final JFrame window;
    private final sortArray sortArrays = new sortArray(100, 600);
    private final StackQueueManager dsManager = new StackQueueManager();
    private final BinarySearchTree tree = new BinarySearchTree();
    private final HashTable hashTable = new HashTable();
    private final SortPanel panel;

    private final JTextField valueInput = new JTextField(4);
    private final JSlider speedSlider = new JSlider(1, 100, 60);
    private final JComboBox<String> algoDropDown =
            new JComboBox<>(new String[]{"Bubble Sort", "Selection Sort", "Insertion Sort", "Quick Sort"});
    private JButton startButton;

    /** true while a sort / tree / hash animation is running on a background thread */
    private final AtomicBoolean busy = new AtomicBoolean(false);

    public SortVisualizer() {
        window = new JFrame("Data Structures Visualizer");
        window.setLayout(new BorderLayout());

        panel = new SortPanel(sortArrays, dsManager, tree, hashTable);

        // ---------- per-mode control cards ----------
        CardLayout cardLayout = new CardLayout();
        JPanel cards = new JPanel(cardLayout);
        cards.setOpaque(false);
        cards.add(buildSortCard(),  "Sorting");
        cards.add(buildStackCard(), "Stack");
        cards.add(buildQueueCard(), "Queue");
        cards.add(buildTreeCard(),  "Binary Tree");
        cards.add(buildHashCard(),  "Hash Table");

        // ---------- top row: mode, value, speed ----------
        String[] modeNames = {"Sorting", "Stack", "Queue", "Binary Tree", "Hash Table"};
        SortPanel.Mode[] modes = SortPanel.Mode.values();
        String[] intro = {
                "Pick an algorithm and press Start.",
                "LIFO: push adds on top, pop removes from the top.",
                "FIFO: enqueue adds at the rear, dequeue removes from the front.",
                "Smaller keys go left, larger keys go right. Insert some values!",
                "10 buckets, separate chaining, h(k) = k mod 10. Try keys that collide (e.g. 5, 15, 25)."
        };
        JComboBox<String> modeBox = new JComboBox<>(modeNames);
        modeBox.addActionListener(e -> {
            int idx = modeBox.getSelectedIndex();
            cardLayout.show(cards, modeNames[idx]);
            panel.setMode(modes[idx]);
            if (!busy.get()) panel.setStatus(intro[idx]);
        });

        speedSlider.setOpaque(false);
        speedSlider.setPreferredSize(new Dimension(130, 24));
        speedSlider.addChangeListener(e -> applySpeed());
        applySpeed();

        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        topRow.setOpaque(false);
        topRow.add(label("Mode:"));
        topRow.add(modeBox);
        topRow.add(label("   Value:"));
        topRow.add(valueInput);
        topRow.add(label("   Speed:"));
        topRow.add(speedSlider);

        JPanel controlPanel = new JPanel(new BorderLayout());
        controlPanel.setBackground(CONTROL_BG);
        controlPanel.add(topRow, BorderLayout.NORTH);
        controlPanel.add(cards, BorderLayout.CENTER);

        window.add(panel, BorderLayout.CENTER);
        window.add(controlPanel, BorderLayout.NORTH);

        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }

    // =====================================================================
    //  Control cards
    // =====================================================================
    private JPanel buildSortCard() {
        algoDropDown.addActionListener(e -> {
            sortArrays.setAlgorithm((String) algoDropDown.getSelectedItem());
            panel.repaint();
        });

        JSlider sizeSlider = new JSlider(10, 200, 100);
        sizeSlider.setOpaque(false);
        sizeSlider.setPreferredSize(new Dimension(130, 24));
        sizeSlider.addChangeListener(e -> {
            if (!sizeSlider.getValueIsAdjusting() && !busy.get()) {
                sortArrays.resize(sizeSlider.getValue());
                panel.setStatus("New array with " + sizeSlider.getValue() + " bars.");
            }
        });

        startButton = button("Start Sort", this::startSort);
        return card(label("Algorithm:"), algoDropDown,
                startButton,
                button("Stop", sortArrays::requestStop),
                button("Shuffle", () -> {
                    if (busy.get()) return;
                    sortArrays.shuffle();
                    panel.setStatus("Array shuffled.");
                }),
                button("New Array", () -> {
                    if (busy.get()) return;
                    sortArrays.generateRandomArray(600);
                    panel.setStatus("New random array.");
                }),
                label("  Size:"), sizeSlider);
    }

    private JPanel buildStackCard() {
        return card(
                button("Push", () -> { Integer v = readValue(); if (v != null) dsManager.push(v, panel); }),
                button("Pop", () -> dsManager.pop(panel)),
                button("Peek", () -> dsManager.peekStack(panel)),
                button("Clear", () -> dsManager.clearStack(panel)));
    }

    private JPanel buildQueueCard() {
        return card(
                button("Enqueue", () -> { Integer v = readValue(); if (v != null) dsManager.enqueue(v, panel); }),
                button("Dequeue", () -> dsManager.dequeue(panel)),
                button("Peek", () -> dsManager.peekQueue(panel)),
                button("Clear", () -> dsManager.clearQueue(panel)));
    }

    private JPanel buildTreeCard() {
        return card(
                button("Insert", () -> { Integer v = readValue(); if (v != null) runAsync(() -> tree.insert(v, panel)); }),
                button("Search", () -> { Integer v = readValue(); if (v != null) runAsync(() -> tree.search(v, panel)); }),
                button("Delete", () -> { Integer v = readValue(); if (v != null) runAsync(() -> tree.delete(v, panel)); }),
                label("  Traversals:"),
                button("Inorder", () -> runAsync(() -> tree.inorder(panel))),
                button("Preorder", () -> runAsync(() -> tree.preorder(panel))),
                button("Postorder", () -> runAsync(() -> tree.postorder(panel))),
                button("Level-order", () -> runAsync(() -> tree.levelOrder(panel))),
                label("  "),
                button("Random Fill", () -> runAsync(() -> tree.randomFill(10, panel))),
                button("Clear", () -> runAsync(() -> tree.clear(panel))));
    }

    private JPanel buildHashCard() {
        return card(
                button("Insert", () -> { Integer v = readValue(); if (v != null) runAsync(() -> hashTable.insert(v, panel)); }),
                button("Search", () -> { Integer v = readValue(); if (v != null) runAsync(() -> hashTable.search(v, panel)); }),
                button("Delete", () -> { Integer v = readValue(); if (v != null) runAsync(() -> hashTable.delete(v, panel)); }),
                button("Random Fill", () -> runAsync(() -> hashTable.randomFill(15, panel))),
                button("Clear", () -> runAsync(() -> hashTable.clear(panel))));
    }

    // =====================================================================
    //  Actions
    // =====================================================================
    private void startSort() {
        if (!busy.compareAndSet(false, true)) return;
        String selected = (String) algoDropDown.getSelectedItem();
        startButton.setEnabled(false);
        Thread t = new Thread(() -> {
            try {
                sortArrays.runSort(selected, panel);
            } finally {
                busy.set(false);
                SwingUtilities.invokeLater(() -> startButton.setEnabled(true));
            }
        }, "sort-thread");
        t.setDaemon(true);
        t.start();
    }

    /** Runs a tree / hash operation off the UI thread so the animation can pause. */
    private void runAsync(Runnable task) {
        if (!busy.compareAndSet(false, true)) {
            panel.setStatus("Please wait - the current animation is still running (try the Speed slider).");
            return;
        }
        Thread t = new Thread(() -> {
            try {
                task.run();
            } finally {
                busy.set(false);
            }
        }, "ds-thread");
        t.setDaemon(true);
        t.start();
    }

    /** Slider is 1 (slow) .. 100 (fast). Sorting needs tiny delays, tree/hash need long ones. */
    private void applySpeed() {
        int s = speedSlider.getValue();
        sortArrays.setDelay(Math.max(1, (101 - s) / 4));
        int ms = 30 + (100 - s) * 10;
        tree.setDelay(ms);
        hashTable.setDelay(ms);
    }

    private Integer readValue() {
        try {
            int v = Integer.parseInt(valueInput.getText().trim());
            valueInput.setText("");
            valueInput.requestFocusInWindow();
            return v;
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(window, "Please enter a whole number (for example 42).");
            return null;
        }
    }

    // =====================================================================
    //  Small UI helpers
    // =====================================================================
    private JButton button(String text, Runnable action) {
        JButton b = new JButton(text);
        b.setFocusable(false);
        b.addActionListener(e -> action.run());
        return b;
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(Color.WHITE);
        return l;
    }

    private JPanel card(Component... components) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        p.setOpaque(false);
        for (Component c : components) p.add(c);
        return p;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SortVisualizer::new);
    }
}