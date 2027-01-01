
; ======================================================================
; REINA CARNIVORA (etype 5) - drawn on BG1 tiles 320+
; ======================================================================
SpawnQueen:
  .a16
  .i16
  ldx #0
  lda #(112 << 8)
  sta ex,x
  lda #(56 << 8)
  sta ey,x
  lda #1
  sta ealive,x
  lda #5
  sta etype,x
  stz eflash,x
  stz etim,x
  stz edir,x
  stz eaux,x
  lda #39
  ldy theme
  cpy #2
  bne :+
  lda #48
: ldy active+2
  cpy #1
  bne :+
  sta tmpa
  lsr tmpa
  clc
  adc tmpa
: sta ehp,x
  sta bmax
.ifdef BOSSHP1
  lda #1
  sta ehp,x
.endif
  stz qst
  stz qph
.ifdef QPH2
  lda #1
  sta qph
  lda #20
  sta ehp,x
.endif
  stz qeye
  lda #80
  sta qtm
  rts

; X = enemy 0 (queen). AI runs every frame
QueenAI:
  .a16
  .i16
  lda qph
  bne @p2
  lda ehp,x
  asl
  cmp bmax
  bcs @p2
  lda #1
  sta qph
  SFX 5
  sep #$20
  .a8
  lda #20
  sta shk
  rep #$20
  .a16
  stz qst
  stz qeye
  lda #70
  sta qtm
@p2:
  lda qst
  cmp #3
  beq @bite
  cmp #4
  beq @stun
  ; idle
  lda qtm
  bne :+
  jmp @pick
: dec qtm
  rts
@stun:
  lda qtm
  beq @sd
  dec qtm
  rts
@sd:
  stz qst
  lda #50
  sta qtm
  rts
@bite:
  lda qtm
  beq @bang
  dec qtm
  rts
@bang:
  stz qeye
  SFX 2
  sep #$20
  .a8
  lda #16
  sta shk
  rep #$20
  .a16
  ldy #0
@bp:
  lda active,y
  cmp #1
  bne @bn
  lda px,y
  xba
  and #$00FF
  sec
  sbc #120
  bpl :+
  eor #$FFFF
  inc
: cmp #62
  bcs @bn
  lda py,y
  xba
  and #$00FF
  sec
  sbc #80
  bpl :+
  eor #$FFFF
  inc
: cmp #58
  bcs @bn
  jsr HurtP
@bn:
  iny
  iny
  cpy #4
  bcc @bp
  lda #4
  sta qst
  lda #120
  sta qtm
  rts
@pick:
  jsr Rand
  and #$0003
  sta qatk
  lda theme
  cmp #2
  bne @nyeti
  lda qph
  bne @yp2
  lda qatk
  beq @yroot
  cmp #1
  beq @yslam
  jmp QFan
@yroot:
  jsr QRoot1
  jmp QRootLine
@yslam:
  jsr QCircle
  lda #4
  sta qst
  lda #100
  sta qtm
  rts
@yp2:
  lda qatk
  beq @yslam
  cmp #1
  beq @yline
  cmp #2
  beq @yroot
  lda #2
  sta fkind
  jsr QFan
  stz fkind
  rts
@yline:
  jmp QRootLine
@nyeti:
  lda qph
  bne @ph2
  lda qatk
  cmp #1
  beq @root1
  cmp #2
  beq @startbite
  jmp QFan
@root1:
  jmp QRoot1
@ph2:
  lda qatk
  beq @c
  cmp #1
  beq @l
  cmp #2
  beq @startbite
  jmp QWasps
@c:
  jmp QCircle
@l:
  jmp QRootLine
@startbite:
  lda #3
  sta qst
  lda #1
  sta qeye
  lda #55
  sta qtm
  rts

QFan:
  .a16
  .i16
  lda #(124 << 8)
  sta tmpx
  lda #(100 << 8)
  sta tmpy
  ldy #0
@l:
  phy
  lda fan_v,y
  sta fvx
  lda fan_v+2,y
  sta fvy
  jsr EShootXY
  ply
  iny
  iny
  iny
  iny
  cpy #20
  bcc @l
  lda #85
  sta qtm
  rts

QCircle:
  .a16
  .i16
  jsr Rand
  and #$000F
  sta qgap
  stz qcnt
@l:
  lda qcnt
  sec
  sbc qgap
  and #$000F
  cmp #3
  bcc @skip
  lda #(124 << 8)
  sta tmpx
  lda #(84 << 8)
  sta tmpy
  lda qcnt
  asl
  asl
  tay
  lda circ_v,y
  sta fvx
  lda circ_v+2,y
  sta fvy
  jsr EShootXY
@skip:
  inc qcnt
  lda qcnt
  cmp #16
  bcc @l
  lda #70
  sta qtm
  rts

; roots on each active player (warning then hit)
QRoot1:
  .a16
  .i16
  stz qcnt
@p:
  ldy qcnt
  lda active,y
  cmp #1
  bne @n
  lda py,y
  xba
  and #$00FF
  sta qsy
  lda px,y
  xba
  and #$00FF
  ldy qsy
  jsr SpawnRoot
@n:
  inc qcnt
  inc qcnt
  lda qcnt
  cmp #4
  bcc @p
  ldx #0
  lda #90
  sta qtm
  rts

QRootLine:
  .a16
  .i16
  ldy #0
@pl:
  lda active,y
  cmp #1
  beq @found
  iny
  iny
  cpy #4
  bcc @pl
  ldy #0
@found:
  lda px,y
  xba
  and #$00FF
  sta qsx
  stz qcnt
@r:
  lda qcnt
  asl
  asl
  sta tmpa
  asl
  clc
  adc tmpa            ; *20... (qcnt*4 + qcnt*8 = *12)
  clc
  adc #112
  tay
  lda qsx
  jsr SpawnRoot
  inc qcnt
  lda qcnt
  cmp #6
  bcc @r
  ldx #0
  lda #75
  sta qtm
  rts

QWasps:
  .a16
  .i16
  ldx #2
  stz qcnt
@s:
  lda ealive,x
  bne @n
  lda qcnt
  cmp #2
  bcs @done
  lda #1
  sta ealive,x
  lda #4
  sta etype,x
  lda #3
  sta ehp,x
  stz eflash,x
  stz eaux,x
  stz evx,x
  stz efxt,x
  stz edir,x
  lda #20
  sta etim,x
  lda qcnt
  beq :+
  lda #(200 << 8)
  bra :++
: lda #(48 << 8)
: sta ex,x
  lda #(150 << 8)
  sta ey,x
  inc qcnt
@n:
  inx
  inx
  cpx #12
  bcc @s
@done:
  ldx #0
  lda qcnt
  bne :+
  jmp QRootLine
: lda #90
  sta qtm
  rts

; draw: write boss tiles into the BG1 map buffer + choose palette
DrawQueen:
  .a16
  .i16
  lda #0
  ldy qph
  beq :+
  lda #1
: sta qpal
  lda eflash,x
  beq @nf
  and #$0002
  beq @nf
  lda #2
  sta qpal
  bra @pl
@nf:
  lda qeye
  beq @pl
  lda blink
  and #$0004
  beq @pl
  lda #3
  ldy qph
  beq :+
  lda #4
: sta qpal
@pl:
  lda qpal
  asl
  asl
  asl
  asl
  asl
  clc
  adc #.loword(boss_pal)
  ldy theme
  cpy #2
  bne :+
  sec
  sbc #.loword(boss_pal)
  clc
  adc #.loword(boss2_pal)
: sta qpsrc
  lda #1
  sta qpalon
  sta bigdma
  phx
  ldx #0
@t:
  lda theme
  cmp #2
  beq @m2
  lda f:boss_map,x
  bra @m3
@m2:
  lda f:boss2_map,x
@m3:
  cmp #$FFFF
  beq @done
  sta tmpa
  and #$00FF
  asl
  sta tmpx
  lda tmpa
  xba
  and #$00FF
  asl
  asl
  asl
  asl
  asl
  asl
  clc
  adc tmpx
  tay
  lda theme
  cmp #2
  beq @m4
  lda f:boss_map+2,x
  bra @m5
@m4:
  lda f:boss2_map+2,x
@m5:
  ora #$1000
  sta map,y
  inx
  inx
  inx
  inx
  bra @t
@done:
  plx
  rts

fan_v:
  .word $FEB0,$00B0
  .word $FF60,$0120
  .word $0000,$0160
  .word $00A0,$0120
  .word $0150,$00B0
circ_v:
  .word $0130,$0000
  .word $0119,$0074
  .word $00D7,$00D7
  .word $0074,$0119
  .word $0000,$0130
  .word $FF8C,$0119
  .word $FF29,$00D7
  .word $FEE7,$0074
  .word $FED0,$0000
  .word $FEE7,$FF8C
  .word $FF29,$FF29
  .word $FF8C,$FEE7
  .word $0000,$FED0
  .word $0074,$FEE7
  .word $00D7,$FF29
  .word $0119,$FF8C
