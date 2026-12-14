package com.framepacing.pacing;

/**
 * Calcula o prazo de cada quadro sobre uma grade de tempo fixa, o que evita
 * acumular erro. Sem dependências de Minecraft, para poder ser testado.
 */
final class FrameScheduler {

    private static final long MAX_TOLERANCE_NS = 1000000L;

    private int fps;
    private long interval;
    private long deadline;

    /** Próximo quadro volta a ser a origem da grade. */
    void reset() {
        fps = 0;
    }

    /**
     * @param now        System.nanoTime() atual
     * @param targetFps  limite escolhido pelo jogador (maior que zero)
     * @return instante até o qual esperar
     */
    long nextDeadline(long now, int targetFps) {
        if (targetFps != fps) {
            fps = targetFps;
            interval = 1000000000L / targetFps;
            deadline = now;
            return deadline;
        }
        deadline += interval;
        long lateness = now - deadline;
        // Atraso pequeno: mantém a grade. Atraso grande (stutter, pausa): recomeça
        // daqui, sem disparar uma rajada de quadros curtos para "compensar".
        if (lateness > Math.min(interval / 8, MAX_TOLERANCE_NS)) {
            deadline = now;
        } else if (-lateness > interval) {
            deadline = now + interval;
        }
        return deadline;
    }
}
