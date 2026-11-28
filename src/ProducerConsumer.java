import java.util.LinkedList;
import java.util.Queue;

/**
 * Demonstrates producer-consumer coordination with a bounded buffer.
 * Producers finish their work before poison-pill values stop the consumers.
 */
public class ProducerConsumer {
    private static final int CAPACITY = 5;
    private static final int ITEMS_PER_PRODUCER = 10;
    private static final int CONSUMER_COUNT = 2;
    private static final int STOP_SIGNAL = -1;

    private final Queue<Integer> queue = new LinkedList<>();

    private synchronized void produce(int item) throws InterruptedException {
        while (queue.size() == CAPACITY) {
            wait();
        }

        queue.add(item);
        System.out.println(Thread.currentThread().getName() + " produced: " + item);
        notifyAll();
    }

    private synchronized int consume() throws InterruptedException {
        while (queue.isEmpty()) {
            wait();
        }

        int item = queue.remove();
        System.out.println(Thread.currentThread().getName() + " consumed: " + item);
        notifyAll();
        return item;
    }

    private static Thread createProducer(
            ProducerConsumer sharedBuffer, String name, int firstValue) {
        return new Thread(() -> {
            try {
                for (int i = 0; i < ITEMS_PER_PRODUCER; i++) {
                    sharedBuffer.produce(firstValue + i);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println(name + " was interrupted.");
            }
        }, name);
    }

    private static Thread createConsumer(ProducerConsumer sharedBuffer, String name) {
        return new Thread(() -> {
            try {
                while (true) {
                    int item = sharedBuffer.consume();
                    if (item == STOP_SIGNAL) {
                        System.out.println(name + " finished.");
                        return;
                    }
                    Thread.sleep(100);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println(name + " was interrupted.");
            }
        }, name);
    }

    public static void main(String[] args) {
        ProducerConsumer sharedBuffer = new ProducerConsumer();

        Thread producerOne = createProducer(sharedBuffer, "Producer-1", 0);
        Thread producerTwo = createProducer(sharedBuffer, "Producer-2", 1000);
        Thread consumerOne = createConsumer(sharedBuffer, "Consumer-1");
        Thread consumerTwo = createConsumer(sharedBuffer, "Consumer-2");

        consumerOne.start();
        consumerTwo.start();
        producerOne.start();
        producerTwo.start();

        try {
            // Wait until both producers have completed all their work.
            producerOne.join();
            producerTwo.join();

            // One stop signal per consumer ensures both consumers can exit.
            for (int i = 0; i < CONSUMER_COUNT; i++) {
                sharedBuffer.produce(STOP_SIGNAL);
            }

            consumerOne.join();
            consumerTwo.join();
            System.out.println("Producer-consumer demonstration completed.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            producerOne.interrupt();
            producerTwo.interrupt();
            consumerOne.interrupt();
            consumerTwo.interrupt();
            System.err.println("Main thread interrupted; stopping the demonstration.");
        }
    }
}
