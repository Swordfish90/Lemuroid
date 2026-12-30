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

.segment "BSS"
nmiflag: .res 2
joy:     .res 4
joyold:  .res 4
active:  .res 4
px:      .res 4
py:      .res 4
face:    .res 4
anim:    .res 4
swing:   .res 4
spd:     .res 2
tmpx:    .res 2
tmpy:    .res 2
bx:      .res 2
by:      .res 2
tcol:    .res 2
moved:   .res 2
tile:    .res 2
attr:    .res 2
cur:     .res 2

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
  ; --- PPU setup
  lda #$01
  sta $2105            ; mode 1
  lda #$10
  sta $2107            ; BG1 tilemap at word $1000
  lda #$00
  sta $210B            ; BG1 chr at word $0000
  lda #$02
  sta $2101            ; OBJ: 8x8/16x16, base word $4000
  lda #$11
  sta $212C            ; BG1 + OBJ on main screen
  stz $210D
  stz $210D
  stz $210E
  stz $210E
  ; --- clear VRAM with a fixed-source DMA (64 KiB of zeros)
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
  ; --- background tiles
  lda #$80
  sta $2115
  ldx #$0000
  stx $2116
  DMA_CH0 $01, $18, bg_chr, (bg_chr_end - bg_chr)
  ; --- tilemap
  ldx #$1000
  stx $2116
  DMA_CH0 $01, $18, tilemap, (tilemap_end - tilemap)
  ; --- sprite tiles
  ldx #$4000
  stx $2116
  DMA_CH0 $01, $18, obj_chr, (obj_chr_end - obj_chr)
  ; --- palettes
  stz $2121
  DMA_CH0 $00, $22, pal_bg, 32
  lda #$80
  sta $2121
  DMA_CH0 $00, $22, pal_obj, 64
  ; --- OAM buffer: everything hidden, all sprites 16x16
  A16
  ldx #0
  lda #$F000
: sta oam,x
  inx
  inx
  stz oam,x          ; placeholder, overwritten below
  inx
  inx
  cpx #512
  bcc :-
  ; (stz above wrote tile/attr = 0; y word was written first)
  ldx #0
  lda #$AAAA
: sta oam+512,x
  inx
  inx
  cpx #32
  bcc :-
  ; --- game state
  lda #1
  sta active+0
  lda #(112 << 8)
  sta px+0
  sta py+0
  lda #(136 << 8)
  sta px+2
  lda #(112 << 8)
  sta py+2
  lda #$0140
  sta spd
  A8
  lda #$0F
  sta $2100            ; screen on
  lda #$81
  sta $4200            ; NMI + auto joypad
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
  ; player 2 joins with Start
  lda active+2
  bne @p2on
  lda joy+2
  and #$1000
  beq @p2on
  lda joyold+2
  and #$1000
  bne @p2on
  lda #1
  sta active+2
@p2on:
  ldx #0
@ploop:
  stx cur
  lda active,x
  beq @next
  jsr UpdatePlayer
  ldx cur
  jsr DrawPlayer
@next:
  ldx cur
  inx
  inx
  cpx #4
  bcc @ploop
  jmp MainLoop

; ------------------------------------------------------------------
; X = player index * 2
UpdatePlayer:
  .a16
  .i16
  stz moved
  lda joy,x
  and #$0800            ; up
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
  and #$0400            ; down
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
  and #$0200            ; left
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
  and #$0100            ; right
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
  lda swing,x
  beq @newswing
  dec
  sta swing,x
  rts
@newswing:
  lda joy,x
  and #$8000            ; B
  beq @done
  lda joyold,x
  and #$8000
  bne @done
  lda #12
  sta swing,x
@done:
  rts

; Is the 10x8 feet box at (tmpx,tmpy) (8.8 fixed) free? Carry set = blocked. Keeps X.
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

; A = x pixel, Y = y pixel. Carry set = solid.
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
  and #$00F0            ; row * 16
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

; X = player index * 2
DrawPlayer:
  .a16
  .i16
  txa
  asl
  asl
  tay                   ; Y = OAM offset of the player's body sprite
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
  phx
  tax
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
  txa                   ; palette = player (X already = index*2 = pal<<1)
  ora attr
  ora #$20
  sta attr
  lda by
  xba
  ora bx
  sta oam+0,y
  lda attr
  xba
  ora tile
  sta oam+2,y
  ; sword
  lda swing,x
  bne @sw
  lda #$F000
  sta oam+4,y
  rts
@sw:
  lda face,x
  phx
  tax
  lda bx
  clc
  adc sword_dx,x
  sta tmpx
  lda by
  clc
  adc sword_dy,x
  sta tmpy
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
  lda tmpy
  xba
  ora tmpx
  sta oam+4,y
  lda attr
  xba
  ora tile
  sta oam+6,y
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
  ldx #$0400
  stx $4302
  lda #$00
  sta $4304
  ldx #$0220
  stx $4305
  lda #$01
  sta $420B
  lda #1
  sta nmiflag
  rep #$30
  .a16
  .i16
  ply
  plx
  pla
  rti
