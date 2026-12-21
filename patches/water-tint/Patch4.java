import org.objectweb.asm.*;
import java.io.*;
import java.util.*;
import java.util.zip.*;
public class Patch4 {
    static int n=0;
    public static void main(String[] a) throws Exception {
        try (ZipFile in = new ZipFile(a[0]); ZipOutputStream out = new ZipOutputStream(new FileOutputStream(a[1]))) {
            for (Enumeration<? extends ZipEntry> e = in.entries(); e.hasMoreElements();) {
                ZipEntry ze = e.nextElement();
                byte[] d = in.getInputStream(ze).readAllBytes();
                if (ze.getName().endsWith(".class")) d = patch(d, ze.getName());
                ZipEntry ne = new ZipEntry(ze.getName()); if (ze.getTime()!=-1) ne.setTime(ze.getTime());
                out.putNextEntry(ne); out.write(d); out.closeEntry();
            }
            out.putNextEntry(new ZipEntry("mekanism/common/util/FluidTint.class")); out.write(new FileInputStream(a[2]).readAllBytes()); out.closeEntry();
        }
        System.out.println("replaced=" + n);
    }
    static byte[] patch(byte[] b, String nm) {
        ClassReader cr = new ClassReader(b); ClassWriter cw = new ClassWriter(cr, 0); boolean[] hit = {false};
        cr.accept(new ClassVisitor(Opcodes.ASM9, cw) {
            public MethodVisitor visitMethod(int acc, String n0, String d, String s, String[] ex) {
                return new MethodVisitor(Opcodes.ASM9, super.visitMethod(acc, n0, d, s, ex)) {
                    public void visitMethodInsn(int op, String owner, String name, String desc, boolean itf) {
                        if (op == Opcodes.INVOKEINTERFACE && owner.equals("net/fabricmc/fabric/api/client/render/fluid/v1/FluidRenderHandler") && name.equals("getFluidColor")) {
                            hit[0] = true; n++; System.out.println("  " + nm);
                            super.visitMethodInsn(Opcodes.INVOKESTATIC, "mekanism/common/util/FluidTint", "color",
                              "(L" + owner + ";" + desc.substring(1), false);
                        } else super.visitMethodInsn(op, owner, name, desc, itf);
                    }
                };
            }
        }, 0);
        return hit[0] ? cw.toByteArray() : b;
    }
}
