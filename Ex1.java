package lab11;

public class Ex1 {
    static class MathTask implements Runnable {
        private final long iterations;

        public MathTask(long iterations) {
            this.iterations = iterations;
        }

        @Override
        public void run() {
            double result = 0;
            for (long i = 0; i < iterations; i++) {
                result += Math.sin(i) * Math.cos(i) + Math.pow(i, 1.1);
            }
            if (result == 42.0) System.out.println("Wait, what?");
        }
    }

    static void runSingleThreaded(int coreCount) {
        long totalIterations = 100_000_000L;
        new MathTask(totalIterations).run();
    }

    static void runMultiThreaded(int coreCount) {
        long totalIterations = 100_000_000L;
        long iterationsPerThread = totalIterations / coreCount;

        Thread[] threads = new Thread[coreCount];

        for (int i = 0; i < coreCount; i++) {
            threads[i] = new Thread(new MathTask(iterationsPerThread));
        }

        for (Thread t : threads) {
            t.start();
        }

        for (Thread t : threads) {
            try {
                t.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public static void main(String[] args) {
        int coreCount = Runtime.getRuntime().availableProcessors();
        System.out.println("System Hardware detected: " + coreCount + " logical processors");

        System.out.println("\n--- Starting Single-Thread (slow)");
        long singleStart = System.currentTimeMillis();
        runSingleThreaded(coreCount);
        long singleEnd = System.currentTimeMillis();
        long singleTime = singleEnd - singleStart;
        System.out.println("Single-Thread time: " + singleTime + " ms");

        System.out.println("\n--- Starting Multi-Thread (fast)");
        long multiStart = System.currentTimeMillis();
        runMultiThreaded(coreCount);
        long multiEnd = System.currentTimeMillis();
        long multiTime = multiEnd - multiStart;
        System.out.println("Multi-Thread time: " + multiTime + " ms");

        double speedup = (double) singleTime / multiTime;
        System.out.printf("%nSpeedup Factor: %.2fx%n", speedup);
    }
}