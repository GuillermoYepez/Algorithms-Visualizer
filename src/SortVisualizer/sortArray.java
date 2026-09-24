package SortVisualizer;

import java.util.Random;

public class sortArray {
    private volatile int[] array;
    private final int maxHeight;
    private final Random rand = new Random();

    // ---- state the panel reads to draw colours and stats ----
    private volatile int currentIndex = -1;
    private volatile int compareIndex = -1;
    private volatile int sweepIndex = -1;       // bars before this index are drawn green ("sorted")
    private volatile int comparisons = 0;
    private volatile int swaps = 0;
    private volatile int delay = 10;            // ms between animation steps
    private volatile boolean stopRequested = false;
    private volatile String algorithm = "Bubble Sort";

    /** Thrown internally to unwind out of a running sort when Stop is pressed. */
    private static class SortStoppedException extends RuntimeException {}

    public sortArray(int size, int maxHeight) {
        this.maxHeight = maxHeight;
        array = new int[size];
        generateRandomArray(maxHeight);
    }

    // Fills the array with random values (heights for the bars)
    public void generateRandomArray(int maxHeight) {
        int[] a = array;
        for (int i = 0; i < a.length; i++) {
            a[i] = rand.nextInt(maxHeight) + 10; // +10 so bars aren't 0 height
        }
        resetState();
    }

    public void resize(int newSize) {
        array = new int[newSize];
        generateRandomArray(maxHeight);
    }

    /** Fisher-Yates shuffle (every ordering equally likely). */
    public void shuffle() {
        int[] a = array;
        for (int i = a.length - 1; i > 0; i--) {
            int j = rand.nextInt(i + 1);
            int temp = a[i]; a[i] = a[j]; a[j] = temp;
        }
        resetState();
    }

    private void resetState() {
        currentIndex = -1;
        compareIndex = -1;
        sweepIndex = -1;
        comparisons = 0;
        swaps = 0;
    }

    // =====================================================================
    //  Runs the chosen algorithm, handles Stop, and plays the green "done" sweep
    // =====================================================================
    public void runSort(String name, SortPanel panel) {
        stopRequested = false;
        resetState();
        algorithm = name;
        panel.setStatus("Running " + name + "...");
        try {
            switch (name) {
                case "Bubble Sort":    bubbleSort(panel);    break;
                case "Selection Sort": selectionSort(panel); break;
                case "Insertion Sort": insertionSort(panel); break;
                case "Quick Sort":     quickSort(panel, 0, array.length - 1); break;
                default: break;
            }
            currentIndex = -1;
            compareIndex = -1;
            for (int k = 0; k <= array.length; k++) {   // green sweep
                sweepIndex = k;
                panel.repaint();
                sleepRaw(8);
            }
            panel.setStatus(name + " finished: " + comparisons + " comparisons, " + swaps + " swaps/shifts.");
        } catch (SortStoppedException e) {
            panel.setStatus("Sort stopped.");
        } finally {
            currentIndex = -1;
            compareIndex = -1;
            panel.repaint();
        }
    }

    // ---------------- ALGORITHMS ----------------
    public void bubbleSort(SortPanel panel) {
        int n = array.length;
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                currentIndex = j;
                compareIndex = j + 1;
                comparisons++;
                if (array[j] > array[j + 1]) {
                    swap(j, j + 1);
                }
                step(panel);
            }
        }
    }

    public void selectionSort(SortPanel panel) {
        int n = array.length;
        for (int i = 0; i < n - 1; i++) {
            int min_idx = i;
            for (int j = i + 1; j < n; j++) {
                currentIndex = j;            // the element being scanned
                compareIndex = min_idx;      // the smallest found so far
                comparisons++;
                if (array[j] < array[min_idx]) {
                    min_idx = j;
                }
                step(panel);
            }
            swap(min_idx, i);                // put the minimum in its final place
            step(panel);
        }
    }

    public void insertionSort(SortPanel panel) {
        int n = array.length;
        for (int i = 1; i < n; ++i) {
            int key = array[i];
            int j = i - 1;
            currentIndex = i;                // the element we are currently placing

            while (j >= 0) {
                comparisons++;
                compareIndex = j;            // the element we are comparing against
                if (array[j] > key) {
                    array[j + 1] = array[j]; // shift right
                    swaps++;
                    j--;
                    step(panel);
                } else {
                    break;
                }
            }
            array[j + 1] = key;
            step(panel);
        }
    }

    public void quickSort(SortPanel panel, int low, int high) {
        if (low < high) {
            int pi = partition(panel, low, high);
            quickSort(panel, low, pi - 1);   // recursion on the left part
            quickSort(panel, pi + 1, high);  // recursion on the right part
        }
    }

    private int partition(SortPanel panel, int low, int high) {
        int pivot = array[high];
        int i = low - 1;

        for (int j = low; j < high; j++) {
            currentIndex = j;
            compareIndex = high;             // high is the pivot
            comparisons++;
            if (array[j] < pivot) {
                i++;
                swap(i, j);
            }
            step(panel);
        }
        swap(i + 1, high);                   // pivot goes to its final position
        step(panel);
        return i + 1;
    }

    // ---------------- HELPERS ----------------
    private void swap(int i, int j) {
        if (i == j) return;
        int temp = array[i];
        array[i] = array[j];
        array[j] = temp;
        swaps++;
    }

    /** One animation frame: check for Stop, repaint, wait. */
    private void step(SortPanel panel) {
        if (stopRequested) throw new SortStoppedException();
        panel.repaint();
        try {
            Thread.sleep(delay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SortStoppedException();
        }
    }

    private void sleepRaw(int ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    public void requestStop() { stopRequested = true; }
    public void setDelay(int ms) { this.delay = ms; }
    public void setAlgorithm(String name) { this.algorithm = name; }

    /** Big-O cheat sheet shown on screen - handy for exam revision. */
    public String getAlgorithmInfo() {
        switch (algorithm) {
            case "Bubble Sort":
                return "Time O(n^2) best/avg/worst (this version has no early exit)  |  Space O(1)  |  Stable";
            case "Selection Sort":
                return "Time O(n^2) always  |  Space O(1)  |  Not stable  |  at most n-1 swaps";
            case "Insertion Sort":
                return "Time O(n) best, O(n^2) avg/worst  |  Space O(1)  |  Stable";
            case "Quick Sort":
                return "Time O(n log n) avg, O(n^2) worst (last-element pivot)  |  Space O(log n)  |  Not stable";
            default:
                return "";
        }
    }

    // ---------------- GETTERS ----------------
    public int[] getArray() { return array; }
    public int getCurrentIndex() { return currentIndex; }
    public int getCompareIndex() { return compareIndex; }
    public int getSweepIndex() { return sweepIndex; }
    public int getComparisons() { return comparisons; }
    public int getSwaps() { return swaps; }
    public String getAlgorithm() { return algorithm; }
    public int getMaxValue() { return maxHeight + 10; }
}