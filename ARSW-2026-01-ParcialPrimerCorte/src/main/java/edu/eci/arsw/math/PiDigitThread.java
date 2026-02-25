package main.java.edu.eci.arsw.math;



public class PiDigitThread extends Thread {

    private int start;

    private int count;

    private byte[] result;

    private int threadId;

    private static volatile boolean paused = false;

    private static final Object pauseLock = new Object();

    private long processed = 0;

    public PiDigitThread(int threadId, int start, int count) {

        this.threadId = threadId;

        this.start = start;

        this.count = count;

        this.result = new byte[count];

    }

    public byte[] getResult() {

        return result;

    }

    public long getProcessed() {

        return processed;

    }

    @Override

    public void run() {

        result = PiDigits.getDigits(start, count);

        processed = count;

    }

    // ---------- PAUSE CONTROL ----------

    public static void requestPause() {

        paused = true;

    }

    public static void resumeThreads() {

        synchronized (pauseLock) {

            paused = false;

            pauseLock.notifyAll();

        }

    }

    public static void checkPause() {

        if (paused) {

            synchronized (pauseLock) {

                try {

                    pauseLock.wait();

                } catch (InterruptedException e) {

                    e.printStackTrace();

                }

            }

        }

    }

}