import org.objectweb.asm.*;
import java.io.*;
import java.util.*;
import java.util.zip.*;
public class Patch5 implements Opcodes {
    public static void main(String[] a) throws Exception {
        try (ZipFile in = new ZipFile(a[0]); ZipOutputStream out = new ZipOutputStream(new FileOutputStream(a[1]))) {
            for (Enumeration<? extends ZipEntry> e = in.entries(); e.hasMoreElements();) {
                ZipEntry ze = e.nextElement();
                byte[] d = in.getInputStream(ze).readAllBytes();
                String n = ze.getName();
                if (n.equals("mekanism/client/render/MekanismRenderer.class")) d = patch(d);
                if (n.equals("mekanism/common/util/FluidTint.class")) d = new FileInputStream(a[2]).readAllBytes();
                ZipEntry ne = new ZipEntry(n); if (ze.getTime()!=-1) ne.setTime(ze.getTime());
                out.putNextEntry(ne); out.write(d); out.closeEntry();
            }
        }
    }
    static byte[] patch(byte[] b) {
        ClassReader cr = new ClassReader(b); ClassWriter cw = new ClassWriter(cr, 0);
        cr.accept(new ClassVisitor(ASM9, cw) {
            public MethodVisitor visitMethod(int acc, String n, String d, String s, String[] ex) {
                MethodVisitor mv = super.visitMethod(acc, n, d, s, ex);
                if (n.equals("getColorARGB") && d.equals("(Lmekanism/api/FluidStack;)I")) {
                    return new MethodVisitor(ASM9, mv) {
                        public void visitInsn(int op) {
                            if (op == IRETURN) {
                                super.visitVarInsn(ALOAD, 0);
                                super.visitMethodInsn(INVOKESTATIC, "mekanism/common/util/FluidTint", "fix", "(ILmekanism/api/FluidStack;)I", false);
                                System.out.println("patched getColorARGB");
                            }
                            super.visitInsn(op);
                        }
                        public void visitMaxs(int s, int l) { super.visitMaxs(Math.max(s, 3), l); }
                    };
                }
                if (n.equals("color") && d.equals("(Lnet/minecraft/class_332;Lmekanism/api/FluidStack;)V")) {
                    mv.visitCode();
                    Label end = new Label();
                    mv.visitVarInsn(ALOAD, 1);
                    mv.visitMethodInsn(INVOKEVIRTUAL, "mekanism/api/FluidStack", "isEmpty", "()Z", false);
                    mv.visitJumpInsn(IFNE, end);
                    mv.visitVarInsn(ALOAD, 0);
                    mv.visitVarInsn(ALOAD, 1);
                    mv.visitMethodInsn(INVOKESTATIC, "mekanism/client/render/MekanismRenderer", "getColorARGB", "(Lmekanism/api/FluidStack;)I", false);
                    mv.visitMethodInsn(INVOKESTATIC, "mekanism/client/render/MekanismRenderer", "color", "(Lnet/minecraft/class_332;I)V", false);
                    mv.visitLabel(end);
                    mv.visitFrame(F_SAME, 0, null, 0, null);
                    mv.visitInsn(RETURN);
                    mv.visitMaxs(3, 2);
                    mv.visitEnd();
                    System.out.println("rewrote color(FluidStack)");
                    return null;
                }
                return mv;
            }
        }, 0);
        return cw.toByteArray();
    }
}
