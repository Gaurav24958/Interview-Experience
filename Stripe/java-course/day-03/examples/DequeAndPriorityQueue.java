import java.util.*;

// Day 3, Concept 10: ArrayDeque as a stack and a queue, and PriorityQueue.
// Run: java DequeAndPriorityQueue.java
//
// Expected output:
//   peek enter card, pop enter card, left [click pay, open page]
//   served A, next B
//   poll on empty = null (pop would throw NoSuchElementException)
//   printed [10, 20, 40, 50, 30] but polled: 10 20 30 40 50
//   desk order: T-b T-d T-a T-c
public class DequeAndPriorityQueue {

    record Ticket(String id, int priority, int seq) {}

    public static void main(String[] args) {
        Deque<String> stack = new ArrayDeque<>();
        stack.push("open page");
        stack.push("click pay");
        stack.push("enter card");
        System.out.println("peek " + stack.peek() + ", pop " + stack.pop() + ", left " + stack);

        Queue<String> line = new ArrayDeque<>();
        line.offer("A");
        line.offer("B");
        line.offer("C");
        System.out.println("served " + line.poll() + ", next " + line.peek());

        Deque<Integer> empty = new ArrayDeque<>();
        System.out.println("poll on empty = " + empty.poll() + " (pop would throw NoSuchElementException)");

        PriorityQueue<Integer> pq = new PriorityQueue<>();
        for (int x : new int[]{50, 20, 40, 10, 30}) pq.offer(x);
        System.out.print("printed " + pq + " but polled:");
        while (!pq.isEmpty()) System.out.print(" " + pq.poll());
        System.out.println();

        PriorityQueue<Ticket> desk = new PriorityQueue<>(
                Comparator.comparingInt(Ticket::priority).thenComparingInt(Ticket::seq));
        desk.addAll(List.of(new Ticket("T-a", 3, 1), new Ticket("T-b", 1, 2), new Ticket("T-c", 3, 3), new Ticket("T-d", 1, 4)));
        System.out.print("desk order:");
        while (!desk.isEmpty()) System.out.print(" " + desk.poll().id());
        System.out.println();
    }
}
