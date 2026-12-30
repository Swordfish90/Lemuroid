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
sprites=[char('down',0),char('down',1),char('up',0),char('up',1),char('side',0),char('side',1),sword_v(),sword_h()]
parts=[split(s) for s in sprites]
obj=bytearray()
for k in range(8): obj+=tile4(parts[k][0])+tile4(parts[k][1])   # row 0 of tiles
for k in range(8): obj+=tile4(parts[k][2])+tile4(parts[k][3])   # row 1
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
metas=[floor_tile(),wall_tile(),hud_tile()]
bg=bytearray(tile4([[0]*8 for _ in range(8)]))
first=[]
for m in metas:
    first.append(len(bg)//32)
    for t in split(m): bg+=tile4(t)
open('bg_chr.bin','wb').write(bg)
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
bgp=[(0,0,0),(24,24,40),(48,48,72),(64,64,92),(40,28,24),(110,70,50),(150,100,70),(200,170,60)]
bgp+= [(0,0,0)]*(16-len(bgp))
def objp(main,hi): 
    p=[(0,0,0),(16,12,24),(240,200,160),main,hi,(110,70,40),(250,250,250),(170,180,200),(230,240,255)]
    return p+[(0,0,0)]*(16-len(p))
pal_bg=b''.join(col(*c) for c in bgp)
pal_obj=b''.join(col(*c) for c in objp((60,100,220),(120,160,255))+objp((200,50,90),(255,120,150)))
open('pal_bg.bin','wb').write(pal_bg);open('pal_obj.bin','wb').write(pal_obj)
print(len(obj),len(bg),len(rb))
