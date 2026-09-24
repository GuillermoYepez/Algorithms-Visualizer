package DataStructures;

import SortVisualizer.SortPanel;
import java.util.ArrayDeque;
import java.util.ArrayList;

/**
 * Holds ONE stack and ONE queue (they used to share a single list, which meant
 * pushing and enqueueing mixed together on screen).
 */
public class StackQueueManager {
    public static final int MAX_STACK = 10;   // limits chosen so everything fits on screen
    public static final int MAX_QUEUE = 15;

    // STACK: index 0 = bottom, last index = top
    private final ArrayList<Integer> stack = new ArrayList<>();

    // QUEUE: ArrayDeque gives O(1) at BOTH ends. (Removing index 0 from an
    // ArrayList is O(n) because every element shifts left - see the old version.)
    private final ArrayDeque<Integer> queue = new ArrayDeque<>();

    // ---------------- STACK (LIFO) ----------------
    public void push(int value, SortPanel panel) {
        if (stack.size() >= MAX_STACK) {
            panel.setStatus("Stack overflow! The stack is full (" + MAX_STACK + " items).");
            return;
        }
        stack.add(value);                                   // add at the top (end)
        panel.setStatus("push(" + value + ")  ->  " + value + " is now the top.");
    }

    public void pop(SortPanel panel) {
        if (stack.isEmpty()) {
            panel.setStatus("Stack underflow! Nothing to pop.");
            return;
        }
        int removed = stack.remove(stack.size() - 1);       // remove from the top (end)
        panel.setStatus("pop()  ->  removed " + removed + ".");
    }

    public void peekStack(SortPanel panel) {
        if (stack.isEmpty()) panel.setStatus("peek(): the stack is empty.");
        else panel.setStatus("peek()  ->  top is " + stack.get(stack.size() - 1) + " (not removed).");
    }

    public void clearStack(SortPanel panel) {
        stack.clear();
        panel.setStatus("Stack cleared.");
    }

    // ---------------- QUEUE (FIFO) ----------------
    public void enqueue(int value, SortPanel panel) {
        if (queue.size() >= MAX_QUEUE) {
            panel.setStatus("Queue is full (" + MAX_QUEUE + " items).");
            return;
        }
        queue.addLast(value);                               // add at the rear
        panel.setStatus("enqueue(" + value + ")  ->  added at the rear.");
    }

    public void dequeue(SortPanel panel) {
        if (queue.isEmpty()) {
            panel.setStatus("Queue underflow! Nothing to dequeue.");
            return;
        }
        int removed = queue.removeFirst();                  // remove from the front
        panel.setStatus("dequeue()  ->  removed " + removed + " from the front.");
    }

    public void peekQueue(SortPanel panel) {
        if (queue.isEmpty()) panel.setStatus("peek(): the queue is empty.");
        else panel.setStatus("peek()  ->  front is " + queue.peekFirst() + " (not removed).");
    }

    public void clearQueue(SortPanel panel) {
        queue.clear();
        panel.setStatus("Queue cleared.");
    }

    public ArrayList<Integer> getStack() { return stack; }
    public ArrayDeque<Integer> getQueue() { return queue; }
}