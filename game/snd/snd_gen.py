import math, struct
NOTE_NAMES={'C':0,'C#':1,'D':2,'D#':3,'E':4,'F':5,'F#':6,'G':7,'G#':8,'A':9,'A#':10,'B':11}
def midi(n,o): return 12*(o+1)+NOTE_NAMES[n]
def freq(m): return 440.0*2**((m-69)/12)
LOOP_SAMPLES=48
def pitch_for(f): return int(round(f*4096/(32000.0/LOOP_SAMPLES)))
def note_idx(n,o): return midi(n,o)-32   # idx 1 = A1? (midi 33)
# ---------------- BRR encoder ----------------
def clamp16(v): return max(-32768,min(32767,v))
def wrap15(v):
    v=clamp16(v)
    v=(v*2)&0xFFFF
    if v>=0x8000: v-=0x10000
    return v>>1
def decode_block(nibs,rng,flt,old,older):
    out=[]
    for n in nibs:
        s=(n<<rng)>>1
        if flt==0: p=0
        elif flt==1: p=old+((-old)>>4)
        elif flt==2: p=(old<<1)+((-((old<<1)+old))>>5)-older+(older>>4)
        else: p=(old<<1)+((-(old+(old<<2)+(old<<3)))>>6)-older+((((older<<1)+older))>>4)
        v=wrap15(s+p)
        out.append(v)
        older=old; old=v
    return out,old,older
def encode_block(samples,old,older,allowed_filters=(0,1,2,3)):
    best=None
    for flt in allowed_filters:
        for rng in range(0,13):
            # choose nibbles greedily sample by sample
            nibs=[];o=old;oo=older;err=0;ok=True
            for t in samples:
                # prediction
                if flt==0: p=0
                elif flt==1: p=o+((-o)>>4)
                elif flt==2: p=(o<<1)+((-((o<<1)+o))>>5)-oo+(oo>>4)
                else: p=(o<<1)+((-(o+(o<<2)+(o<<3)))>>6)-oo+((((oo<<1)+oo))>>4)
                target=t-p
                # s=(n<<rng)>>1 -> n ~ target*2/2^rng
                n=int(round(target*2/(1<<rng)))
                if n>7 or n<-8: n=max(-8,min(7,n))
                s=(n<<rng)>>1
                v=wrap15(s+p)
                err+=(v-t)**2
                nibs.append(n);oo=o;o=v
            if best is None or err<best[0]: best=(err,flt,rng,nibs,o,oo)
    err,flt,rng,nibs,o,oo=best
    return flt,rng,nibs,o,oo,err
def brr_loop_sample(wave48):
    # block0: lead-in (filter 0), blocks 1..2: loop. 48 samples = 3 blocks; lead-in is a copy of the first block
    # layout: [lead block(16) of wave[0:16]] + loop blocks wave[0:48] -> 64 samples, loop start = block 1
    seq=list(wave48[0:16])+list(wave48)
    blocks=[seq[i:i+16] for i in range(0,64,16)]
    out=bytearray();old=older=0
    for bi,b in enumerate(blocks):
        flt,rng,nibs,old,older,err=encode_block(b,old,older,(0,) if bi==0 else (1,2,3))
        hdr=(rng<<4)|(flt<<2)
        if bi==len(blocks)-1: hdr|=3     # end + loop
        out.append(hdr)
        for i in range(0,16,2):
            out.append(((nibs[i]&15)<<4)|(nibs[i+1]&15))
    return bytes(out)
def make_wave():
    w=[]
    for i in range(LOOP_SAMPLES):
        th=2*math.pi*i/LOOP_SAMPLES
        v=math.sin(th)+0.28*math.sin(2*th)+0.10*math.sin(3*th)
        w.append(v)
    m=max(abs(x) for x in w)
    return [int(round(x/m*20000)) for x in w]
brr=brr_loop_sample(make_wave())
DIR_ADDR=0x0200; BRR_ADDR=0x0300
dirbin=struct.pack('<HH',BRR_ADDR,BRR_ADDR+9)
# ---------------- music ----------------
def N(n,o,d): return (note_idx(n,o),d)
R=lambda d:(0,d)
bars_bass=[('A',2),('F',2),('C',3),('G',2),('A',2),('F',2),('G',2),('A',2)]
chords={'Am':['A','C','E'],'F':['F','A','C'],'C':['C','E','G'],'G':['G','B','D']}
prog=['Am','F','C','G','Am','F','G','Am']
bass=[]
for (n,o) in bars_bass: bass.append(N(n,o,8))
arp=[]
for c in prog:
    t=chords[c]
    base=3 if c!='C' else 4
    # arpeggio over 8 eighths, notes in octave 3/4
    def oc(name,start):
        o=4 if NOTE_NAMES[name]<NOTE_NAMES['F'] or name in('A','B') and False else 4
        return o
    seq=[(t[0],4),(t[1],4),(t[2],4),(t[1],4),(t[0],4),(t[1],4),(t[2],4),(t[1],4)]
    for (n,o) in seq: arp.append(N(n,o,1))
mel=[('E',5,4),('C',5,2),('D',5,2),  ('C',5,4),('A',4,2),('C',5,2),  ('G',4,4),('E',5,2),('D',5,2),  ('D',5,4),('B',4,2),('G',4,2),
     ('E',5,2),('G',5,2),('E',5,4),  ('C',5,4),('A',4,4),  ('B',4,4),('D',5,4),  ('A',4,8)]
melody=[N(n,o,d) for (n,o,d) in mel]
# fix: bar 6 has 'C5 4, A4 4' (8) ok; bars total 8*8=64 eighths
def stream(notes): 
    b=[];
    for n,d in notes: b+= [n,d]
    b.append(0xFF); return b
for nm,s in (('arp',arp),('mel',melody),('bass',bass)):
    tot=sum(d for n,d in s); assert tot==64,(nm,tot)
# ---------------- pitch table ----------------
pt=[0]
for idx in range(1,80):
    pt.append(min(0x3FFF,pitch_for(freq(idx+32))))
# ---------------- sfx ----------------
def P(f): return pitch_for(f)
NOISE=0xFF
def sfx(voice,srcn,a1,a2,vl,vr,steps): return dict(v=voice,s=srcn,a1=a1,a2=a2,vl=vl,vr=vr,steps=steps)
def adsr(a,d,s,r): return (0x80|(d<<4)|a, (s<<5)|r)
def tone_steps(lst,last_extra=0):
    st=[]
    for i,(f,d) in enumerate(lst): st.append((P(f),d,1 if i==0 else 0))
    return st
def noise_steps(lst):
    st=[]
    for i,(rate,d) in enumerate(lst): st.append((rate,d,1 if i==0 else 0))
    return st
S={}
S[1]=sfx(3,NOISE,*adsr(15,3,2,16),0x34,0x34,noise_steps([(24,1),(20,1),(16,1),(12,1)]))
S[2]=sfx(4,0,*adsr(15,3,1,18),0x40,0x40,tone_steps([(300,1),(180,2)]))
S[3]=sfx(3,NOISE,*adsr(15,2,1,12),0x50,0x50,noise_steps([(26,2),(22,2),(18,2),(14,3),(10,3),(8,4)]))
S[4]=sfx(5,0,*adsr(15,3,3,16),0x34,0x34,tone_steps([(1200,1),(1000,1),(800,1),(650,1),(500,2)]))
S[5]=sfx(6,0,*adsr(15,3,2,18),0x44,0x44,tone_steps([(260,1),(180,1),(120,2)]))
S[6]=sfx(6,0,*adsr(15,2,4,14),0x50,0x50,tone_steps([(330,2),(262,2),(196,2),(150,3)]))
S[7]=sfx(7,0,*adsr(14,4,5,12),0x40,0x40,tone_steps([(523,2),(659,2),(784,2),(1047,7)]))
S[8]=sfx(7,0,*adsr(14,4,5,12),0x40,0x40,tone_steps([(392,2),(523,2),(659,2),(784,2),(1047,2),(1319,8)]))
S[9]=sfx(3,NOISE,*adsr(10,3,3,12),0x1C,0x1C,noise_steps([(8,2),(10,2),(12,2),(9,3)]))
S[10]=sfx(7,0,*adsr(14,4,5,12),0x40,0x40,tone_steps([(523,3),(784,3),(659,3),(1047,10)]))
S[11]=sfx(6,0,*adsr(15,4,4,14),0x30,0x30,tone_steps([(880,2)]))
S[12]=sfx(6,0,*adsr(15,4,4,14),0x38,0x38,tone_steps([(660,2),(990,4)]))
S[13]=sfx(7,0,*adsr(12,4,5,10),0x40,0x40,tone_steps([(440,5),(349,5),(294,5),(220,16)]))
S[14]=sfx(7,0,*adsr(14,4,5,12),0x38,0x38,tone_steps([(659,3),(880,8)]))
S[15]=sfx(4,0,*adsr(15,3,2,14),0x50,0x50,tone_steps([(80,3),(60,3),(45,4)]))
# ---------------- emit assembly data ----------------
def db(lst): 
    out=[]
    for i in range(0,len(lst),16): out.append('.db '+','.join(str(x) for x in lst[i:i+16]))
    return '\n'.join(out)
lines=[]
lines.append('pitchtab:')
for p in pt: lines.append(f'.dw {p}')
for nm,s in (('arp',arp),('mel',melody),('bass',bass)):
    lines.append(f'mus_{nm}:'); lines.append(db(stream(s)))
tab=[]
for i in range(1,16):
    d=S[i]; lines.append(f'sfx{i}:')
    lines.append(db([d['v'],d['s'],d['a1'],d['a2'],d['vl'],d['vr']]))
    for (pl,dur,kon) in d['steps']:
        # noise "pitch" is the noise rate in low byte
        if d['s']==NOISE: lines.append(db([pl&0xFF,0,dur,kon]))
        else: lines.append(db([pl&0xFF,pl>>8,dur,kon]))
    lines.append(db([0xFF]))
lines.append('sfxtab:')
for i in range(1,16): lines.append(f'.dw sfx{i}')
open('audio_data.inc','w').write('\n'.join(lines)+'\n')
open('dir.bin','wb').write(dirbin); open('brr.bin','wb').write(brr)
print('brr',len(brr),'pitchA4',pitch_for(440))
