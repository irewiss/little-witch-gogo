GREEK={'Alp':'Alpha','Bet':'Beta','Gam':'Gamma','Del':'Delta','Eps':'Epsilon','Zet':'Zeta','Eta':'Eta','The':'Theta','Iot':'Iota','Kap':'Kappa','Lam':'Lambda','Mu':'Mu','Nu':'Nu','Xi':'Xi','Omi':'Omicron','Pi':'Pi','Rho':'Rho','Sig':'Sigma','Tau':'Tau','Ups':'Upsilon','Phi':'Phi','Chi':'Chi','Psi':'Psi','Ome':'Omega'}
def name_of(r):
    p=r['proper'].strip()
    if p: return p
    b=r['bayer'].strip()
    if b:
        base=b.split('-')[0]
        g=''.join(ch for ch in base if ch.isalpha()); num=''.join(ch for ch in base if ch.isdigit())
        return GREEK.get(g,g)+(' '+num if num else '')
    fl=r['flam'].strip()
    if fl: return fl+' '+r['con']
    return 'HIP '+r['hip']
