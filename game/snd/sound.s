.memorymap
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

  mov $f2,#$00
  mov $f3,#$00
  mov $f2,#$01
  mov $f3,#$00
  mov $f2,#$02
  mov $f3,#$00
  mov $f2,#$03
  mov $f3,#$00
  mov $f2,#$05
  mov $f3,#$00
  mov $f2,#$06
  mov $f3,#$00
  mov $f2,#$07
  mov $f3,#$00
  mov $f2,#$04
  mov $f3,#$00
  mov $f2,#$10
  mov $f3,#$00
  mov $f2,#$11
  mov $f3,#$00
  mov $f2,#$12
  mov $f3,#$00
  mov $f2,#$13
  mov $f3,#$00
  mov $f2,#$15
  mov $f3,#$00
  mov $f2,#$16
  mov $f3,#$00
  mov $f2,#$17
  mov $f3,#$00
  mov $f2,#$14
  mov $f3,#$00
  mov $f2,#$20
  mov $f3,#$00
  mov $f2,#$21
  mov $f3,#$00
  mov $f2,#$22
  mov $f3,#$00
  mov $f2,#$23
  mov $f3,#$00
  mov $f2,#$25
  mov $f3,#$00
  mov $f2,#$26
  mov $f3,#$00
  mov $f2,#$27
  mov $f3,#$00
  mov $f2,#$24
  mov $f3,#$00
  mov $f2,#$30
  mov $f3,#$00
  mov $f2,#$31
  mov $f3,#$00
  mov $f2,#$32
  mov $f3,#$00
  mov $f2,#$33
  mov $f3,#$00
  mov $f2,#$35
  mov $f3,#$00
  mov $f2,#$36
  mov $f3,#$00
  mov $f2,#$37
  mov $f3,#$00
  mov $f2,#$34
  mov $f3,#$00
  mov $f2,#$40
  mov $f3,#$00
  mov $f2,#$41
  mov $f3,#$00
  mov $f2,#$42
  mov $f3,#$00
  mov $f2,#$43
  mov $f3,#$00
  mov $f2,#$45
  mov $f3,#$00
  mov $f2,#$46
  mov $f3,#$00
  mov $f2,#$47
  mov $f3,#$00
  mov $f2,#$44
  mov $f3,#$00
  mov $f2,#$50
  mov $f3,#$00
  mov $f2,#$51
  mov $f3,#$00
  mov $f2,#$52
  mov $f3,#$00
  mov $f2,#$53
  mov $f3,#$00
  mov $f2,#$55
  mov $f3,#$00
  mov $f2,#$56
  mov $f3,#$00
  mov $f2,#$57
  mov $f3,#$00
  mov $f2,#$54
  mov $f3,#$00
  mov $f2,#$60
  mov $f3,#$00
  mov $f2,#$61
  mov $f3,#$00
  mov $f2,#$62
  mov $f3,#$00
  mov $f2,#$63
  mov $f3,#$00
  mov $f2,#$65
  mov $f3,#$00
  mov $f2,#$66
  mov $f3,#$00
  mov $f2,#$67
  mov $f3,#$00
  mov $f2,#$64
  mov $f3,#$00
  mov $f2,#$70
  mov $f3,#$00
  mov $f2,#$71
  mov $f3,#$00
  mov $f2,#$72
  mov $f3,#$00
  mov $f2,#$73
  mov $f3,#$00
  mov $f2,#$75
  mov $f3,#$00
  mov $f2,#$76
  mov $f3,#$00
  mov $f2,#$77
  mov $f3,#$00
  mov $f2,#$74
  mov $f3,#$00
  mov $f2,#$0c
  mov $f3,#$50
  mov $f2,#$1c
  mov $f3,#$50
  mov $f2,#$2c
  mov $f3,#$24
  mov $f2,#$3c
  mov $f3,#$24
  mov $f2,#$0d
  mov $f3,#$48
  mov $f2,#$0f
  mov $f3,#$7f
  mov $f2,#$1f
  mov $f3,#$00
  mov $f2,#$2f
  mov $f3,#$00
  mov $f2,#$3f
  mov $f3,#$00
  mov $f2,#$4f
  mov $f3,#$00
  mov $f2,#$5f
  mov $f3,#$00
  mov $f2,#$6f
  mov $f3,#$00
  mov $f2,#$7f
  mov $f3,#$00
  mov $f2,#$5d
  mov $f3,#$02
  mov $f2,#$6d
  mov $f3,#$c0
  mov $f2,#$7d
  mov $f3,#$03
  mov $f2,#$4d
  mov $f3,#$07
  mov $f2,#$3d
  mov $f3,#$00
  mov $f2,#$2d
  mov $f3,#$00
  mov $f2,#$5c
  mov $f3,#$00
  mov $f2,#$4c
  mov $f3,#$00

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

  mov $f2,#$00
  mov $f3,#$1c
  mov $f2,#$01
  mov $f3,#$1c
  mov $f2,#$05
  mov $f3,#$d8
  mov $f2,#$06
  mov $f3,#$ac
  mov $f2,#$04
  mov $f3,#$00
  mov $f2,#$10
  mov $f3,#$26
  mov $f2,#$11
  mov $f3,#$1e
  mov $f2,#$15
  mov $f3,#$d9
  mov $f2,#$16
  mov $f3,#$ad
  mov $f2,#$14
  mov $f3,#$00
  mov $f2,#$20
  mov $f3,#$30
  mov $f2,#$21
  mov $f3,#$30
  mov $f2,#$25
  mov $f3,#$d8
  mov $f2,#$26
  mov $f3,#$ca
  mov $f2,#$24
  mov $f3,#$00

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

  dec mw0
  bne mdone0
mfetch0:
  mov y,#0
  mov a,[mp0l]+y
  cmp a,#$ff
  bne mplay0
  mov a,#<mus_arp
  mov mp0l,a
  mov a,#>mus_arp
  mov mp0h,a
  bra mfetch0
mplay0:
  mov t0,a
  incw mp0l
  mov a,[mp0l]+y
  mov mw0,a
  incw mp0l
  mov a,t0
  beq mrest0
  asl a
  mov x,a
  mov a,!pitchtab+x
  mov t0,a
  mov a,!pitchtab+1+x
  mov t1,a
  mov y,#2
  mov a,t0
  call !dspw
  mov y,#3
  mov a,t1
  call !dspw
  mov a,konm
  or a,#1
  mov konm,a
  bra mdone0
mrest0:
  mov a,kofm
  or a,#1
  mov kofm,a
mdone0:

  dec mw1
  bne mdone1
mfetch1:
  mov y,#0
  mov a,[mp1l]+y
  cmp a,#$ff
  bne mplay1
  mov a,#<mus_mel
  mov mp1l,a
  mov a,#>mus_mel
  mov mp1h,a
  bra mfetch1
mplay1:
  mov t0,a
  incw mp1l
  mov a,[mp1l]+y
  mov mw1,a
  incw mp1l
  mov a,t0
  beq mrest1
  asl a
  mov x,a
  mov a,!pitchtab+x
  mov t0,a
  mov a,!pitchtab+1+x
  mov t1,a
  mov y,#18
  mov a,t0
  call !dspw
  mov y,#19
  mov a,t1
  call !dspw
  mov a,konm
  or a,#2
  mov konm,a
  bra mdone1
mrest1:
  mov a,kofm
  or a,#2
  mov kofm,a
mdone1:

  dec mw2
  bne mdone2
mfetch2:
  mov y,#0
  mov a,[mp2l]+y
  cmp a,#$ff
  bne mplay2
  mov a,#<mus_bass
  mov mp2l,a
  mov a,#>mus_bass
  mov mp2h,a
  bra mfetch2
mplay2:
  mov t0,a
  incw mp2l
  mov a,[mp2l]+y
  mov mw2,a
  incw mp2l
  mov a,t0
  beq mrest2
  asl a
  mov x,a
  mov a,!pitchtab+x
  mov t0,a
  mov a,!pitchtab+1+x
  mov t1,a
  mov y,#34
  mov a,t0
  call !dspw
  mov y,#35
  mov a,t1
  call !dspw
  mov a,konm
  or a,#4
  mov konm,a
  bra mdone2
mrest2:
  mov a,kofm
  or a,#4
  mov kofm,a
mdone2:

tickend:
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

.include "audio_data.inc"
