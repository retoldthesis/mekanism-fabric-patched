# Transaction fix

Crash this fixes: `IllegalStateException: An outer transaction is already active on this thread`, e.g. when shift-clicking an item that holds fluid into a Mekanism machine's fluid slot.

The port calls `Transaction.openOuter()` in 241 places. If anything else on the same thread still has a transaction open, that throws. `Patch.java` (uses ASM 9.x) rewrites every one of those calls to `mekanism.common.util.TxFix.open()` and adds `TxFix` to the jar. `TxFix.open()` opens a *nested* transaction when one is already open, and a normal outer one otherwise. `Check.java` confirms no direct calls are left.

```
javac -cp <fabric-transfer-api.jar> -d cls TxFix.java
javac -cp asm-9.6.jar Patch.java Check.java
java -cp .:asm-9.6.jar Patch in.jar out.jar cls/mekanism/common/util/TxFix.class
java -cp .:asm-9.6.jar Check out.jar
```
