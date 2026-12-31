from PIL import Image
import numpy as np, struct
G=(248,200,56);GR=(112,104,136);W=(248,248,248)
SH=[(24,16,24),(16,10,20)]
def load(k): return np.array(Image.open(f'menu/{k}_full.png').convert('RGB'))
def eq(a,c): return (a==np.array(c)).all(-1)
def textmask(a,x0,y0,x1,y1,cols):
    m=np.zeros(a.shape[:2],bool)
    sub=a[y0:y1+1,x0:x1+1]
    mm=np.zeros(sub.shape[:2],bool)
    for c in cols: mm|=eq(sub,c)
    m[y0:y1+1,x0:x1+1]=mm
    return m
def erase(a,m):
    out=a.copy()
    H,Wd=m.shape
    for y in range(H):
        for x in range(Wd):
            if m[y,x]:
                xx=x
                while xx>=0 and m[y,xx]: xx-=1
                if xx<0:
                    xx=x
                    while xx<Wd and m[y,xx]: xx+=1
                out[y,x]=a[y,xx] if 0<=xx<Wd else a[y,x]
    return out
def recolor(a,rect,mapping):
    x0,y0,x1,y1=rect
    o=a.copy()
    for src,dst in mapping.items():
        m=eq(o[y0:y1+1,x0:x1+1],src)
        sub=o[y0:y1+1,x0:x1+1]; sub[m]=dst
    return o
def ring(a,rect,src,dst,t=2):
    x0,y0,x1,y1=rect
    o=a.copy()
    for y in range(y0,y1+1):
        for x in range(x0,x1+1):
            if (x-x0<t or x1-x<t or y-y0<t or y1-y<t) and tuple(o[y,x])==src: o[y,x]=dst
    return o
def tile4(px):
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
screens={}
# ---------------- MENU ----------------
a=load('menu')
bands=[(95,55,175,67),(95,72,175,84),(95,89,175,101)]
masks=[textmask(a,*b,[G,W]+SH) for b in bands]
allm=masks[0]|masks[1]|masks[2]
base=erase(a,allm)
def layer(i,mapping,arrows=False):
    m=masks[i]
    L=np.zeros(a.shape,np.uint8);Mk=np.zeros(m.shape,bool)
    ys,xs=np.where(m)
    for y,x in zip(ys,xs):
        c=tuple(a[y,x])
        L[y,x]=mapping.get(c,c);Mk[y,x]=True
    return L,Mk

def textpix(i,xmin=0,xmax=999):
    m=masks[i].copy()
    m[:, :xmin]=False; m[:, xmax+1:]=False
    return m
m0=textpix(0,113,145); arL=textpix(0,0,111); arR=textpix(0,147,999)
def bb(m):
    ys,xs=np.where(m); return xs.min(),xs.max(),ys.min(),ys.max()
tb=[bb(m0),bb(masks[1]),bb(masks[2])]
menu_vars=[]
for k in range(3):
    img=base.copy()
    for i in range(3):
        m=(m0,masks[1],masks[2])[i]
        x0,x1,y0,y1=tb[i]
        dy=y0-tb[0][2]
        ys,xs=np.where(m)
        for y,x in zip(ys,xs):
            c=tuple(a[y,x])
            if c==G and i!=k: c=W
            if c==W and i==k: c=G
            img[y,x]=c
        if i==k:
            for arr,sh in ((arL,x0-tb[0][0]),(arR,x1-tb[0][1])):
                ys,xs=np.where(arr)
                for y,x in zip(ys,xs): img[y+dy,x+sh]=a[y,x]
    menu_vars.append(img)
screens['menu']=menu_vars
j=load('jug')
C1=(20,60,120,196);C2=(136,60,236,196)
v1=ring(j,C1,G,GR); v1=ring(v1,C2,GR,G)
v1=recolor(v1,(35,165,112,180),{G:W}); v1=recolor(v1,(150,165,226,180),{W:G})
screens['jug']=[j,v1]
r=load('rol')
cards=[(6,50,82,190),(90,50,166,190),(174,50,250,190)]
lab=[(24,117,72,129),(110,117,150,129),(194,117,232,129)]
rb=r.copy(); rb[193:208,24:70]=(32,56,40)
rb=ring(rb,cards[0],G,GR); rb=recolor(rb,lab[0],{G:W})
rv=[]
for k in range(3):
    im=rb.copy()
    im=ring(im,cards[k],GR,G); im=recolor(im,lab[k],{W:G})
    rv.append(im)
screens['rol']=rv
n=load('nom')
PAN=(40,32,56); FLD=(16,10,20)
n[63:76,20:112]=FLD; n[63:76,146:238]=FLD
n[80:101,44:65]=n[80:101,44+126:65+126]
n[137:158,170:191]=n[137:158,170-126:191-126]
# 1-player variant: only P1 panel, centred (shifted 64 px = 8 tiles)
n1=n.copy()
bgcol=n[:,1:2].copy()
one=np.repeat(bgcol,256,axis=1)
one[:,64:64+127]=n[:,0:127]
# keep title row (top 32 px) from original
one[0:32,:]=n[0:32,:]
screens['nom']=[n,one]
from collections import Counter
def build(name,imgs,idx):
    allpix=np.concatenate([i.reshape(-1,3) for i in imgs])
    cnt=Counter(map(tuple,allpix))
    cols=[c for c,_ in cnt.most_common()]
    if len(cols)>16:
        keep=cols[:16]
        near=lambda c:min(keep,key=lambda k:sum((int(p)-int(q))**2 for p,q in zip(c,k)))
        mp={c:(c if c in keep else near(c)) for c in cols}
    else:
        keep=cols; mp={c:c for c in cols}
    pal=keep
    pi={c:i for i,c in enumerate(pal)}
    tiles={};chr_=bytearray();maps=[]
    for im in imgs:
        mp_=bytearray()
        for ty in range(28):
            for tx in range(32):
                blk=im[ty*8:ty*8+8,tx*8:tx*8+8]
                px=[[pi[mp[tuple(blk[y,x])]] for x in range(8)] for y in range(8)]
                key=tuple(map(tuple,px))
                if key not in tiles:
                    tiles[key]=len(tiles)
                    chr_+=tile4(px)
                mp_+=struct.pack('<H',tiles[key]|0x0800)
        mp_+=bytes(2048-len(mp_))
        maps.append(bytes(mp_))
    words=b''.join(struct.pack('<H',(int(c[0])>>3)|((int(c[1])>>3)<<5)|((int(c[2])>>3)<<10)) for c in pal)
    words+=bytes(32-len(words))
    open(f'scr{idx}_chr.bin','wb').write(chr_)
    open(f'scr{idx}_pal.bin','wb').write(words)
    open(f'scr{idx}_maps.bin','wb').write(b''.join(maps))
    print(name,'colors',len(cols),'->',len(pal),'tiles',len(tiles),'maps',len(maps),'bytes',len(chr_))
    return mp
for idx,name in enumerate(('menu','jug','nom','rol')):
    mp=build(name,screens[name],idx)
    for vi,im in enumerate(screens[name]):
        Image.fromarray(np.array([[mp[tuple(p)] for p in row] for row in im],np.uint8)).resize((512,448),Image.NEAREST).save(f'menu/prev_{name}{vi}.png')
