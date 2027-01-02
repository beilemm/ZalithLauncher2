#!/usr/bin/env python3
"""Usage: port.py <ZalithLauncher2-main>  (run from the Lumen folder)"""
import re,sys,shutil,pathlib as P
src=P.Path(sys.argv[1]); out=P.Path('composeApp'); OLD='com.movtery.zalithlauncher'; NEW='dev.lumen'
main=out/'src/commonMain'; res=main/'composeResources'
for d in (main/'kotlin/ported',res,P.Path('pending')): shutil.rmtree(d,ignore_errors=True)
ren=lambda s:re.sub(r'Zalith ?Launcher ?2?|\bZL2\b','Lumen',s)
files={}
for f in src.rglob('*.kt'):
    r=f.relative_to(src)
    if 'src' in r.parts and not re.search('test|terms|privacy|splash',str(r),re.I): files[r]=f.read_text('utf-8')
def fq(s):
    p=re.search(r'^package ([\w.]+)',s,re.M); p=p[1] if p else ''
    n=re.findall(r'^(?:(?:public|internal|data|sealed|enum|abstract|open|annotation|value|const|suspend|inline)\s+)*(?:class|interface|object|fun|val|var|typealias)\s+(?:<[^>]*>\s*)?(?:[\w<>?]+\.)?(\w+)',s,re.M)
    return p,{f'{p}.{x}' for x in n}
info={r:fq(s) for r,s in files.items()}
owner={n:r for r,(p,ns) in info.items() for n in ns}
OK=('androidx.compose.','kotlin.','kotlinx.coroutines.')
why={}
def check(r,s):
    for i in re.findall(r'^import ([\w.]+)',s,re.M):
        if i.startswith(OK) or i in (OLD+'.R',): continue
        if i in owner: continue
        return i
    m=re.search(r'LocalContext|\bContext\b|BuildConfig|System\.(?!Logger)\w+|R\.(raw|plurals|array)',s)
    return m and m[0]
for r,s in files.items():
    w=check(r,s)
    if w: why[r]=w
while True:
    new={}
    for r,s in files.items():
        if r in why: continue
        deps={owner[i] for i in re.findall(r'^import ([\w.]+)',s,re.M) if i in owner}
        # same-package references have no import
        p=info[r][0]
        deps|={o for n,o in owner.items() if o!=r and n.rsplit('.',1)[0]==p and re.search(r'\b%s\b'%n.rsplit('.',1)[1],s)}
        bad=[d for d in deps if d in why]
        if bad: new[r]='needs '+str(bad[0])
    if not new: break
    why.update(new)
for r,s in files.items():
    s=re.sub(rf'^import {OLD}\.R\n','',s,flags=re.M).replace(OLD,NEW)
    add=[]
    if re.search(r'\bR\.(string|drawable)\.',s):
        s=re.sub(r'\bR\.(string|drawable)\.',r'Res.\1.',s); add=['lumen.res.*']
        for fn in ('stringResource','painterResource'):
            if f'import androidx.compose.ui.res.{fn}' in s:
                s=s.replace(f'import androidx.compose.ui.res.{fn}',f'import org.jetbrains.compose.resources.{fn}')
    if add: s=re.sub(r'^(package .*\n)',lambda m:m[1]+''.join(f'\nimport {a}' for a in add)+'\n',s,count=1,flags=re.M)
    dst=(P.Path('pending') if r in why else main/'kotlin/ported')/r
    dst.parent.mkdir(parents=True,exist_ok=True); dst.write_text(s,'utf-8')
zr=src/'ZalithLauncher/src/main/res'
(res/'values').mkdir(parents=True); (res/'drawable').mkdir()
x=(zr/'values/strings.xml').read_text('utf-8')
x=re.sub(r'\s*<string name="[^"]*(terms|privacy)[^"]*"[^>]*>.*?</string>','',x,flags=re.S|re.I)
x=ren(x).replace('</resources>','    <string name="lumen_unofficial">Lumen is an unofficial fork and is not affiliated with the original authors.</string>\n</resources>')
(res/'values/strings.xml').write_text(x,'utf-8')
for f in zr.glob('drawable*/*.xml'):
    if f.name.startswith('ic_') and not re.search('launcher|logo|zl',f.name): shutil.copy(f,res/'drawable'/f.name)
shutil.copy(src/'LICENSE','LICENSE')
P.Path('PENDING.txt').write_text('\n'.join(f'{r}: {w}' for r,w in sorted(why.items())))
print('compiled',len(files)-len(why),'pending',len(why),'control',sum('LayerController' in r.parts and r not in why for r in files),'/',sum('LayerController' in r.parts for r in files))
import runpy; runpy.run_path(str(P.Path(__file__).with_name('merge.py')))
