import java.util.LinkedList;
import java.util.Queue;
public class ProducerConsumer {
    // Bounded buffer
 private Queue<Integer> queue = new LinkedList<>();
 private int capacity = 5;
 // synchronization
    // without sync race conditions may occur
 private synchronized void produce(int item) throws InterruptedException {
    // conditional variables
     // thread coordination
     while (queue.size() == capacity) {
         wait();
     }
     queue.add(item);
     System.out.println("producer:" +item);
     // usage of notifyAll()
     notifyAll();
 }
 // synchronization
 private synchronized int consume() throws InterruptedException  {
// conditional variables
     // thread coordination
     while (queue.isEmpty()) {
         wait();
     }
     int item = queue.poll();
     System.out.println("consumer:" + item);
     // usage of notifyALl()
     notifyAll();
     return item;
 }
    public static void main(String[] args) {
        ProducerConsumer  pc = new ProducerConsumer();

    Thread producer = new Thread(() ->{
        for (int i = 0; i <= 10; i++){
            try{
                pc.produce(i);
                Thread.sleep(500);
            }catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    });
 Thread consumer = new Thread(() -> {
     for (int i = 0; i <= 10; i++){
         try {
             pc.consume();
             Thread.sleep(800);

         } catch (InterruptedException e){
             e.printStackTrace();
         }
     }
 });
        producer.start();
        consumer.start();

    }
}
