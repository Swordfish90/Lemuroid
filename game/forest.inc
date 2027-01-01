; ======================================================================
; FOREST ENEMIES (plant = etype 3, wasp = etype 4), enemy bullets, roots
; ======================================================================
; X = enemy*2, Y = player*2 -> ftdx, ftdy = player - enemy (pixels), A = manhattan
FDist:
  .a16
  .i16
  lda px,y
  xba
  and #$00FF
  sta ftdx
  lda ex,x
  xba
  and #$00FF
  sta ftdy
  lda ftdx
  sec
  sbc ftdy
  sta ftdx
  lda py,y
  xba
  and #$00FF
  sta ftdy
  lda ey,x
  xba
  and #$00FF
  sta ftd0
  lda ftdy
  sec
  sbc ftd0
  sta ftdy
  lda ftdx
  bpl :+
  eor #$FFFF
  inc
: sta ftd0
  lda ftdy
  bpl :+
  eor #$FFFF
  inc
: clc
  adc ftd0
  rts

; nearest active player: Y = idx*2 ($FFFF none); ftdx/ftdy valid
FTarget:
  .a16
  .i16
  lda active+0
  cmp #1
  bne @one
  lda active+2
  cmp #1
  bne @use0
  ldy #0
  jsr FDist
  sta ftd1
  ldy #2
  jsr FDist
  cmp ftd1
  bcs @use0
  ldy #2
  rts
@use0:
  ldy #0
  jsr FDist
  ldy #0
  rts
@one:
  lda active+2
  cmp #1
  bne @none
  ldy #2
  jsr FDist
  ldy #2
  rts
@none:
  ldy #$FFFF
  rts

; in: ftdx, ftdy, fspd (8.8)  out: fvx, fvy  (8-direction)
FVel:
  .a16
  .i16
  lda ftdx
  bpl :+
  eor #$FFFF
  inc
: sta ftd0
  lda ftdy
  bpl :+
  eor #$FFFF
  inc
: sta ftd1
  lda fspd
  lsr
  sta tmpa
  lda fspd
  lsr
  lsr
  clc
  adc tmpa
  sta fvx
  sta fvy
  lda ftd0
  asl
  cmp ftd1
  bcs :+
  stz fvx
  lda fspd
  sta fvy
  bra @sign
: lda ftd1
  asl
  cmp ftd0
  bcs @sign
  stz fvy
  lda fspd
  sta fvx
@sign:
  lda ftdx
  bpl :+
  lda #0
  sec
  sbc fvx
  sta fvx
: lda ftdy
  bpl :+
  lda #0
  sec
  sbc fvy
  sta fvy
: rts

; hurt player Y (idx*2) by 1
HurtP:
  .a16
  .i16
  lda inv,y
  bne @r
  lda hp,y
  sec
  sbc #1
  sta hp,y
  SFX 6
  sep #$20
  .a8
  lda #12
  sta shk
  rep #$20
  .a16
  lda hp,y
  beq @dead
  bmi @dead
  lda invdur,y
  sta inv,y
  rts
@dead:
  lda #0
  sta hp,y
  lda #2
  sta active,y
@r:
  rts

; X = enemy: shoot a bullet with velocity fvx/fvy
EShoot:
  .a16
  .i16
  lda ex,x
  clc
  adc #$0400
  sta tmpx
  lda ey,x
  clc
  adc #$0400
  sta tmpy
EShootXY:
  ldy #0
@f:
  lda ebl,y
  beq @free
  iny
  iny
  cpy #16
  bcc @f
  rts
@free:
  lda tmpx
  sta ebx,y
  lda tmpy
  sta eby,y
  lda fvx
  sta ebvx,y
  lda fvy
  sta ebvy,y
  lda fkind
  sta ebk,y
  lda #150
  sta ebl,y
  SFX 4
  rts

; A = x px, Y = y px : new root hazard
SpawnRoot:
  .a16
  .i16
  sta tmpa
  ldx #0
@f:
  lda rootl,x
  beq @free
  inx
  inx
  cpx #8
  bcc @f
  rts
@free:
  lda tmpa
  sta rtx,x
  tya
  sta rty,x
  lda #90
  sta rootl,x
  rts

UpdateEBul:
  .a16
  .i16
  ldx #0
@l:
  lda ebl,x
  bne @live
  jmp @n
@live:
  dec ebl,x
  lda ebx,x
  clc
  adc ebvx,x
  sta ebx,x
  lda eby,x
  clc
  adc ebvy,x
  sta eby,x
  lda ebx,x
  xba
  and #$00FF
  clc
  adc #8
  sta nx1
  lda eby,x
  xba
  and #$00FF
  clc
  adc #8
  sta ny1
  lda nx1
  ldy ny1
  jsr Solid
  bcc @fly
  stz ebl,x
  jmp @n
@fly:
  lda #9
  sta nw
  sta nh
  ldy #0
@p:
  lda active,y
  cmp #1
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
  stz ebl,x
  lda ebk,x
  beq @dmg
  cmp #1
  bne @fz
  lda #120
  sta pslow,y
  jmp @n
@fz:
  lda #60
  sta pfrz,y
  jmp @n
@dmg:
  phx
  jsr HurtP
  plx
  jmp @n
@pn:
  iny
  iny
  cpy #4
  bcc @p
  ; draw
  txa
  asl
  clc
  adc #160
  tay
  lda eby,x
  xba
  and #$00FF
  dec
  xba
  sta tmpn
  lda ebx,x
  xba
  and #$00FF
  ora tmpn
  sta oam+0,y
  lda #(40 | ($2C << 8))
  sta oam+2,y
@n:
  inx
  inx
  cpx #16
  bcs :+
  jmp @l
: rts

UpdateRoots:
  .a16
  .i16
  ldx #0
@l:
  lda rootl,x
  bne @lv
  jmp @n
@lv:
  dec rootl,x
  lda rootl,x
  cmp #30
  bcs @warn
  ; active: hit players
  lda rtx,x
  clc
  adc #8
  sta nx1
  lda rty,x
  clc
  adc #8
  sta ny1
  lda #13
  sta nw
  sta nh
  ldy #0
@p:
  lda active,y
  cmp #1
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
  phx
  jsr HurtP
  plx
@pn:
  iny
  iny
  cpy #4
  bcc @p
  lda rootl,x
  bra @draw
@warn:
  lda rootl,x
  and #$0004
  beq @n
  lda #0
@draw:
  txa
  asl
  clc
  adc #192
  tay
  lda rty,x
  dec
  and #$00FF
  xba
  sta tmpn
  lda rtx,x
  and #$00FF
  ora tmpn
  sta oam+0,y
  lda rootl,x
  cmp #30
  bcc :+
  lda #(38 | ($2E << 8))
  bra @st
: lda #(38 | ($2E << 8))
@st:
  sta oam+2,y
@n:
  inx
  inx
  cpx #8
  bcs :+
  jmp @l
: rts

; ---- per-enemy AI for etype>=3 (called from UpdateEnemy when idle) ----
FEnemy:
  .a16
  .i16
  lda etype,x
  cmp #4
  bne @plant
  jmp @wasp
@plant:
  stz evx,x
  jsr FTarget
  cpy #$FFFF
  beq @pr
  jsr FDistAgain
  lda eaux,x
  beq @idle
  dec eaux,x
  lda #1
  sta evx,x
  lda eaux,x
  cmp #1
  bne @pr
  ; fire a seed
  lda #$0180
  sta fspd
  jsr FVel
  stz fkind
  lda theme
  cmp #2
  bne :+
  lda #1
  sta fkind
: jsr EShoot
  stz fkind
  bra @pr
@idle:
  lda etim,x
  beq @rdy
  dec etim,x
  bra @near
@rdy:
  lda ftd2
  cmp #40
  bcc @near
  cmp #170
  bcs @near
  lda #24
  sta eaux,x
  lda #120
  sta etim,x
@near:
  lda ftd2
  cmp #26
  bcs @pr
  lda #1
  sta evx,x
@pr:
  rts
@wasp:
  lda eaux,x
  cmp #1
  beq @aim
  cmp #2
  beq @dash
  cmp #3
  bne @patrol
  ; rest
  lda etim,x
  beq @torest
  dec etim,x
  rts
@torest:
  stz eaux,x
  lda #20
  sta etim,x
  rts
@aim:
  lda etim,x
  beq @launch
  dec etim,x
  rts
@launch:
  jsr FTarget
  cpy #$FFFF
  bne :+
  stz eaux,x
  rts
: lda #$0300
  sta fspd
  jsr FVel
  lda fvx
  sta evx,x
  lda fvy
  sta evy,x
  lda #2
  sta eaux,x
  lda #26
  sta etim,x
  rts
@dash:
  lda etim,x
  beq @dend
  dec etim,x
  lda ex,x
  clc
  adc evx,x
  sta ex,x
  lda ey,x
  clc
  adc evy,x
  sta ey,x
  jmp WaspClamp
@dend:
  lda #3
  sta eaux,x
  lda #45
  sta etim,x
  rts
@patrol:
  lda etim,x
  bne @pmove
  ; choose new direction and maybe start an attack
  jsr FTarget
  cpy #$FFFF
  beq @pdir
  jsr FDistAgain
  lda ftd2
  cmp #150
  bcs @pdir
  jsr Rand
  and #$0003
  bne @pdir
  lda #1
  sta eaux,x
  lda #60
  sta etim,x
  rts
@pdir:
  jsr Rand
  sta tmpn
  and #$0003
  asl
  sta edir,x
  lda tmpn
  xba
  and #$001F
  clc
  adc #20
  sta etim,x
  rts
@pmove:
  dec etim,x
  lda edir,x
  tay
  lda ex,x
  clc
  adc wasp_dx,y
  sta ex,x
  lda ey,x
  clc
  adc wasp_dy,y
  sta ey,x
  jmp WaspClamp

; keep wasp inside the room (flies over bushes)
WaspClamp:
  .a16
  .i16
  lda ex,x
  cmp #(16 << 8)
  bcs :+
  lda #(16 << 8)
  sta ex,x
: lda ex,x
  cmp #(224 << 8)
  bcc :+
  lda #(224 << 8)
  sta ex,x
: lda ey,x
  cmp #(48 << 8)
  bcs :+
  lda #(48 << 8)
  sta ey,x
: lda ey,x
  cmp #(192 << 8)
  bcc :+
  lda #(192 << 8)
  sta ey,x
: rts

; recompute distance for Y target -> ftd2
FDistAgain:
  .a16
  .i16
  jsr FDist
  sta ftd2
  rts

wasp_dx: .word $0080,0,$FF80,0
wasp_dy: .word 0,$0080,0,$FF80
