#!/bin/bash
set -e
cd /home/claude/game/rom
export PATH=$PATH:/home/claude/game/cc65/bin
export OUT=${OUT:-mazmorra.sfc}
python3 gen.py >/dev/null
ca65 $DEFS -o game.o game.s -l game.lst
ld65 -C snes.cfg -o $OUT game.o -m game.map
python3 - <<'P'
import os
out=os.environ['OUT']
d=bytearray(open(out,'rb').read())
assert len(d)==262144,len(d)
d[0x7FDC:0x7FE0]=bytes([0xFF,0xFF,0,0])
s=sum(d)&0xFFFF
c=s^0xFFFF
d[0x7FDC:0x7FE0]=bytes([c&255,c>>8,s&255,s>>8])
open(out,'wb').write(d)
print("ok",len(d))
P
