import org.objectweb.asm.*;
import java.io.*;
import java.util.*;
import java.util.zip.*;

public class PatchHolders {
    static int replaced = 0;
    public static void main(String[] a) throws Exception {
        try (ZipFile in = new ZipFile(a[0]); ZipOutputStream out = new ZipOutputStream(new FileOutputStream(a[1]))) {
            for (Enumeration<? extends ZipEntry> e = in.entries(); e.hasMoreElements();) {
                ZipEntry ze = e.nextElement();
                byte[] data = in.getInputStream(ze).readAllBytes();
                if (ze.getName().endsWith(".class")) data = patch(data, ze.getName());
                ZipEntry ne = new ZipEntry(ze.getName());
                if (ze.getTime() != -1) ne.setTime(ze.getTime());
                out.putNextEntry(ne); out.write(data); out.closeEntry();
            }
        }
        System.out.println("replaced=" + replaced);
    }
    static byte[] patch(byte[] b, String n0) {
        ClassReader cr = new ClassReader(b);
        ClassWriter cw = new ClassWriter(cr, 0);
        final boolean[] hit = {false};
        cr.accept(new ClassVisitor(Opcodes.ASM9, cw) {
            public MethodVisitor visitMethod(int acc, String n, String d, String s, String[] ex) {
                return new MethodVisitor(Opcodes.ASM9, super.visitMethod(acc, n, d, s, ex)) {
                    public void visitMethodInsn(int op, String owner, String name, String desc, boolean itf) {
                        if (op == Opcodes.INVOKEINTERFACE && name.equals("method_40269") && desc.equals("(Ljava/lang/Object;)Lnet/minecraft/class_6880$class_6883;")) {
                            hit[0] = true; replaced++; System.out.println("  " + n0);
                            super.visitMethodInsn(op, owner, "method_47983", "(Ljava/lang/Object;)Lnet/minecraft/class_6880;", itf);
                        } else super.visitMethodInsn(op, owner, name, desc, itf);
                    }
                };
            }
        }, 0);
        return hit[0] ? cw.toByteArray() : b;
    }
}
