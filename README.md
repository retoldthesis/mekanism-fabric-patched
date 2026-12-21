# Mekanism for Fabric 1.20.1 - patched

Somebody ported Mekanism to Fabric, which is honestly impressive. I run a big modpack on it, kept running into small things, and fixed them. Instead of keeping a jar named `final_FINAL_really2.jar` on my desktop, here it is with a changelog like a real adult project.

These are my own private reworks and fixes for my modpack, shared as-is in case they help someone else. No support, no promises, and I'm also sending the bugs I found upstream to the port's author so hopefully this repo becomes unnecessary.

**It is not my port.** All the hard work is [ErfinderLabyrinth's MekanismForFabric](https://github.com/ErfinderLabyrinth/MekanismForFabric-unofficial), which is built on [Aidan Brady's Mekanism](https://github.com/mekanism/Mekanism). Everything is MIT, credits in [NOTICE.md](NOTICE.md). Not affiliated with either of them. If something here breaks, don't bother them, bother me.

## What you get

- Works on Fabric Loader 0.16.14 (the original wants 0.18.3+).
- Cardboard boxes can be unpacked again. Yes, that was broken. Yes, I lost a flawless certus crystal to it.
- No more `outer transaction is already active` crash when you shift-click a bucket into a machine.
- A few mixin fixes for Sodium, scrolling and Tinkers' / Sophisticated Backpacks models. Full list in the [changelog](CHANGELOG.md).
- Bonus mod: `mekanism-compat-recipes` brings back the AE2 and Farmer's Delight recipes the port dropped.

## Install

1. Grab the jars from the [latest release](../../releases/latest).
2. Put `Mekanism-1.20.1-0.1.1.12-PATCHED.jar` in `mods/` **instead of** the original Mekanism jar. Don't run both.
3. Optional: put `mekanism-compat-recipes-*.jar` in `mods/` too.
4. Needs Fabric API and Cloth Config. Do this on the server and on every client.

## Does it work?

For my pack and my friends, yes. I tested it by playing, and some of the crash fixes only by reading bytecode and hoping, so if you find a bug please open an issue with the crash report attached. "It crashed" alone gets you a sad emoji and nothing else.

## Building / how the patches work

No fork of the port, no Gradle - the fixes are small scripts that patch the released jar:

- `patches/txfix` - rewrites the transaction calls (ASM)
- `patches/cardboard-box-fix` - the one-byte cardboard box fix
- `compat-recipes` - source of the data-only recipe mod

## License

MIT, same as Mekanism and the port. See [LICENSE](LICENSE).
