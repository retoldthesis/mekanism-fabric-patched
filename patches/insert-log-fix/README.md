# insert-log-fix
Spurious `Stack size changed by a different amount (N) than requested (0)` ERROR flood (stack trace every tick, tens of thousands of lines) from an Electrolytic Separator draining gas into a gas tank item. Cause: ported call sites compare `Storage.insert(...)` (Fabric: returns amount inserted) against 0 (Forge: remainder). Transfers worked; only the log was wrong. `Patch.java` (ASM) replaces the `0` with the inserted amount in `ChemicalInventorySlot.drainChemicalTank` and `PacketDropperUse`.
```
javac -cp asm-9.6.jar Patch.java && java -cp .:asm-9.6.jar Patch in.jar out.jar
```
