# Dedicated server crash on crafting (NoClassDefFoundError: class_1132)

`MekanismClient.tryGetSingleplayerServer()` returned `IntegratedServer` (`class_1132`), a client-only class.
`RecipeUpgradeData` and `ItemRecipeData` call it, so on a dedicated server the verifier tried to load
`class_1132` the first time one of those classes was used (for example crafting with a Mekanism item in an
AE2 crafting terminal) and the whole server went down with `ClassNotFoundException: net.minecraft.class_1132`.

The patch changes the return type of that method and its two call sites to `net.minecraft.server.MinecraftServer`.
Nothing else changes, the client still returns the integrated server.

Run with ASM 9.6: `java -cp asm-9.6.jar:. PatchServerClass in.jar out.jar`
