#!/usr/bin/env python3
"""Cardboard box fix: BlockCardboardBox.canReplace had the Fabric PlayerBlockBreakEvents.BEFORE result inverted,
so a box could never be unpacked. One byte: the conditional jump `ifne` (0x9a) becomes `ifeq` (0x99).

usage: cardboard_box_fix.py in.jar out.jar
"""
import sys, zipfile

PATTERN = bytes.fromhex("b9 00 c1 06 00 9a 00 05 04 ac 03 ac".replace(" ", ""))
NAME = "mekanism/common/block/BlockCardboardBox.class"

src, dst = sys.argv[1], sys.argv[2]
with zipfile.ZipFile(src) as zin, zipfile.ZipFile(dst, "w", zipfile.ZIP_DEFLATED) as zout:
    for item in zin.infolist():
        data = zin.read(item.filename)
        if item.filename == NAME:
            if data.count(PATTERN) != 1:
                sys.exit(f"pattern found {data.count(PATTERN)} times, expected 1 - wrong version?")
            i = data.index(PATTERN) + 5
            data = data[:i] + b"\x99" + data[i + 1:]
        zout.writestr(item, data)
print("patched", NAME)
