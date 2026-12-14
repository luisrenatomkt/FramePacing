package com.framepacing.pacing;

/** Teste sem bibliotecas: executado pelo workflow com Java 8. */
public final class FrameSchedulerTest {

    public static void main(String[] args) {
        int[] rates = {30, 60, 75, 120, 144, 165, 180, 240, 255, 280, 360, 500};
        for (int fps : rates) {
            long interval = 1000000000L / fps;
            FrameScheduler s = new FrameScheduler();
            long start = 5000L;
            check(s.nextDeadline(start, fps) == start, "primeiro quadro", fps);
            for (int i = 1; i <= 1000; i++) {
                long now = start + (i - 1) * interval + interval / 3;
                check(s.nextDeadline(now, fps) == start + i * interval, "grade sem deriva", fps);
            }
            long late = start + 2000 * interval;
            check(s.nextDeadline(late, fps) == late, "recuperacao de stutter", fps);
            check(s.nextDeadline(late + 1, fps) == late + interval, "sem rajada", fps);
            s.reset();
            check(s.nextDeadline(late + 2, fps) == late + 2, "reset", fps);
        }
        System.out.println("FrameScheduler: OK");
    }

    private static void check(boolean ok, String what, int fps) {
        if (!ok) {
            throw new AssertionError(what + " @ " + fps + " FPS");
        }
    }
}
