import org.objectweb.asm.*;
import java.util.*;
import java.util.zip.*;
public class Check {
    public static void main(String[] a) throws Exception {
        int left = 0, via = 0;
        try (ZipFile z = new ZipFile(a[0])) {
            for (Enumeration<? extends ZipEntry> e = z.entries(); e.hasMoreElements();) {
                ZipEntry ze = e.nextElement();
                if (!ze.getName().endsWith(".class") || ze.getName().equals("mekanism/common/util/TxFix.class")) continue;
                String n = ze.getName();
                new ClassReader(z.getInputStream(ze).readAllBytes()).accept(new ClassVisitor(Opcodes.ASM9) {
                    public MethodVisitor visitMethod(int acc, String nm, String d, String s, String[] ex) {
                        return new MethodVisitor(Opcodes.ASM9) {
                            public void visitMethodInsn(int op, String o, String name, String desc, boolean itf) {
                                if (name.equals("openOuter") && o.endsWith("Transaction")) System.out.println("LEFT in " + n);
                            }
                        };
                    }
                }, 0);
            }
        }
        System.out.println("check done");
    }
}
