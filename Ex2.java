package lab11;

public class Ex2 {
    static class SharedResource {

        private int value   = 0;
        private boolean bChanged = false;  
        public synchronized int get() throws InterruptedException {
            while (!bChanged) {
                System.out.println("  [Consumer] Nothing ready yet – calling wait()...");
                wait();
            }
            bChanged = false;   
            System.out.println("  [Consumer] Got value: " + value);
            return value;
        }
    public synchronized void set(int newValue) {
        value    = newValue;
        bChanged = true;    
        System.out.println("  [Producer] Set value to: " + newValue + "  → calling notify()");
        notify();           
        }
    }
    public static void main(String[] args) throws InterruptedException {

        SharedResource resource = new SharedResource();

        Thread consumer = new Thread(() -> {
            try {
                System.out.println("[Consumer] Started – waiting for values...");

                int v1 = resource.get();
                System.out.println("[Consumer] Processed first value : " + v1);

                int v2 = resource.get();
                System.out.println("[Consumer] Processed second value: " + v2);

                System.out.println("[Consumer] Done.");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("[Consumer] Interrupted!");
            }
        }, "Consumer");

        Thread producer = new Thread(() -> {
            try {
                System.out.println("[Producer] Started.");

                Thread.sleep(1000);         
                resource.set(42);

                Thread.sleep(1500);          
                resource.set(99);

                System.out.println("[Producer] Done.");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("[Producer] Interrupted!");
            }
        }, "Producer");

        
        consumer.start();
        producer.start();

        consumer.join();
        producer.join();

        System.out.println(" Both threads finished. Program complete.");
    }
}
