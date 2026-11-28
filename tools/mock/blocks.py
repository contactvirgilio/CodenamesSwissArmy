import base64
from playwright.sync_api import sync_playwright
D='lemuroid-app/src/main/res/drawable-nodpi/'  # run from the repo root
def img(n,cls='',st=''):
    return f'<img class="{cls}" style="{st}" src="data:image/webp;base64,{base64.b64encode(open(D+"media_"+n+".webp","rb").read()).decode()}">'
G=[('Super Metroid','snes','SNES','#5b4b9e'),('Sonic the Hedgehog 2','genesis','Genesis','#23508f'),('Metroid Fusion','gba','GBA','#43408c'),('Super Mario 64','n64','Nintendo 64','#2f7d54'),('Link’s Awakening DX','gbc','GB Color','#8a3f7c'),('Mega Man 2','nes','NES','#a83a38'),('Metal Slug X','neogeo','Neo Geo','#9a6a1c')]
def nav(items,on,cls):
    return f'<div class="{cls}">'+''.join(f'<span class="{"on" if i==on else ""}">{i}</span>' for i in items)+'</div>'
N=['Home','Favorites','Systems','Search','Settings']
# A: shelf
def A(p):
    n,m,s,c=G[0]
    side=''.join(f'<div class="mini">{img(g[1])}</div>' for g in G[1:(4 if p else 6)])
    return f'''<div class="a" style="background:radial-gradient(circle at 50% 38%,{c}cc,#0d0d11 68%)">
{nav(N if not p else N[:4],'Home','tabs')}
<div class="hero">{img(m,'big')}</div>
<div class="ttl">{n}</div><div class="sub">{s} · 6 h 20 min</div><div class="btn">▶ Resume</div>
<div class="lab">Recent</div><div class="row">{side}</div>
{'<div class="lab">Discover</div><div class="row">'+''.join(f'<div class="mini">{img(g[1])}</div>' for g in G[4:7])+'</div>' if p else ''}
</div>'''
# B: list + preview
def B(p):
    rows=''.join(f'<div class="li {"sel" if i==0 else ""}"><i style="background:{g[3]}"></i><b>{g[0]}</b><em>{g[2]}</em></div>' for i,g in enumerate(G[:(7 if p else 6)]))
    prev=f'<div class="prev" style="background:{G[0][3]}">{img("snes")}<b>{G[0][0]}</b><em>SNES · Resume ▶</em></div>'
    return f'''<div class="b"><div class="head"><b>Recent</b><span>Discover</span><span>Favorites</span></div>
<div class="body">{prev}<div class="list">{rows}</div></div>{nav(['Home','Systems','Search','Settings'],'Home','bnav')}</div>'''
# C: blocks
def C(p):
    def t(g,cl=''): return f'<div class="t {cl}" style="background:{g[3]}">{img(g[1])}<b>{g[0]}</b></div>'
    cont=f'<div class="t cont sel" style="background:{G[0][3]}">{img("snes")}<div><em>CONTINUE</em><b>{G[0][0]}</b><em>SNES · 6 h 20 min</em></div></div>'
    sysb='<div class="t stat"><em>THIS WEEK</em><strong>4 h</strong><em>5 games</em></div>'
    return f'''<div class="c">{nav(N if not p else N[:4],'Home','chips')}<div class="grid">{cont}{t(G[1])}{t(G[2])}{t(G[3])}{t(G[4])}{sysb}{t(G[5]) if p else ''}{t(G[6]) if p else ''}</div></div>'''
css='''*{box-sizing:border-box;margin:0;padding:0;font-family:Inter;font-style:normal}body{background:#26262b;color:#fff;padding:20px;width:920px}
h2{font-size:24px;margin:14px 0 4px}p{font-size:15px;color:#bbb;margin-bottom:12px}.pair{display:flex;gap:24px;align-items:flex-start}
.s{overflow:hidden;background:#0d0d11;border:3px solid #000}.r{width:502px;height:438px}.ph{width:354px;height:746px;border-radius:26px}
.a,.b,.c{width:100%;height:100%;display:flex;flex-direction:column}img{object-fit:contain}
.a{align-items:center;padding:14px}.ph .a{padding-top:28px}.tabs{display:flex;gap:18px;font-size:13px;color:#ffffff88}.tabs .on{color:#fff;font-weight:700;border-bottom:3px solid #ff6fae;padding-bottom:4px}
.big{height:164px;width:200px;margin-top:14px;filter:drop-shadow(0 16px 18px #000b)}.ph .big{height:230px;width:260px;margin-top:34px}
.ttl{font-size:25px;font-weight:800;margin-top:8px}.sub{font-size:12px;color:#ccc;margin-top:3px}.btn{margin-top:9px;background:#ff6fae;color:#16060d;font-weight:700;font-size:13px;padding:7px 26px;border-radius:20px}
.lab{align-self:flex-start;font-size:11px;color:#aaa;margin:12px 4px 6px;font-weight:600}.row{display:flex;gap:10px;align-self:stretch}.mini{flex:1;height:66px;background:#ffffff12;border-radius:12px;padding:6px}.mini img{width:100%;height:100%}.ph .mini{height:96px}
.b .head{display:flex;gap:20px;padding:16px 16px 10px;font-size:14px;color:#777}.b .head b{color:#fff}.ph .b .head{padding-top:28px}
.body{flex:1;display:flex;gap:12px;padding:0 12px;min-height:0}.ph .body{flex-direction:column}
.prev{width:210px;display:flex;flex-direction:column;justify-content:flex-end;padding:14px;margin-bottom:10px}.prev img{flex:1;min-height:0;width:100%;margin-bottom:10px}.prev b{font-size:18px}.prev em{font-size:12px;color:#ddd;margin-top:3px}
.ph .prev{width:100%;height:290px;margin:0}.list{flex:1;min-width:0}.li{display:flex;align-items:center;gap:9px;height:56px;padding-right:8px;border-bottom:1px solid #222}.ph .li{height:49px}.li i{width:5px;align-self:stretch;margin:7px 0}.li b{flex:1;font-size:13px;font-weight:600;white-space:nowrap;overflow:hidden;text-overflow:ellipsis}.li em{font-size:10px;color:#888}.li.sel{background:#ff6fae40}
.bnav{display:flex;justify-content:space-around;padding:13px;font-size:12px;color:#777;border-top:1px solid #222}.bnav .on{color:#ff6fae;font-weight:700}
.c{padding:10px;background:#000}.ph .c{padding-top:28px}.chips{display:flex;gap:6px;margin-bottom:10px}.chips span{flex:1;text-align:center;font-size:12px;padding:8px 0;background:#1b1b1f;color:#999}.chips .on{background:#fff;color:#000;font-weight:700}
.grid{flex:1;display:grid;grid-template-columns:repeat(4,1fr);grid-template-rows:repeat(3,1fr);gap:8px;min-height:0}.ph .grid{grid-template-columns:1fr 1fr;grid-template-rows:1.25fr repeat(4,1fr)}
.t{display:flex;flex-direction:column;padding:8px;min-height:0;min-width:0}.t img{flex:1;min-height:0;width:100%}.t b{font-size:11px;margin-top:5px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis}
.cont{grid-column:span 4;grid-row:span 1;flex-direction:row;align-items:center;gap:14px;padding:12px}.cont img{width:42%;height:100%;flex:none}.cont div{display:flex;flex-direction:column;gap:5px;min-width:0}.cont b{font-size:22px;white-space:normal}.cont em,.stat em{font-size:11px;color:#ddd;font-weight:600}.ph .cont{grid-column:span 2}.cont.sel{outline:3px solid #ff6fae;outline-offset:-3px}
.r .grid{grid-template-rows:1.5fr 1fr 1fr}.r .stat{grid-column:span 4;flex-direction:row;justify-content:space-between;align-items:center;padding:0 16px}.stat{background:#1b1b1f;justify-content:center;align-items:center}.stat strong{font-size:30px}.r .stat strong{font-size:22px}
.ph .grid .t:last-child{grid-column:span 2}.cont.sel{background-image:linear-gradient(#ff6fae33,#ff6fae33)}'''

css+='.sys{flex:1;display:grid;grid-template-columns:repeat(4,1fr);grid-auto-rows:116px;gap:8px;overflow:hidden}.ph .sys{grid-template-columns:1fr 1fr;grid-auto-rows:118px}.t em{font-size:10px;color:#ffffffbb}.hd{display:flex;justify-content:space-between;align-items:center;margin-bottom:10px;height:36px}.hd span{background:#1b1b1f;padding:9px 14px;font-size:12px}.hd b{font-size:17px}.t.sel{outline:3px solid #ff6fae;outline-offset:-3px}'
def key(): return '<img src="data:image/webp;base64,'+base64.b64encode(open(D+"all_systems_key.webp","rb").read()).decode()+'">'
def chips(p): return nav(['Home','Favorites','Systems','Search'] if p else N[:4]+['Activity','Settings'],'Systems','chips')
S=[('SNES','snes','#5b4b9e',42),('Genesis','genesis','#23508f',37),('GB Advance','gba','#43408c',55),('Nintendo 64','n64','#2f7d54',12),('GB Color','gbc','#8a3f7c',28),('NES','nes','#a83a38',61),('Neo Geo Pocket','ngp','#9a6a1c',9),('Game Boy','gb','#4d6b3a',33),('Nintendo DS','nds','#37606e',14)]
def systems(p):
    t=f'<div class="t sel" style="background:#2a2d34">{key()}<b>All systems</b><em>291 games</em></div>'
    t+=''.join(f'<div class="t" style="background:{c}">{img(i)}<b>{n}</b><em>{k} games</em></div>' for n,i,c,k in S[:(9 if p else 7)])
    return f'<div class="c">{chips(p)}<div class="sys">{t}</div></div>'
SN=['Super Metroid','Chrono Trigger','F-Zero','Donkey Kong Country','Contra III','Yoshi’s Island','Super Mario Kart','Mega Man X','Star Fox','EarthBound','ActRaiser','Pilotwings']
def games(p):
    t=''.join(f'<div class="t {"sel" if i==0 else ""}" style="background:#5b4b9e">{img("snes")}<b>{("♥ " if i in(0,3) else "")+n}</b></div>' for i,n in enumerate(SN[:(10 if p else 8)]))
    return f'<div class="c"><div class="hd"><span>‹ Back</span><b>SNES · 42</b><span>⚙</span></div><div class="sys">{t}</div></div>'
html=f'<style>{css}</style>'
for name,d,f in [('Blocks · Systems','All systems first, one colour block per system.',systems),('Blocks · Game list','Same blocks, one system.',games)]:
    html+=f'<h2>{name}</h2><p>{d}</p><div class="pair"><div class="s r">{f(False)}</div><div class="s ph">{f(True)}</div></div>'
with sync_playwright() as pw:
    b=pw.chromium.launch();pg=b.new_page(viewport={'width':920,'height':800},device_scale_factor=1.25);pg.set_content(html);pg.wait_for_timeout(400);pg.screenshot(path='/home/claude/mock/blocks-systems.png',full_page=True);b.close()
