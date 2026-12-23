import org.objectweb.asm.*;
import java.io.*;
import java.util.*;
import java.util.zip.*;

/** Fabric Storage.insert returns the amount INSERTED, Forge insert returns the REMAINDER. A few ported call sites
 *  still did logMismatchedStackSize(storage.insert(res, amt, tx), 0) -> logged an ERROR (with a stack trace) every tick
 *  a transfer succeeded. Compare against the inserted amount instead of 0. */
public class Patch {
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
                    int lastLload = -1, insertLload = -1; boolean afterInsert = false;
                    public void visitVarInsn(int op, int v) { afterInsert = false; if (op == Opcodes.LLOAD) lastLload = v; super.visitVarInsn(op, v); }
                    public void visitMethodInsn(int op, String owner, String name, String desc, boolean itf) {
                        afterInsert = op == Opcodes.INVOKEINTERFACE && name.equals("insert")
                            && owner.equals("net/fabricmc/fabric/api/transfer/v1/storage/Storage")
                            && desc.equals("(Ljava/lang/Object;JLnet/fabricmc/fabric/api/transfer/v1/transaction/TransactionContext;)J");
                        if (afterInsert) insertLload = lastLload;
                        super.visitMethodInsn(op, owner, name, desc, itf);
                    }
                    public void visitInsn(int op) {
                        if (op == Opcodes.LCONST_0 && afterInsert && insertLload >= 0 && n0.endsWith("ChemicalInventorySlot.class") && n.equals("drainChemicalTank")) {
                            hit[0] = true; replaced++; System.out.println("  " + n0 + " " + n + " lload " + insertLload);
                            afterInsert = false; super.visitVarInsn(Opcodes.LLOAD, insertLload); return;
                        }
                        afterInsert = false; super.visitInsn(op);
                    }
                    public void visitJumpInsn(int op, Label l) { afterInsert = false; super.visitJumpInsn(op, l); }
                    public void visitFieldInsn(int op, String o, String n2, String d2) { afterInsert = false; super.visitFieldInsn(op, o, n2, d2); }
                };
            }
        }, 0);
        return hit[0] ? cw.toByteArray() : b;
    }
}
