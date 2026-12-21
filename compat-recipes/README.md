# Mekanism compat recipes (AE2 + Farmer's Delight)

The Forge version of Mekanism ships crushing / enriching / sawing recipes for AE2 and Farmer's Delight blocks. The Fabric port dropped them. This is a data-only mod that puts 65 of them back: the recipes are the original ones, converted to Fabric (`fabric:load_conditions` instead of `forge:mod_loaded`, `c:` tags instead of `forge:`), so they only load when the other mod is installed.

Drop the jar into `mods/`. Needs Fabric API and the Mekanism port.
