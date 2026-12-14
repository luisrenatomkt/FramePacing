package com.framepacing.pacing;

/** Espera híbrida: dorme enquanto é seguro e cede a CPU no trecho final. */
final class FramePacer {

    private static final long MIN_MARGIN_NS = 1000000L;
    private static final long MAX_MARGIN_NS = 4000000L;

    private final FrameScheduler scheduler = new FrameScheduler();
    /** Estimativa de quanto um sleep(1) realmente demora nesta máquina. */
    private long sleepCost = 1500000L;

    FramePacer() {
        requestHighResolutionTimer();
    }

    void reset() {
        scheduler.reset();
    }

    void sync(int fps) {
        long now = System.nanoTime();
        long deadline = scheduler.nextDeadline(now, fps);

        while (deadline - now > sleepCost) {
            try {
                Thread.sleep(1L);
            } catch (InterruptedException ignored) {
                // Mesmo comportamento do limitador original da LWJGL.
            }
            long after = System.nanoTime();
            long cost = after - now;
            // Sobe na hora, desce devagar; o teto limita o custo de CPU.
            sleepCost = cost > sleepCost ? cost : sleepCost - (sleepCost - cost) / 64;
            sleepCost = Math.max(MIN_MARGIN_NS, Math.min(MAX_MARGIN_NS, sleepCost));
            now = after;
        }

        while (deadline - System.nanoTime() > 0L) {
            Thread.yield();
        }
    }

    /**
     * No Windows, uma thread adormecida para sempre mantém o temporizador em alta
     * resolução. A LWJGL faz o mesmo dentro de Display.sync, que deixa de ser
     * chamado quando o FramePacing assume.
     */
    private static void requestHighResolutionTimer() {
        if (!System.getProperty("os.name", "").startsWith("Windows")) {
            return;
        }
        Thread timer = new Thread("FramePacing Timer") {
            @Override
            public void run() {
                try {
                    Thread.sleep(Long.MAX_VALUE);
                } catch (InterruptedException ignored) {
                    // encerrando
                }
            }
        };
        timer.setDaemon(true);
        timer.start();
    }
}
