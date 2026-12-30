package link.e4mc.core;

import cpw.mods.fml.relauncher.IClassTransformer;
import org.spongepowered.asm.lib.ClassReader;
import org.spongepowered.asm.lib.ClassVisitor;
import org.spongepowered.asm.lib.ClassWriter;
import org.spongepowered.asm.lib.MethodVisitor;
import org.spongepowered.asm.lib.Opcodes;

@SuppressWarnings("unused")
public class GameTransformer implements IClassTransformer {

    private static final String INTEGRATED_SERVER = "net.minecraft.server.integrated.IntegratedServer";
    private static final String INTEGRATED_SERVER_OBF = "bjg";
    private static final String SERVER_ADDRESS = "net.minecraft.client.multiplayer.ServerAddress";
    private static final String SERVER_ADDRESS_OBF = "bdy";
    private static final String NATIVE_LIBRARY_LOADER = "dev.xhyrom.e4mc.shadow.io.netty.util.internal.NativeLibraryLoader";

    private static final String HOOKS = "link/e4mc/core/GameHooks";

    @Override
    public byte[] transform(String name, String transformedName, byte[] bytes) {
        if (name == null || bytes == null) {
            return bytes;
        }
        if (name.equals(INTEGRATED_SERVER)) {
            return transformIntegratedServer(bytes, false);
        }
        if (name.equals(INTEGRATED_SERVER_OBF)) {
            return transformIntegratedServer(bytes, true);
        }
        if (name.equals(SERVER_ADDRESS)) {
            return transformServerAddress(bytes, false);
        }
        if (name.equals(SERVER_ADDRESS_OBF)) {
            return transformServerAddress(bytes, true);
        }
        if (name.equals(NATIVE_LIBRARY_LOADER)) {
            return transformNativeLibraryLoader(bytes);
        }
        return bytes;
    }

    private static byte[] transformIntegratedServer(byte[] bytes, boolean obfuscated) {
        ClassReader reader = new ClassReader(bytes);
        ClassWriter writer = new ClassWriter(reader, ClassWriter.COMPUTE_MAXS);
        reader.accept(new ClassVisitor(Opcodes.ASM5, writer) {
            @Override
            public MethodVisitor visitMethod(int access, String name, String desc, String signature, String[] exceptions) {
                MethodVisitor mv = super.visitMethod(access, name, desc, signature, exceptions);

                if (obfuscated) {
                    if ("a".equals(name) && "(Laaj;Z)Ljava/lang/String;".equals(desc)) {
                        return new ShareToLanVisitor(mv);
                    }
                    if (("k".equals(name) || "n".equals(name)) && "()V".equals(desc)) {
                        return new CallAtStartVisitor(mv, "onIntegratedServerStop");
                    }
                } else {
                    if ("shareToLAN".equals(name) && "(Lnet/minecraft/world/EnumGameType;Z)Ljava/lang/String;".equals(desc)) {
                        return new ShareToLanVisitor(mv);
                    }
                    if (("stopServer".equals(name) || "initiateShutdown".equals(name)) && "()V".equals(desc)) {
                        return new CallAtStartVisitor(mv, "onIntegratedServerStop");
                    }
                }

                return mv;
            }
        }, 0);
        return writer.toByteArray();
    }

    private static byte[] transformServerAddress(byte[] bytes, boolean obfuscated) {
        ClassReader reader = new ClassReader(bytes);
        ClassWriter writer = new ClassWriter(reader, ClassWriter.COMPUTE_MAXS);
        reader.accept(new ClassVisitor(Opcodes.ASM5, writer) {
            @Override
            public MethodVisitor visitMethod(int access, String name, String desc, String signature, String[] exceptions) {
                MethodVisitor mv = super.visitMethod(access, name, desc, signature, exceptions);

                if (obfuscated) {
                    if ("a".equals(name) && "(Ljava/lang/String;)Lbdy;".equals(desc)) {
                        return new RewriteAddressVisitor(mv);
                    }
                } else if ("func_78860_a".equals(name) && "(Ljava/lang/String;)Lnet/minecraft/client/multiplayer/ServerAddress;".equals(desc)) {
                    return new RewriteAddressVisitor(mv);
                }

                return mv;
            }
        }, 0);
        return writer.toByteArray();
    }

    private static byte[] transformNativeLibraryLoader(byte[] bytes) {
        ClassReader reader = new ClassReader(bytes);
        ClassWriter writer = new ClassWriter(reader, ClassWriter.COMPUTE_MAXS);
        reader.accept(new ClassVisitor(Opcodes.ASM5, writer) {
            @Override
            public MethodVisitor visitMethod(int access, String name, String desc, String signature, String[] exceptions) {
                MethodVisitor mv = super.visitMethod(access, name, desc, signature, exceptions);

                if ("getResource".equals(name) && "(Ljava/lang/String;Ljava/lang/ClassLoader;)Ljava/net/URL;".equals(desc)) {
                    return new NativeResourceVisitor(mv);
                }

                return mv;
            }
        }, 0);
        return writer.toByteArray();
    }

    private static class ShareToLanVisitor extends MethodVisitor {
        public ShareToLanVisitor(MethodVisitor mv) {
            super(Opcodes.ASM5, mv);
        }

        @Override
        public void visitInsn(int opcode) {
            if (opcode == Opcodes.ARETURN) {
                super.visitInsn(Opcodes.DUP);
                super.visitMethodInsn(Opcodes.INVOKESTATIC, HOOKS, "onShareToLAN", "(Ljava/lang/String;)V", false);
            }
            super.visitInsn(opcode);
        }
    }

    private static class CallAtStartVisitor extends MethodVisitor {
        private final String methodName;

        public CallAtStartVisitor(MethodVisitor mv, String methodName) {
            super(Opcodes.ASM5, mv);
            this.methodName = methodName;
        }

        @Override
        public void visitCode() {
            super.visitCode();
            super.visitMethodInsn(Opcodes.INVOKESTATIC, HOOKS, methodName, "()V", false);
        }
    }

    private static class RewriteAddressVisitor extends MethodVisitor {
        public RewriteAddressVisitor(MethodVisitor mv) {
            super(Opcodes.ASM5, mv);
        }

        @Override
        public void visitCode() {
            super.visitCode();
            super.visitVarInsn(Opcodes.ALOAD, 0);
            super.visitMethodInsn(
                    Opcodes.INVOKESTATIC,
                    HOOKS,
                    "rewriteServerAddress",
                    "(Ljava/lang/String;)Ljava/lang/String;",
                    false
            );
            super.visitVarInsn(Opcodes.ASTORE, 0);
        }
    }

    private static class NativeResourceVisitor extends MethodVisitor {
        public NativeResourceVisitor(MethodVisitor mv) {
            super(Opcodes.ASM5, mv);
        }

        @Override
        public void visitInsn(int opcode) {
            if (opcode == Opcodes.ARETURN) {
                super.visitVarInsn(Opcodes.ALOAD, 0);
                super.visitVarInsn(Opcodes.ALOAD, 1);
                super.visitMethodInsn(
                        Opcodes.INVOKESTATIC,
                        HOOKS,
                        "fixNativeLibraryResource",
                        "(Ljava/net/URL;Ljava/lang/String;Ljava/lang/ClassLoader;)Ljava/net/URL;",
                        false
                );
            }
            super.visitInsn(opcode);
        }
    }
}
