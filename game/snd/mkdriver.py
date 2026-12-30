chan=[(0,'arp'),(1,'mel'),(2,'bass')]
src=[]
A=src.append
A('''.memorymap
defaultslot 0
slotsize $10000
slot 0 $0000
.endme
.rombankmap
bankstotal 1
banksize $10000
banks 1
.endro
.define lastcmd $00
.define musdiv $01
.define kofm $02
.define konm $03
.define nonm $04
.define tpl $05
.define tph $06
.define t0 $07
.define t1 $08
.define vb $09
.define mw0 $0A
.define mw1 $0B
.define mw2 $0C
.define mp0l $10
.define mp0h $11
.define mp1l $12
.define mp1h $13
.define mp2l $14
.define mp2h $15
.define sw $20
.define sl $26
.define sh $2C
.define cnt $32

.org $0200
.incbin "dir.bin"
.org $0300
.incbin "brr.bin"
.org $0600
reset:
  mov x,#$ef
  mov sp,x
  mov a,#0
  mov x,#$ef
clrzp:
  mov $00+x,a
  dec x
  bne clrzp
  mov $00,a
  mov $f2,#$6c
  mov $f3,#$e0
''')
def dsp(reg,val): A(f'  mov $f2,#${reg:02x}\n  mov $f3,#${val:02x}')
for v in range(8):
    b=v*16
    for r in (0,1,2,3,5,6,7): dsp(b+r,0)
    dsp(b+4,0)
dsp(0x0C,0x50);dsp(0x1C,0x50)
dsp(0x2C,0x24);dsp(0x3C,0x24)
dsp(0x0D,0x48)
for i in range(8): dsp(0x0F+0x10*i,0x7F if i==0 else 0)
dsp(0x5D,0x02)
dsp(0x6D,0xC0)
dsp(0x7D,0x03)
dsp(0x4D,0x07)
dsp(0x3D,0x00)
dsp(0x2D,0x00)
dsp(0x5C,0x00)
dsp(0x4C,0x00)
A('''
  ; clear the echo buffer $C000-$D7FF
  mov a,#0
  mov y,#0
  mov tpl,y
  mov x,#$c0
clrecho:
  mov tph,x
  mov y,#0
clrpage:
  mov [tpl]+y,a
  inc y
  bne clrpage
  inc x
  cmp x,#$d8
  bne clrecho
''')
# music voices setup: pad, melody, bass volumes + adsr
setup=[(0,0x1C,0x1C,8,5,5,12),(1,0x26,0x1E,9,5,5,13),(2,0x30,0x30,8,5,6,10)]
for (v,vl,vr,a,d,s,r) in setup:
    b=v*16
    dsp(b+0,vl);dsp(b+1,vr);dsp(b+5,0x80|(d<<4)|a);dsp(b+6,(s<<5)|r);dsp(b+4,0)
for v in range(3,8):
    pass
A('''
  mov a,$f4
  mov lastcmd,a
  mov musdiv,#1
  mov mw0,#1
  mov mw1,#1
  mov mw2,#1
  mov a,#<mus_arp
  mov mp0l,a
  mov a,#>mus_arp
  mov mp0h,a
  mov a,#<mus_mel
  mov mp1l,a
  mov a,#>mus_mel
  mov mp1h,a
  mov a,#<mus_bass
  mov mp2l,a
  mov a,#>mus_bass
  mov mp2h,a
  mov $fa,#250
  mov $f1,#$01
  mov $f2,#$6c
  mov $f3,#$00
main:
  mov a,$fd
  beq nocmd
  call !tick
nocmd:
  mov a,$f4
  cmp a,lastcmd
  beq main
  mov lastcmd,a
  and a,#$7f
  beq main
  call !startsfx
  bra main

dspw:
  mov $f2,y
  mov $f3,a
  ret

tick:
  mov kofm,#0
  mov konm,#0
  call !sfxtick
  dec musdiv
  beq +
  jmp !tickend
+:
  mov musdiv,#14
''')
for i,(v,nm) in enumerate(chan):
    A(f'''  dec mw{v}
  bne mdone{v}
mfetch{v}:
  mov y,#0
  mov a,[mp{v}l]+y
  cmp a,#$ff
  bne mplay{v}
  mov a,#<mus_{nm}
  mov mp{v}l,a
  mov a,#>mus_{nm}
  mov mp{v}h,a
  bra mfetch{v}
mplay{v}:
  mov t0,a
  incw mp{v}l
  mov a,[mp{v}l]+y
  mov mw{v},a
  incw mp{v}l
  mov a,t0
  beq mrest{v}
  asl a
  mov x,a
  mov a,!pitchtab+x
  mov t0,a
  mov a,!pitchtab+1+x
  mov t1,a
  mov y,#{v*16+2}
  mov a,t0
  call !dspw
  mov y,#{v*16+3}
  mov a,t1
  call !dspw
  mov a,konm
  or a,#{1<<v}
  mov konm,a
  bra mdone{v}
mrest{v}:
  mov a,kofm
  or a,#{1<<v}
  mov kofm,a
mdone{v}:
''')
A('''tickend:
  mov y,#$5c
  mov a,kofm
  call !dspw
  mov y,#$4c
  mov a,konm
  call !dspw
  ret

; A = sfx id (1..15)
startsfx:
  dec a
  asl a
  mov x,a
  mov a,!sfxtab+x
  mov tpl,a
  mov a,!sfxtab+1+x
  mov tph,a
  mov y,#0
  mov a,[tpl]+y
  mov t0,a            ; voice
  inc y
  mov a,[tpl]+y
  mov t1,a            ; srcn or $ff = noise
  ; voice base register
  mov a,t0
  asl a
  asl a
  asl a
  asl a
  mov vb,a
  ; slot index = voice-3
  mov a,t0
  setc
  sbc a,#3
  mov x,a
  ; bit mask for voice
  mov a,t0
  mov y,a
  mov a,!bits+y
  mov cnt,a
  ; NON register
  mov a,t1
  cmp a,#$ff
  bne tonevoice
  mov a,nonm
  or a,cnt
  mov nonm,a
  mov a,#0
  bra setsrc
tonevoice:
  mov a,cnt
  eor a,#$ff
  and a,nonm
  mov nonm,a
  mov a,t1
setsrc:
  mov t1,a
  mov y,#$3d
  mov a,nonm
  call !dspw
  mov a,vb
  or a,#4
  mov y,a
  mov a,t1
  call !dspw
  ; adsr1, adsr2, volL, volR  (bytes 2..5 of the def)
  mov y,#2
  mov a,[tpl]+y
  mov t1,a
  mov a,vb
  or a,#5
  mov y,a
  mov a,t1
  call !dspw
  mov y,#3
  mov a,[tpl]+y
  mov t1,a
  mov a,vb
  or a,#6
  mov y,a
  mov a,t1
  call !dspw
  mov y,#4
  mov a,[tpl]+y
  mov t1,a
  mov a,vb
  mov y,a
  mov a,t1
  call !dspw
  mov y,#5
  mov a,[tpl]+y
  mov t1,a
  mov a,vb
  or a,#1
  mov y,a
  mov a,t1
  call !dspw
  ; kill whatever this voice was playing, steps start next tick
  mov a,tpl
  clrc
  adc a,#6
  mov sl+x,a
  mov a,tph
  adc a,#0
  mov sh+x,a
  mov a,#1
  mov sw+x,a
  ret

sfxtick:
  mov x,#0
sfxloop:
  mov a,sw+x
  bne +
  jmp !sfxnext
+:
  dec a
  mov sw+x,a
  beq +
  jmp !sfxnext
+:
  mov a,sl+x
  mov tpl,a
  mov a,sh+x
  mov tph,a
  mov y,#0
  mov a,[tpl]+y
  cmp a,#$ff
  bne sfxstep
  ; end of sfx: key off this voice
  mov a,x
  clrc
  adc a,#3
  mov y,a
  mov a,!bits+y
  or a,kofm
  mov kofm,a
  bra sfxnext
sfxstep:
  mov t0,a            ; pitch lo (or noise rate)
  inc y
  mov a,[tpl]+y
  mov t1,a            ; pitch hi
  inc y
  mov a,[tpl]+y
  mov sw+x,a          ; duration
  inc y
  mov a,[tpl]+y
  mov cnt,a           ; kon flag
  ; advance pointer by 4
  mov a,tpl
  clrc
  adc a,#4
  mov sl+x,a
  mov a,tph
  adc a,#0
  mov sh+x,a
  ; voice number -> y
  mov a,x
  clrc
  adc a,#3
  mov y,a
  mov vb,a
  ; noise or tone? check NON bit
  mov a,!bits+y
  and a,nonm
  beq sfxtone
  ; noise: FLG = rate
  mov a,t0
  and a,#$1f
  mov y,#$6c
  call !dspw
  bra sfxkon
sfxtone:
  mov a,vb
  asl a
  asl a
  asl a
  asl a
  or a,#2
  mov y,a
  mov a,t0
  call !dspw
  mov a,vb
  asl a
  asl a
  asl a
  asl a
  or a,#3
  mov y,a
  mov a,t1
  call !dspw
sfxkon:
  mov a,cnt
  bne +
  jmp !sfxnext
+:
  mov y,vb
  mov a,!bits+y
  or a,konm
  mov konm,a
sfxnext:
  inc x
  cmp x,#5
  beq +
  jmp !sfxloop
+:
  ret

bits:
.db 1,2,4,8,16,32,64,128
''')
A('.include "audio_data.inc"\n')
open('sound.s','w').write('\n'.join(src))
