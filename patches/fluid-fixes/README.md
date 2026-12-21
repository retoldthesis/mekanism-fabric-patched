# fluid-fixes

Two ASM patches, run over the port jar.

**PatchHolders**: `Registry.createIntrusiveHolder` (`method_40269`) throws on a frozen registry. The port called it for tag checks in `FluidStackIngredientCreator$TaggedFluidStackIngredient.testType`, `OredictionificatorFilter` and the JEI `ChemicalStackHelper`. Pumping water into an Electrolytic Separator on a dedicated server hit it and crashed the server. Now they call `Registry.getEntry` (`wrapAsHolder`) instead.

**PatchTankCapacity**: the port passes Fabric amounts (81000 per bucket) straight through, and the tank tiers/pump already use that scale, but the tanks of six machines still had the Forge mB number (24000, 10000). A bucket (81000) could never fit, so you couldn't empty one into the Electrolytic Separator, and the Fluidic Plenisher (needs 81000 per block) could never place anything. Capacities of Electrolytic Separator, Fluidic Plenisher, Rotary Condensentrator, Chemical Washer, PRC and Nutritional Liquifier are multiplied by 81.

Not changed: recipe fluid amounts are still mB numbers, so those machines use very little fluid.
