import java.util.Random;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class Main {

    private static final BlockingQueue<String> queueA = new ArrayBlockingQueue<>(100);
    private static final BlockingQueue<String> queueB = new ArrayBlockingQueue<>(100);
    private static final BlockingQueue<String> queueC = new ArrayBlockingQueue<>(100);

    private static volatile int maxACount = -1;
    private static volatile int maxBCount = -1;
    private static volatile int maxCCount = -1;
    private static volatile String bestAString = "";
    private static volatile String bestBString = "";
    private static volatile String bestCString = "";

    public static void main(String[] args) throws InterruptedException {
        int totalTexts = 10_000;

        Thread generator = new Thread(() -> {
            for (int i = 0; i < totalTexts; i++) {
                String text = generateText("abc", 100_000);
                try {
                    queueA.put(text);
                    queueB.put(text);
                    queueC.put(text);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });

        Thread analyzerA = new Thread(() -> {
            try {
                for (int i = 0; i < totalTexts; i++) {
                    String text = queueA.take();
                    int count = countChar(text, 'a');
                    if (count > maxACount) {
                        maxACount = count;
                        bestAString = text;
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        Thread analyzerB = new Thread(() -> {
            try {
                for (int i = 0; i < totalTexts; i++) {
                    String text = queueB.take();
                    int count = countChar(text, 'b');
                    if (count > maxBCount) {
                        maxBCount = count;
                        bestBString = text;
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        Thread analyzerC = new Thread(() -> {
            try {
                for (int i = 0; i < totalTexts; i++) {
                    String text = queueC.take();
                    int count = countChar(text, 'c');
                    if (count > maxCCount) {
                        maxCCount = count;
                        bestCString = text;
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        generator.start();
        analyzerA.start();
        analyzerB.start();
        analyzerC.start();

        generator.join();
        analyzerA.join();
        analyzerB.join();
        analyzerC.join();

        System.out.println("Максимум 'a': " + maxACount);
        System.out.println("Максимум 'b': " + maxBCount);
        System.out.println("Максимум 'c': " + maxCCount);
    }

    public static String generateText(String letters, int length) {
        Random random = new Random();
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < length; i++) {
            text.append(letters.charAt(random.nextInt(letters.length())));
        }
        return text.toString();
    }
    
    public static int countChar(String text, char ch) {
        int count = 0;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == ch) {
                count++;
            }
        }
        return count;
    }
}