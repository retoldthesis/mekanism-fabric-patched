import org.objectweb.asm.*;
import java.io.*;
import java.util.*;
import java.util.zip.*;

/** With ModernFix dynamic resources, BlockModel.resolveParents is never run for the "children" of a mekanism:composite
 *  model, so their parents stay unresolved and they bake to ZERO quads: factories (and every composite model) have an
 *  invisible/missing inventory icon. Resolve each child's parents right before it is baked (idempotent). */
public class Patch {
    static int hits = 0;
    public static void main(String[] a) throws Exception {
        try (ZipFile in = new ZipFile(a[0]); ZipOutputStream out = new ZipOutputStream(new FileOutputStream(a[1]))) {
            for (Enumeration<? extends ZipEntry> e = in.entries(); e.hasMoreElements();) {
                ZipEntry ze = e.nextElement();
                byte[] data = in.getInputStream(ze).readAllBytes();
                if (ze.getName().equals("mekanism/client/model/composite/CompositeGeometry.class")) data = patch(data);
                ZipEntry ne = new ZipEntry(ze.getName());
                if (ze.getTime() != -1) ne.setTime(ze.getTime());
                out.putNextEntry(ne); out.write(data); out.closeEntry();
            }
        }
        System.out.println("hits=" + hits);
        if (hits != 1) throw new RuntimeException("expected exactly 1 hit");
    }
    static byte[] patch(byte[] b) {
        ClassReader cr = new ClassReader(b);
        ClassWriter cw = new ClassWriter(cr, ClassWriter.COMPUTE_MAXS);
        cr.accept(new ClassVisitor(Opcodes.ASM9, cw) {
            public MethodVisitor visitMethod(int acc, String n, String d, String s, String[] ex) {
                MethodVisitor mv = super.visitMethod(acc, n, d, s, ex);
                if (!n.equals("bake")) return mv;
                return new MethodVisitor(Opcodes.ASM9, mv) {
                    public void visitVarInsn(int op, int v) {
                        super.visitVarInsn(op, v);
                        if (op == Opcodes.ASTORE && v == 13 && hits == 0) {
                            hits++;
                            super.visitVarInsn(Opcodes.ALOAD, 13);
                            super.visitVarInsn(Opcodes.ALOAD, 3);
                            Handle meta = new Handle(Opcodes.H_INVOKESTATIC, "java/lang/invoke/LambdaMetafactory", "metafactory",
                                "(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite;", false);
                            super.visitInvokeDynamicInsn("apply", "(Lnet/minecraft/class_7775;)Ljava/util/function/Function;", meta,
                                Type.getMethodType("(Ljava/lang/Object;)Ljava/lang/Object;"),
                                new Handle(Opcodes.H_INVOKEINTERFACE, "net/minecraft/class_7775", "method_45872", "(Lnet/minecraft/class_2960;)Lnet/minecraft/class_1100;", true),
                                Type.getMethodType("(Lnet/minecraft/class_2960;)Lnet/minecraft/class_1100;"));
                            super.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "net/minecraft/class_793", "method_45785", "(Ljava/util/function/Function;)V", false);
                        }
                    }
                };
            }
        }, 0);
        return cw.toByteArray();
    }
}
