import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.LinkedList;
import java.util.Queue;


public class ActivityLogger implements Runnable {
    private final Queue<String> messages = new LinkedList<>();
    private boolean running = true;


    public synchronized void log(String message) {
        messages.add(LocalDateTime.now().withNano(0) + "  " + message);
        notifyAll();
    }

    public synchronized void shutdown() {
        running = false;
        notifyAll();
    }

    // Consumer side: waits while there is nothing to write.
    private synchronized String next() throws InterruptedException {
        while (messages.isEmpty() && running) wait();
        return messages.poll(); // null only after shutdown, once the queue is empty
    }

    @Override
    public void run() {
        try {
            String message;
            while ((message = next()) != null) {
                try (FileWriter writer = new FileWriter("activity.log", true)) {
                    writer.write(message + System.lineSeparator());
                } catch (IOException exception) {
                    System.out.println("Could not write the activity log: " + exception.getMessage());
                }
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
    }
}
