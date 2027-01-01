; ======================================================================
; ELEMENTS: 1 earth, 2 air, 3 ice, 4 lightning, 5 fire
; wheel chord: L + (X earth, A air, B ice, Y lightning, R fire)
; ======================================================================
chord_m: .word $0040,$0080,$8000,$4000,$0010
elbit:   .word 0,2,4,8,16,32

; X = player*2. Called at start of UpdatePlayer
ElemChord:
  .a16
  .i16
  lda pfrz,x
  beq @nf
  dec pfrz,x
  stz joy,x
  rts
@nf:
  lda pslow,x
  beq @ns
  dec pslow,x
  lda blink
  and #$0001
  beq @ns
  lda joy,x
  and #$F0FF
  sta joy,x
@ns:
  lda joy,x
  and #$0020
  bne :+
  rts
: lda joy,x
  eor joyold,x
  and joy,x
  sta tmpa
  ldy #0
@l:
  lda tmpa
  and chord_m,y
  bne @got
  iny
  iny
  cpy #10
  bcc @l
  bra @mask
@got:
  tya
  lsr
  inc
  sta tmpn             ; element 1..5
  asl
  tay
  lda eown,x
  and elbit,y
  beq @mask
  lda tmpn
  sta elem,x
  lda mp,x
  cmp #2
  bcc @mask
  sec
  sbc #2
  sta mp,x
  lda #14
  sta acool,x
  phx
  jsr CastSpell
  plx
@mask:
  lda joy,x
  and #$3F2F
  sta joy,x
  rts

; X = enemy*2.  A = 1 -> skip AI this frame
EnemyStatus:
  .a16
  .i16
  lda efxt,x
  bne :+
@ok:
  lda #0
  rts
: dec efxt,x
  lda efxk,x
  cmp #3
  beq @ice
  cmp #4
  beq @lit
  cmp #5
  beq @fire
  bra @ok
@ice:
  lda etype,x
  cmp #5
  beq @slow
  cmp #2
  beq @slow
  lda #1
  rts
@slow:
  lda blink
  and #1
  rts
@lit:
  lda efxt,x
  and #$003F
  cmp #30
  bcs @ok
  lda #1
  rts
@fire:
  lda efxt,x
  and #$003F
  bne @ok
  lda #1
  sta tmpn
  stz hitel
  stz owner
  phx
  jsr DamageEnemy
  plx
  lda #0
  rts

; called from DamageEnemy before damage is applied: X = enemy, tmpn = damage
ApplyElem:
  .a16
  .i16
  lda hitel
  bne :+
  rts
: cmp #1
  bne @nearth
  inc tmpn
  lda etype,x
  cmp #5
  bne @rx
  lda theme
  cmp #1
  bne @rx
  lda tmpn
  lsr
  clc
  adc tmpn
  sta tmpn
  rts
@rx:
  rts
@nearth:
  cmp #2
  bne :+
  lda etype,x
  cmp #5
  bne @ry
  lda theme
  cmp #2
  bne @ry
  lda tmpn
  lsr
  clc
  adc tmpn
  sta tmpn
  rts
@ry:
  rts
:
  cmp #3
  bne @nice
  lda #90
  ldy #3
  bra @set
@nice:
  cmp #4
  bne @nlit
  lda #300
  ldy #4
  bra @set
@nlit:
  cmp #5
  bne @r
  lda #192
  ldy #5
@set:
  sta efxt,x
  tya
  sta efxk,x
  lda etype,x
  cmp #5
  bne @r
  lda theme
  cmp #2
  bne :+
  lda efxk,x
  cmp #3
  bne :+
  stz efxt,x
  stz efxk,x
  rts
: lda efxt,x
  cmp #120
  bcc @r
  lda #120
  sta efxt,x
@r:
  rts

; X = player: give element for this floor to everyone
GiveElem:
  .a16
  .i16
  lda floor
  cmp #6
  bcs @no
  sta tmpn
  asl
  tay
  ldx #0
@p:
  lda eown,x
  ora elbit,y
  sta eown,x
  lda elem,x
  bne :+
  lda tmpn
  sta elem,x
: inx
  inx
  cpx #4
  bcc @p
  lda tmpn
  dec
  asl
  tay
  lda el_names,y
  sta msgptr
  lda #240
  sta msgt
  sec
  rts
@no:
  clc
  rts
el_names: .word s_e1,s_e2,s_e3,s_e4,s_e5
s_e1: .asciiz "PODER DE TIERRA"
s_e2: .asciiz "PODER DE AIRE"
s_e3: .asciiz "PODER DE HIELO"
s_e4: .asciiz "PODER DE RAYO"
s_e5: .asciiz "PODER DE FUEGO"
