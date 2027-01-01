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
clr_start:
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
pspd:     .res 4
swb:      .res 4
tri:      .res 4
mp:       .res 4
mmp:      .res 4
bdmg:     .res 4
invdur:   .res 4
mreg:     .res 4
acool:    .res 4
ex:       .res 12
ey:       .res 12
ekx:      .res 12
bcl:      .res 4
eky:      .res 12
ehp:      .res 12
edir:     .res 12
etim:     .res 12
eflash:   .res 12
ealive:   .res 12
etype:    .res 12
prx:      .res 12
pry:      .res 12
pdx:      .res 12
pdy:      .res 12
plife:    .res 12
pown:     .res 12
eaux:     .res 12
evx:      .res 12
evy:      .res 12
ebl:      .res 16
ebk:      .res 16
fkind:    .res 2
pslow:    .res 4
pfrz:     .res 4
ebx:      .res 16
eby:      .res 16
ebvx:     .res 16
ebvy:     .res 16
rootl:      .res 8
rtx:      .res 8
rty:      .res 8
ftdx:     .res 2
ftdy:     .res 2
ftd0:     .res 2
ftd1:     .res 2
ftd2:     .res 2
fspd:     .res 2
fvx:      .res 2
fvy:      .res 2
qst:      .res 2
qtm:      .res 2
qph:      .res 2
qatk:     .res 2
qcnt:     .res 2
qgap:     .res 2
qeye:     .res 2
qpal:     .res 2
qpalon:   .res 2
qpsrc:    .res 2
qsx:      .res 2
qsy:      .res 2
eown:     .res 4
elfl:     .res 2
hitel:    .res 2
pelem:    .res 12
efxk:     .res 12
efxt:     .res 12
clr_end:
rtype:    .res 50
rvis:     .res 50
rclr:     .res 50
rlist:    .res 50
ridx:     .res 2
bright:   .res 2
transt:   .res 2
transk:   .res 2
floor:    .res 2
theme:    .res 2
thmdma:   .res 2
rn:       .res 2
target:   .res 2
msgptr:   .res 2
msgt:     .res 2
trig:     .res 2
trigdir:  .res 2
who:      .res 2
dval:     .res 2
dirv:     .res 2
nbi:      .res 2
nbn:      .res 2
nbr:      .res 2
nbc:      .res 2
nbk:      .res 2
bestd:    .res 2
bestr:    .res 2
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
eidx:     .res 2
pcur:     .res 2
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
xpn:      .res 2
mr:       .res 2
mc:       .res 2
rmap:     .res 256

.segment "BSS"
sndtog: .res 1
tmp0: .res 1
scrid: .res 2
scrvar: .res 2
scchr: .res 2
scsize: .res 2
scpal: .res 2
scmap: .res 2
msel: .res 2
kc: .res 4
kr: .res 4
kdone: .res 4
nlen: .res 4
pname0: .res 10
pname1: .res 10
tattr: .res 2
tcnt: .res 2
elem: .res 4
palp: .res 4
role: .res 4
pc0: .res 2
pc1: .res 2
pl: .res 2
pm: .res 2
pr: .res 2
ro: .res 2
mcnt: .res 2
mb: .res 2
mbrk: .res 2
hshow: .res 2
bmax: .res 2
hb: .res 2
hy: .res 2
hpx: .res 2
hcnt: .res 2
hrem: .res 2
tmpa: .res 2
tmpb: .res 2
shk: .res 1
.segment "MAPBUF"
map:      .res 2048

.segment "OAMBUF"
oam:      .res 544

.segment "HEADER"
  .byte "MAZMORRA ARCANA      "
  .byte $20, $00, $08, $00, $01, $33, $00
  .word $0000, $0000

.segment "VECTORS"
  .word 0, 0
  .word Dummy, Dummy, Dummy, Nmi
  .word 0, Dummy
  .word 0, 0
  .word Dummy, 0, Dummy, Dummy
  .word Reset, Dummy

.segment "SCR0"
s0_chr: .incbin "scr0_chr.bin"
s0_pal: .incbin "scr0_pal.bin"
s0_maps: .incbin "scr0_maps.bin"
.segment "SCR1"
s1_chr: .incbin "scr1_chr.bin"
s1_pal: .incbin "scr1_pal.bin"
s1_maps: .incbin "scr1_maps.bin"
.segment "SCR2"
s2_chr: .incbin "scr2_chr.bin"
s2_pal: .incbin "scr2_pal.bin"
s2_maps: .incbin "scr2_maps.bin"
.segment "SCR3"
s3_chr: .incbin "scr3_chr.bin"
s3_pal: .incbin "scr3_pal.bin"
s3_maps: .incbin "scr3_maps.bin"
.segment "RODATA"
scr_tab:
  .word .LOWORD(s0_chr), s0_pal - s0_chr, .LOWORD(s0_pal), .LOWORD(s0_maps)
  .word .LOWORD(s1_chr), s1_pal - s1_chr, .LOWORD(s1_pal), .LOWORD(s1_maps)
  .word .LOWORD(s2_chr), s2_pal - s2_chr, .LOWORD(s2_pal), .LOWORD(s2_maps)
  .word .LOWORD(s3_chr), s3_pal - s3_chr, .LOWORD(s3_pal), .LOWORD(s3_maps)
chartab_tr: .incbin "chartab_tr.bin"
pal_txt: .incbin "pal_txt.bin"
kx_p1: .word 16,35,54,73,92,111
ky_t:  .word 91,110,129,148,167
shk_tab: .byte 0,2,0,254,0
chartab:  .incbin "chartab.bin"
zeros:    .word 0
bg_chr:   .incbin "bg_chr.bin"
bg_chr_end:
.segment "RODATA2"
spc_img: .incbin "spc.bin"
spc_img_end:
obj_chr:  .incbin "obj_chr.bin"
obj_chr_end:
boss_chr:   .incbin "boss_chr.bin"
boss_chr_end:
boss2_chr:  .incbin "boss2_chr.bin"
boss2_chr_end:
boss2_map:  .incbin "boss2_map.bin"
boss2_pal:  .incbin "boss2_pal.bin"
dun_ice:    .incbin "dun_ice.bin"
boss_map:   .incbin "boss_map.bin"
boss_pal:   .incbin "boss_pal.bin"
dun_cave:   .incbin "dun_cave.bin"
dun_forest: .incbin "dun_forest.bin"
.segment "RODATA"
tilemap:  .incbin "tilemap.bin"
tilemap_end:
room:     .incbin "room.bin"
room_f:   .incbin "room_f.bin"
room_fb:  .incbin "room_fb.bin"
pal_forest: .incbin "pal_bg_forest.bin"
pal_ice:  .incbin "pal_bg_ice.bin"
pal67_forest: .incbin "pal67_forest.bin"
pal67_ice: .incbin "pal67_ice.bin"
room_i:   .incbin "room_i.bin"
room_ib:  .incbin "room_ib.bin"
meta_tab: .incbin "meta_tab.bin"
pal_bg:   .incbin "pal_bg.bin"
pal_obj:  .incbin "pal_obj.bin"
pal_art:  .incbin "pal_art.bin"
.include "frametab.inc"
face_id:    .word 0, 2, 4, 4
face_flip:  .word $00, $00, $40, $00
sword_dx:   .word 0, 0, $FFF2, 14
sword_dy:   .word 14, $FFF2, 0, 0
sword_id:   .word 6, 6, 7, 7
sword_flip: .word $00, $80, $40, $00
; enemy velocities per type (slime, bat, boss) x dir (down, up, left, right)
evel_dx:  .word 0, 0, $FF80, $0080,  0, 0, $FF40, $00C0,  0, 0, $FFA0, $0060
evel_dy:  .word $0080, $FF80, 0, 0,  $00C0, $FF40, 0, 0,  $0060, $FFA0, 0, 0
cell_dx:  .word 0, 16, $FFF0, 0, 0
cell_dy:  .word 0, 0, 0, 16, $FFF0
; spell velocity by face (down, up, left, right)
sp_vx:    .word 0, 0, $FD00, $0300
sp_vy:    .word $0300, $FD00, 0, 0
rowt:     .word 0,0,0,0,0, 1,1,1,1,1, 2,2,2,2,2, 3,3,3,3,3, 4,4,4,4,4
colt:     .word 0,1,2,3,4, 0,1,2,3,4, 0,1,2,3,4, 0,1,2,3,4, 0,1,2,3,4
door_cells: .word 39, 40, 215, 216, 112, 128, 127, 143
; arrival spots after leaving through up/down/left/right: P1 x,y, P2 x,y
arrive:   .word 104, 176, 128, 176
          .word 104, 44, 128, 44
          .word 224, 104, 224, 120
          .word 16, 104, 16, 120
item_names: .word s_i0, s_i1, s_i2, s_i3, s_i4, s_i5, s_i6, s_i7
item_fx:    .word Fx0, Fx1, Fx2, Fx3, Fx4, Fx5, Fx6, Fx7
s_title:  .asciiz "MAZMORRA ARCANA"
s_by:     .asciiz "UN JUEGO DE CUCHITOGAMES"
s_push:   .asciiz "PULSA START"
s_one:    .asciiz "1 JUGADOR"
s_two:    .asciiz "2 JUGADORES"
s_copy:   .asciiz "2026 CUCHITOGAMES"
s_p1:     .asciiz "P1"
s_p2:     .asciiz "P2"
s_hp:     .asciiz "HP:"
s_lv:     .asciiz "LV:"
s_xp:     .asciiz "XP:"
s_mp:     .asciiz "MP:"
s_slash:  .asciiz "/"
s_join:   .asciiz "P2 PULSA START"
s_piso:   .asciiz "PISO:"
s_selmap: .asciiz "SELECT:MAPA"
s_pisoc: .asciiz "PISO"
s_found:  .asciiz "COFRE:"
s_boss:   .asciiz "JEFE VENCIDO!"
s_clear:  .asciiz "SALA LIMPIA"
s_over:   .asciiz "FIN DEL JUEGO"
s_reach:  .asciiz "PISO ALCANZADO:"
s_dead:   .asciiz "VUELVE A INTENTARLO"
s_load:   .asciiz "CARGANDO PISO"
s_mapt:   .asciiz "MAPA DEL PISO"
s_legend: .asciiz "S INICIO  C COFRE  B JEFE"
s_back:   .asciiz "SELECT: VOLVER"
s_i0:     .asciiz "CORAZON DE ORO +2"
s_i1:     .asciiz "ESPADA ARDIENTE"
s_i2:     .asciiz "BOTAS ALADAS"
s_i3:     .asciiz "LIBRO DE FUEGO X3"
s_i4:     .asciiz "ANILLO DE MANA +4"
s_i5:     .asciiz "BOMBA GRANDE"
s_i6:     .asciiz "ESCUDO DE ROBLE"
s_i7:     .asciiz "POCION MAGICA"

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


UploadSpc:
  A8
  rep #$10
  .i16
: lda $2140
  cmp #$AA
  bne :-
: lda $2141
  cmp #$BB
  bne :-
  ldx #$0200
  stx $2142
  lda #$01
  sta $2141
  lda #$CC
  sta $2140
: lda $2140
  cmp #$CC
  bne :-
  ldx #0
  ldy #0
@lp:
  lda f:spc_img,x
  sta $2141
  tya
  sta $2140
: lda $2140
  sta tmp0
  tya
  cmp tmp0
  bne :-
  iny
  inx
  cpx #(spc_img_end - spc_img)
  bne @lp
  ldx #$0600
  stx $2142
  stz $2141
  tya
  clc
  adc #2
  sta $2140
  rts

PlaySfx:
  pha
  lda sndtog
  eor #$80
  sta sndtog
  pla
  ora sndtog
  sta $2140
  rts


.macro SFX n
  pha
  lda #n
  jsr PlaySfx16
  pla
.endmacro

PlaySfx16:
  .a16
  sep #$20
  .a8
  jsr PlaySfx
  rep #$20
  .a16
  rts

; ======================================================================
; New title screens (backgrounds are the user's sketches, in BG2)
; ======================================================================

; A = screen id, X = variant. Loads tiles, palette and map in forced blank.
LoadScr:
  .a16
  .i16
  sta scrid
  stx scrvar
  asl
  asl
  asl
  tay
  lda scr_tab,y
  sta scchr
  lda scr_tab+2,y
  sta scsize
  lda scr_tab+4,y
  sta scpal
  lda scr_tab+6,y
  sta scmap
  A8
  stz $4200
  lda #$80
  sta $2100
  lda #$80
  sta $2115
  ldx #$2000
  stx $2116
  lda #$01
  sta $4300
  lda #$18
  sta $4301
  ldx scchr
  stx $4302
  lda scrid
  clc
  adc #2
  sta $4304
  ldx scsize
  stx $4305
  lda #$01
  sta $420B
  lda #$20
  sta $2121
  stz $4300
  lda #$22
  sta $4301
  ldx scpal
  stx $4302
  ldx #32
  stx $4305
  lda #$01
  sta $420B
  lda #$00
  sta $2121
  ldx scpal
  stx $4302
  ldx #2
  stx $4305
  lda #$01
  sta $420B
  lda #$10
  sta $2121
  ldx #.LOWORD(pal_txt)
  stx $4302
  lda #^pal_txt
  sta $4304
  ldx #32
  stx $4305
  lda #$01
  sta $420B
  lda #$30
  sta $2121
  ldx #(.LOWORD(pal_txt) + 64)
  stx $4302
  ldx #32
  stx $4305
  lda #$01
  sta $420B
  lda #$60
  sta $2108
  lda #$20
  sta $210B
  lda #$13
  sta $212C
  stz $210F
  stz $210F
  stz $2110
  stz $2110
  A16
  jsr LoadMapOnlyBody
  A8
  lda #$81
  sta $4200
  A16
  rts

; map only (already in forced blank when called from LoadScr, else we make it)
LoadMap:
  .a16
  .i16
  stx scrvar
  A8
  stz $4200
  lda #$80
  sta $2100
  A16
  jsr LoadMapOnlyBody
  A8
  lda #$81
  sta $4200
  A16
  rts

LoadMapOnlyBody:
  .a16
  .i16
  lda scrvar
  xba
  asl
  asl
  asl
  and #$FFFF
  sta tmpa
  lda scrvar
  asl
  asl
  asl
  asl
  asl
  asl
  asl
  asl
  asl
  asl
  asl
  clc
  adc scmap
  sta tmpa
  A8
  lda #$80
  sta $2115
  ldx #$6000
  stx $2116
  lda #$01
  sta $4300
  lda #$18
  sta $4301
  ldx tmpa
  stx $4302
  lda scrid
  clc
  adc #2
  sta $4304
  ldx #2048
  stx $4305
  lda #$01
  sta $420B
  A16
  rts

ClrMap:
  .a16
  .i16
  ldx #0
  lda #0
: sta map,x
  inx
  inx
  cpx #2048
  bcc :-
  rts

; X = string, Y = map offset, tattr = palette attr. transparent font.
PutTr:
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
  lda chartab_tr,x
  ora tattr
  sta map,y
  iny
  iny
  bra @l
@done:
  rts

; A = mask, X = player offset. Z clear when newly pressed.
Edge:
  .a16
  sta tmpa
  lda joyold,x
  eor #$FFFF
  and joy,x
  and tmpa
  rts

InitTitle:
  .a16
  .i16
  stz state
  stz menu_ph
  stz menu_sel
  stz msel
  jsr ClrMap
  lda #0
  ldx #0
  jmp LoadScr

; draw a cursor box sprite. A = centre x, Y = centre y, X = oam byte offset
BoxSprite:
  .a16
  .i16
  sec
  sbc #8
  and #$00FF
  sta tmpa
  tya
  sec
  sbc #9
  xba
  and #$FF00
  ora tmpa
  sta oam+32,x
  lda #$2060
  sta oam+34,x
  rts

TitleFrame:
  .a16
  .i16
  lda menu_ph
  asl
  tax
  jmp (tf_tab,x)
tf_tab: .word .LOWORD(TfMenu), .LOWORD(TfPlayers), .LOWORD(TfNames), .LOWORD(TfRole), .LOWORD(TfRole)

TfConfirm:
  ; A: Z clear if A/Start pressed by player 0 (or 1)
  .a16
  ldx #0
  lda #$1080
  jsr Edge
  bne @y
  ldx #2
  lda #$1080
  jsr Edge
@y:
  rts

TfMenu:
  .a16
  .i16
  ldx #0
  lda #$0800
  jsr Edge
  beq @nu
  lda msel
  beq @nu
  dec msel
  SFX 11
  ldx msel
  jsr LoadMap
@nu:
  ldx #0
  lda #$0400
  jsr Edge
  beq @nd
  lda msel
  cmp #2
  bcs @nd
  inc msel
  SFX 11
  ldx msel
  jsr LoadMap
@nd:
  jsr TfConfirm
  beq @r
  lda msel
  bne @r
  SFX 12
  lda #1
  sta menu_ph
  stz menu_sel
  lda #1
  ldx #0
  jmp LoadScr
@r:
  rts

TfPlayers:
  .a16
  .i16
  ldx #0
  lda #$0300
  jsr Edge
  beq @nm
  lda menu_sel
  eor #1
  sta menu_sel
  SFX 11
  ldx menu_sel
  jsr LoadMap
@nm:
  jsr TfConfirm
  beq @r
  SFX 12
  lda #2
  sta menu_ph
  stz kc+0
  stz kc+2
  stz kr+0
  stz kr+2
  stz kdone+0
  stz nlen+0
  stz nlen+2
  stz pname0
  stz pname1
  lda menu_sel
  bne :+
  lda #1
  sta kdone+2
  bra :++
: stz kdone+2
: jsr ClrMap
  ldx #0
  lda menu_sel
  bne :+
  ldx #1
: lda #2
  jmp LoadScr
@r:
  rts

; --------------------------------------------------- name entry
TfNames:
  .a16
  .i16
  ldx #0
  jsr NamePlayer
  ldx #2
  jsr NamePlayer
  ; all done?
  lda kdone+0
  beq @r
  lda kdone+2
  beq @r
  lda #3
  sta menu_ph
  stz role+0
  stz role+2
  jsr ClrMap
  lda #3
  ldx #0
  jmp LoadScr
@r:
  rts

; X = player offset (0/2)
NamePlayer:
  .a16
  .i16
  stx hpx
  lda kdone,x
  beq @sk753
  jmp @draw
@sk753:
  lda #$0800
  jsr Edge
  beq @nu
  ldx hpx
  lda kr,x
  beq @nu
  dec
  sta kr,x
  SFX 11
@nu:
  ldx hpx
  lda #$0400
  jsr Edge
  beq @nd
  ldx hpx
  lda kr,x
  cmp #5
  bcs @nd
  inc
  sta kr,x
  SFX 11
@nd:
  ldx hpx
  lda #$0200
  jsr Edge
  beq @nl
  ldx hpx
  lda kc,x
  beq @nl
  dec
  sta kc,x
  SFX 11
@nl:
  ldx hpx
  lda #$0100
  jsr Edge
  beq @nr
  ldx hpx
  lda kc,x
  cmp #5
  bcs @nr
  inc
  sta kc,x
  SFX 11
@nr:
  ; B = delete
  ldx hpx
  lda #$8000
  jsr Edge
  beq @na
  jsr NameDel
@na:
  ldx hpx
  lda #$0080
  jsr Edge
  bne @sk809
  jmp @draw
@sk809:
  ldx hpx
  lda kr,x
  cmp #5
  bne :+
  jsr NameDel
  bra @draw
: cmp #4
  bne @letter
  lda kc,x
  cmp #2
  bcc @letter
  ; OK
  lda nlen,x
  bne :+
  jsr NameDefault
: ldx hpx
  lda #1
  sta kdone,x
  SFX 12
  bra @draw
@letter:
  ; index = kr*6+kc
  lda kr,x
  asl
  sta tmpa
  asl
  clc
  adc tmpa
  clc
  adc kc,x
  sta tcnt
  lda nlen,x
  cmp #8
  bcs @draw
  ldy hpx
  tya
  beq :+
  ldy #10
  bra :++
: ldy #0
: lda nlen,x
  sta tmpa
  tya
  clc
  adc tmpa
  tay
  lda tcnt
  clc
  adc #'A'
  A8
  sta pname0,y
  lda #0
  sta pname0+1,y
  A16
  inc nlen,x
  SFX 12
@draw:
  ldx hpx
  jsr NameDraw
  rts

NameDel:
  .a16
  .i16
  lda nlen,x
  beq @r
  dec
  sta nlen,x
  sta tmpa
  ldy #0
  txa
  beq :+
  ldy #10
: tya
  clc
  adc tmpa
  tay
  A8
  lda #0
  sta pname0,y
  A16
  SFX 11
@r:
  rts

NameDefault:
  .a16
  .i16
  ldy #0
  txa
  beq :+
  ldy #10
: A8
  lda #'J'
  sta pname0,y
  lda #'U'
  sta pname0+1,y
  lda #'G'
  sta pname0+2,y
  lda #'1'
  cpx #0
  beq :+
  lda #'2'
: sta pname0+3,y
  lda #0
  sta pname0+4,y
  A16
  lda #4
  sta nlen,x
  rts

; draw typed text + cursor box for player X
NameDraw:
  .a16
  .i16
  stx hpx
  ; clear 8 cells of the field row 8 + '_' marker
  lda #((8 * 32 + 4) * 2)
  cpx #0
  beq :+
  lda #((8 * 32 + 20) * 2)
  bra :++
: ldy menu_sel
  bne :+
  lda #((8 * 32 + 12) * 2)
: tay
  sty hy
  ldx #9
  lda #0
@c:
  sta map,y
  iny
  iny
  dex
  bne @c
  ldx hpx
  lda #0
  sta tattr
  ; text
  lda #0
  cpx #0
  beq :+
  lda #10
: clc
  adc #.LOWORD(pname0)
  tax
  ldy hy
  jsr PutTr
  ; underscore after the text
  ldx hpx
  lda kdone,x
  bne @box
  lda nlen,x
  cmp #8
  bcs @box
  asl
  clc
  adc hy
  tay
  ldx #.LOWORD(s_us)
  jsr PutTr
@box:
  ldx hpx
  lda kdone,x
  bne @r
  ; centre of the cursor box
  lda kr,x
  cmp #5
  beq @borrar
  cmp #4
  bne @grid
  lda kc,x
  cmp #2
  bcs @ok
@grid:
  lda kc,x
  asl
  tay
  lda kx_p1,y
  pha
  lda kr,x
  asl
  tay
  lda ky_t,y
  tay
  pla
  bra @pos
@ok:
  lda #94
  ldy #167
  bra @pos
@borrar:
  lda #69
  ldy #191
@pos:
  cpx #0
  bne :+
  pha
  lda menu_sel
  bne @nos
  pla
  clc
  adc #64
  pha
@nos:
  txa
  asl
  asl
  tax
  pla
  jmp BoxSprite
: clc
  adc #126
  pha
  txa
  asl
  asl
  tax
  pla
  jmp BoxSprite
@r:
  rts

s_us: .asciiz "_"

; --------------------------------------------------- role select
TfRole:
  .a16
  .i16
  lda menu_ph
  sec
  sbc #3
  asl
  tax
  stx hpx
  lda #$0300
  jsr Edge
  beq @nm
  ldx hpx
  lda #$0100
  jsr Edge
  beq @left
  ldx hpx
  lda role,x
  inc
  cmp #3
  bcc @sv
  lda #0
  bra @sv
@left:
  ldx hpx
  lda role,x
  dec
  bpl @sv
  lda #2
@sv:
  ldx hpx
  sta role,x
  SFX 11
  ldx hpx
  lda role,x
  tax
  jsr LoadMap
@nm:
  ; name under the selected card
  ldx #((24 * 32 + 0) * 2)
  lda #0
@cl:
  sta map,x
  inx
  inx
  cpx #((26 * 32 + 0) * 2)
  bcc @cl
  ldx hpx
  lda role,x
  asl
  tay
  lda rcx,y
  sta tmpa
  ldy #0
  txa
  beq :+
  ldy #10
: sty hy
  ; length of the name
  ldx hpx
  lda nlen,x
  asl
  asl
  sta tcnt
  lda tmpa
  sec
  sbc tcnt
  lsr
  lsr
  lsr
  asl
  clc
  adc #((25 * 32) * 2)
  tay
  ldx hpx
  lda #$0400
  cpx #0
  beq :+
  lda #$0C00
: sta tattr
  lda hy
  clc
  adc #.LOWORD(pname0)
  tax
  jsr PutTr
  ; confirm
  jsr TfConfirm
  beq @r
  SFX 12
  lda menu_ph
  cmp #3
  bne @go
  lda menu_sel
  beq @go
  lda #4
  sta menu_ph
  stz role+2
  ldx #0
  jsr LoadMap
  rts
@go:
  jmp StartGame
@r:
  rts

rcx: .word 45,129,214

StartGame:
  .a16
  .i16
  jsr ClrMap
  A8
  lda #$11
  sta $212C
  stz $2121
  stz $2122
  stz $2122
  A16
  jmp InitGame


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
  jsr UploadSpc
  lda #$01
  sta $2105
  lda #$10
  sta $2107
  lda #$00
  sta $210B
  lda #$62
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
  ldx #$1400
  stx $2116
  DMA_CH0 $01, $18, boss_chr, (boss_chr_end - boss_chr)
  stz $2121
  DMA_CH0 $00, $22, pal_bg, 32
  lda #$80
  sta $2121
  DMA_CH0 $00, $22, pal_obj, 256
  A16
  ldx #0
  lda #$E000
: sta oam,x
  inx
  inx
  stz oam,x
  inx
  inx
  cpx #512
  bcc :-
  ldx #0
  lda #$0000
: sta oam+512,x
  inx
  inx
  cpx #32
  bcc :-
  lda #$0022
  sta oam+512
  lda #.LOWORD(pal_art)
  sta palp+0
  sta palp+2
  lda #$ACE1
  sta rng
  lda #15
  sta bright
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
  lda state
  cmp #4
  bne @notrans
  jsr TransFrame
  jmp MainLoop
@notrans:
  jsr ClearOam
  lda state
  beq @title
  cmp #1
  beq @play
  cmp #3
  beq @map
  jsr OverFrame
  jmp MainLoop
@map:
  jsr MapFrame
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
  lda #$E000
: sta oam,x
  inx
  inx
  inx
  inx
  cpx #256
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


OldInitTitle:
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


OldTitleFrame:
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
  cmp #2
  bcc :+
  jmp RoleSel
: lda menu_ph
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
  sta oam+32
  lda #(14 | ($20 << 8))
  sta oam+34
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
  lda #2
  sta menu_ph
  stz role+0
  stz role+2
@done:
  rts

s_elige:  .asciiz "ELIGE TU ROL"
s_jug1:   .asciiz "JUGADOR 1"
s_jug2:   .asciiz "JUGADOR 2"
s_rn0:    .asciiz "<  ESPADACHIN  >"
s_rn1:    .asciiz "<     MAGO     >"
s_rn2:    .asciiz "<   ARQUERO    >"
s_rd0:    .asciiz "VIDA ALTA  ESPADA"
s_rd1:    .asciiz "MUCHO MANA  MAGIA"
s_rd2:    .asciiz "FLECHAS RAPIDAS"
s_rok:    .asciiz "A O START: LISTO"

RoleSel:
  .a16
  .i16
  lda #$E000
  sta oam+32
  lda menu_ph
  sec
  sbc #2
  asl
  tax
  stx hpx
  lda menu_ph
  cmp #3
  beq :+
  TXT s_jug1, 12, 14
  bra :++
: TXT s_jug2, 12, 14
: TXT s_elige, 10, 12
  ldx hpx
  lda role,x
  asl
  tay
  lda rn_tab,y
  tax
  ldy #((17 * 32 + 8) * 2)
  jsr PutText
  ldx hpx
  lda role,x
  asl
  tay
  lda rd_tab,y
  tax
  ldy #((19 * 32 + 7) * 2)
  jsr PutText
  TXT s_rok, 8, 21
  ldx hpx
  lda joy,x
  and #$0300
  beq @nomove
  lda joyold,x
  and #$0300
  bne @nomove
  lda joy,x
  and #$0100
  beq @left
  lda role,x
  inc
  cmp #3
  bcc @sv
  lda #0
  bra @sv
@left:
  lda role,x
  dec
  bpl @sv
  lda #2
@sv:
  sta role,x
  SFX 11
@nomove:
  ldx hpx
  lda joy,x
  and #$1080
  beq @rd
  lda joyold,x
  and #$1080
  bne @rd
  SFX 12
  lda menu_ph
  cmp #3
  beq @start
  lda menu_sel
  beq @start
  lda #3
  sta menu_ph
  rts
@start:
  jmp InitGame
@rd:
  rts

rn_tab: .word .LOWORD(s_rn0), .LOWORD(s_rn1), .LOWORD(s_rn2)
rd_tab: .word .LOWORD(s_rd0), .LOWORD(s_rd1), .LOWORD(s_rd2)


OverFrame:
  .a16
  .i16
  ldx #0
  jsr NewStart
  beq @r
  jsr InitTitle
@r:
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
  lda bright
  sta $2100
  lda shk
  beq @noshk
  dec shk
  lda #0
  xba
  lda shk
  and #3
  tax
  lda shk_tab,x
  sta $210D
  stz $210D
  lda shk_tab+1,x
  sta $210E
  stz $210E
  bra @shkd
@noshk:
  stz $210D
  stz $210D
  stz $210E
  stz $210E
@shkd:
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
  lda #$A0
  sta $2121
  stz $4300
  lda #$22
  sta $4301
  ldx palp+0
  stx $4302
  lda #^pal_art
  sta $4304
  ldx #32
  stx $4305
  lda #$01
  sta $420B
  lda #$B0
  sta $2121
  ldx palp+2
  stx $4302
  ldx #32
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
  lda thmdma
  bne :+
  jmp @nothm
: cmp #1
  beq @st1
  cmp #2
  bne @st3chk
  lda #3
  sta thmdma
  jmp @nothm
@st3chk:
  stz thmdma
  ; stage 3: boss tiles for this theme
  lda theme
  bne :+
  jmp @nothm
: lda #$80
  sta $2115
  ldx #$1400
  stx $2116
  lda #$01
  sta $4300
  lda #$18
  sta $4301
  lda theme
  cmp #2
  beq @b2
  ldx #.loword(boss_chr)
  stx $4302
  ldx #(boss_chr_end - boss_chr)
  bra @bset
@b2:
  ldx #.loword(boss2_chr)
  stx $4302
  ldx #(boss2_chr_end - boss2_chr)
@bset:
  stx $4305
  lda #^boss_chr
  sta $4304
  lda #$01
  sta $420B
  jmp @nothm
@st1:
  lda #2
  sta thmdma
  lda #$80
  sta $2115
  ldx #$0000
  stx $2116
  lda #$01
  sta $4300
  lda #$18
  sta $4301
  ldx #.loword(dun_cave)
  lda theme
  beq @thg
  ldx #.loword(dun_forest)
  cmp #2
  bne @thg
  ldx #.loword(dun_ice)
@thg:
  stx $4302
  lda #^dun_cave
  sta $4304
  ldx #1312
  stx $4305
  lda #$01
  sta $420B
  stz $2121
  stz $4300
  lda #$22
  sta $4301
  ldx #.loword(pal_bg)
  lda theme
  beq @tpg
  ldx #.loword(pal_forest)
  cmp #2
  bne @tpg
  ldx #.loword(pal_ice)
@tpg:
  stx $4302
  lda #^pal_forest
  sta $4304
  ldx #32
  stx $4305
  lda #$01
  sta $420B
  ; OBJ palettes 6 and 7
  lda #$E0
  sta $2121
  ldx #.loword(pal67_forest)
  lda theme
  cmp #2
  bne :+
  ldx #.loword(pal67_ice)
: stx $4302
  lda #^pal_forest
  sta $4304
  ldx #64
  stx $4305
  lda #$01
  sta $420B
@nothm:
  lda qpalon
  beq @noq
  stz qpalon
  lda #$40
  sta $2121
  stz $4300
  lda #$22
  sta $4301
  ldx qpsrc
  stx $4302
  lda #^boss_pal
  sta $4304
  ldx #32
  stx $4305
  lda #$01
  sta $420B
@noq:
  lda #1
  sta nmiflag
  rep #$30
  .a16
  .i16
  ply
  plx
  pla
  rti

; ======================================================================
; Solid: A = x pixel, Y = y pixel. Carry set = blocked. Cell values: odd = solid.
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
  lda rmap,y
  and #$0001
  bne @solid
  clc
  rts
@solid:
  sec
  rts

InitOver:
  .a16
  .i16
  SFX 13
  lda #2
  sta state
  jsr FillMap
  jsr BrickFrame
  ldx #.LOWORD(s_over)
  ldy #((8 * 32 + 9) * 2)
  jsr PutText
  ldx #.LOWORD(s_reach)
  ldy #((12 * 32 + 7) * 2)
  jsr PutText
  lda floor
  ldy #((12 * 32 + 23) * 2)
  jsr PutDec2
  ldx #.LOWORD(s_dead)
  ldy #((16 * 32 + 6) * 2)
  jsr PutText
  ldx #.LOWORD(s_push)
  ldy #((20 * 32 + 10) * 2)
  jsr PutText
  lda #1
  sta bigdma
  rts

; ----------------------------------------------------------------------
InitPlayerStats:                ; X = player index * 2
  .a16
  .i16
  lda #3
  sta hp,x
  sta mhp,x
  lda #1
  sta lvl,x
  stz xp,x
  lda #$0140
  sta pspd,x
  lda #6
  sta mp,x
  sta mmp,x
  lda #4
  sta bdmg,x
  lda #60
  sta invdur,x
  lda role,x
  beq @sw
  cmp #1
  beq @mg
  lda #$0150
  sta pspd,x
  rts
@sw:
  lda #5
  sta hp,x
  sta mhp,x
  lda #$0128
  sta pspd,x
  rts
@mg:
  lda #10
  sta mp,x
  sta mmp,x
  rts

InitGame:
  .a16
  .i16
  ldx #clr_start
: stz 0,x
  inx
  inx
  cpx #clr_end
  bcc :-
  lda #1
  sta active+0
  lda menu_sel
  beq @one
  lda #1
  sta active+2
@one:
  ldx #0
  jsr InitPlayerStats
  ldx #2
  jsr InitPlayerStats
.ifdef START_FLOOR
  lda #START_FLOOR
.else
  lda #1
.endif
  sta floor
.ifdef ALLELEM
  lda #$003E
  sta eown+0
  sta eown+2
  lda #ALLELEM
  sta elem+0
  sta elem+2
.endif
  stz msgt
  jsr NewFloor
  lda #1
  sta state
  sta bigdma
  rts

NewFloor:
  .a16
  .i16
  stz elfl
  stz theme
  lda floor
  cmp #2
  bcc :+
  lda #1
  sta theme
  lda floor
  cmp #3
  bcc :+
  lda #2
  sta theme
: lda #1
  sta thmdma
  jsr GenDungeon
  lda #12
  sta ridx
.ifdef TESTROOM
  ldx #0
@tf:
  lda rtype,x
  cmp #TESTROOM
  beq @tfound
  inx
  inx
  cpx #50
  bcc @tf
  bra @tdone
@tfound:
  txa
  lsr
  sta ridx
@tdone:
.endif
  lda #(104 << 8)
  sta px+0
  lda #(128 << 8)
  sta px+2
  lda #(112 << 8)
  sta py+0
  sta py+2
  jmp EnterRoom

; ----------------------------------------------------------------------
; neighbour position: A = room, Y = dir*2 (0 up,2 down,4 left,6 right) -> A (or $FFFF)
NbPos:
  .a16
  .i16
  sta nbi
  asl
  tax
  lda rowt,x
  sta nbr
  lda colt,x
  sta nbc
  cpy #2
  bcc @up
  beq @down
  cpy #4
  beq @left
  lda nbc
  cmp #4
  bcs @none
  lda nbi
  inc
  rts
@up:
  lda nbr
  beq @none
  lda nbi
  sec
  sbc #5
  rts
@down:
  lda nbr
  cmp #4
  bcs @none
  lda nbi
  clc
  adc #5
  rts
@left:
  lda nbc
  beq @none
  lda nbi
  dec
  rts
@none:
  lda #$FFFF
  rts

; like NbPos but $FFFF also when no room exists there
Nb:
  .a16
  .i16
  jsr NbPos
  cmp #$FFFF
  beq @r
  sta nbn
  asl
  tax
  lda rtype,x
  beq @none
  lda nbn
@r:
  rts
@none:
  lda #$FFFF
  rts

; A = room -> A = number of neighbours that exist
CountNb:
  .a16
  .i16
  sta nbk
  stz cnt
  ldy #0
@l:
  lda nbk
  jsr Nb
  cmp #$FFFF
  beq @n
  inc cnt
@n:
  iny
  iny
  cpy #8
  bcc @l
  lda cnt
  rts

GenDungeon:
  .a16
  .i16
  ldx #0
: stz rtype,x
  stz rvis,x
  stz rclr,x
  inx
  inx
  cpx #50
  bcc :-
  lda #2
  sta rtype+24
  lda #12
  sta rlist
  lda #1
  sta rn
  lda floor
  cmp #3
  bcc @f
  lda #3
@f:
  clc
  adc #6
  sta target
  lda #200
  sta stry
@try:
  lda rn
  cmp target
  bcs @done
  dec stry
  beq @done
  jsr Rand
  and #$000F
@mod:
  cmp rn
  bcc @pick
  sec
  sbc rn
  bra @mod
@pick:
  asl
  tax
  lda rlist,x
  sta ecur
  jsr Rand
  and #$0003
  asl
  tay
  lda ecur
  jsr NbPos
  cmp #$FFFF
  beq @try
  sta sidx
  asl
  tax
  lda rtype,x
  bne @try
  lda sidx
  jsr CountNb
  cmp #2
  bcs @try
  lda sidx
  asl
  tax
  lda #1
  sta rtype,x
  lda rn
  asl
  tax
  lda sidx
  sta rlist,x
  inc rn
  jmp @try
@done:
  ; boss = farthest room from the start
  lda #1
  sta bestr
  stz bestd
  ldy #2
@bl:
  lda rlist,y
  sta nbi
  asl
  tax
  lda rowt,x
  sec
  sbc #2
  bpl @r1
  eor #$FFFF
  inc
@r1:
  sta tmpn
  lda colt,x
  sec
  sbc #2
  bpl @c1
  eor #$FFFF
  inc
@c1:
  clc
  adc tmpn
  cmp bestd
  bcc @bn
  beq @bn
  sta bestd
  lda nbi
  sta bestr
@bn:
  iny
  iny
  tya
  lsr
  cmp rn
  bcc @bl
  lda bestr
  asl
  tax
  lda #4
  sta rtype,x
  ; chest = a dead end that is not the boss
  stz bestr
  ldy #2
@cl:
  lda rlist,y
  sta nbi
  asl
  tax
  lda rtype,x
  cmp #1
  bne @cn
  lda nbi
  phy
  jsr CountNb
  ply
  cmp #1
  bne @cn
  lda nbi
  sta bestr
  bra @gotc
@cn:
  iny
  iny
  tya
  lsr
  cmp rn
  bcc @cl
  ; fallback: first normal room
  ldy #2
@fl:
  lda rlist,y
  sta nbi
  asl
  tax
  lda rtype,x
  cmp #1
  beq @ff
  iny
  iny
  bra @fl
@ff:
  lda nbi
  sta bestr
@gotc:
  lda bestr
  asl
  tax
  lda #3
  sta rtype,x
  ; start and chest rooms count as cleared
  lda #1
  sta rclr+24
  sta rclr,x
  sta rvis+24
  rts

; ----------------------------------------------------------------------
BuildRmap:
  .a16
  .i16
  ldx #0
  lda theme
  bne @rf0
: lda room,x
  sta rmap,x
  inx
  inx
  cpx #256
  bcc :-
  bra @rfd
@rf0:
  cmp #2
  beq @ice
@rf:
  lda ridx
  asl
  tay
  lda rtype,y
  cmp #4
  beq @rfb
: lda room_f,x
  sta rmap,x
  inx
  inx
  cpx #256
  bcc :-
  bra @rfd
@rfb:
: lda room_fb,x
  sta rmap,x
  inx
  inx
  cpx #256
  bcc :-
  bra @rfd
@ice:
  lda ridx
  asl
  tay
  lda rtype,y
  cmp #4
  beq @ib
: lda room_i,x
  sta rmap,x
  inx
  inx
  cpx #256
  bcc :-
  bra @rfd
@ib:
: lda room_ib,x
  sta rmap,x
  inx
  inx
  cpx #256
  bcc :-
@rfd:
  lda ridx
  asl
  tax
  lda rclr,x
  beq @closed
  lda #2
  bra @dv
@closed:
  lda #3
@dv:
  sta dval
  stz dirv
@dl:
  ldy dirv
  lda ridx
  jsr Nb
  cmp #$FFFF
  beq @nd
  lda dirv
  asl
  tax
  lda door_cells,x
  sta tmpx
  lda door_cells+2,x
  sta tmpy
  A8
  lda dval
  ldx tmpx
  sta rmap,x
  ldx tmpy
  sta rmap,x
  A16
@nd:
  inc dirv
  inc dirv
  lda dirv
  cmp #8
  bcc @dl
  lda ridx
  asl
  tax
  lda rtype,x
  cmp #3
  bne @nochest
  lda rclr,x
  cmp #2
  bcs @opened
  A8
  lda #6
  sta rmap+119
  A16
  rts
@opened:
  A8
  lda #8
  sta rmap+119
  A16
  rts
@nochest:
  cmp #4
  bne @r
  lda rclr,x
  bne @stairs
  lda theme
  beq @r
  cmp #2
  beq @ys0
  ldy #0
@qs:
  lda q_cells,y
  tax
  lda #7
  A8
  sta rmap,x
  A16
  iny
  iny
  cpy #20
  bcc @qs
  rts
@ys0:
  ldy #0
@ys:
  lda y_cells,y
  tax
  lda #7
  A8
  sta rmap,x
  A16
  iny
  iny
  cpy #56
  bcc @ys
  rts
@stairs:
  A8
  lda #10
  sta rmap+119
  A16
@r:
  rts
q_cells: .word 54,55,56,57,58,70,71,72,73,74
y_cells: .word 53,54,55,56,57,58,59,69,70,71,72,73,74,75,85,86,87,88,89,90,91,101,102,103,104,105,106,107

BuildTilemap:
  .a16
  .i16
  ldx #0
: lda tilemap,x
  sta map,x
  inx
  inx
  cpx #256
  bcc :-
  lda #2
  sta by
@r:
  stz bx
@c:
  lda by
  asl
  asl
  asl
  asl
  clc
  adc bx
  tax
  lda rmap,x
  and #$00FF
  asl
  asl
  asl
  sta tmpn
  lda by
  xba
  lsr
  sta tcol              ; r * 128
  lda bx
  asl
  asl
  clc
  adc tcol
  sta tcol
  ldy tmpn
  ldx tcol
  lda meta_tab,y
  sta map,x
  lda meta_tab+2,y
  sta map+2,x
  lda meta_tab+4,y
  sta map+64,x
  lda meta_tab+6,y
  sta map+66,x
  inc bx
  lda bx
  cmp #16
  bcc @c
  inc by
  lda by
  cmp #14
  bcc @r
  rts

EnterRoom:
  .a16
  .i16
  ldx #0
: stz ealive,x
  stz efxt,x
  stz efxk,x
  stz plife,x
  inx
  inx
  cpx #12
  bcc :-
  stz bombt+0
  stz bombt+2
  stz expt+0
  stz expt+2
  ldx #0
: stz ebl,x
  inx
  inx
  cpx #16
  bcc :-
  ldx #0
: stz rootl,x
  inx
  inx
  cpx #8
  bcc :-
  lda ridx
  asl
  tax
  lda #1
  sta rvis,x
  jsr BuildRmap
  lda ridx
  asl
  tax
  lda rclr,x
  bne @built
  lda rtype,x
  cmp #4
  bne @norm
  jsr SpawnBoss
  bra @built
@norm:
  jsr SpawnNormal
@built:
  jsr BuildTilemap
  lda #1
  sta bigdma
  rts

; ----------------------------------------------------------------------
PlayFrame:
  .a16
  .i16
  lda joy+0
  and #$2000
  beq @nosel
  lda joyold+0
  and #$2000
  bne @nosel
  lda #3
  sta state
  jmp MapBuild
@nosel:
  lda active+2
  bne @p2
  ldx #2
  jsr NewStart
  beq @p2
  lda #1
  sta active+2
  ldx #2
  jsr InitPlayerStats
  lda active+0
  cmp #1
  bne @p2
  lda px+0
  sta px+2
  lda py+0
  sta py+2
@p2:
  stz trig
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
  inc cnt
  jsr DrawEnemy
@enext:
  ldx ecur
  inx
  inx
  cpx #12
  bcc @eloop
  jsr UpdateProj
  jsr UpdateEBul
  jsr UpdateRoots
  ; room cleared?
  lda cnt
  beq :+
  jmp @trig
: lda ridx
  asl
  tax
  lda rclr,x
  bne @trig
  lda #1
  sta rclr,x
  jsr BuildRmap
  jsr BuildTilemap
  lda #1
  sta bigdma
  lda ridx
  asl
  tax
  lda rtype,x
  cmp #4
  bne @norm
  ldx #.LOWORD(s_boss)
  stx msgptr
  lda #200
  sta msgt
  ldx #0
@bh:
  lda active,x
  cmp #1
  bne @bn
  lda mhp,x
  sta hp,x
@bn:
  inx
  inx
  cpx #4
  bcc @bh
  bra @trig
@norm:
  SFX 14
  ldx #.LOWORD(s_clear)
  stx msgptr
  lda #90
  sta msgt
  ldx #0
@nh:
  lda active,x
  cmp #1
  bne @nn
  lda hp,x
  cmp mhp,x
  bcs @nn
  inc hp,x
@nn:
  inx
  inx
  cpx #4
  bcc @nh
@trig:
  lda trig
  beq @tdone
  cmp #1
  bne @t2
  lda #1
  sta transk
  bra @starttrans
@t2:
  cmp #2
  bne @t3
  jsr DoChest
  bra @tdone
@t3:
  lda #3
  sta transk
@starttrans:
  stz transt
  lda #4
  sta state
@tdone:
  lda msgt
  beq @gameover
  dec msgt
@gameover:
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

DoDoor:
  .a16
  .i16
  SFX 9
  lda trigdir
  asl
  tay
  sty dirv
  lda ridx
  jsr Nb
  cmp #$FFFF
  beq @r
  sta ridx
  lda dirv
  asl
  asl
  tax                   ; dir*2 -> *8 bytes per arrive entry
  lda arrive,x
  xba
  sta px+0
  lda arrive+2,x
  xba
  sta py+0
  lda arrive+4,x
  xba
  sta px+2
  lda arrive+6,x
  xba
  sta py+2
  jsr EnterRoom
@r:
  rts

DoChest:
  .a16
  .i16
  SFX 7
  lda ridx
  asl
  tax
  lda rclr,x
  cmp #2
  bcs @r
  lda #2
  sta rclr,x
  lda elfl
  bne @rnd
  jsr GiveElem
  bcc @rnd
  lda #1
  sta elfl
  SFX 12
  jsr BuildRmap
  jsr BuildTilemap
  lda #1
  sta bigdma
  rts
@rnd:
  jsr Rand
  and #$0007
  sta tmpn
  asl
  tay
  lda item_names,y
  sta msgptr
  lda #240
  sta msgt
  lda tmpn
  asl
  tay
  lda item_fx,y
  sta tcol
  ldx who
  jsr DoFx
  jsr BuildRmap
  jsr BuildTilemap
  lda #1
  sta bigdma
@r:
  rts

DoFx:
  .a16
  jmp (tcol)

; item effects: X = player index * 2
Fx0:
  lda mhp,x
  clc
  adc #2
  sta mhp,x
  sta hp,x
  rts
Fx1:
  lda swb,x
  clc
  adc #2
  sta swb,x
  rts
Fx2:
  lda pspd,x
  clc
  adc #$0040
  cmp #$0300
  bcc :+
  lda #$0300
: sta pspd,x
  rts
Fx3:
  lda #1
  sta tri,x
  rts
Fx4:
  lda mmp,x
  clc
  adc #4
  sta mmp,x
  sta mp,x
  rts
Fx5:
  lda bdmg,x
  clc
  adc #3
  sta bdmg,x
  rts
Fx6:
  lda invdur,x
  clc
  adc #60
  sta invdur,x
  rts
Fx7:
  lda mhp,x
  sta hp,x
  lda mmp,x
  clc
  adc #2
  sta mmp,x
  sta mp,x
  rts

DoStairs:
  .a16
  .i16
  SFX 10
  inc floor
  jmp NewFloor

; ----------------------------------------------------------------------
; X = player index * 2
UpdatePlayer:
  .a16
  .i16
  stz moved
  jsr ElemChord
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
  sbc pspd,x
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
  adc pspd,x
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
  sbc pspd,x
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
  adc pspd,x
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
  lda bcl,x
  beq :+
  dec bcl,x
: lda joy,x
  and #$8080
  beq @bomb
  lda joyold,x
  and #$8080
  bne @bomb
  lda role,x
  beq @sw
  lda bcl,x
  bne @bomb
  jsr RangedShot
  bra @bomb
@sw:
  lda #12
  sta swing,x
  SFX 1
@bomb:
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
  SFX 3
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
  SFX 2
@bdone:
  ; mana regeneration
  lda mreg,x
  inc
  sta mreg,x
  cmp #90
  bcc @mok
  stz mreg,x
  lda mp,x
  cmp mmp,x
  bcs @mok
  inc mp,x
@mok:
  lda acool,x
  beq @cast
  dec acool,x
  bra @cell
@cast:
  lda joy,x
  and #$0000
  beq @cell
  lda joyold,x
  and #$0080
  bne @cell
  lda mp,x
  cmp #2
  bcc @cell
  sec
  sbc #2
  sta mp,x
  lda #14
  sta acool,x
  jsr CastSpell
@cell:
  ; what is under the feet?
  lda px,x
  xba
  and #$00FF
  clc
  adc #8
  lsr
  lsr
  lsr
  lsr
  sta tcol
  lda py,x
  xba
  and #$00FF
  clc
  adc #12
  and #$00F0
  clc
  adc tcol
  tay
  lda rmap,y
  and #$00FF
  cmp #2
  beq @door
  cmp #6
  beq @chest
  cmp #10
  beq @stairs
  rts
@door:
  tya
  and #$00F0
  cmp #$0040
  bcc @up
  cmp #$00C0
  bcs @down
  tya
  and #$000F
  cmp #2
  bcc @left
  lda #3
  bra @setd
@up:
  lda #0
  bra @setd
@down:
  lda #1
  bra @setd
@left:
  lda #2
@setd:
  sta trigdir
  lda #1
  sta trig
  rts
@chest:
  lda #2
  sta trig
  stx who
  rts
@stairs:
  lda #3
  sta trig
  rts

; X = player index * 2
RangedShot:
  .a16
  .i16
  lda face,x
  tay
  lda sp_vx,y
  sta tmpx
  lda sp_vy,y
  sta tmpy
  lda role,x
  cmp #2
  beq @arrow
  lda #26
  sta bcl,x
  SFX 4
  jmp SpawnProj
@arrow:
  lda #14
  sta bcl,x
  lda tmpx
  cmp #$8000
  ror
  clc
  adc tmpx
  sta tmpx
  lda tmpy
  cmp #$8000
  ror
  clc
  adc tmpy
  sta tmpy
  SFX 1
  jmp SpawnProj

CastSpell:
  .a16
  .i16
  SFX 4
  lda face,x
  tay
  lda sp_vx,y
  sta tmpx
  lda sp_vy,y
  sta tmpy
  jsr SpawnProj
  lda tri,x
  beq @r
  lda face,x
  cmp #4
  bcs @horiz
  lda tmpx
  pha
  lda tmpy
  pha
  lda #$FF00
  sta tmpx
  jsr SpawnProj
  lda #$0100
  sta tmpx
  jsr SpawnProj
  pla
  pla
  rts
@horiz:
  lda tmpy
  pha
  lda #$FF00
  sta tmpy
  jsr SpawnProj
  lda #$0100
  sta tmpy
  jsr SpawnProj
  pla
@r:
  rts

; X = player, tmpx/tmpy = velocity
SpawnProj:
  .a16
  .i16
  ldy #0
@f:
  lda plife,y
  beq @free
  iny
  iny
  cpy #12
  bcc @f
  rts
@free:
  lda px,x
  sta prx,y
  lda py,x
  sta pry,y
  lda tmpx
  sta pdx,y
  lda tmpy
  sta pdy,y
  lda #50
  sta plife,y
  txa
  sta pown,y
  lda elem,x
  sta pelem,y
  rts

UpdateProj:
  .a16
  .i16
  ldx #0
@pl:
  stx pcur
  lda plife,x
  bne @live
  jmp @pn
@live:
  dec plife,x
  lda prx,x
  clc
  adc pdx,x
  sta prx,x
  lda pry,x
  clc
  adc pdy,x
  sta pry,x
  lda prx,x
  xba
  and #$00FF
  clc
  adc #8
  sta nx1
  lda pry,x
  xba
  and #$00FF
  clc
  adc #8
  sta ny1
  lda nx1
  ldy ny1
  jsr Solid
  bcc @fly
  ldx pcur
  stz plife,x
  jmp @pn
@fly:
  ldy #0
@el:
  lda ealive,y
  bne :+
  jmp @en
: lda eflash,y
  beq :+
  jmp @en
: sty eidx
  lda ex,y
  xba
  and #$00FF
  clc
  adc #8
  sta nx2
  lda ey,y
  xba
  and #$00FF
  clc
  adc #9
  sta ny2
  lda #12
  sta nw
  sta nh
  lda etype,y
  cmp #5
  bne :+
  lda nx2
  clc
  adc #8
  sta nx2
  lda ny2
  clc
  adc #7
  sta ny2
  lda #46
  sta nw
  lda #42
  sta nh
  bra @nb
: cmp #2
  bne @nb
  lda nx2
  clc
  adc #8
  sta nx2
  lda ny2
  clc
  adc #7
  sta ny2
  lda #24
  sta nw
  sta nh
@nb:
  jsr Near
  bcc @en2
  ldx pcur
  lda pown,x
  sta owner
  lda pelem,x
  sta hitel
  stz plife,x
  ldx owner
  lda lvl,x
  lsr
  clc
  adc #2
  sta tmpn
  ldx eidx
  jsr DamageEnemy
  bra @pn2
@en2:
  ldy eidx
@en:
  iny
  iny
  cpy #12
  bcs :+
  jmp @el
:
@pn2:
  ldx pcur
@pn:
  ; draw
  lda plife,x
  beq @skip
  txa
  asl
  clc
  adc #104
  tay
  lda pry,x
  xba
  and #$00FF
  dec
  xba
  sta tmpn
  lda prx,x
  xba
  and #$00FF
  ora tmpn
  sta oam+0,y
  lda #(40 | ($20 << 8))
  sta oam+2,y
@skip:
  inx
  inx
  cpx #12
  bcs @done
  jmp @pl
@done:
  rts

; X = enemy index*2, tmpn = damage, owner = player
DamageEnemy:
  .a16
  .i16
  SFX 5
  sep #$20
  .a8
  lda #5
  sta shk
  rep #$20
  .a16
  lda #20
  sta eflash,x
  stz ekx,x
  stz eky,x
  ldy owner
  lda ex,x
  sec
  sbc px,y
  sta tmpx
  lda ey,x
  sec
  sbc py,y
  sta tmpy
  lda tmpx
  bpl :+
  eor #$FFFF
  inc
: sta tmpa
  lda tmpy
  bpl :+
  eor #$FFFF
  inc
: cmp tmpa
  bcs @kvert
  lda tmpx
  bmi @kl
  lda #$0180
  sta ekx,x
  bra @kdone
@kl:
  lda #$FE80
  sta ekx,x
  bra @kdone
@kvert:
  lda tmpy
  bmi @ku
  lda #$0180
  sta eky,x
  bra @kdone
@ku:
  lda #$FE80
  sta eky,x
@kdone:
  jsr ApplyElem
  lda hitel
  cmp #2
  bne :+
  lda etype,x
  cmp #2
  beq :+
  cmp #5
  beq :+
  asl ekx,x
  asl eky,x
: lda ehp,x
  sec
  sbc tmpn
  sta ehp,x
  beq @die
  bmi @die
  rts
@die:
  stz ealive,x
  lda etype,x
  cmp #5
  beq @qd
  cmp #2
  bne @one
  lda #8
  bra @give
@qd:
  ldy #0
@qh:
  lda mhp,y
  cmp #14
  bcs @qn
  clc
  adc #2
  sta mhp,y
  lda hp,y
  clc
  adc #2
  sta hp,y
@qn:
  iny
  iny
  cpy #4
  bcc @qh
  ldx #0
: stz ebl,x
  inx
  inx
  cpx #16
  bcc :-
  lda #8
  bra @give
@one:
  lda etype,x
  bne @one1
  lda theme
  cmp #2
  bne @one1
  lda eaux,x
  bne @one1
  jsr SplitSlime
@one1:
  lda #1
@give:
  ldy owner
  jmp GiveXp

; Y = player index*2, A = amount
GiveXp:
  .a16
  .i16
  clc
  adc xp,y
  sta xp,y
@chk:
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
  SFX 8
  lda mmp,y
  inc
  sta mmp,y
  bra @chk
@r:
  rts

; ----------------------------------------------------------------------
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
  lda role,x
  asl
  sta tmpa
  asl
  clc
  adc tmpa
  clc
  adc elem,x
  asl
  tay
  lda frame_t,y
  sta tmpa
  and #$00FF
  sta tile
  lda tmpa
  xba
  and #$0001
  ora #$20
  sta attr
  txa
  clc
  adc #4
  ora attr
  sta attr
  lda face,x
  cmp #2
  bne :+
  lda attr
  ora #$40
  sta attr
: ; palette pointer for this player
  lda tmpa
  pha
  lda role,x
  asl
  sta tmpa
  asl
  clc
  adc tmpa
  clc
  adc elem,x
  asl
  asl
  asl
  asl
  asl
  clc
  adc #.LOWORD(pal_art)
  sta palp,x
  pla
  sta tmpa
  lda by
  sec
  sbc #16
  sta tmpb
  lda anim,x
  lsr
  lsr
  lsr
  and #1
  beq :+
  dec tmpb
: lda tmpb
  xba
  sta tmpb
  lda bx
  sec
  sbc #8
  and #$00FF
  ora tmpb
  ldy oo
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

; ----------------------------------------------------------------------
; X = enemy index * 2
UpdateEnemy:
  .a16
  .i16
  jsr EnemyStatus
  sta tmpb
  lda ealive,x
  bne :+
  rts
: lda etype,x
  cmp #5
  bne @nq
  lda eflash,x
  beq :+
  dec eflash,x
: lda tmpb
  bne :+
  jsr QueenAI
:   ldx ecur
  jmp @contact
@nq:
  lda tmpb
  beq @nsk
  lda eflash,x
  beq :+
  dec eflash,x
: rts
@nsk:
  lda eflash,x
  beq @act
  dec
  sta eflash,x
  cmp #12
  bcc @kbd
  lda ex,x
  clc
  adc ekx,x
  sta tmpx
  lda ey,x
  clc
  adc eky,x
  sta tmpy
  lda etype,x
  cmp #2
  beq @kbd
  cmp #3
  beq @kbd
  cmp #4
  beq @kbd
  cmp #5
  beq @kbd
  jsr BoxFree
  bcs @kbd
  lda tmpx
  sta ex,x
  lda tmpy
  sta ey,x
@kbd:
  jmp @contact
@act:
  lda etype,x
  cmp #3
  bcc @old
  jsr FEnemy
  ldx ecur
  jmp @contact
@old:
  lda etim,x
  beq @newdir
  dec
  sta etim,x
  lda etype,x
  asl
  asl
  asl
  sta tmpn
  lda edir,x
  clc
  adc tmpn
  tay
  lda ex,x
  clc
  adc evel_dx,y
  sta tmpx
  lda ey,x
  clc
  adc evel_dy,y
  sta tmpy
  lda etype,x
  cmp #2
  bne @plain
  lda tmpx
  clc
  adc #$0800
  sta tmpx
  lda tmpy
  clc
  adc #$0800
  sta tmpy
  jsr BoxFree
  bcs @bounce
  lda tmpx
  sec
  sbc #$0800
  sta ex,x
  lda tmpy
  sec
  sbc #$0800
  sta ey,x
  jmp @contact
@plain:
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
  lda etype,x
  cmp #1
  bne @sl
  lda tmpn
  and #$0001
  bne :+
  jmp @rnd
:
  bra @chase
@sl:
  lda tmpn
  and #$0003
  bne :+
  jmp @rnd
:
@chase:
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
  lda etype,x
  cmp #1
  bne @contact
  lda etim,x
  lsr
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
  lda etype,x
  cmp #5
  bne :+
  lda nx1
  clc
  adc #8
  sta nx1
  lda ny1
  clc
  adc #7
  sta ny1
  lda #40
  sta nw
  lda #34
  sta nh
  bra @cn
: cmp #2
  bne @cn
  lda nx1
  clc
  adc #8
  sta nx1
  lda ny1
  clc
  adc #7
  sta ny1
  lda #20
  sta nw
  sta nh
@cn:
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
  bra @pn
@dead:
  lda #0
  sta hp,y
  lda #2
  sta active,y
@pn:
  iny
  iny
  cpy #4
  bcc @pl
  rts

.include "forest.inc"
.include "queen.inc"
.include "elem.inc"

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
  lda etype,x
  cmp #5
  bne :+
  lda nx2
  clc
  adc #8
  sta nx2
  lda ny2
  clc
  adc #7
  sta ny2
  lda #44
  sta nw
  lda #40
  sta nh
  bra @sm
: cmp #2
  bne @sm
  lda nx2
  clc
  adc #8
  sta nx2
  lda ny2
  clc
  adc #7
  sta ny2
  lda #26
  sta nw
  sta nh
@sm:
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
  clc
  adc swb,y
  sta tmpn
  sty owner
  lda elem,y
  sta hitel
  jmp DamageEnemy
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
  ldy owner
  lda bdmg,y
  sta tmpn
  stz hitel
  jmp DamageEnemy
@nextp:
  iny
  iny
  cpy #4
  bcs @end
  jmp @p
@end:
  rts

; X = enemy index * 2
DrawEnemy:
  .a16
  .i16
  lda etype,x
  cmp #5
  bne :+
  jmp DrawQueen
:
  lda eflash,x
  beq @s
  and #$0002
  beq @s
  rts
@s:
  lda ex,x
  xba
  and #$00FF
  sta bx
  lda ey,x
  xba
  and #$00FF
  dec
  sta by
  lda etype,x
  cmp #2
  bne :+
  jmp @boss
: cmp #3
  bcc :+
  jmp DrawForestEnemy
: txa
  asl
  clc
  adc #16
  tay
  lda by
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
  ldy etype,x
  beq @sl
  clc
  adc #10
  bra @sl2
@sl:
  ldy theme
  cpy #2
  bne @sl2
  sec
  sbc #32
  clc
  adc #102
  ora #$0C00
@sl2:
  ora #$2000
  ldy #0
  sta tmpn
  txa
  asl
  clc
  adc #16
  tay
  lda tmpn
  sta oam+2,y
  rts
@boss:
  ldy #88
  lda by
  xba
  ora bx
  sta oam+0,y
  lda #(64 | ($20 << 8))
  sta oam+2,y
  lda bx
  clc
  adc #16
  sta tmpx
  lda by
  xba
  ora tmpx
  sta oam+4,y
  lda #(66 | ($20 << 8))
  sta oam+6,y
  lda by
  clc
  adc #16
  sta tmpy
  xba
  ora bx
  sta oam+8,y
  lda #(68 | ($20 << 8))
  sta oam+10,y
  lda tmpy
  xba
  ora tmpx
  sta oam+12,y
  lda #(70 | ($20 << 8))
  sta oam+14,y
  rts

SpawnBoss:
  .a16
  .i16
  lda theme
  beq :+
  jmp SpawnQueen
:
  ldx #0
  lda #(104 << 8)
  sta ex,x
  lda #(88 << 8)
  sta ey,x
  lda #1
  sta ealive,x
  lda #2
  sta etype,x
  stz eflash,x
  stz etim,x
  stz edir,x
  lda floor
  asl
  asl
  asl
  clc
  adc floor
  adc floor
  clc
  adc #20
  sta ehp,x
  sta bmax
.ifdef BOSSHP1
  lda #1
  sta ehp,x
.endif
  rts

SpawnNormal:
  .a16
  .i16
  jsr Rand
  and #$0001
  clc
  adc #2
  sta scnt
  lda floor
  lsr
  clc
  adc scnt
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
  cmp #2
  bcs :+
  jmp @bad
:
  cmp #14
  bcs @bad
  lda tmpn
  lsr
  lsr
  lsr
  lsr
  and #$000F
  sta by
  cmp #4
  bcc @bad
  cmp #12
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
  lda #7
  sta bx
  lda #7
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
  lda theme
  beq @cave
  stz eaux,x
  stz evx,x
  cmp #2
  bne @forest
  jsr Rand
  and #$0003
  beq @snow
  stz etype,x
  lda #4
  sta ehp,x
  bra @next
@snow:
  lda #3
  sta etype,x
  lda #5
  sta ehp,x
  bra @next
@forest:
  jsr Rand
  and #$0003
.ifdef FORCEWASP
  lda #3
.endif
  cmp #2
  bcs @wasp
  lda #3
  sta etype,x
  lda #5
  sta ehp,x
  bra @next
@wasp:
  lda #4
  sta etype,x
  lda #3
  sta ehp,x
  lda #20
  sta etim,x
  bra @next
@cave:
  jsr Rand
  and #$0003
  bne @slime
  lda #1
  sta etype,x
  lda floor
  lsr
  lsr
  inc
  sta ehp,x
  bra @next
@slime:
  stz etype,x
  lda floor
  lsr
  clc
  adc #2
  sta ehp,x
@next:
  inc sidx
  inc sidx
  lda sidx
  lsr
  cmp scnt
  bcs @end
  jmp @loop
@end:
  rts

; ----------------------------------------------------------------------
s_jefe:   .asciiz "JEFE"
s_hjoin:  .asciiz "START: P2"

; draw bar for the boss, row 2 of right panel
BossBar:
  .a16
  .i16
  ldx #.LOWORD(s_jefe)
  ldy #((2 * 32 + 20) * 2)
  jsr PutText
  lda ehp+0
  sta tmpa
  asl
  asl
  asl
  sec
  sbc tmpa
  sta tmpa
  stz tmpn
  ldy #((2 * 32 + 24) * 2)
  ldx #7
@c:
  lda tmpn
  cmp tmpa
  bcs @e
  lda chartab+('=' - 32) * 2
  bra @w
@e:
  lda chartab+('-' - 32) * 2
@w:
  sta map,y
  iny
  iny
  lda tmpn
  clc
  adc bmax
  sta tmpn
  dex
  bne @c
  rts

; panel border: pc0..pc1 columns, rows 0..3
Panel:
  .a16
  .i16
  lda #PAN_TL
  sta pl
  lda #PAN_T
  sta pm
  lda #PAN_TR
  sta pr
  lda #0
  sta ro
  jsr PanRow
  lda #PAN_L
  sta pl
  lda #FILL
  sta pm
  lda #PAN_R
  sta pr
  lda #64
  sta ro
  jsr PanRow
  lda #128
  sta ro
  jsr PanRow
  lda #PAN_BL
  sta pl
  lda #PAN_B
  sta pm
  lda #PAN_BR
  sta pr
  lda #192
  sta ro
PanRow:
  .a16
  .i16
  lda pc0
  asl
  clc
  adc ro
  tay
  lda pl
  sta map,y
  iny
  iny
  lda pc1
  sec
  sbc pc0
  dec
  tax
: lda pm
  sta map,y
  iny
  iny
  dex
  bne :-
  lda pr
  sta map,y
  rts

; print up to X count chars: X=string ptr, Y=map offset, A=count
PutN:
  .a16
  .i16
  sta mcnt
@l:
  lda a:0,x
  and #$00FF
  sec
  sbc #32
  asl
  phx
  tax
  lda chartab,x
  plx
  sta map,y
  inx
  iny
  iny
  dec mcnt
  bne @l
  rts

; message in right panel, split in two rows of 11 chars
PutMsg:
  .a16
  .i16
  stx mb
  stz mbrk
  ldy #0
@s:
  tya
  clc
  adc mb
  tax
  lda a:0,x
  and #$00FF
  beq @end
  cmp #32
  bne :+
  sty mbrk
: iny
  cpy #11
  bcc @s
  tya
  clc
  adc mb
  tax
  lda a:0,x
  and #$00FF
  beq @end
  cmp #32
  beq :+
  lda mbrk
  bne @brk
  ldy #11
  sty mbrk
  bra @brk
: sty mbrk
@brk:
  lda mbrk
  ldx mb
  ldy #((1 * 32 + 20) * 2)
  jsr PutN
  lda mb
  clc
  adc mbrk
  inc
  tax
  ldy #((2 * 32 + 20) * 2)
  lda a:0,x
  and #$00FF
  beq @r
  jmp PutText
@end:
  tya
  ldx mb
  ldy #((1 * 32 + 20) * 2)
  cpy #0
  jsr PutN
@r:
  rts

HudPlayer:
  .a16
  .i16
  stx hpx
  lda hb
  tay
  ldx #8
@cl:
  lda #FILL
  sta map,y
  sta map+64,y
  iny
  iny
  dex
  bne @cl
  ldx hpx
  lda mhp,x
  inc
  lsr
  cmp #9
  bcc :+
  lda #8
: sta hcnt
  lda hb
  sta hy
  lda hp,x
  sta hrem
@hl:
  lda hcnt
  beq @gems
  lda hrem
  bmi @he
  cmp #2
  bcs @hf
  cmp #1
  beq @hh
@he:
  lda #HEART_E
  bra @hput
@hh:
  lda #HEART_H
  bra @hput
@hf:
  lda #HEART_F
@hput:
  ldy hy
  sta map,y
  iny
  iny
  sty hy
  lda hrem
  sec
  sbc #2
  sta hrem
  dec hcnt
  bra @hl
@gems:
  ldx hpx
  lda mmp,x
  cmp #9
  bcc :+
  lda #8
: sta hcnt
  lda hb
  clc
  adc #64
  sta hy
  lda mp,x
  sta hrem
@gl:
  lda hcnt
  beq @txt
  lda hrem
  beq @ge
  bmi @ge
  lda #GEM_F
  bra @gput
@ge:
  lda #GEM_E
@gput:
  ldy hy
  sta map,y
  iny
  iny
  sty hy
  lda hrem
  dec
  sta hrem
  dec hcnt
  bra @gl
@txt:
  lda hshow
  bne :+
  rts
: ldx #.LOWORD(s_lv)
  lda hb
  clc
  adc #16
  tay
  jsr PutText
  ldx hpx
  lda lvl,x
  pha
  lda hb
  clc
  adc #22
  tay
  pla
  jsr PutDec2
  ldx hpx
  lda xp,x
  pha
  lda hb
  clc
  adc #(64 + 16)
  tay
  pla
  jsr PutDec2
  ldx #.LOWORD(s_slash)
  lda hb
  clc
  adc #(64 + 20)
  tay
  jsr PutText
  ldx hpx
  lda lvl,x
  sta tcol
  asl
  clc
  adc tcol
  pha
  lda hb
  clc
  adc #(64 + 22)
  tay
  pla
  jmp PutDec2

; portrait sprite: X = oam byte offset, A = x, Y = attr (palette)
Portrait:
  .a16
  .i16
  sta tmpa
  lda #(7 << 8)
  ora tmpa
  sta oam,x
  lda role,y
  asl
  clc
  adc #$00C0
  sta tmpa
  tya
  clc
  adc #$0025
  xba
  ora tmpa
  sta oam+2,x
  rts

DrawHud:
  .a16
  .i16
  ldx #0
  lda #FILL
: sta map,x
  inx
  inx
  cpx #256
  bcc :-
  lda active+2
  beq :+
  jmp @two
: ; ---- one player
  stz pc0
  lda #17
  sta pc1
  jsr Panel
  lda #19
  sta pc0
  lda #31
  sta pc1
  jsr Panel
  lda #((1 * 32 + 4) * 2)
  sta hb
  lda #1
  sta hshow
  ldx #0
  jsr HudPlayer
  ldy #0
  lda #8
  ldx #128
  jsr Portrait
  ldx #.LOWORD(s_piso)
  ldy #((1 * 32 + 20) * 2)
  jsr PutText
  lda floor
  ldy #((1 * 32 + 25) * 2)
  jsr PutDec2
  lda msgt
  beq @nomsg
  ldx msgptr
  jmp PutMsg
@nomsg:
  lda ealive+0
  beq @hint
  lda etype+0
  cmp #2
  beq @bb
  cmp #5
  bne @hint
@bb:
  jmp BossBar
@hint:
  lda blink
  and #$40
  bne @h2
  ldx #.LOWORD(s_selmap)
  ldy #((2 * 32 + 20) * 2)
  jmp PutText
@h2:
  ldx #.LOWORD(s_hjoin)
  ldy #((2 * 32 + 21) * 2)
  jmp PutText
; ---- two players
@two:
  stz pc0
  lda #12
  sta pc1
  jsr Panel
  lda #19
  sta pc0
  lda #31
  sta pc1
  jsr Panel
  stz hshow
  lda #((1 * 32 + 4) * 2)
  sta hb
  ldx #0
  jsr HudPlayer
  lda #((1 * 32 + 20) * 2)
  sta hb
  ldx #2
  jsr HudPlayer
  ldy #0
  lda #8
  ldx #128
  jsr Portrait
  ldy #2
  lda #232
  ldx #132
  jsr Portrait
  ldx #.LOWORD(s_pisoc)
  ldy #((1 * 32 + 14) * 2)
  jsr PutText
  lda floor
  ldy #((2 * 32 + 15) * 2)
  jsr PutDec2
  lda msgt
  beq @r2
  lda #0
  ldx msgptr
  jmp PutMsg2
@r2:
  rts

; two-player message: single line in the centre row 3 is not available, so
; show it over the middle panel row 2 (up to 6 chars is too short): skip
PutMsg2:
  rts

; ----------------------------------------------------------------------
; full-screen map of the floor (Select toggles)
MapFrame:
  .a16
  .i16
  lda joy+0
  and #$2000
  beq @blinkit
  lda joyold+0
  and #$2000
  bne @blinkit
  lda #1
  sta state
  jsr BuildTilemap
  lda #1
  sta bigdma
  rts
@blinkit:
  lda ridx
  asl
  tax
  lda rowt,x
  sta tmpn
  asl
  clc
  adc tmpn
  clc
  adc #7
  asl
  asl
  asl
  asl
  asl
  asl
  sta tmpn
  lda colt,x
  sta tcol
  asl
  clc
  adc tcol
  clc
  adc #9
  asl
  clc
  adc tmpn
  tax
  lda blink
  and #$0010
  beq @floor
  lda #STAR
  sta map,x
  rts
@floor:
  lda #1
  sta map,x
  rts

MapBuild:
  .a16
  .i16
  jsr FillMap
  jsr BrickFrame
  ldx #.LOWORD(s_mapt)
  ldy #((3 * 32 + 9) * 2)
  jsr PutText
  ldx #.LOWORD(s_piso)
  ldy #((4 * 32 + 11) * 2)
  jsr PutText
  lda floor
  ldy #((4 * 32 + 16) * 2)
  jsr PutDec2
  ldx #.LOWORD(s_legend)
  ldy #((24 * 32 + 3) * 2)
  jsr PutText
  ldx #.LOWORD(s_back)
  ldy #((22 * 32 + 8) * 2)
  jsr PutText
  stz mr
@row:
  stz mc
@col:
  lda mr
  asl
  sta tmpn
  asl
  asl
  clc
  adc tmpn
  clc
  adc mc
  sta nbi                ; room = r*5 + c  (r*10 via shifts: r*2 + r*8 ... fixed below)
  lda mr
  sta tmpn
  asl
  asl
  clc
  adc tmpn
  clc
  adc mc
  sta nbi
  asl
  tax
  lda rtype,x
  bne :+
  jmp @next
:
  lda rvis,x
  bne @known
  ; seen? any visited neighbour
  stz cnt
  ldy #0
@nb:
  lda nbi
  jsr Nb
  cmp #$FFFF
  beq @nn
  asl
  tax
  lda rvis,x
  beq @nn
  lda #1
  sta cnt
@nn:
  iny
  iny
  cpy #8
  bcc @nb
  lda cnt
  bne :+
  jmp @next
:
  lda #0
  bra @draw1
@known:
  lda #1
@draw1:
  sta nbk                ; 1 = visited
  ; tile position: col = 9 + mc*3, row = 7 + mr*3
  lda mc
  sta tmpn
  asl
  clc
  adc tmpn
  clc
  adc #9
  sta tcol
  lda mr
  sta tmpn
  asl
  clc
  adc tmpn
  clc
  adc #7
  asl
  asl
  asl
  asl
  asl
  asl                    ; row * 64
  sta tmpn
  lda tcol
  asl
  clc
  adc tmpn
  tax                    ; x = byte offset of top-left tile
  lda nbk
  beq @unseen
  lda #1
  sta map,x
  lda #2
  sta map+2,x
  lda #3
  sta map+64,x
  lda #4
  sta map+66,x
  ; letter for special rooms
  stx tmpx
  lda nbi
  asl
  tax
  lda rtype,x
  ldx tmpx
  cmp #2
  bne @n2
  lda chartab + (('S' - 32) * 2)
  sta map+2,x
  bra @cur
@n2:
  cmp #3
  bne @n3
  lda chartab + (('C' - 32) * 2)
  sta map+2,x
  bra @cur
@n3:
  cmp #4
  bne @cur
  lda chartab + (('B' - 32) * 2)
  sta map+2,x
@cur:
  lda nbi
  cmp ridx
  bne @next
  lda blink
  and #$0010
  beq @next
  lda #STAR
  sta map,x
  bra @next
@unseen:
  lda chartab + (('?' - 32) * 2)
  sta map,x
@next:
  inc mc
  lda mc
  cmp #5
  bcs @rdone
  jmp @col
@rdone:
  inc mr
  lda mr
  cmp #5
  bcs @fin
  jmp @row
@fin:
  rts

; ----------------------------------------------------------------------
; fade between rooms / loading card between floors
TransFrame:
  .a16
  .i16
  inc transt
  lda transt
  ldx transk
  cpx #3
  beq @stairs
  cmp #13
  bcc @out
  beq @dchg
  sec
  sbc #13
  cmp #15
  bcc @setb
@done:
  lda #15
  sta bright
  lda #1
  sta state
  rts
@out:
  sta tmpn
  lda #15
  sec
  sbc tmpn
  sta bright
  rts
@dchg:
  stz bright
  jmp DoDoor
@setb:
  sta bright
  rts
@stairs:
  cmp #13
  bcc @out
  beq @card
  cmp #29
  bcc @sin
  cmp #81
  bcc @hold
  cmp #96
  bcc @sout
  beq @schg
  sec
  sbc #96
  cmp #15
  bcc @setb
  bra @done
@sin:
  sec
  sbc #13
  sta bright
  rts
@hold:
  lda #15
  sta bright
  rts
@sout:
  sta tmpn
  lda #95
  sec
  sbc tmpn
  sta bright
  rts
@schg:
  stz bright
  jmp DoStairs
@card:
  stz bright
  jsr ClearOam
  jsr FillMap
  jsr BrickFrame
  ldx #.LOWORD(s_load)
  ldy #((12 * 32 + 9) * 2)
  jsr PutText
  lda floor
  inc
  ldy #((12 * 32 + 23) * 2)
  jsr PutDec2
  lda #1
  sta bigdma
  rts

; X = enemy*2, bx/by set: draw plant / wasp
DrawForestEnemy:
  .a16
  .i16
  txa
  asl
  clc
  adc #16
  tay
  lda by
  xba
  ora bx
  sta oam+0,y
  lda etype,x
  cmp #4
  beq @wasp
  lda #72
  ldy theme
  cpy #2
  bne :+
  lda #98
: ldy evx,x
  beq :+
  clc
  adc #2
: bra @set
@wasp:
  lda eaux,x
  cmp #1
  bne @wf
  lda blink
  and #$0002
  beq @wf
  txa
  asl
  clc
  adc #16
  tay
  lda #$E000
  sta oam+0,y
  rts
@wf:
  lda blink
  lsr
  lsr
  and #1
  asl
  clc
  adc #76
@set:
  ora #$2C00
  sta tmpn
  txa
  asl
  clc
  adc #16
  tay
  lda tmpn
  sta oam+2,y
  rts

; X = dying big ice slime: spawn two mini slimes
SplitSlime:
  .a16
  .i16
  phx
  lda ex,x
  sta tmpx
  lda ey,x
  sta tmpy
  ldy #0
  ldx #6
@l:
  lda ealive,x
  bne @n
  lda #1
  sta ealive,x
  stz etype,x
  lda #1
  sta eaux,x
  sta ehp,x
  stz eflash,x
  stz etim,x
  stz edir,x
  stz evx,x
  stz efxt,x
  stz ekx,x
  stz eky,x
  lda tmpx
  cpy #0
  bne :+
  sec
  sbc #$0800
  bra :++
: clc
  adc #$0800
: sta ex,x
  lda tmpy
  sta ey,x
  iny
  cpy #2
  bcs @d
@n:
  inx
  inx
  cpx #12
  bcc @l
@d:
  plx
  rts
