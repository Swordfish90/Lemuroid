.p816
.smart +
.macro A8
  sep #$20
  .a8
.endmacro
.macro A16
  rep #$20
  .a16
.endmacro

.include "consts.inc"

.segment "BSS"
state:    .res 2
nmiflag:  .res 2
bigdma:   .res 2
menu_ph:  .res 2
menu_sel: .res 2
blink:    .res 2
rng:      .res 2
rtmp:     .res 2
joy:      .res 4
joyold:   .res 4
active:   .res 4
px:       .res 4
py:       .res 4
face:     .res 4
anim:     .res 4
swing:    .res 4
swx:      .res 4
swy:      .res 4
hp:       .res 4
mhp:      .res 4
lvl:      .res 4
xp:       .res 4
inv:      .res 4
bombt:    .res 4
bombx:    .res 4
bomby:    .res 4
expt:     .res 4
ex:       .res 12
ey:       .res 12
ehp:      .res 12
edir:     .res 12
etim:     .res 12
eflash:   .res 12
ealive:   .res 12
wave:     .res 2
wdelay:   .res 2
spd:      .res 2
tmpx:     .res 2
tmpy:     .res 2
bx:       .res 2
by:       .res 2
tcol:     .res 2
moved:    .res 2
tile:     .res 2
attr:     .res 2
cur:      .res 2
ecur:     .res 2
sptr:     .res 2
tmpn:     .res 2
tens:     .res 2
nx1:      .res 2
ny1:      .res 2
nx2:      .res 2
ny2:      .res 2
nw:       .res 2
nh:       .res 2
cnt:      .res 2
ccell:    .res 2
owner:    .res 2
oo:       .res 2
scnt:     .res 2
sidx:     .res 2
stry:     .res 2

.segment "MAPBUF"
map:      .res 2048

.segment "OAMBUF"
oam:     .res 544

.segment "HEADER"
  .byte "MAZMORRA ARCANA      "   ; 21 bytes
  .byte $20, $00, $05, $00, $01, $33, $00
  .word $0000, $0000

.segment "VECTORS"
  .word 0, 0                       ; $FFE0 unused
  .word Dummy, Dummy, Dummy, Nmi   ; $FFE4 COP, BRK, ABORT, NMI
  .word 0, Dummy                   ; $FFEC unused, $FFEE IRQ
  .word 0, 0                       ; $FFF0 unused
  .word Dummy, 0, Dummy, Dummy     ; $FFF4 COP, -, ABORT, NMI (emulation)
  .word Reset, Dummy               ; $FFFC RESET, $FFFE IRQ/BRK

.segment "RODATA"
chartab:  .incbin "chartab.bin"
e_dx:     .word 0, 0, $FF80, $0080
e_dy:     .word $0080, $FF80, 0, 0
cell_dx:  .word 0, 16, $FFF0, 0, 0
cell_dy:  .word 0, 0, 0, 16, $FFF0
s_title:  .asciiz "MAZMORRA ARCANA"
s_by:     .asciiz "UN JUEGO DE CUCHITOGAMES"
s_push:   .asciiz "PULSA START"
s_blank:  .asciiz "                          "
s_one:    .asciiz "1 JUGADOR"
s_two:    .asciiz "2 JUGADORES"
s_copy:   .asciiz "2026 CUCHITOGAMES"
s_p1:     .asciiz "P1"
s_p2:     .asciiz "P2"
s_hp:     .asciiz "HP:"
s_lv:     .asciiz "LV:"
s_xp:     .asciiz "XP:"
s_slash:  .asciiz "/"
s_join:   .asciiz "P2 PULSA START"
s_wave:   .asciiz "OLA:"
s_over:   .asciiz "FIN DEL JUEGO"
s_reach:  .asciiz "OLA ALCANZADA:"
s_dead:   .asciiz "VUELVE A INTENTARLO"
zeros:    .word 0
bg_chr:   .incbin "bg_chr.bin"
bg_chr_end:
obj_chr:  .incbin "obj_chr.bin"
obj_chr_end:
tilemap:  .incbin "tilemap.bin"
tilemap_end:
room:     .incbin "room.bin"
pal_bg:   .incbin "pal_bg.bin"
pal_obj:  .incbin "pal_obj.bin"
; indexed by face (0 down, 2 up, 4 left, 6 right)
face_id:    .word 0, 2, 4, 4
face_flip:  .word $00, $00, $40, $00
sword_dx:   .word 0, 0, $FFF2, 14
sword_dy:   .word 14, $FFF2, 0, 0
sword_id:   .word 6, 6, 7, 7
sword_flip: .word $00, $80, $40, $00

.segment "CODE"
Dummy:
  rti

.macro DMA_CH0 mode, dest, srclabel, size
  lda #mode
  sta $4300
  lda #dest
  sta $4301
  ldx #.LOWORD(srclabel)
  stx $4302
  lda #^srclabel
  sta $4304
  ldx #size
  stx $4305
  lda #$01
  sta $420B
.endmacro

.macro TXT label, col, row
  ldx #.LOWORD(label)
  ldy #((row * 32 + col) * 2)
  jsr PutText
.endmacro

Reset:
  sei
  clc
  xce
  rep #$38
  .a16
  .i16
  ldx #$1FFF
  txs
  lda #0
  tcd
  sep #$30
  .a8
  .i8
  lda #$8F
  sta $2100
  ldx #$33
: stz $2100,x
  dex
  bne :-
  ldx #$0D
: stz $4200,x
  dex
  bne :-
  rep #$30
  .a16
  .i16
  ldx #$1FFE
: stz $0000,x
  dex
  dex
  bpl :-
  A8
  lda #$01
  sta $2105
  lda #$10
  sta $2107
  lda #$00
  sta $210B
  lda #$02
  sta $2101
  lda #$11
  sta $212C
  stz $210D
  stz $210D
  stz $210E
  stz $210E
  lda #$80
  sta $2115
  stz $2116
  stz $2117
  lda #$09
  sta $4300
  lda #$18
  sta $4301
  ldx #.LOWORD(zeros)
  stx $4302
  lda #^zeros
  sta $4304
  ldx #$0000
  stx $4305
  lda #$01
  sta $420B
  lda #$80
  sta $2115
  ldx #$0000
  stx $2116
  DMA_CH0 $01, $18, bg_chr, (bg_chr_end - bg_chr)
  ldx #$4000
  stx $2116
  DMA_CH0 $01, $18, obj_chr, (obj_chr_end - obj_chr)
  stz $2121
  DMA_CH0 $00, $22, pal_bg, 32
  lda #$80
  sta $2121
  DMA_CH0 $00, $22, pal_obj, 64
  A16
  ldx #0
  lda #$F000
: sta oam,x
  inx
  inx
  stz oam,x
  inx
  inx
  cpx #512
  bcc :-
  ldx #0
  lda #$AAAA
: sta oam+512,x
  inx
  inx
  cpx #32
  bcc :-
  lda #$ACE1
  sta rng
  lda #$0140
  sta spd
  jsr InitTitle
  A8
  lda #$0F
  sta $2100
  lda #$81
  sta $4200
  A16

MainLoop:
  A8
: lda nmiflag
  beq :-
  stz nmiflag
: lda $4212
  and #$01
  bne :-
  A16
  lda joy+0
  sta joyold+0
  lda joy+2
  sta joyold+2
  lda $4218
  sta joy+0
  lda $421A
  sta joy+2
  inc blink
  jsr ClearOam
  lda state
  beq @title
  cmp #1
  beq @play
  jsr OverFrame
  jmp MainLoop
@title:
  jsr TitleFrame
  jmp MainLoop
@play:
  jsr PlayFrame
  jmp MainLoop

; ------------------------------------------------------------------
ClearOam:
  .a16
  .i16
  ldx #0
  lda #$F000
: sta oam,x
  inx
  inx
  inx
  inx
  cpx #128
  bcc :-
  rts

; A = 1 if player X (index*2) was just pressed Start (new press)
NewStart:
  .a16
  lda joy,x
  and #$1000
  beq @no
  lda joyold,x
  and #$1000
  bne @no
  lda #1
  rts
@no:
  lda #0
  rts

Rand:
  .a16
  lda rng
  sta rtmp
  asl
  asl
  asl
  asl
  asl
  asl
  asl
  eor rtmp
  sta rng
  lsr
  lsr
  lsr
  lsr
  lsr
  lsr
  lsr
  lsr
  lsr
  eor rng
  sta rng
  xba
  and #$FF00
  eor rng
  sta rng
  rts

; X = string address, Y = map byte offset
PutText:
  .a16
  .i16
  stx sptr
@l:
  ldx sptr
  lda a:0,x
  and #$00FF
  beq @done
  inc sptr
  sec
  sbc #32
  asl
  tax
  lda chartab,x
  sta map,y
  iny
  iny
  bra @l
@done:
  rts

; A = value 0..99, Y = map byte offset
PutDec2:
  .a16
  .i16
  sta tmpn
  stz tens
@l:
  lda tmpn
  cmp #10
  bcc @d
  sbc #10
  sta tmpn
  inc tens
  bra @l
@d:
  lda tens
  clc
  adc #DIGIT0
  sta map,y
  lda tmpn
  clc
  adc #DIGIT0
  sta map+2,y
  rts

FillMap:
  .a16
  .i16
  ldx #0
  lda #FILL
: sta map,x
  inx
  inx
  cpx #2048
  bcc :-
  rts

; brick frame around the title/game over screens
BrickFrame:
  .a16
  .i16
  ldy #0
@row:
  ldx #0
@col:
  cpy #2
  bcc @put
  cpy #26
  bcs @put
  cpx #2
  bcc @put
  cpx #30
  bcs @put
  bra @skip
@put:
  tya
  and #1
  asl
  sta tmpn
  txa
  and #1
  ora tmpn
  clc
  adc #TILE_WALL
  sta tile
  tya
  asl
  asl
  asl
  asl
  asl
  asl
  sta tmpn
  txa
  asl
  clc
  adc tmpn
  sta tmpn
  phx
  ldx tmpn
  lda tile
  sta map,x
  plx
@skip:
  inx
  cpx #32
  bcc @col
  iny
  cpy #28
  bcc @row
  rts

InitTitle:
  .a16
  .i16
  stz state
  stz menu_ph
  stz menu_sel
  jsr FillMap
  jsr BrickFrame
  TXT s_title, 8, 6
  TXT s_by, 4, 9
  TXT s_copy, 7, 24
  rts

TitleFrame:
  .a16
  .i16
  ldy #13
@clr:
  tya
  asl
  asl
  asl
  asl
  asl
  asl
  clc
  adc #4
  sta tmpn
  lda #0
  sta cnt
@clc:
  lda tmpn
  clc
  adc cnt
  tax
  lda #FILL
  sta map,x
  inc cnt
  inc cnt
  lda cnt
  cmp #56
  bcc @clc
  iny
  cpy #22
  bcc @clr
  lda menu_ph
  bne @menu
  lda blink
  and #$0020
  beq @chk
  TXT s_push, 10, 17
@chk:
  ldx #0
  jsr NewStart
  beq @done
  lda #1
  sta menu_ph
  lda blink
  eor rng
  ora #1
  sta rng
  rts
@menu:
  TXT s_one, 11, 15
  TXT s_two, 11, 18
  lda menu_sel
  beq @s0
  lda #(18 * 8 - 4)
  bra @sy
@s0:
  lda #(15 * 8 - 4)
@sy:
  xba
  ora #72
  sta oam+0
  lda #(14 | ($20 << 8))
  sta oam+2
  lda joy
  and #$0C00
  beq @sel
  lda joyold
  and #$0C00
  bne @sel
  lda menu_sel
  eor #1
  sta menu_sel
@sel:
  ldx #0
  jsr NewStart
  bne @go
  lda joy
  and #$0080
  beq @done
  lda joyold
  and #$0080
  bne @done
@go:
  jsr InitGame
@done:
  rts

OverFrame:
  .a16
  .i16
  ldx #0
  jsr NewStart
  beq @r
  jsr InitTitle
@r:
  rts

InitOver:
  .a16
  .i16
  lda #2
  sta state
  jsr FillMap
  jsr BrickFrame
  TXT s_over, 9, 8
  TXT s_reach, 8, 12
  lda wave
  ldy #((12 * 32 + 23) * 2)
  jsr PutDec2
  TXT s_dead, 6, 16
  TXT s_push, 10, 20
  lda #1
  sta bigdma
  rts

; ------------------------------------------------------------------
InitGame:
  .a16
  .i16
  ; copy the room tilemap from ROM into the map buffer
  ldx #0
: lda tilemap,x
  sta map,x
  inx
  inx
  cpx #(tilemap_end - tilemap)
  bcc :-
  ; clear all game state words from px.. up to ealive (they are contiguous)
  ldx #0
  lda #0
: sta active,x
  inx
  inx
  cpx #(wave - active)
  bcc :-
  lda #1
  sta active+0
  lda menu_sel
  beq @one
  lda #1
  sta active+2
@one:
  lda #(112 << 8)
  sta px+0
  sta py+0
  sta py+2
  lda #(136 << 8)
  sta px+2
  lda #3
  sta hp+0
  sta hp+2
  sta mhp+0
  sta mhp+2
  lda #1
  sta lvl+0
  sta lvl+2
  stz wave
  lda #60
  sta wdelay
  lda #1
  sta state
  sta bigdma
  rts

PlayFrame:
  .a16
  .i16
  ; player 2 can join with Start
  lda active+2
  bne @p2
  ldx #2
  jsr NewStart
  beq @p2
  lda #1
  sta active+2
  lda #3
  sta hp+2
  sta mhp+2
  lda #1
  sta lvl+2
  stz xp+2
@p2:
  ldx #0
@ploop:
  stx cur
  lda active,x
  cmp #1
  bne @next
  jsr UpdatePlayer
  ldx cur
  jsr DrawPlayer
@next:
  ldx cur
  inx
  inx
  cpx #4
  bcc @ploop
  ; enemies
  stz cnt
  ldx #0
@eloop:
  stx ecur
  lda ealive,x
  beq @enext
  jsr UpdateEnemy
  ldx ecur
  jsr HitEnemy
  ldx ecur
  lda ealive,x
  beq @enext
  jsr DrawEnemy
@enext:
  ldx ecur
  lda ealive,x
  beq @eskip
  inc cnt
@eskip:
  inx
  inx
  cpx #12
  bcc @eloop
  ; waves
  lda cnt
  bne @alive
  lda wdelay
  bne @wait
  lda #90
  sta wdelay
  bra @alive
@wait:
  dec wdelay
  bne @alive
  inc wave
  jsr SpawnWave
  ; heal one heart between waves
  ldx #0
@heal:
  lda active,x
  cmp #1
  bne @hn
  lda hp,x
  cmp mhp,x
  bcs @hn
  inc hp,x
@hn:
  inx
  inx
  cpx #4
  bcc @heal
@alive:
  ; game over when nobody is left standing
  lda active+0
  cmp #1
  beq @hud
  lda active+2
  cmp #1
  beq @hud
  jsr InitOver
  rts
@hud:
  jsr DrawHud
  rts

; ------------------------------------------------------------------
; X = player index * 2
UpdatePlayer:
  .a16
  .i16
  stz moved
  lda inv,x
  beq @i0
  dec inv,x
@i0:
  lda joy,x
  and #$0800
  beq @noup
  lda #2
  sta face,x
  lda py,x
  sec
  sbc spd
  sta tmpy
  lda px,x
  sta tmpx
  jsr BoxFree
  bcs @noup
  lda tmpy
  sta py,x
  inc moved
@noup:
  lda joy,x
  and #$0400
  beq @nodown
  lda #0
  sta face,x
  lda py,x
  clc
  adc spd
  sta tmpy
  lda px,x
  sta tmpx
  jsr BoxFree
  bcs @nodown
  lda tmpy
  sta py,x
  inc moved
@nodown:
  lda joy,x
  and #$0200
  beq @noleft
  lda #4
  sta face,x
  lda px,x
  sec
  sbc spd
  sta tmpx
  lda py,x
  sta tmpy
  jsr BoxFree
  bcs @noleft
  lda tmpx
  sta px,x
  inc moved
@noleft:
  lda joy,x
  and #$0100
  beq @noright
  lda #6
  sta face,x
  lda px,x
  clc
  adc spd
  sta tmpx
  lda py,x
  sta tmpy
  jsr BoxFree
  bcs @noright
  lda tmpx
  sta px,x
  inc moved
@noright:
  lda moved
  beq @still
  lda anim,x
  inc
  sta anim,x
  bra @sword
@still:
  stz anim,x
@sword:
  ; sword rectangle (top-left pixel) for this frame
  lda px,x
  xba
  and #$00FF
  sta bx
  lda py,x
  xba
  and #$00FF
  sta by
  lda face,x
  tay
  lda bx
  clc
  adc sword_dx,y
  sta swx,x
  lda by
  clc
  adc sword_dy,y
  sta swy,x
  lda swing,x
  beq @newswing
  dec
  sta swing,x
  bra @bomb
@newswing:
  lda joy,x
  and #$8000
  beq @bomb
  lda joyold,x
  and #$8000
  bne @bomb
  lda #12
  sta swing,x
@bomb:
  ; bomb timers
  lda expt,x
  beq @nex
  dec expt,x
@nex:
  lda bombt,x
  beq @place
  dec
  sta bombt,x
  bne @bdone
  lda #20
  sta expt,x
  bra @bdone
@place:
  lda expt,x
  bne @bdone
  lda joy,x
  and #$4000
  beq @bdone
  lda joyold,x
  and #$4000
  bne @bdone
  lda bx
  clc
  adc #8
  and #$FFF0
  sta bombx,x
  lda by
  clc
  adc #10
  and #$FFF0
  sta bomby,x
  lda #90
  sta bombt,x
@bdone:
  rts

BoxFree:
  .a16
  .i16
  lda tmpx
  xba
  and #$00FF
  sta bx
  lda tmpy
  xba
  and #$00FF
  sta by
  lda bx
  clc
  adc #3
  pha
  lda by
  clc
  adc #8
  tay
  pla
  jsr Solid
  bcs @blocked
  lda bx
  clc
  adc #12
  pha
  lda by
  clc
  adc #8
  tay
  pla
  jsr Solid
  bcs @blocked
  lda bx
  clc
  adc #3
  pha
  lda by
  clc
  adc #15
  tay
  pla
  jsr Solid
  bcs @blocked
  lda bx
  clc
  adc #12
  pha
  lda by
  clc
  adc #15
  tay
  pla
  jsr Solid
  bcs @blocked
  clc
  rts
@blocked:
  sec
  rts

Solid:
  .a16
  .i16
  cmp #256
  bcs @solid
  lsr
  lsr
  lsr
  lsr
  sta tcol
  tya
  cmp #256
  bcs @solid
  and #$00F0
  clc
  adc tcol
  tay
  lda room,y
  and #$00FF
  bne @solid
  clc
  rts
@solid:
  sec
  rts

; carry set if |nx1-nx2| < nw and |ny1-ny2| < nh
Near:
  .a16
  lda nx1
  sec
  sbc nx2
  bpl @a
  eor #$FFFF
  inc
@a:
  cmp nw
  bcs @far
  lda ny1
  sec
  sbc ny2
  bpl @b
  eor #$FFFF
  inc
@b:
  cmp nh
  bcs @far
  sec
  rts
@far:
  clc
  rts


; X = player index * 2
DrawPlayer:
  .a16
  .i16
  lda inv,x
  beq @show
  and #$0004
  beq @show
  rts
@show:
  txa
  asl
  asl
  sta oo
  lda px,x
  xba
  and #$00FF
  sta bx
  lda py,x
  xba
  and #$00FF
  dec
  sta by
  lda face,x
  sta tmpn
  phx
  ldx tmpn
  lda face_id,x
  sta tile
  lda face_flip,x
  sta attr
  plx
  lda anim,x
  lsr
  lsr
  lsr
  and #1
  clc
  adc tile
  asl
  sta tile
  txa
  ora attr
  ora #$20
  sta attr
  ldy oo
  lda by
  xba
  ora bx
  sta oam+0,y
  lda attr
  xba
  ora tile
  sta oam+2,y
  lda swing,x
  beq @bombs
  lda face,x
  sta tmpn
  phx
  ldx tmpn
  lda sword_id,x
  asl
  sta tile
  lda sword_flip,x
  sta attr
  plx
  txa
  ora attr
  ora #$20
  sta attr
  lda swy,x
  dec
  xba
  ora swx,x
  ldy oo
  sta oam+4,y
  lda attr
  xba
  ora tile
  sta oam+6,y
@bombs:
  lda bombt,x
  beq @ex
  txa
  asl
  clc
  adc #40
  tay
  lda bomby,x
  dec
  xba
  ora bombx,x
  sta oam+0,y
  lda #(36 | ($20 << 8))
  sta oam+2,y
@ex:
  lda expt,x
  beq @out
  txa
  asl
  sta tmpn
  asl
  asl
  clc
  adc tmpn
  clc
  adc #48
  sta oo
  stz ccell
@cell:
  ldy ccell
  lda cell_dx,y
  clc
  adc bombx,x
  sta tmpx
  lda cell_dy,y
  clc
  adc bomby,x
  sta tmpy
  lda tmpx
  clc
  adc #8
  pha
  lda tmpy
  clc
  adc #8
  tay
  pla
  jsr Solid
  bcs @skip
  lda ccell
  asl
  clc
  adc oo
  tay
  lda tmpy
  dec
  xba
  ora tmpx
  sta oam+0,y
  lda #(38 | ($20 << 8))
  sta oam+2,y
@skip:
  inc ccell
  inc ccell
  lda ccell
  cmp #10
  bcc @cell
@out:
  rts

; X = enemy index * 2
UpdateEnemy:
  .a16
  .i16
  lda eflash,x
  beq @act
  dec
  sta eflash,x
  jmp @contact
@act:
  lda etim,x
  beq @newdir
  dec
  sta etim,x
  lda edir,x
  tay
  lda ex,x
  clc
  adc e_dx,y
  sta tmpx
  lda ey,x
  clc
  adc e_dy,y
  sta tmpy
  jsr BoxFree
  bcs @bounce
  lda tmpx
  sta ex,x
  lda tmpy
  sta ey,x
  jmp @contact
@bounce:
  stz etim,x
  jmp @contact
@newdir:
  jsr Rand
  sta tmpn
  and #$0003
  bne :+
  jmp @rnd
:
  stz owner
  lda active+2
  cmp #1
  bne @tgt
  lda active+0
  cmp #1
  bne @t2
  lda tmpn
  and #$0004
  beq @tgt
@t2:
  lda #2
  sta owner
@tgt:
  ldy owner
  lda active,y
  cmp #1
  bne @rnd
  lda px,y
  xba
  and #$00FF
  sta nx1
  lda py,y
  xba
  and #$00FF
  sta ny1
  lda ex,x
  xba
  and #$00FF
  sta nx2
  lda ey,x
  xba
  and #$00FF
  sta ny2
  lda nx1
  sec
  sbc nx2
  sta tmpx
  lda ny1
  sec
  sbc ny2
  sta tmpy
  lda tmpx
  bpl @ax
  eor #$FFFF
  inc
@ax:
  sta tcol
  lda tmpy
  bpl @ay
  eor #$FFFF
  inc
@ay:
  cmp tcol
  bcs @vert
  lda tmpx
  bmi @left
  lda #6
  bra @setd
@left:
  lda #4
  bra @setd
@vert:
  lda tmpy
  bmi @up
  lda #0
  bra @setd
@up:
  lda #2
  bra @setd
@rnd:
  lda tmpn
  lsr
  lsr
  and #$0003
  asl
@setd:
  sta edir,x
  lda tmpn
  xba
  and #$001F
  clc
  adc #24
  sta etim,x
@contact:
  lda ex,x
  xba
  and #$00FF
  clc
  adc #8
  sta nx1
  lda ey,x
  xba
  and #$00FF
  clc
  adc #9
  sta ny1
  lda #10
  sta nw
  sta nh
  ldy #0
@pl:
  lda active,y
  cmp #1
  bne @pn
  lda inv,y
  bne @pn
  lda px,y
  xba
  and #$00FF
  clc
  adc #8
  sta nx2
  lda py,y
  xba
  and #$00FF
  clc
  adc #10
  sta ny2
  jsr Near
  bcc @pn
  lda hp,y
  dec
  sta hp,y
  bne @hurt
  lda #2
  sta active,y
  bra @pn
@hurt:
  lda #60
  sta inv,y
@pn:
  iny
  iny
  cpy #4
  bcc @pl
  rts

; X = enemy index * 2 (alive)
HitEnemy:
  .a16
  .i16
  lda eflash,x
  beq @go
  rts
@go:
  lda ex,x
  xba
  and #$00FF
  clc
  adc #8
  sta nx2
  lda ey,x
  xba
  and #$00FF
  clc
  adc #9
  sta ny2
  lda #13
  sta nw
  sta nh
  ldy #0
@p:
  lda active,y
  cmp #1
  beq :+
  jmp @nextp
:
  lda swing,y
  cmp #5
  bcc @bomb
  lda swx,y
  clc
  adc #8
  sta nx1
  lda swy,y
  clc
  adc #8
  sta ny1
  jsr Near
  bcc @bomb
  lda lvl,y
  lsr
  inc
  sta tmpn
  sty owner
  bra @hit
@bomb:
  lda expt,y
  beq @nextp
  sty owner
  stz ccell
@cl:
  ldy owner
  lda bombx,y
  sta tmpx
  lda bomby,y
  sta tmpy
  ldy ccell
  lda cell_dx,y
  clc
  adc tmpx
  clc
  adc #8
  sta nx1
  lda cell_dy,y
  clc
  adc tmpy
  clc
  adc #8
  sta ny1
  jsr Near
  bcs @bhit
  inc ccell
  inc ccell
  lda ccell
  cmp #10
  bcc @cl
  ldy owner
  bra @nextp
@bhit:
  lda #4
  sta tmpn
  bra @hit
@nextp:
  iny
  iny
  cpy #4
  bcs :+
  jmp @p
:
  rts
@hit:
  lda #20
  sta eflash,x
  lda ehp,x
  sec
  sbc tmpn
  sta ehp,x
  beq @die
  bmi @die
  rts
@die:
  stz ealive,x
  ldy owner
  jsr GiveXp
  rts

; Y = player index * 2
GiveXp:
  .a16
  .i16
  lda xp,y
  inc
  sta xp,y
  lda lvl,y
  sta tmpn
  asl
  clc
  adc tmpn
  sta tmpn
  lda xp,y
  cmp tmpn
  bcc @r
  sec
  sbc tmpn
  sta xp,y
  lda lvl,y
  inc
  sta lvl,y
  lda mhp,y
  inc
  sta mhp,y
  sta hp,y
@r:
  rts

; X = enemy index * 2
DrawEnemy:
  .a16
  .i16
  lda eflash,x
  beq @s
  and #$0002
  beq @s
  rts
@s:
  txa
  asl
  clc
  adc #16
  tay
  lda ex,x
  xba
  and #$00FF
  sta bx
  lda ey,x
  xba
  and #$00FF
  dec
  xba
  ora bx
  sta oam+0,y
  lda blink
  lsr
  lsr
  lsr
  lsr
  and #1
  asl
  clc
  adc #32
  ora #$2000
  sta oam+2,y
  rts

SpawnWave:
  .a16
  .i16
  lda wave
  clc
  adc #2
  cmp #7
  bcc @n
  lda #6
@n:
  sta scnt
  stz sidx
@loop:
  lda #20
  sta stry
@try:
  jsr Rand
  sta tmpn
  and #$000F
  sta bx
  cmp #1
  bcs :+
  jmp @bad
:
  cmp #15
  bcs @bad
  lda tmpn
  lsr
  lsr
  lsr
  lsr
  and #$000F
  sta by
  cmp #3
  bcc @bad
  cmp #13
  bcs @bad
  lda bx
  asl
  asl
  asl
  asl
  clc
  adc #8
  pha
  lda by
  asl
  asl
  asl
  asl
  clc
  adc #8
  tay
  pla
  jsr Solid
  bcs @bad
  ; keep away from the players
  lda bx
  asl
  asl
  asl
  asl
  sta nx1
  lda by
  asl
  asl
  asl
  asl
  sta ny1
  lda #56
  sta nw
  sta nh
  ldy #0
@pp:
  lda active,y
  cmp #1
  bne @pnx
  lda px,y
  xba
  and #$00FF
  sta nx2
  lda py,y
  xba
  and #$00FF
  sta ny2
  jsr Near
  bcs @bad
@pnx:
  iny
  iny
  cpy #4
  bcc @pp
  bra @place
@bad:
  dec stry
  beq :+
  jmp @try
:
  lda #2
  sta bx
  lda #3
  sta by
@place:
  ldx sidx
  lda bx
  asl
  asl
  asl
  asl
  xba
  sta ex,x
  lda by
  asl
  asl
  asl
  asl
  xba
  sta ey,x
  lda #1
  sta ealive,x
  stz eflash,x
  stz etim,x
  stz edir,x
  lda wave
  lsr
  clc
  adc #2
  sta ehp,x
  inc sidx
  inc sidx
  lda sidx
  lsr
  cmp scnt
  bcs :+
  jmp @loop
:
  rts

DrawHud:
  .a16
  .i16
  ldx #64
: lda tilemap,x
  sta map,x
  inx
  inx
  cpx #192
  bcc :-
  TXT s_p1, 1, 1
  TXT s_hp, 4, 1
  lda hp+0
  ldy #((1 * 32 + 7) * 2)
  jsr PutDec2
  TXT s_lv, 10, 1
  lda lvl+0
  ldy #((1 * 32 + 13) * 2)
  jsr PutDec2
  TXT s_xp, 1, 2
  lda xp+0
  ldy #((2 * 32 + 4) * 2)
  jsr PutDec2
  TXT s_slash, 6, 2
  lda lvl+0
  sta tcol
  asl
  clc
  adc tcol
  ldy #((2 * 32 + 7) * 2)
  jsr PutDec2
  lda active+2
  bne @p2
  TXT s_join, 17, 1
  bra @wave
@p2:
  TXT s_p2, 17, 1
  TXT s_hp, 20, 1
  lda hp+2
  ldy #((1 * 32 + 23) * 2)
  jsr PutDec2
  TXT s_lv, 26, 1
  lda lvl+2
  ldy #((1 * 32 + 29) * 2)
  jsr PutDec2
  TXT s_xp, 17, 2
  lda xp+2
  ldy #((2 * 32 + 20) * 2)
  jsr PutDec2
  TXT s_slash, 22, 2
  lda lvl+2
  sta tcol
  asl
  clc
  adc tcol
  ldy #((2 * 32 + 23) * 2)
  jsr PutDec2
@wave:
  TXT s_wave, 10, 2
  lda wave
  ldy #((2 * 32 + 14) * 2)
  jsr PutDec2
  rts

Nmi:
  rep #$30
  .a16
  .i16
  pha
  phx
  phy
  sep #$20
  .a8
  lda $4210
  stz $2102
  stz $2103
  lda #$00
  sta $4300
  lda #$04
  sta $4301
  ldx #$1000
  stx $4302
  lda #$00
  sta $4304
  ldx #$0220
  stx $4305
  lda #$01
  sta $420B
  lda #$80
  sta $2115
  ldx #$1000
  stx $2116
  lda #$01
  sta $4300
  lda #$18
  sta $4301
  ldx #$0800
  stx $4302
  lda #$00
  sta $4304
  ldx #$0800
  lda state
  cmp #1
  bne @big
  lda bigdma
  bne @big
  ldx #$0100
@big:
  stx $4305
  lda #$01
  sta $420B
  stz bigdma
  lda #1
  sta nmiflag
  rep #$30
  .a16
  .i16
  ply
  plx
  pla
  rti
