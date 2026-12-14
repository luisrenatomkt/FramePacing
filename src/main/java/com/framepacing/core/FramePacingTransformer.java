package com.framepacing.core;

import net.minecraft.launchwrapper.IClassTransformer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

/**
 * Troca, somente na classe Minecraft, a chamada Display.sync(int) por
 * FramePacingHooks.sync(int). A assinatura é idêntica, então a pilha e os
 * stack map frames não mudam. Display é da LWJGL e não é ofuscado.
 */
public class FramePacingTransformer implements IClassTransformer {

    private static final Logger LOG = LogManager.getLogger("FramePacing");
    private static final String HOOKS = "com/framepacing/pacing/FramePacingHooks";

    @Override
    public byte[] transform(String name, String transformedName, byte[] bytes) {
        if (bytes == null || !"net.minecraft.client.Minecraft".equals(transformedName)) {
            return bytes;
        }
        try {
            ClassNode node = new ClassNode();
            new ClassReader(bytes).accept(node, 0);

            int replaced = 0;
            for (Object m : node.methods) {
                for (AbstractInsnNode insn : ((MethodNode) m).instructions.toArray()) {
                    if (insn.getOpcode() != Opcodes.INVOKESTATIC) {
                        continue;
                    }
                    MethodInsnNode call = (MethodInsnNode) insn;
                    if ("org/lwjgl/opengl/Display".equals(call.owner)
                            && "sync".equals(call.name) && "(I)V".equals(call.desc)) {
                        call.owner = HOOKS;
                        replaced++;
                    }
                }
            }

            if (replaced == 0) {
                LOG.warn("Display.sync nao encontrado (outro mod alterou o loop). Nada foi modificado.");
                return bytes;
            }
            ClassWriter writer = new ClassWriter(0);
            node.accept(writer);
            LOG.info("Limitador de quadros substituido ({} chamada(s)).", replaced);
            return writer.toByteArray();
        } catch (Throwable t) {
            LOG.error("Falha na transformacao; mantendo o comportamento original.", t);
            return bytes;
        }
    }
}
