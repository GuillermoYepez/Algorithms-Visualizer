package DataStructures;

import SortVisualizer.SortPanel;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Hash table using SEPARATE CHAINING (each bucket holds a list of keys).
 * Hash function: h(k) = k mod CAPACITY.
 */
public class HashTable {
    public static final int CAPACITY = 10;
    public static final int MAX_CHAIN = 12;   // display limit per bucket

    private final List<List<Integer>> buckets = new ArrayList<>();
    private int size = 0;
    private int collisions = 0;
    private final Random rand = new Random();

    // ---- animation state (read by SortPanel when painting) ----
    private volatile int activeBucket = -1, activePos = -1;
    private volatile int foundBucket = -1, foundPos = -1;
    private volatile int delay = 400;
    private volatile boolean animate = true;

    public HashTable() {
        for (int i = 0; i < CAPACITY; i++) buckets.add(new CopyOnWriteArrayList<>());
    }

    /** floorMod so negative keys still land in 0..CAPACITY-1 */
    public int hash(int key) { return Math.floorMod(key, CAPACITY); }

    // =====================================================================
    public void insert(int key, SortPanel panel) {
        resetHighlights();
        int b = hash(key);
        goToBucket(key, b, panel);
        List<Integer> chain = buckets.get(b);

        for (int i = 0; i < chain.size(); i++) {
            look(b, i, panel, "Bucket " + b + ": comparing " + key + " with " + chain.get(i));
            if (chain.get(i) == key) {
                foundBucket = b; foundPos = i; activePos = -1;
                panel.setStatus(key + " is already in the table (duplicates ignored).");
                return;
            }
        }
        if (chain.size() >= MAX_CHAIN) {
            panel.setStatus("Bucket " + b + " is full (display limit of " + MAX_CHAIN + ").");
            return;
        }
        boolean collision = !chain.isEmpty();
        chain.add(key);
        size++;
        if (collision) collisions++;
        activePos = -1;
        foundBucket = b; foundPos = chain.size() - 1;
        panel.setStatus(collision
                ? "COLLISION at bucket " + b + "! " + key + " is chained onto the end of the list."
                : "Inserted " + key + " into empty bucket " + b + ".");
    }

    public void search(int key, SortPanel panel) {
        resetHighlights();
        int b = hash(key);
        goToBucket(key, b, panel);
        List<Integer> chain = buckets.get(b);

        for (int i = 0; i < chain.size(); i++) {
            look(b, i, panel, "Bucket " + b + ": comparing " + key + " with " + chain.get(i));
            if (chain.get(i) == key) {
                activePos = -1;
                foundBucket = b; foundPos = i;
                panel.setStatus("Found " + key + " in bucket " + b + " (position " + i + " in the chain).");
                return;
            }
        }
        activePos = -1;
        panel.setStatus(key + " not found - bucket " + b + " was searched completely.");
    }

    public void delete(int key, SortPanel panel) {
        resetHighlights();
        int b = hash(key);
        goToBucket(key, b, panel);
        List<Integer> chain = buckets.get(b);

        for (int i = 0; i < chain.size(); i++) {
            look(b, i, panel, "Bucket " + b + ": comparing " + key + " with " + chain.get(i));
            if (chain.get(i) == key) {
                chain.remove(i);              // i is an int -> removes by INDEX
                size--;
                activePos = -1;
                panel.setStatus("Deleted " + key + " from bucket " + b + ".");
                return;
            }
        }
        activePos = -1;
        panel.setStatus(key + " not found - nothing to delete.");
    }

    public void clear(SortPanel panel) {
        for (List<Integer> chain : buckets) chain.clear();
        size = 0;
        collisions = 0;
        resetHighlights();
        panel.setStatus("Hash table cleared.");
    }

    /** Adds random keys instantly (no animation) - great for showing collisions. */
    public void randomFill(int count, SortPanel panel) {
        animate = false;
        try {
            for (int i = 0; i < count; i++) insert(rand.nextInt(99) + 1, panel);
        } finally {
            animate = true;
            resetHighlights();
        }
        panel.setStatus("Added random keys. Look for buckets with more than one item = collisions.");
    }

    // ---------------- helpers ----------------
    private void goToBucket(int key, int b, SortPanel panel) {
        activeBucket = b;
        if (animate) {
            panel.setStatus("h(" + key + ") = " + key + " mod " + CAPACITY + " = " + b);
            pause();
        }
    }

    private void look(int b, int pos, SortPanel panel, String msg) {
        activeBucket = b;
        activePos = pos;
        if (animate) {
            panel.setStatus(msg);
            pause();
        }
    }

    private void pause() {
        try { Thread.sleep(delay); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    private void resetHighlights() {
        activeBucket = activePos = foundBucket = foundPos = -1;
    }

    // ---- getters used by SortPanel ----
    public int getCapacity() { return CAPACITY; }
    public List<Integer> getChain(int bucket) { return buckets.get(bucket); }
    public int size() { return size; }
    public int getCollisions() { return collisions; }
    public double getLoadFactor() { return size / (double) CAPACITY; }
    public int getActiveBucket() { return activeBucket; }
    public int getActivePos() { return activePos; }
    public int getFoundBucket() { return foundBucket; }
    public int getFoundPos() { return foundPos; }
    public void setDelay(int ms) { this.delay = ms; }
}