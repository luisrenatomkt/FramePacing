package com.framepacing.pacing;

import net.minecraft.client.Minecraft;
import org.apache.logging.log4j.LogManager;
import org.lwjgl.opengl.Display;

/** Ponto de entrada chamado pelo bytecode transformado. Só na thread de render. */
public final class FramePacingHooks {

    private static final FramePacer PACER = new FramePacer();
    private static boolean disabled;

    private FramePacingHooks() {
    }

    public static void sync(int fps) {
        if (!disabled && fps > 0) {
            try {
                // Com VSync ligado, o comportamento original é preservado.
                if (!Minecraft.getMinecraft().gameSettings.enableVsync) {
                    PACER.sync(fps);
                    return;
                }
                PACER.reset();
            } catch (RuntimeException e) {
                disable(e);
            } catch (LinkageError e) {
                disable(e);
            }
        }
        Display.sync(fps);
    }

    private static void disable(Throwable cause) {
        disabled = true;
        LogManager.getLogger("FramePacing").error("Desativado; usando o limitador original.", cause);
    }
}
