package inspection.util;

/**
 * Utility class for measuring algorithm execution time.
 * Supports running a task multiple times and reporting the average.
 */
public class Timer {

    private long startTime;
    private long endTime;

    public void start() {
        startTime = System.nanoTime();
    }

    public void stop() {
        endTime = System.nanoTime();
    }

    public long getElapsedNanos() {
        return endTime - startTime;
    }

    public double getElapsedMillis() {
        return (endTime - startTime) / 1_000_000.0;
    }

    /**
     * Functional interface for timed tasks.
     */
    public interface TimedTask {
        void run();
    }

    /**
     * Run a task multiple times and return the average time in nanoseconds.
     *
     * @param task      the task to execute
     * @param runs      number of repetitions
     * @param dataSetup optional setup function to reset data before each run (can be null)
     * @return average elapsed time in nanoseconds
     */
    public static long measureAverage(TimedTask task, Runnable dataSetup, int runs) {
        long totalNanos = 0;
        for (int i = 0; i < runs; i++) {
            if (dataSetup != null) {
                dataSetup.run();
            }
            Timer timer = new Timer();
            timer.start();
            task.run();
            timer.stop();
            totalNanos += timer.getElapsedNanos();
        }
        return totalNanos / runs;
    }
}
