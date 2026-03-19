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
     System.out.println(Thread.currentThread().getName() +"producer:" +item);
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
     System.out.println(Thread.currentThread().getName() +"consumer:" + item);
     // usage of notifyALl()
     notifyAll();
     return item;
 }
    public static void main(String[] args) {
        ProducerConsumer  pc = new ProducerConsumer();

    Thread producer1 = new Thread(() ->{
        int i = 0;
            try{
                while (true) {
                    pc.produce(i++);
                    Thread.sleep(500);
                }
            }catch (InterruptedException e) {
                e.printStackTrace();
            }

    }, "Producer-1");

        Thread producer2 = new Thread(() ->{
            int i = 1000;
                try{
                    while (true) {
                        pc.produce(i++);
                    }
                }catch (InterruptedException e) {
                    e.printStackTrace();
                }

        }, "Producer-2");
 Thread consumer1 = new Thread(() -> {
         try {
             while (true) {
                 int item = pc.consume();
                 if (item == -1) {
                     System.out.println(Thread.currentThread().getName() + "EXITING....");
                     break;
                 }
                 Thread.sleep(800);
             }

         } catch (InterruptedException e){
             e.printStackTrace();
         }
 }, "Consumer-1");
        Thread consumer2 = new Thread(() -> {
                try {
                    while (true) {
                        int item = pc.consume();
                        if (item == -1) {
                            System.out.println(Thread.currentThread().getName() + "EXITING....");
                            break;
                        }
                        Thread.sleep(600);
                    }


                } catch (InterruptedException e){
                    e.printStackTrace();
                }

        }, "CONSUMER-2");
        producer1.start();
        producer2.start();
        consumer1.start();
        consumer2.start();

        new Thread(()  -> {
            try {
                Thread.sleep(5000);
                System.out.println("\n---- Initiating  Shutdown ----");
                pc.produce(-1);
                pc.produce(-1);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

        }).start();


    }
}


