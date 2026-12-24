# Lays out every constellation for a landscape phone screen, from real sky positions.
# x in [-1, 1], y in [-0.5, 0.5] (screen y down), z in [-0.8, 0.8] (negative = nearer the camera), from real distances.
# Figure stars come from Stellarium's modern sky culture; field stars (real, same constellation, bright) are added
# so small constellations can hold a puzzle. Big figures are trimmed to their brightest stars.
import json, math, csv, random
raw=json.load(open('data/raw.json'))
hyg=[]
with open('data/dl/hyg.csv') as f:
    for r in csv.DictReader(f):
        if not r['hip'] or not r['con']: continue
        try: m=float(r['mag'])
        except: continue
        if m>5.6: continue
        hyg.append(r)
from prep_names import name_of
MAXF=12   # figure stars kept at most
def unit(ra,dec):
    a=math.radians(ra); d=math.radians(dec); return (math.cos(d)*math.cos(a), math.cos(d)*math.sin(a), math.sin(d))
def proj(c, s):
    # gnomonic projection around centre c (unit vector): east to the left, north up (screen y down)
    cx,cy,cz=c
    # local basis: east e, north n
    ra0=math.atan2(cy,cx); dec0=math.asin(max(-1,min(1,cz)))
    e=(-math.sin(ra0), math.cos(ra0), 0.0)
    n=(-math.sin(dec0)*math.cos(ra0), -math.sin(dec0)*math.sin(ra0), math.cos(dec0))
    dot=s[0]*cx+s[1]*cy+s[2]*cz
    xi=(s[0]*e[0]+s[1]*e[1]+s[2]*e[2])/dot; eta=(s[0]*n[0]+s[1]*n[1]+s[2]*n[2])/dot
    return (-xi, -eta)
def trim(stars, edges):
    """Contract the figure to MAXF stars: drop the faintest leaf, or bridge over the faintest middle star."""
    st={s['hip']:s for s in stars}; E={tuple(e) for e in edges}
    def nb(h): return [b if a==h else a for (a,b) in E if h in (a,b)]
    while len(st)>MAXF:
        cand=sorted(st.values(), key=lambda s:-s['mag'])
        done=False
        for s in cand:
            h=s['hip']; ns=nb(h)
            if len(ns)<=2:
                E={e for e in E if h not in e}
                if len(ns)==2: E.add((min(ns),max(ns)))
                del st[h]; done=True; break
        if not done:
            h=cand[0]['hip']; E={e for e in E if h not in e}; del st[h]
    return list(st.values()), sorted(E)
out={}
for c in raw:
    stars=c['stars']; edges=[tuple(e) for e in c['edges']]
    if len(stars)<2: continue
    if len(stars)>MAXF: stars,edges=trim(stars,edges)
    hips={s['hip'] for s in stars}
    # field stars: same constellation (for asterisms: the constellation most of its stars belong to), bright, near the figure
    cons=[s['con'] for s in stars]; con=max(set(cons),key=cons.count)
    U=[unit(s['ra'],s['dec']) for s in stars]
    cen=[sum(u[i] for u in U) for i in range(3)]; L=math.sqrt(sum(v*v for v in cen)); cen=[v/L for v in cen]
    rad=max(math.degrees(math.acos(max(-1,min(1,sum(a*b for a,b in zip(u,cen)))))) for u in U)
    field=[]
    for r in hyg:
        if r['con']!=con: continue
        h=int(r['hip'])
        if h in hips: continue
        u=unit(float(r['ra'])*15,float(r['dec']))
        ang=math.degrees(math.acos(max(-1,min(1,sum(a*b for a,b in zip(u,cen))))))
        if ang>max(rad*1.2+2, 9.0): continue
        if float(r['mag'])>(5.8 if len(stars)<=6 else 5.3): continue
        field.append(dict(hip=h,name=name_of(r),ra=float(r['ra'])*15,dec=float(r['dec']),dist=float(r['dist']) if r['dist'] else 0,
                          mag=float(r['mag']),var=r['var'].strip(),con=r['con'],bayer=r['bayer'].strip(),ci=float(r['ci']) if r['ci'] else .6,field=True))
    field.sort(key=lambda s:s['mag'])
    field=field[:max(2,14-len(stars))]
    allst=[dict(s,field=False) for s in stars]+field
    P=[proj(cen,unit(s['ra'],s['dec'])) for s in allst]
    # rotation that fills a 2:1 box best, preferring north up
    best=None
    for deg in range(-90,91,3):
        a=math.radians(deg); ca,sa=math.cos(a),math.sin(a)
        Q=[(x*ca-y*sa, x*sa+y*ca) for x,y in P[:len(stars)]]
        w=max(q[0] for q in Q)-min(q[0] for q in Q); h=max(q[1] for q in Q)-min(q[1] for q in Q)
        sc=min(2/max(w,1e-9), 1/max(h,1e-9))
        score=sc*(1-0.22*abs(deg)/90)
        if best is None or score>best[0]: best=(score,deg)
    a=math.radians(best[1]); ca,sa=math.cos(a),math.sin(a)
    Q=[(x*ca-y*sa, x*sa+y*ca) for x,y in P]
    F=Q
    mx=(max(q[0] for q in F)+min(q[0] for q in F))/2; my=(max(q[1] for q in F)+min(q[1] for q in F))/2
    w=max(q[0] for q in F)-min(q[0] for q in F); h=max(q[1] for q in F)-min(q[1] for q in F)
    sc=min(2/max(w,1e-9), 1/max(h,1e-9))
    pts=[[ (x-mx)*sc, (y-my)*sc ] for x,y in Q]
    # field stars outside the box are dropped
    keep=[i for i,p in enumerate(pts) if i<len(stars) or (abs(p[0])<=1.0 and abs(p[1])<=0.5)]
    allst=[allst[i] for i in keep]; pts=[pts[i] for i in keep]
    # loosen: min 0.25 apart, stay in the box
    for it in range(400):
        moved=False
        for i in range(len(pts)):
            for j in range(i+1,len(pts)):
                dx=pts[j][0]-pts[i][0]; dy=pts[j][1]-pts[i][1]; d=math.hypot(dx,dy)
                if d<0.25:
                    moved=True
                    if d<1e-6: dx,dy,d=0.01,0.0,0.01
                    push=(0.25-d)/2+1e-4; ux,uy=dx/d,dy/d
                    pts[i][0]-=ux*push; pts[i][1]-=uy*push; pts[j][0]+=ux*push; pts[j][1]+=uy*push
        for p in pts: p[0]=max(-1,min(1,p[0])); p[1]=max(-.5,min(.5,p[1]))
        if not moved: break
    # depth: half log distance, half rank
    ds=[s['dist'] if 0<s['dist']<99999 else 300 for s in allst]
    order=sorted(range(len(ds)),key=lambda i:ds[i]); rank=[0]*len(ds)
    for k,i in enumerate(order): rank[i]=k/(max(1,len(ds)-1))
    lg=[math.log(d) for d in ds]; lo,hi=min(lg),max(lg)
    zs=[(0.5*((l-lo)/(hi-lo) if hi>lo else .5)+0.5*r)*1.6-0.8 for l,r in zip(lg,rank)]
    idx={s['hip']:i for i,s in enumerate(allst)}
    out[c['kind']+':'+c['id']]=dict(kind=c['kind'],id=c['id'],english=c['english'],native=c['native'],con=con,rot=best[1],
        stars=[dict(name=s['name'],hip=s['hip'],x=round(p[0],3),y=round(p[1],3),z=round(z,2),mag=s['mag'],var=s['var'],bayer=s['bayer'],ci=s['ci'],field=s.get('field',False),dist=s['dist'])
               for s,p,z in zip(allst,pts,zs)],
        lines=[(idx[a],idx[b]) for a,b in edges if a in idx and b in idx])
json.dump(out,open('data/layout.json','w'),indent=0)
print(len(out),'layouts')
for k,v in out.items():
    if v['kind']=='con': print(k, v['native'], 'fig',sum(1 for s in v['stars'] if not s['field']),'field',sum(1 for s in v['stars'] if s['field']),'rot',v['rot'])
