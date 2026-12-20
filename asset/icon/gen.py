import math, os
C=54.0
R=17.5; W=8.0          # G centreline radius, stroke width
A0=-46; A1=2           # gap from A0 (upper right) going ccw round to A1 (right, just below middle)
def pt(r,a): a=math.radians(a); return (C+r*math.cos(a), C+r*math.sin(a))
f=lambda v: f"{v:.2f}".rstrip('0').rstrip('.')
# G arc as centreline path, large arc ccw (sweep-flag 0 in SVG y-down = counterclockwise)
s=pt(R,A0); e=pt(R,A1)
G_ARC=f"M{f(s[0])},{f(s[1])} A{f(R)},{f(R)} 0 1,0 {f(e[0])},{f(e[1])} L{f(C+13*R/21)},{f(e[1])}"
# crossbar from arc end inward
CB=None
CBY=e[1]
# play triangle with soft corners, pointing right, centred slightly left
tx0,tx1,ty=47.3,58.8,54.0; h=6.8; rr=1.6
TRI=(f"M{f(tx0+rr*0.3)},{f(ty-h+rr)} "
     f"Q{f(tx0)},{f(ty-h)} {f(tx0)},{f(ty-h+rr*1.6)} ".replace('',''))
# simpler: build polygon with quadratic rounded corners
P=[(tx0,ty-h),(tx1,ty),(tx0,ty+h)]
def rounded(P,r):
    out=[]; n=len(P)
    for i in range(n):
        p0=P[i-1]; p1=P[i]; p2=P[(i+1)%n]
        def towards(a,b,d):
            L=math.hypot(b[0]-a[0],b[1]-a[1]); return (a[0]+(b[0]-a[0])*d/L, a[1]+(b[1]-a[1])*d/L)
        a=towards(p1,p0,r); b=towards(p1,p2,r)
        out.append((a,p1,b))
    d=f"M{f(out[0][2][0])},{f(out[0][2][1])} "
    for i in range(1,n+1):
        a,p,b=out[i%n]
        d+=f"L{f(a[0])},{f(a[1])} Q{f(p[0])},{f(p[1])} {f(b[0])},{f(b[1])} "
    return d+"Z"
TRI=rounded(P,1.9)
# echo arcs either side of the G (part of the logo, so they are in the foreground and the monochrome)
EW=3.2
def arcd(r,a0,a1):
    p0=pt(r,a0); p1=pt(r,a1); return f"M{f(p0[0])},{f(p0[1])} A{f(r)},{f(r)} 0 0,1 {f(p1[0])},{f(p1[1])}"
ECHO_ARCS=[(arcd(r,-38,38),o) for r,o in [(26,.85),(31.5,.45)]]+[(arcd(r,142,218),o) for r,o in [(26,.85),(31.5,.45)]]
ECHO=[(38.5,0.7,0.16),(45.5,0.6,0.10),(52.5,0.6,0.06)]
open('geom.txt','w').write(G_ARC+"\n"+TRI+"\n")
# ---------- SVG (108 grid) ----------
def svg_layers(fg=True,bg=True,mono=False,size=108,view=(0,0,108,108)):
    x,y,w,h=view
    o=[f'<svg xmlns="http://www.w3.org/2000/svg" width="{size}" height="{size}" viewBox="{x} {y} {w} {h}">',
    '<defs>',
    '<radialGradient id="bg" cx="54" cy="50" r="76" gradientUnits="userSpaceOnUse"><stop offset="0" stop-color="#1F2740"/><stop offset=".55" stop-color="#141A2C"/><stop offset="1" stop-color="#0B0F1B"/></radialGradient>',
    '<radialGradient id="glow" cx="54" cy="54" r="40" gradientUnits="userSpaceOnUse"><stop offset="0" stop-color="#8B5CF6" stop-opacity=".34"/><stop offset=".55" stop-color="#C04BD0" stop-opacity=".12"/><stop offset="1" stop-color="#C04BD0" stop-opacity="0"/></radialGradient>',
    '<linearGradient id="g" x1="30" y1="44" x2="80" y2="66" gradientUnits="userSpaceOnUse"><stop offset="0" stop-color="#FF6A4D"/><stop offset=".34" stop-color="#F0428A"/><stop offset=".66" stop-color="#9B5CF6"/><stop offset="1" stop-color="#2ED3C6"/></linearGradient>',
    '<linearGradient id="t" x1="45" y1="46" x2="59" y2="62" gradientUnits="userSpaceOnUse"><stop offset="0" stop-color="#FFB26B"/><stop offset="1" stop-color="#FF4D6D"/></linearGradient>',
    '<linearGradient id="ring" x1="20" y1="20" x2="88" y2="88" gradientUnits="userSpaceOnUse"><stop offset="0" stop-color="#FF7A6B"/><stop offset=".5" stop-color="#B26CF7"/><stop offset="1" stop-color="#36D6C8"/></linearGradient>',
    '</defs>']
    if bg:
        o.append('<rect x="0" y="0" width="108" height="108" fill="url(#bg)"/>')
        o.append('<rect x="0" y="0" width="108" height="108" fill="url(#glow)"/>')
        for r,sw,a in ECHO:
            o.append(f'<circle cx="54" cy="54" r="{r}" fill="none" stroke="url(#ring)" stroke-width="{sw}" stroke-opacity="{a}"/>')
    if fg:
        col = '#000' if mono else None
        for d_,op in ECHO_ARCS:
            o.append(f'<path d="{d_}" fill="none" stroke="{col or "url(#ring)"}" stroke-width="{EW}" stroke-linecap="round" stroke-opacity="{1 if mono else op}"/>')
        o.append(f'<path d="{G_ARC}" fill="none" stroke="{col or "url(#g)"}" stroke-width="{W}" stroke-linecap="round" stroke-linejoin="round"/>')
        o.append(f'<path d="{TRI}" fill="{col or "url(#t)"}"/>')
    o.append('</svg>'); return "\n".join(o)
os.makedirs('out/svg',exist_ok=True)
open('out/svg/goonj-icon-full-108.svg','w').write(svg_layers())
open('out/svg/goonj-icon-foreground.svg','w').write(svg_layers(bg=False))
open('out/svg/goonj-icon-background.svg','w').write(svg_layers(fg=False))
open('out/svg/goonj-icon-monochrome.svg','w').write(svg_layers(bg=False,mono=True))
open('out/svg/goonj-playstore-512.svg','w').write(svg_layers(size=512,view=(15,15,78,78)))
# ---------- Android vector drawables ----------
NS='xmlns:android="http://schemas.android.com/apk/res/android" xmlns:aapt="http://schemas.android.com/aapt"'
def grad_attr(name,typ,stops,**k):
    a=" ".join(f'android:{kk}="{v}"' for kk,v in k.items())
    s="".join(f'\n                <item android:offset="{o}" android:color="{c}"/>' for o,c in stops)
    return f'''
        <aapt:attr name="android:{name}">
            <gradient android:type="{typ}" {a}>{s}
            </gradient>
        </aapt:attr>'''
G_STOPS=[(0,"#FFFF6A4D"),(0.34,"#FFF0428A"),(0.66,"#FF9B5CF6"),(1,"#FF2ED3C6")]
T_STOPS=[(0,"#FFFFB26B"),(1,"#FFFF4D6D")]
def hexa(c,a): return "#%02X%s"%(round(a*255),c[1:])
def vd(body): return f'<?xml version="1.0" encoding="utf-8"?>\n<vector {NS}\n    android:width="108dp" android:height="108dp"\n    android:viewportWidth="108" android:viewportHeight="108">\n{body}\n</vector>\n'
gl=lambda: grad_attr("strokeColor","linear",G_STOPS,startX=30,startY=44,endX=80,endY=66)
RING_STOPS=[(0,"#FFFF7A6B"),(0.5,"#FFB26CF7"),(1,"#FF36D6C8")]
arcs_vd="".join(f'''    <path android:pathData="{d_}" android:strokeWidth="{EW:g}" android:strokeLineCap="round" android:strokeAlpha="{op}">{grad_attr("strokeColor","linear",RING_STOPS,startX=20,startY=20,endX=88,endY=88)}
    </path>
''' for d_,op in ECHO_ARCS)
arcs_plain=lambda c,ind="    ": "".join(f'{ind}<path android:pathData="{d_}" android:strokeColor="{c}" android:strokeWidth="{EW:g}" android:strokeLineCap="round"/>\n' for d_,op in ECHO_ARCS)
fgbody=f'''    <!-- Echo arcs (goonj = echo) -->
{arcs_vd}    <!-- Goonj "G": one gradient stroke, coral to teal, as in the earlier icon -->
    <path android:pathData="{G_ARC}" android:strokeWidth="{W:g}" android:strokeLineCap="round" android:strokeLineJoin="round">{gl()}
    </path>
    <!-- Play mark -->
    <path android:pathData="{TRI}">{grad_attr("fillColor","linear",T_STOPS,startX=45,startY=46,endX=59,endY=62)}
    </path>'''
rings="".join(f'''
    <path android:pathData="M{54-r:g},54 a{r:g},{r:g} 0 1,0 {2*r:g},0 a{r:g},{r:g} 0 1,0 {-2*r:g},0" android:strokeWidth="{sw:g}" android:strokeAlpha="{a}">{grad_attr("strokeColor","linear",[(0,"#FFFF7A6B"),(0.5,"#FFB26CF7"),(1,"#FF36D6C8")],startX=20,startY=20,endX=88,endY=88)}
    </path>''' for r,sw,a in ECHO)
bgbody=f'''    <!-- Deep navy -->
    <path android:pathData="M0,0h108v108h-108z">{grad_attr("fillColor","radial",[(0,"#FF1F2740"),(0.55,"#FF141A2C"),(1,"#FF0B0F1B")],centerX=54,centerY=50,gradientRadius=76)}
    </path>
    <!-- Soft violet light behind the G -->
    <path android:pathData="M0,0h108v108h-108z">{grad_attr("fillColor","radial",[(0,"#578B5CF6"),(0.55,"#1FC04BD0"),(1,"#00C04BD0")],centerX=54,centerY=54,gradientRadius=40)}
    </path>
    <!-- Echo rings (goonj = echo) -->{rings}'''
monobody=arcs_plain("#FF000000")+f'''    <path android:pathData="{G_ARC}" android:strokeColor="#FF000000" android:strokeWidth="{W:g}" android:strokeLineCap="round" android:strokeLineJoin="round"/>
    <path android:fillColor="#FF000000" android:pathData="{TRI}"/>'''
# notification: crop to the mark, white
stat=f'''<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="70" android:viewportHeight="70">
    <group android:translateX="-19" android:translateY="-19">
{arcs_plain("#FFFFFFFF","        ")}
        <path android:pathData="{G_ARC}" android:strokeColor="#FFFFFFFF" android:strokeWidth="{W:g}" android:strokeLineCap="round" android:strokeLineJoin="round"/>
        <path android:fillColor="#FFFFFFFF" android:pathData="{TRI}"/>
    </group>
</vector>
'''
os.makedirs('out/res/drawable',exist_ok=True); os.makedirs('out/res/mipmap-anydpi-v26',exist_ok=True)
open('out/res/drawable/ic_launcher_foreground.xml','w').write(vd(fgbody))
open('out/res/drawable/ic_launcher_background.xml','w').write(vd(bgbody))
open('out/res/drawable/ic_launcher_monochrome.xml','w').write(vd(monobody))
open('out/res/drawable/ic_stat_goonj.xml','w').write(stat)
ad='''<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@drawable/ic_launcher_background" />
    <foreground android:drawable="@drawable/ic_launcher_foreground" />
    <monochrome android:drawable="@drawable/ic_launcher_monochrome" />
</adaptive-icon>
'''
open('out/res/mipmap-anydpi-v26/ic_launcher.xml','w').write(ad)
open('out/res/mipmap-anydpi-v26/ic_launcher_round.xml','w').write(ad)
print(G_ARC,TRI,sep="\n")
