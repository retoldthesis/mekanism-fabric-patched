import org.objectweb.asm.*;
import java.io.*;
import java.util.*;
import java.util.zip.*;

public class Patch {
    static int replaced = 0, classes = 0;
    public static void main(String[] a) throws Exception {
        try (ZipFile in = new ZipFile(a[0]); ZipOutputStream out = new ZipOutputStream(new FileOutputStream(a[1]))) {
            for (Enumeration<? extends ZipEntry> e = in.entries(); e.hasMoreElements();) {
                ZipEntry ze = e.nextElement();
                byte[] data = in.getInputStream(ze).readAllBytes();
                if (ze.getName().endsWith(".class")) data = patch(data);
                ZipEntry ne = new ZipEntry(ze.getName());
                if (ze.getTime() != -1) ne.setTime(ze.getTime());
                out.putNextEntry(ne); out.write(data); out.closeEntry();
            }
            byte[] helper = new FileInputStream(a[2]).readAllBytes();
            out.putNextEntry(new ZipEntry("mekanism/common/util/TxFix.class")); out.write(helper); out.closeEntry();
        }
        System.out.println("classes touched=" + classes + " call sites replaced=" + replaced);
    }
    static byte[] patch(byte[] b) {
        ClassReader cr = new ClassReader(b);
        ClassWriter cw = new ClassWriter(cr, 0);
        final boolean[] hit = {false};
        cr.accept(new ClassVisitor(Opcodes.ASM9, cw) {
            public MethodVisitor visitMethod(int acc, String n, String d, String s, String[] ex) {
                return new MethodVisitor(Opcodes.ASM9, super.visitMethod(acc, n, d, s, ex)) {
                    public void visitMethodInsn(int op, String owner, String name, String desc, boolean itf) {
                        if (op == Opcodes.INVOKESTATIC && owner.equals("net/fabricmc/fabric/api/transfer/v1/transaction/Transaction") && name.equals("openOuter")) {
                            hit[0] = true; replaced++;
                            super.visitMethodInsn(Opcodes.INVOKESTATIC, "mekanism/common/util/TxFix", "open", desc, false);
                        } else super.visitMethodInsn(op, owner, name, desc, itf);
                    }
                };
            }
        }, 0);
        if (hit[0]) { classes++; return cw.toByteArray(); }
        return b;
    }
}
