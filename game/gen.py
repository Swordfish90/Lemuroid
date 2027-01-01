import struct
# ---------- helpers ----------
def tile4(px):  # px: 8x8 list of lists of 0..15 -> 32 bytes
    out=bytearray()
    for plane_pair in (0,2):
        for y in range(8):
            b0=b1=0
            for x in range(8):
                v=px[y][x]
                b0=(b0<<1)|((v>>plane_pair)&1)
                b1=(b1<<1)|((v>>(plane_pair+1))&1)
            out+=bytes([b0,b1])
    return out
def canvas(): return [[0]*16 for _ in range(16)]
def rect(c,x0,y0,x1,y1,v):
    for y in range(y0,y1+1):
        for x in range(x0,x1+1): c[y][x]=v
def outline(c):
    n=[r[:] for r in c]
    for y in range(16):
        for x in range(16):
            if c[y][x]==0:
                for dx,dy in((1,0),(-1,0),(0,1),(0,-1)):
                    xx,yy=x+dx,y+dy
                    if 0<=xx<16 and 0<=yy<16 and c[yy][xx]!=0: n[y][x]=1;break
    return n
def hflip(c): return [r[::-1] for r in c]
def split(c): # 4 tiles TL,TR,BL,BR
    t=lambda ox,oy:[[c[oy+y][ox+x] for x in range(8)] for y in range(8)]
    return [t(0,0),t(8,0),t(0,8),t(8,8)]
# ---------- characters ----------
def char(direction,frame):
    c=canvas()
    # legs
    if direction in('down','up'):
        if frame==0: rect(c,5,13,6,14,5);rect(c,9,13,10,14,5)
        else: rect(c,5,12,6,13,5);rect(c,9,13,10,14,5);rect(c,9,14,10,14,5)
    else:
        if frame==0: rect(c,6,13,7,14,5);rect(c,8,13,9,14,5)
        else: rect(c,5,13,6,14,5);rect(c,9,12,10,13,5)
    # body
    if direction in('down','up'):
        rect(c,4,8,11,12,3);rect(c,5,8,5,11,4);rect(c,4,11,11,11,5)
        rect(c,3,9,3,11,2);rect(c,12,9,12,11,2)
    else:
        rect(c,5,8,10,12,3);rect(c,6,8,6,11,4);rect(c,5,11,10,11,5)
        rect(c,7,9,9,11,4)
    # head
    if direction=='down':
        rect(c,4,2,11,7,3);rect(c,5,1,10,1,3);rect(c,5,2,10,2,4)
        rect(c,5,4,10,7,2);c[5][6]=1;c[5][9]=1
    elif direction=='up':
        rect(c,4,2,11,7,3);rect(c,5,1,10,1,3);rect(c,5,2,10,3,4);rect(c,4,6,11,7,3)
    else:
        rect(c,4,2,11,7,3);rect(c,5,1,10,1,3);rect(c,5,2,10,2,4)
        rect(c,7,4,11,7,2);c[5][9]=1
    c=outline(c)
    if direction=='side': pass
    return c
def sword_v():
    c=canvas()
    rect(c,7,0,8,2,5);rect(c,5,3,10,3,5)
    rect(c,7,4,8,14,7);rect(c,7,4,7,14,8)
    return outline(c)
def sword_h():
    c=canvas()
    rect(c,0,7,2,8,5);rect(c,3,5,3,10,5)
    rect(c,4,7,14,8,7);rect(c,4,7,14,7,8)
    return outline(c)
def slime(f):
    c=canvas()
    if f==0:
        rect(c,3,7,12,13,11);rect(c,4,5,11,6,11);rect(c,5,4,10,4,11)
        rect(c,3,12,12,13,12)
    else:
        rect(c,2,8,13,13,11);rect(c,4,6,11,7,11);rect(c,5,5,10,5,11)
        rect(c,2,12,13,13,12)
    rect(c,5,7,6,9,6);rect(c,9,7,10,9,6)
    c[8][6]=1;c[8][10]=1;c[9][6]=1;c[9][10]=1
    rect(c,5,5,6,5,10) if False else None
    return outline(c)
def bomb():
    c=canvas()
    rect(c,4,6,11,13,13);rect(c,5,5,10,14,13);rect(c,6,4,9,4,13)
    c[7][6]=8;c[7][7]=8;c[8][6]=8
    rect(c,8,2,9,3,5);c[1][10]=10;c[1][11]=9;c[2][11]=9;c[0][11]=14
    return outline(c)
def blast():
    c=canvas()
    rect(c,2,2,13,13,9);rect(c,4,1,11,14,9);rect(c,1,4,14,11,9)
    rect(c,4,4,11,11,10);rect(c,6,6,9,9,6)
    return c
def fireball():
    c=canvas()
    rect(c,5,5,10,10,9);rect(c,6,4,9,11,9);rect(c,4,6,11,9,9)
    rect(c,6,6,9,9,10);rect(c,7,7,8,8,6)
    return c
def bat(f):
    c=canvas()
    rect(c,6,6,9,10,13);rect(c,6,5,6,5,13);rect(c,9,5,9,5,13)
    c[7][7]=14;c[7][8]=14
    if f==0:
        rect(c,1,4,5,7,15);rect(c,10,4,14,7,15);rect(c,2,8,4,8,15);rect(c,11,8,13,8,15)
    else:
        rect(c,1,8,5,11,15);rect(c,10,8,14,11,15);rect(c,2,7,4,7,15);rect(c,11,7,13,7,15)
    return outline(c)
def boss_big():
    c=[[0]*32 for _ in range(32)]
    def R(x0,y0,x1,y1,v):
        for y in range(y0,y1+1):
            for x in range(x0,x1+1): c[y][x]=v
    R(4,12,27,29,15);R(7,8,24,11,15);R(10,6,21,7,15);R(8,26,23,29,12)
    R(8,15,12,20,6);R(19,15,23,20,6);R(10,17,11,20,1);R(21,17,22,20,1)
    R(11,24,20,25,14)
    R(9,2,22,5,10);R(9,0,10,2,10);R(15,0,16,2,10);R(21,0,22,2,10)
    out=[r[:] for r in c]
    for y in range(32):
        for x in range(32):
            if c[y][x]==0:
                for dx,dy in((1,0),(-1,0),(0,1),(0,-1)):
                    xx,yy=x+dx,y+dy
                    if 0<=xx<32 and 0<=yy<32 and c[yy][xx]!=0: out[y][x]=1;break
    return out
def quad(b):
    return [[ [b[oy+y][ox+x] for x in range(16)] for y in range(16)] for (ox,oy) in((0,0),(16,0),(0,16),(16,16))]
sprites=[char('down',0),char('down',1),char('up',0),char('up',1),char('side',0),char('side',1),sword_v(),sword_h(),slime(0),slime(1),bomb(),blast(),fireball(),bat(0),bat(1),canvas()]+quad(boss_big())
parts=[split(s) for s in sprites]
obj=bytearray()
for g in range(3):
    for k in range(8):
        i=g*8+k
        if i<len(parts): obj+=tile4(parts[i][0])+tile4(parts[i][1])
        else: obj+=bytes(64)
    for k in range(8):
        i=g*8+k
        if i<len(parts): obj+=tile4(parts[i][2])+tile4(parts[i][3])
        else: obj+=bytes(64)
open('obj_chr.bin','wb').write(obj)
# ---------- background ----------
def floor_tile():
    c=canvas();rect(c,0,0,15,15,2)
    rect(c,15,0,15,15,1);rect(c,0,15,15,15,1)
    rect(c,0,0,14,0,3);rect(c,0,0,0,14,3)
    for (x,y) in((4,5),(10,9),(6,12),(12,3)): c[y][x]=3
    return c
def wall_tile():
    c=canvas();rect(c,0,0,15,15,5)
    rect(c,0,7,15,7,4);rect(c,0,15,15,15,4)
    rect(c,7,0,7,6,4);rect(c,3,8,3,14,4);rect(c,11,8,11,14,4)
    rect(c,0,0,15,0,6);rect(c,0,8,15,8,6)
    return c
def hud_tile():
    c=canvas();rect(c,0,0,15,15,1)
    rect(c,0,15,15,15,7);rect(c,0,0,15,0,4)
    return c
FONT={'_':['.....','.....','.....','.....','.....','.....','#####'],'<':['...#.','..#..','.#...','#....','.#...','..#..','...#.'],'>':['.#...','..#..','...#.','....#','...#.','..#..','.#...'],'=':['#####']*7,
'A':['.###.','#...#','#...#','#####','#...#','#...#','#...#'],
'B':['####.','#...#','#...#','####.','#...#','#...#','####.'],
'C':['.####','#....','#....','#....','#....','#....','.####'],
'D':['####.','#...#','#...#','#...#','#...#','#...#','####.'],
'E':['#####','#....','#....','####.','#....','#....','#####'],
'F':['#####','#....','#....','####.','#....','#....','#....'],
'G':['.####','#....','#....','#.###','#...#','#...#','.###.'],
'H':['#...#','#...#','#...#','#####','#...#','#...#','#...#'],
'I':['.###.','..#..','..#..','..#..','..#..','..#..','.###.'],
'J':['..###','...#.','...#.','...#.','...#.','#..#.','.##..'],
'K':['#...#','#..#.','#.#..','##...','#.#..','#..#.','#...#'],
'L':['#....','#....','#....','#....','#....','#....','#####'],
'M':['#...#','##.##','#.#.#','#.#.#','#...#','#...#','#...#'],
'N':['#...#','##..#','#.#.#','#..##','#...#','#...#','#...#'],
'O':['.###.','#...#','#...#','#...#','#...#','#...#','.###.'],
'P':['####.','#...#','#...#','####.','#....','#....','#....'],
'Q':['.###.','#...#','#...#','#...#','#.#.#','#..#.','.##.#'],
'R':['####.','#...#','#...#','####.','#.#..','#..#.','#...#'],
'S':['.####','#....','#....','.###.','....#','....#','####.'],
'T':['#####','..#..','..#..','..#..','..#..','..#..','..#..'],
'U':['#...#','#...#','#...#','#...#','#...#','#...#','.###.'],
'V':['#...#','#...#','#...#','#...#','#...#','.#.#.','..#..'],
'W':['#...#','#...#','#...#','#.#.#','#.#.#','##.##','#...#'],
'X':['#...#','#...#','.#.#.','..#..','.#.#.','#...#','#...#'],
'Y':['#...#','#...#','.#.#.','..#..','..#..','..#..','..#..'],
'Z':['#####','....#','...#.','..#..','.#...','#....','#####'],
'0':['.###.','#...#','#..##','#.#.#','##..#','#...#','.###.'],
'1':['..#..','.##..','..#..','..#..','..#..','..#..','.###.'],
'2':['.###.','#...#','....#','...#.','..#..','.#...','#####'],
'3':['####.','....#','....#','.###.','....#','....#','####.'],
'4':['...#.','..##.','.#.#.','#..#.','#####','...#.','...#.'],
'5':['#####','#....','####.','....#','....#','#...#','.###.'],
'6':['.###.','#....','#....','####.','#...#','#...#','.###.'],
'7':['#####','....#','...#.','..#..','.#...','.#...','.#...'],
'8':['.###.','#...#','#...#','.###.','#...#','#...#','.###.'],
'9':['.###.','#...#','#...#','.####','....#','....#','.###.'],
'-':['.....','.....','.....','#####','.....','.....','.....'],
':':['.....','..#..','..#..','.....','..#..','..#..','.....'],
'!':['..#..','..#..','..#..','..#..','..#..','.....','..#..'],
'/':['....#','....#','...#.','..#..','.#...','#....','#....'],
'.':['.....','.....','.....','.....','.....','.##..','.##..'],
'+':['.....','..#..','..#..','#####','..#..','..#..','.....'],
'?':['.###.','#...#','....#','...#.','..#..','.....','..#..'],
'*':['.....','#.#.#','.###.','#####','.###.','#.#.#','.....'],
}
def font_tile(g):
    px=[[1]*8 for _ in range(8)]
    for y,row in enumerate(g):
        for x,ch in enumerate(row):
            if ch=='#': px[y][x+1]=8
    return px
def door_open():
    c=wall_tile()
    rect(c,2,0,13,15,0);rect(c,2,0,13,1,4);rect(c,2,0,2,15,4);rect(c,13,0,13,15,4)
    rect(c,4,4,11,15,1);rect(c,5,5,10,15,0)
    return c
def door_closed():
    c=wall_tile()
    rect(c,2,0,13,15,10);rect(c,2,0,13,0,9);rect(c,2,15,13,15,4)
    for x in (4,7,10): rect(c,x,2,x+1,13,9)
    rect(c,6,6,9,9,7)
    return c
def chest(open_):
    c=floor_tile()
    rect(c,2,5,13,13,11);rect(c,2,5,13,5,5);rect(c,2,9,13,9,1)
    rect(c,2,5,2,13,1);rect(c,13,5,13,13,1);rect(c,2,13,13,13,1)
    if open_:
        rect(c,3,6,12,8,0);rect(c,5,6,10,6,10)
    else:
        rect(c,7,8,8,11,7)
    return c
def stairs():
    c=floor_tile()
    rect(c,2,2,13,13,0)
    for i in range(4): rect(c,3+i,3+i*2,12-i,4+i*2,[9,9,10,10][i])
    return c
from PIL import Image as _Im
_FP=[(16,32,16),(24,24,24),(32,72,32),(48,112,48),(64,136,56),(96,64,32),(136,96,48),(248,208,48),(240,240,232),(112,176,64),(176,144,88),(232,120,160)]
_sala=_Im.open('../bocetos/MazmorraArcana_bocetos/03_pisos/piso2_bosque/sala.png').convert('RGB')
def _cell(c,r):
    out=[[0]*16 for _ in range(16)]
    for y in range(16):
        for x in range(16):
            p=_sala.getpixel((c*64+x*4+2,r*64+y*4+2))
            out[y][x]=min(range(len(_FP)),key=lambda i:sum((p[k]-_FP[i][k])**2 for k in range(3)))
    return out
def f_chest(open_):
    c=_cell(1,3)
    rect(c,2,5,13,13,6);rect(c,2,5,13,5,10);rect(c,2,9,13,9,0)
    rect(c,2,5,2,13,0);rect(c,13,5,13,13,0);rect(c,2,13,13,13,0)
    if open_:
        rect(c,3,6,12,8,5);rect(c,5,6,10,6,7)
    else:
        rect(c,7,8,8,11,7)
    return c
def f_stairs():
    c=_cell(7,3)
    rect(c,2,2,13,13,0)
    for i in range(4): rect(c,3+i,3+i*2,12-i,4+i*2,[10,10,6,6][i])
    return c
def f_hud():
    c=canvas();rect(c,0,0,15,15,1)
    rect(c,0,15,15,15,7);rect(c,0,0,15,0,2)
    return c
def dun(theme):
    bgx=bytearray(tile4([[0]*8 for _ in range(8)]))
    first=[];mt_first={}
    if theme==0:
        metas=[floor_tile(),wall_tile(),hud_tile()]
        extra={2:door_open(),3:door_closed(),4:floor_tile(),5:wall_tile(),6:chest(False),8:chest(True),10:stairs()}
    else:
        metas=[_cell(1,3),_cell(0,0),f_hud()]
        extra={2:_cell(7,3),3:_cell(7,2),4:_cell(7,3),5:_cell(4,5),6:f_chest(False),8:f_chest(True),10:f_stairs()}
    for m in metas:
        first.append(len(bgx)//32)
        for t in split(m): bgx+=tile4(t)
    for t,m in extra.items():
        mt_first[t]=len(bgx)//32
        for tt in split(m): bgx+=tile4(tt)
    return bgx,first,mt_first
bg,first,mt_first=dun(0)
_bgf,_,_=dun(1)
assert len(_bgf)==len(bg)
open('dun_forest.bin','wb').write(_bgf)
open('dun_cave.bin','wb').write(bg)
FILL=len(bg)//32
bg+=tile4([[1]*8 for _ in range(8)])
HP=['.##.##..','########','########','########','.######.','..####..','...##...','........']
GM=['...##...','..####..','.######.','.######.','..####..','...##...','........','........']
def icon(pat,fn):
    return [[fn(x,ch=='#') for x,ch in enumerate(row)] for row in pat]
ICON={}
for nm,pat,f in (('HEART_F',HP,lambda x,on:12 if on else 1),('HEART_H',HP,lambda x,on:(12 if x<4 else 13) if on else 1),('HEART_E',HP,lambda x,on:13 if on else 1),('GEM_F',GM,lambda x,on:14 if on else 1),('GEM_E',GM,lambda x,on:15 if on else 1)):
    ICON[nm]=len(bg)//32
    bg+=tile4(icon(pat,f))
for nm,a in (('PAN_TL',(1,0,1,0)),('PAN_T',(0,0,1,0)),('PAN_TR',(0,1,1,0)),('PAN_L',(1,0,0,0)),('PAN_R',(0,1,0,0)),('PAN_BL',(1,0,0,1)),('PAN_B',(0,0,0,1)),('PAN_BR',(0,1,0,1))):
    l,r,t,b=a
    px=[[1]*8 for _ in range(8)]
    for y in range(8):
        for x in range(8):
            on=False
            if t and y==3 and (not l or x>=4) and (not r or x<=3): on=True
            if b and y==4 and (not l or x>=4) and (not r or x<=3): on=True
            if l and x==4 and (not t or y>=3) and (not b or y<=4): on=True
            if r and x==3 and (not t or y>=3) and (not b or y<=4): on=True
            if on: px[y][x]=7
    ICON[nm]=len(bg)//32
    bg+=tile4(px)
fidx={}
for ch in FONT:
    fidx[ch]=len(bg)//32
    bg+=tile4(font_tile(FONT[ch]))
def font_tr(g_):
    px=[[0]*8 for _ in range(8)]
    for y,row in enumerate(g_):
        for x,ch in enumerate(row):
            if ch=='#': px[y][x+1]=8
    return px
fidx_tr={}
for ch in FONT:
    fidx_tr[ch]=len(bg)//32
    bg+=tile4(font_tr(FONT[ch]))
open('bg_chr.bin','wb').write(bg)
chartab=[]
for a in range(32,128):
    c=chr(a)
    if c==' ': chartab.append(FILL)
    elif c.upper() in fidx: chartab.append(fidx[c.upper()])
    else: chartab.append(FILL)
chartab_tr=[]
for a in range(32,128):
    c=chr(a)
    chartab_tr.append(fidx_tr[c.upper()] if (c!=' ' and c.upper() in fidx_tr) else 0)
open('chartab_tr.bin','wb').write(b''.join(struct.pack('<H',v) for v in chartab_tr))
open('chartab.bin','wb').write(b''.join(struct.pack('<H',v) for v in chartab))
mt=[[0,0,0,0] for _ in range(12)]
for t,f in ((0,first[0]),(1,first[1]),(2,mt_first[2]),(3,mt_first[3]),(4,mt_first[4]),(5,mt_first[5]),(6,mt_first[6]),(7,first[0]),(8,mt_first[8]),(10,mt_first[10])): mt[t]=[f,f+1,f+2,f+3]
open('meta_tab.bin','wb').write(b''.join(struct.pack('<4H',*m) for m in mt))
open('consts.inc','w').write(f"STAR = {fidx['*']}\nFILL = {FILL}\nTILE_WALL = {first[1]}\nDIGIT0 = {fidx['0']}\n"+''.join(f"{k} = {v}\n" for k,v in ICON.items()))
room="""
HHHHHHHHHHHHHHHH
HHHHHHHHHHHHHHHH
################
#..............#
#..............#
#...##....##...#
#...#......#...#
#..............#
#..............#
#..............#
#...#......#...#
#...##....##...#
#..............#
################""".split()
room=[r for r in room if r]
room=room[:14]
tm=[[0]*32 for _ in range(32)]
rb=bytearray([1]*256)
for r,row in enumerate(room):
    for cc,ch in enumerate(row):
        t={'.':0,'#':1,'H':2}[ch]
        rb[r*16+cc]=0 if t==0 else 1
        f=first[t]
        tm[2*r][2*cc]=f;tm[2*r][2*cc+1]=f+1;tm[2*r+1][2*cc]=f+2;tm[2*r+1][2*cc+1]=f+3
open('room.bin','wb').write(rb)
open('tilemap.bin','wb').write(b''.join(struct.pack('<H',v) for row in tm for v in row))
def col(r,g,b): return struct.pack('<H',(r>>3)|((g>>3)<<5)|((b>>3)<<10))
bgp=[(0,0,0),(24,24,40),(48,48,72),(64,64,92),(40,28,24),(110,70,50),(150,100,70),(200,170,60),(250,250,250),(130,130,145),(60,60,75),(90,55,30)]
bgp+=[(0,0,0)]*(12-len(bgp))+[(225,45,55),(90,25,40),(70,170,255),(35,60,110)]
def objp(main,hi): 
    p=[(0,0,0),(16,12,24),(240,200,160),main,hi,(110,70,40),(250,250,250),(170,180,200),(230,240,255),(255,140,30),(255,230,80),(80,200,90),(40,120,60),(50,50,70),(230,60,60),(150,60,180)]
    return p+[(0,0,0)]*(16-len(p))
pal_bg=b''.join(col(*c) for c in bgp)
_blank=[(0,0,0)]*16
_p1=list(_blank);_p1[8]=(110,160,255)
_p3=list(_blank);_p3[8]=(255,90,90)
open('pal_txt.bin','wb').write(b''.join(col(*c) for c in _p1+_blank+_p3+_blank))
pal_obj=b''.join(col(*c) for c in objp((60,100,220),(120,160,255))+objp((200,50,90),(255,120,150))+objp((150,70,210),(200,150,255))+objp((235,140,40),(255,200,110))+objp((50,170,80),(130,230,140))+objp((225,205,60),(255,240,140)))
_fp=list(_FP)
_fbg=[(0,0,0)]*16
_fbg[:12]=_FP
_fbg[12:16]=bgp[12:16]
open('pal_bg_forest.bin','wb').write(b''.join(col(*c) for c in _fbg))
roomf="""
HHHHHHHHHHHHHHHH
HHHHHHHHHHHHHHHH
################
#......,,......#
#......,,......#
#...bb.,,.bb...#
#...b..,,...b..#
#......,,......#
#,,,,,,,,,,,,,,#
#,,,,,,,,,,,,,,#
#...b..,,...b..#
#...bb.,,.bb...#
#......,,......#
################""".split()
roomf=[r for r in roomf if r][:14]
# sketch: dirt cross on rows 7-8 (0-based room rows 7,8 are y 448..576)
roomf[7]='#,,,,,,,,,,,,,,#'
roomf[8]='#,,,,,,,,,,,,,,#'
roomf[9]='#......,,......#'
rbf=bytearray([1]*256)
for r,row in enumerate(roomf):
    for cc,ch in enumerate(row):
        rbf[r*16+cc]={'.':0,'#':1,'H':1,',':4,'b':5}[ch]
open('room_f.bin','wb').write(rbf)
rbb=bytearray(rbf)
for i in range(256):
    if rbb[i] in (4,5): rbb[i]=0
open('room_fb.bin','wb').write(rbb)
open('pal_bg.bin','wb').write(pal_bg);open('pal_obj.bin','wb').write(pal_obj)
print(len(obj),len(bg),len(rb))

# ---------- character art from the user's sketches ----------
import pickle
from collections import Counter
_nat=pickle.load(open('art_nat.pkl','rb'))
def _arts(ci,ri):
    nat,m=_nat[(ci,ri)]
    px={}
    for y in range(22):
        for x in range(9,32):
            if m[y][x]: px[(x-9,y)]=tuple(int(v) for v in nat[y][x])
    return px
objb=bytearray(open('obj_chr.bin','rb').read())
objb+=bytes(32*(32*16)-len(objb))
pal_art=bytearray()
def put_tile(T,data): objb[T*32:T*32+32]=data
for role in range(3):
    arts=[_arts(role,e) for e in range(6)]
    sets=[set(a.values()) for a in arts]
    common=set.intersection(*sets)
    cnt=Counter(arts[0].values())
    order=sorted(common,key=lambda c:-cnt[c])
    pals=[]
    for e in range(6):
        extras=sorted(sets[e]-common)
        pl=order+extras
        assert len(pl)<=15,(role,e,len(pl))
        pals.append(pl)
    for e in range(6):
        pl=pals[e]; idx={c:i+1 for i,c in enumerate(pl)}
        f=role*6+e
        T=(8+4*(f//4))*16+(f%4)*4
        cv=[[0]*32 for _ in range(32)]
        for (x,y),c in arts[e].items(): cv[y+10][x+1]=idx[c]
        for ty in range(4):
            for tx in range(4):
                put_tile(T+ty*16+tx,tile4([[cv[ty*8+yy][tx*8+xx] for xx in range(8)] for yy in range(8)]))
        words=[0]+[ (c[0]>>3)|((c[1]>>3)<<5)|((c[2]>>3)<<10) for c in pl]
        words+= [0]*(16-len(words))
        pal_art+=b''.join(struct.pack('<H',w) for w in words)
    # portrait (normal element) 16x16: rows 1..16, cols 1..16 of canvas coords
    pl=pals[0]; idx={c:i+1 for i,c in enumerate(pl)}
    pc=[[0]*16 for _ in range(16)]
    for (x,y),c in arts[0].items():
        xx=x-2; yy=y-3
        xx-=0
        if 0<=yy<16 and 1<=xx<17: pc[yy][xx-1]=idx[c]
    T=28*16+role*2
    s=split(pc)
    put_tile(T,tile4(s[0]));put_tile(T+1,tile4(s[1]));put_tile(T+16,tile4(s[2]));put_tile(T+17,tile4(s[3]))
_bx=[[10 if (x in (0,15) or y in (0,15)) else 0 for x in range(16)] for y in range(16)]
_s=split(_bx)
put_tile(96,tile4(_s[0]));put_tile(97,tile4(_s[1]));put_tile(112,tile4(_s[2]));put_tile(113,tile4(_s[3]))

# ---------- forest enemies (from sketch) : sprites 20..23, OBJ palette 6 ----------
_FS=[(0,0,0),(24,24,24),(208,48,48),(128,24,32),(240,240,232),(232,120,160),(112,176,64),(248,208,48),(160,216,232),(96,64,32),(176,144,88),(48,112,48),(32,72,32),(16,32,16),(0,0,0),(0,0,0)]
_map={(24,24,24):1,(208,48,48):2,(128,24,32):3,(240,240,232):4,(232,120,160):5,(112,176,64):6,(248,208,48):7,(160,216,232):8,(48,112,48):11,(32,72,32):12}
def _spr(c,r):
    out=[[0]*16 for _ in range(16)]
    for y in range(16):
        for x in range(16):
            p=_sala.getpixel((c*64+x*4+2,r*64+y*4+2))
            out[y][x]=_map.get(p,0)
    return out
def _fix_plant(g):
    # stem tiles ',' are palette 6; outside plant = grass (0). keep only if connected: rows>=10
    for y in range(16):
        for x in range(16):
            if y<10 and g[y][x]==6: g[y][x]=0
            if g[y][x]==11 and y<10: g[y][x]=0
    for y in range(12,16):
        for x in range(16):
            if g[y][x] in (6,11) and not(7<=x<=8): g[y][x]=0
    return g
plant0=_fix_plant(_spr(2,4))
# open mouth: upper half up 1, lower half down 1
plant1=[[0]*16 for _ in range(16)]
for y in range(0,5):
    if y>=1: plant1[y-1]=plant0[y][:]
for y in range(5,8):
    plant1[y]=[3 if v!=0 else 0 for v in plant0[5]]
plant1[5]=[ (1 if x in(0,15) else 3) if 0<=x<=15 else 0 for x in range(16)]
plant1[6]=[ (1 if x in(0,15) else (5 if 5<=x<=10 else 3)) for x in range(16)]
plant1[7]=[ (1 if x in(0,15) else 3) for x in range(16)]
for y in range(7,11):
    plant1[y+1]=plant0[y][:] if y>=7 else plant1[y+1]
plant1[8]=plant0[7][:];plant1[9]=plant0[8][:];plant1[10]=plant0[9][:]; plant1[11]=plant0[10][:]
for y in range(12,16): plant1[y]=plant0[y-1][:] if y-1>=11 else plant1[y]
wasp0=_spr(12,4)
wasp0=[[ (0 if v in(11,12) else v) for v in row] for row in wasp0]
wasp1=[[0]*16 for _ in range(16)]
# wings down: body stays, wings shifted 3 rows
for y in range(16):
    for x in range(16):
        v=wasp0[y][x]
        if v==8 or (v==4 and y<=4) :
            ny=y+3
            if ny<16: wasp1[ny][x]=v
for y in range(16):
    for x in range(16):
        v=wasp0[y][x]
        if v not in (8,) and not (v==4 and y<=4) and v!=0: wasp1[y][x]=v
def _put(i,cv):
    g,k=divmod(i,8)
    tl=(g*2)*16+k*2
    sp=split(cv)
    put_tile(tl,tile4(sp[0]));put_tile(tl+1,tile4(sp[1]));put_tile(tl+16,tile4(sp[2]));put_tile(tl+17,tile4(sp[3]))
for i,cv in ((20,plant0),(21,plant1),(22,wasp0),(23,wasp1)): _put(i,cv)
pal_f=b''.join(col(*c) for c in _FS)
# seed sprite uses fireball (idx 9,10,6): palette entries 9 brown,10 tan,6 green core
_p7=[(0,0,0)]*16
_p7[1]=(24,24,24);_p7[9]=(96,64,32);_p7[10]=(48,112,48);_p7[6]=(136,96,48)
pal_f=pal_f+b''.join(col(*c) for c in _p7)
open('pal_forest_obj.bin','wb').write(pal_f)
_po=pal_obj[:192]
open('pal_obj.bin','wb').write(_po+pal_f)

# ---------- Reina Carnivora (BG tiles 320+) ----------
_jefe=_Im.open('../bocetos/MazmorraArcana_bocetos/03_pisos/piso2_bosque/jefe.png').convert('RGB')
def _jp(x,y): return _jefe.getpixel((x*4+2,y*4+2))
_GR={(64,136,56),(112,176,64),(48,112,48)}
_qcols=[(48,112,48),(208,48,48),(64,136,56),(32,72,32),(240,240,232),(24,24,24),(128,24,32),(16,32,16),(96,64,32),(112,176,64),(136,96,48),(248,208,48)]
_qtiles={}
for ty in range(32//8,120//8):
    for tx in range(72//8,184//8):
        t=[[_jp(tx*8+x,ty*8+y) for x in range(8)] for y in range(8)]
        if all(p in _GR for r in t for p in r): continue
        _qtiles[(tx,ty)]=t
_uniq={};_order=[]
_q=bytearray();_qmap=bytearray()
for (tx,ty),t in sorted(_qtiles.items(),key=lambda kv:(kv[0][1],kv[0][0])):
    key=str(t)
    if key not in _uniq:
        _uniq[key]=len(_uniq)
        _q+=tile4([[ _qcols.index(p)+1 for p in r] for r in t])
    _qmap+=struct.pack('<BBH',tx,ty,320+_uniq[key])
open('boss_chr.bin','wb').write(_q)
open('boss_map.bin','wb').write(_qmap+b'\xff\xff\xff\xff')
def _mix(c,w,a): return tuple(int(c[i]*(1-a)+w[i]*a) for i in range(3))
def _pq(fn):
    pl=[(0,0,0)]+[fn(c) for c in _qcols]
    pl+=[(0,0,0)]*(16-len(pl))
    return b''.join(col(*c) for c in pl)
def _angry(c):
    m={(48,112,48):(140,50,60),(208,48,48):(255,80,50),(128,24,32):(190,20,30),(96,64,32):(110,50,40),(136,96,48):(170,70,50)}
    return m.get(c,c)
def _flash(c):
    return c if c in _GR and c!=(48,112,48) else _mix(c,(255,255,255),0.75)
def _eye(c):
    m={(248,208,48):(255,255,255),(208,48,48):(255,120,110)}
    return m.get(c,c)
def _angry_eye(c): return _eye(_angry(c))
open('boss_pal.bin','wb').write(_pq(lambda c:c)+_pq(_angry)+_pq(_flash)+_pq(_eye)+_pq(_angry_eye))
print('queen tiles',len(_uniq),len(_qmap)//4)

# ======================= ICE THEME (floor 3) =======================
_IDIR='../bocetos/MazmorraArcana_bocetos/03_pisos/piso3_hielo/'
_isala=_Im.open(_IDIR+'sala.png').convert('RGB')
_ijefe=_Im.open(_IDIR+'jefe.png').convert('RGB')
_IP=[(208,232,240),(24,40,80),(72,104,168),(112,184,232),(104,144,200),(56,88,144),(152,208,232),(248,208,48),(240,248,248),(120,176,224),(96,64,32),(176,144,88)]
def _icell(c,r):
    out=[[0]*16 for _ in range(16)]
    for y in range(16):
        for x in range(16):
            p=_isala.getpixel((c*64+x*4+2,r*64+y*4+2))
            out[y][x]=min(range(len(_IP)),key=lambda i:sum((p[k]-_IP[i][k])**2 for k in range(3)))
    return out
def i_chest(open_):
    c=_icell(1,3)
    rect(c,2,5,13,13,10);rect(c,2,5,13,5,11);rect(c,2,9,13,9,1)
    rect(c,2,5,2,13,1);rect(c,13,5,13,13,1);rect(c,2,13,13,13,1)
    if open_:
        rect(c,3,6,12,8,5);rect(c,5,6,10,6,7)
    else:
        rect(c,7,8,8,11,7)
    return c
def i_stairs():
    c=_icell(7,3)
    rect(c,2,2,13,13,1)
    for i in range(4): rect(c,3+i,3+i*2,12-i,4+i*2,[2,2,5,5][i])
    return c
def i_hud():
    c=canvas();rect(c,0,0,15,15,1)
    rect(c,0,15,15,15,7);rect(c,0,0,15,0,2)
    return c
def dun_ice():
    bgx=bytearray(tile4([[0]*8 for _ in range(8)]))
    metas=[_icell(1,3),_icell(0,0),i_hud()]
    extra={2:_icell(7,3),3:_icell(7,2),4:_icell(7,7),5:_icell(11,4),6:i_chest(False),8:i_chest(True),10:i_stairs()}
    for m in metas:
        for t in split(m): bgx+=tile4(t)
    for t,m in extra.items():
        for tt in split(m): bgx+=tile4(tt)
    return bgx
_bgi=dun_ice()
assert len(_bgi)==len(_bgf)
open('dun_ice.bin','wb').write(_bgi)
_ibg=[(0,0,0)]*16
_ibg[:12]=_IP
_ibg[12:16]=bgp[12:16]
open('pal_bg_ice.bin','wb').write(b''.join(col(*c) for c in _ibg))
_ri="""
HHHHHHHHHHHHHHHH
HHHHHHHHHHHHHHHH
################
#..............#
#..ppp.....ss..#
#..ppp......s..#
#..............#
#.....ppp......#
#.....ppp......#
#........ppp...#
#..s.....ppp...#
#..ss..........#
#..............#
################""".split()
_ri=[r for r in _ri if r][:14]
_ri[4]='#..ppp....ss...#'
_ri[5]='#..ppp.....s...#'
_ri[4]='#..ppp...ss....#'
_ri[5]='#..ppp....s....#'
_ri[10]='#..s.....ppp...#'
_ri[11]='#..ss..........#'
rbi=bytearray([1]*256)
for r,row in enumerate(_ri):
    for cc,ch in enumerate(row):
        rbi[r*16+cc]={'.':0,'#':1,'H':1,'p':4,'s':5}[ch]
open('room_i.bin','wb').write(rbi)
rbib=bytearray(rbi)
for i in range(256):
    if rbib[i] in (4,5): rbib[i]=0
open('room_ib.bin','wb').write(rbib)

# ---- ice enemies: sprites 25..28, OBJ palette 6 (ice) ----
_IS=[(0,0,0),(24,40,80),(240,240,232),(208,48,48),(248,208,48),(24,24,24),(112,184,232),(104,144,200),(72,104,168),(152,208,232),(240,248,248),(56,88,144),(0,0,0),(0,0,0),(0,0,0),(0,0,0)]
_BGI={(208,232,240)}
_imap={_IS[i]:i for i in range(1,12)}
def _ipix(x,y):
    p=_ijefe.getpixel((x*4+2,y*4+2)) if False else _isala.getpixel((x*4+2,y*4+2))
    return 0 if p in _BGI else _imap.get(p,0)
def _isprite(x0,y0,w,h,dy=0,squash=False):
    out=[[0]*16 for _ in range(16)]
    for yy in range(h):
        for xx in range(w):
            v=_ipix(x0+xx,y0+yy)
            ox=xx+(16-w)//2; oy=yy+dy
            if 0<=oy<16 and 0<=ox<16: out[oy][ox]=v
    return out
# snowman: game px x 48..62, y 62..85 (23 rows) -> squeeze to 16 rows
def _snow(frame):
    src=[[_ipix(48+x,62+y) for x in range(14)] for y in range(23)]
    out=[[0]*16 for _ in range(16)]
    for y in range(16):
        sy=min(22,int(y*23/16))
        for x in range(14): out[y][x+1]=src[sy][x]
    if frame:
        out=out[1:]+[[0]*16]
    return out
# slime: game px x 120..136, y 66..78
def _isl(frame):
    out=_isprite(120,66,16,12,dy=4)
    if frame:
        out=out[1:]+[[0]*16]
        for x in range(16):
            if out[14][x]==0 and out[13][x]!=0: out[14][x]=out[13][x]
    return out
for i,cv in ((25,_snow(0)),(26,_snow(1)),(27,_isl(0)),(28,_isl(1))): _put(i,cv)
open('pal6_ice.bin','wb').write(b''.join(col(*c) for c in _IS))
_p7i=[(0,0,0)]*16
_p7i[1]=(24,40,80);_p7i[9]=(72,104,168);_p7i[10]=(152,208,232);_p7i[6]=(240,248,248)
open('pal67_ice.bin','wb').write(b''.join(col(*c) for c in _IS)+b''.join(col(*c) for c in _p7i))
open('pal67_forest.bin','wb').write(open('pal_forest_obj.bin','rb').read()[:64])

# ---- Yeti Rey (BG tiles 320+), stored in its own bank data ----
_YC=[(240,240,232),(208,232,240),(24,40,80),(152,208,232),(72,104,168),(104,144,200),(248,208,48),(24,24,24),(208,48,48),(240,248,248),(56,88,144)]
_YBG={(208,232,240),(240,248,248),(152,208,232)}
def _yp(x,y): return _ijefe.getpixel((x*4+2,y*4+2))
_yt={}
for ty in range(4,16):
    for tx in range(9,23):
        t=[[_yp(tx*8+x,ty*8+y) for x in range(8)] for y in range(8)]
        if all(p in _YBG for r in t for p in r): continue
        _yt[(tx,ty)]=t
_yu={};_yq=bytearray();_ym=bytearray()
for (tx,ty),t in sorted(_yt.items(),key=lambda kv:(kv[0][1],kv[0][0])):
    k=str(t)
    if k not in _yu:
        _yu[k]=len(_yu)
        _yq+=tile4([[_YC.index(p)+1 for p in r] for r in t])
    _ym+=struct.pack('<BBH',tx,ty,320+_yu[k])
open('boss2_chr.bin','wb').write(_yq)
open('boss2_map.bin','wb').write(_ym+b'\xff\xff\xff\xff')
def _ypq(fn):
    pl=[(0,0,0)]+[fn(c) for c in _YC]
    pl+=[(0,0,0)]*(16-len(pl))
    return b''.join(col(*c) for c in pl)
def _yang(c):
    return {(104,144,200):(130,90,170),(72,104,168):(100,70,150),(208,48,48):(255,90,60)}.get(c,c)
def _yfl(c): return c if c in _YBG else _mix(c,(255,255,255),0.75)
def _yey(c): return {(208,48,48):(255,255,255),(248,208,48):(255,255,255)}.get(c,c)
open('boss2_pal.bin','wb').write(_ypq(lambda c:c)+_ypq(_yang)+_ypq(_yfl)+_ypq(_yey)+_ypq(lambda c:_yey(_yang(c))))
print('yeti tiles',len(_yu),len(_ym)//4)
open('obj_chr.bin','wb').write(objb)
open('pal_art.bin','wb').write(pal_art)
print('art ok',len(objb)//32,len(pal_art))
