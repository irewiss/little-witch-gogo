# Build per-constellation star data: positions (RA/Dec), distance, magnitude, names, figure edges.
import json, csv, math, sys
D='data/dl/'
idx=json.load(open(D+'stel_modern_index.json'))
stars={}
with open(D+'hyg.csv') as f:
    for r in csv.DictReader(f):
        if not r['hip']: continue
        try: hip=int(r['hip'])
        except: continue
        stars[hip]=r
GREEK={'Alp':'Alpha','Bet':'Beta','Gam':'Gamma','Del':'Delta','Eps':'Epsilon','Zet':'Zeta','Eta':'Eta','The':'Theta','Iot':'Iota','Kap':'Kappa','Lam':'Lambda','Mu':'Mu','Nu':'Nu','Xi':'Xi','Omi':'Omicron','Pi':'Pi','Rho':'Rho','Sig':'Sigma','Tau':'Tau','Ups':'Upsilon','Phi':'Phi','Chi':'Chi','Psi':'Psi','Ome':'Omega'}
def name_of(r):
    p=r['proper'].strip()
    if p: return p
    b=r['bayer'].strip()
    if b:
        base=b.split('-')[0]
        g=''.join(ch for ch in base if ch.isalpha())
        num=''.join(ch for ch in base if ch.isdigit())
        return GREEK.get(g,g)+(' '+num if num else '')
    fl=r['flam'].strip()
    if fl: return fl+' '+r['con']
    return 'HIP '+r['hip']
out=[]
def collect(kind, items):
    for c in items:
        if c.get('is_ray_helper'): continue
        lines=c.get('lines',[])
        hips=[]; edges=set()
        for ln in lines:
            if isinstance(ln[0], list): continue
            ln=[h for h in ln if isinstance(h,int)]
            for a,b in zip(ln,ln[1:]):
                if a==b: continue
                edges.add((min(a,b),max(a,b)))
            for h in ln:
                if h not in hips: hips.append(h)
        miss=[h for h in hips if h not in stars]
        st=[]
        for h in hips:
            r=stars.get(h)
            if not r: continue
            st.append(dict(hip=h,name=name_of(r),ra=float(r['ra'])*15,dec=float(r['dec']),dist=float(r['dist']) if r['dist'] else 0,mag=float(r['mag']),
                           var=r['var'].strip(),con=r['con'],bayer=r['bayer'].strip(),ci=float(r['ci']) if r['ci'] else 0.6))
        ok={s['hip'] for s in st}
        edges=[e for e in edges if e[0] in ok and e[1] in ok]
        cn=c.get('common_name',{})
        out.append(dict(kind=kind,id=c['id'].split()[-1],english=cn.get('english',''),native=cn.get('native',''),stars=st,edges=edges,missing=miss))
collect('con', idx['constellations'])
collect('ast', idx['asterisms'])
json.dump(out,open('data/raw.json','w'))
for c in out:
    if c['kind']=='con': print(c['id'],c['native'],'/',c['english'],len(c['stars']),'stars',len(c['edges']),'edges','missing',len(c['missing']))
