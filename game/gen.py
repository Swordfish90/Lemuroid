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
metas=[floor_tile(),wall_tile(),hud_tile()]
extra={2:door_open(),3:door_closed(),6:chest(False),8:chest(True),10:stairs()}
bg=bytearray(tile4([[0]*8 for _ in range(8)]))
first=[]
for m in metas:
    first.append(len(bg)//32)
    for t in split(m): bg+=tile4(t)
mt_first={}
for t,m in extra.items():
    mt_first[t]=len(bg)//32
    for tt in split(m): bg+=tile4(tt)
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
for t,f in ((0,first[0]),(1,first[1]),(2,mt_first[2]),(3,mt_first[3]),(6,mt_first[6]),(8,mt_first[8]),(10,mt_first[10])): mt[t]=[f,f+1,f+2,f+3]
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
open('obj_chr.bin','wb').write(objb)
open('pal_art.bin','wb').write(pal_art)
print('art ok',len(objb)//32,len(pal_art))
