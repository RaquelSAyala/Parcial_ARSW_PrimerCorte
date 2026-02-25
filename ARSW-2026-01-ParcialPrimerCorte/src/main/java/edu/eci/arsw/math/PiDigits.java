package main.java.edu.eci.arsw.math;

import java.io.BufferedReader;
import java.io.InputStreamReader;
public class PiDigits {
    private static int DigitsPerSum = 8;
    private static double Epsilon = 1e-17;


    public static byte[] getDigits(int start, int count, int N) {
        if (N <= 0) {
            throw new RuntimeException("Invalid Interval");
        }
        PiDigitThread[] threads = new PiDigitThread[N];
        int block = count / N;
        int remainder = count % N;
        int currentStart = start;
        for (int i = 0; i < N; i++) {
            int size = block + (i == N - 1 ? remainder : 0);
            threads[i] = new PiDigitThread(i, currentStart, size);
            currentStart += size;
        }
        // ---------- THREAD DE CONTROL DE PAUSA ----------
        Thread monitor = new Thread(() -> {
            try {
                while (true) {
                    Thread.sleep(5000);
                    System.out.println("\n--- PAUSA AUTOMÁTICA ---");
                    for (PiDigitThread t : threads) {
                        System.out.println("Hilo " + t.getId() +
                                " procesó " + t.getProcessed() + " dígitos");
                    }
                    System.out.println("Presione ENTER para continuar...");
                    BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
                    br.readLine();
                    PiDigitThread.resumeThreads();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        monitor.setDaemon(true);
        monitor.start();
        // ---------- INICIAR HILOS ----------
        for (int i = 0; i < N; i++) {
            threads[i].start();
        }
        // ---------- JOIN ----------
        for (int i = 0; i < N; i++) {
            try {
                threads[i].join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        byte[] result = new byte[count];
        int index = 0;
        for (int i = 0; i < N; i++) {
            byte[] partial = threads[i].getResult();
            System.arraycopy(partial, 0, result, index, partial.length);
            index += partial.length;
        }
        return result;
    }

    public static byte[] getDigits(int start, int count) {
        byte[] digits = new byte[count];
        double sum = 0;
        for (int i = 0; i < count; i++) {
            if (i % DigitsPerSum == 0) {
                sum = 4 * sum(1, start)
                        - 2 * sum(4, start)
                        - sum(5, start)
                        - sum(6, start);
                start += DigitsPerSum;
            }
            sum = 16 * (sum - Math.floor(sum));
            digits[i] = (byte) sum;

            PiDigitThread.checkPause();
        }
        return digits;
    }
    private static double sum(int m, int n) {
        double sum = 0;
        int d = m;
        int power = n;
        while (true) {
            double term;
            if (power > 0) {
                term = (double) hexExponentModulo(power, d) / d;
            } else {
                term = Math.pow(16, power) / d;
                if (term < Epsilon) break;
            }
            sum += term;
            power--;
            d += 8;
        }
        return sum;
    }
    private static int hexExponentModulo(int p, int m) {
        int power = 1;
        while (power * 2 <= p) power *= 2;
        int result = 1;
        while (power > 0) {
            if (p >= power) {
                result *= 16;
                result %= m;
                p -= power;
            }
            power /= 2;
            if (power > 0) {
                result *= result;
                result %= m;
            }
        }
        return result;
    }
}