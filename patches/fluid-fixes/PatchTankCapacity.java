import org.objectweb.asm.*;
import java.io.*;
import java.util.*;
import java.util.zip.*;

public class PatchTankCapacity {
    static int replaced = 0;
    static final Set<String> T = new HashSet<>(Arrays.asList(
      "TileEntityPressurizedReactionChamber","TileEntityFluidicPlenisher","TileEntityRotaryCondensentrator",
      "TileEntityElectrolyticSeparator","TileEntityChemicalWasher","TileEntityNutritionalLiquifier"));
    public static void main(String[] a) throws Exception {
        try (ZipFile in = new ZipFile(a[0]); ZipOutputStream out = new ZipOutputStream(new FileOutputStream(a[1]))) {
            for (Enumeration<? extends ZipEntry> e = in.entries(); e.hasMoreElements();) {
                ZipEntry ze = e.nextElement();
                byte[] data = in.getInputStream(ze).readAllBytes();
                String n = ze.getName();
                if (n.startsWith("mekanism/common/tile/machine/") && n.endsWith(".class") && T.contains(n.substring(n.lastIndexOf('/')+1, n.length()-6))) data = patch(data, n);
                ZipEntry ne = new ZipEntry(n);
                if (ze.getTime() != -1) ne.setTime(ze.getTime());
                out.putNextEntry(ne); out.write(data); out.closeEntry();
            }
        }
        System.out.println("replaced=" + replaced);
    }
    static byte[] patch(byte[] b, String cn) {
        ClassReader cr = new ClassReader(b);
        ClassWriter cw = new ClassWriter(cr, 0);
        cr.accept(new ClassVisitor(Opcodes.ASM9, cw) {
            public MethodVisitor visitMethod(int acc, String n, String d, String s, String[] ex) {
                MethodVisitor mv = super.visitMethod(acc, n, d, s, ex);
                if (!n.equals("getInitialFluidTanks")) return mv;
                return new MethodVisitor(Opcodes.ASM9, mv) {
                    public void visitLdcInsn(Object v) {
                        if (v instanceof Long && ((Long) v == 10000L || (Long) v == 24000L)) {
                            replaced++; System.out.println("  " + cn + " " + v + " -> " + (Long) v * 81);
                            super.visitLdcInsn((Long) v * 81);
                        } else super.visitLdcInsn(v);
                    }
                };
            }
        }, 0);
        return cw.toByteArray();
    }
}
