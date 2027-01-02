#!/usr/bin/env python3
"""Merge ported sources into a few files (single package dev.lumen)."""
import re,shutil,pathlib as P,collections
K=P.Path('composeApp/src/commonMain/kotlin'); D=K/'ported'
DECL=r'^(?:@\w+(?:\([^)\n]*\))?\s+)*((?:(?:public|private|internal|data|sealed|enum|abstract|open|annotation|value|const|suspend|inline)\s+)*)(?:class|interface|object|fun|val|var|typealias)\s+(?:<[^>]*>\s*)?(?:[\w<>?]+\.)?(\w+)'
src={f:f.read_text('utf-8') for f in sorted(D.rglob('*.kt'))}
pkg={f:re.search(r'^package ([\w.]+)',s,re.M)[1] for f,s in src.items()}
decl={f:{n:m for m,n in re.findall(DECL,s,re.M)} for f,s in src.items()}
count=collections.Counter(n for d in decl.values() for n in d)
# rename clashing names (skip overloaded composables within one file)
ren={}
for f,d in decl.items():
    for n in d:
        if count[n]>1: ren[(f,n)]=f'{n}_{f.stem}'
byfq={f'{pkg[f]}.{n}':v for (f,n),v in ren.items() if 'private' not in decl[f][n]}
groups=collections.defaultdict(list); imports=collections.defaultdict(set); opts=collections.defaultdict(set)
for f,s in src.items():
    g='Control' if 'LayerController' in f.parts else 'Lumen'
    use={n:v for (x,n),v in ren.items() if x==f or (pkg[x]==pkg[f] and n not in decl[f] and 'private' not in decl[x][n])}
    for m in re.finditer(r'^import (dev\.lumen\.[\w.]+)',s,re.M):
        if m[1] in byfq: use[m[1].split('.')[-1]]=byfq[m[1]]
    for a in re.findall(r'^@file:(.+)$',s,re.M): opts[g].add(a.strip())
    body=[]
    for line in s.split('\n'):
        if line.startswith('import '):
            m=re.match(r'import dev\.lumen\.([\w.*]+)(.*)',line)
            if not m: imports[g].add(line); continue
            parts=m[1].split('.'); i=next((i for i,p in enumerate(parts) if p[:1].isupper()),len(parts)-1)
            tail=parts[i:]; tail[0]=use.get(tail[0],tail[0])
            if (len(tail)>1 or m[2]) and tail[-1]!='*': imports[g].add('import dev.lumen.'+'.'.join(tail)+m[2])
        elif not line.startswith(('package ','@file:')): body.append(line)
    b='\n'.join(body)
    for n,v in use.items(): b=re.sub(rf'(?<![\w.]){n}\b(?!\s*=[^=])',v,b)
    b=re.sub(r'\bdev\.lumen\.(?:[a-z_0-9]+\.)+(?=[A-Z])','dev.lumen.',b)
    groups[g].append(f'\n// ===== {f.relative_to(D)} =====\n{b.strip()}\n')
for g,chunks in groups.items():
    head=''.join(f'@file:{a}\n' for a in sorted(opts[g]))+'package dev.lumen\n\n'+'\n'.join(sorted(imports[g]))+'\n'
    (K/f'dev/lumen/{g}.kt').write_text(head+''.join(chunks),'utf-8')
shutil.rmtree(D)
pend=P.Path('pending')
if pend.exists():
    P.Path('PENDING_SOURCES.kt.txt').write_text(''.join(f'\n// ===== {f} =====\n{f.read_text("utf-8")}' for f in sorted(pend.rglob('*.kt'))),'utf-8'); shutil.rmtree(pend)
print(len(src),'->',list(groups),'renamed',len(ren))
