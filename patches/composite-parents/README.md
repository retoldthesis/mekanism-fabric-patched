# composite-parents
Factories (and every `mekanism:composite` model) had a blank/missing inventory icon with ModernFix `dynamic_resources` on: the composite's child models never got their parents resolved and baked to zero quads. `Patch.java` (ASM) resolves each child's parents right before baking in `CompositeGeometry.bake`.
```
javac -cp asm-9.6.jar Patch.java && java -cp .:asm-9.6.jar Patch in.jar out.jar
```
