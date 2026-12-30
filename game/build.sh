#!/bin/bash
set -e
cd /home/claude/game/rom
export PATH=$PATH:/home/claude/game/cc65/bin
python3 gen.py >/dev/null
ca65 -o game.o game.s -l game.lst
ld65 -C snes.cfg -o mazmorra.sfc game.o -m game.map
python3 - <<'P'
d=bytearray(open('mazmorra.sfc','rb').read())
assert len(d)==32768,len(d)
d[0x7FDC:0x7FE0]=bytes([0xFF,0xFF,0,0])
s=sum(d)&0xFFFF
c=s^0xFFFF
d[0x7FDC:0x7FE0]=bytes([c&255,c>>8,s&255,s>>8])
open('mazmorra.sfc','wb').write(d)
print("ok",len(d))
P
