import zipfile, re, sys, xml.etree.ElementTree as ET
NS={'m':'http://schemas.openxmlformats.org/spreadsheetml/2006/main','r':'http://schemas.openxmlformats.org/officeDocument/2006/relationships'}
def load(path):
    z=zipfile.ZipFile(path)
    ss=[]
    root=ET.fromstring(z.read('xl/sharedStrings.xml'))
    for si in root.findall('m:si',NS):
        ss.append(''.join(t.text or '' for t in si.iter('{%s}t'%NS['m'])))
    wb=ET.fromstring(z.read('xl/workbook.xml'))
    rels=ET.fromstring(z.read('xl/_rels/workbook.xml.rels'))
    rmap={r.get('Id'):r.get('Target') for r in rels}
    sheets=[(s.get('name'),'xl/'+rmap[s.get('{%s}id'%NS['r'])].lstrip('/').replace('xl/','')) for s in wb.find('m:sheets',NS)]
    return z,ss,sheets
def col(ref):
    letters=re.match(r'[A-Z]+',ref).group(0); n=0
    for c in letters: n=n*26+ord(c)-64
    return n-1
def rows(z,ss,target,limit=None):
    root=ET.fromstring(z.read(target))
    out=[]
    for row in root.iter('{%s}row'%NS['m']):
        vals={}
        for c in row.findall('m:c',NS):
            v=c.find('m:v',NS); t=c.get('t')
            if v is None:
                isn=c.find('m:is',NS)
                val=''.join(x.text or '' for x in isn.iter('{%s}t'%NS['m'])) if isn is not None else None
            elif t=='s': val=ss[int(v.text)]
            else: val=v.text
            vals[col(c.get('r'))]=val
        if vals:
            m=max(vals); out.append([vals.get(i) for i in range(m+1)])
        if limit and len(out)>=limit: break
    return out
if __name__=='__main__':
    z,ss,sheets=load(sys.argv[1])
    for name,target in sheets:
        print('==',name,target)
        for r in rows(z,ss,target,limit=int(sys.argv[2]) if len(sys.argv)>2 else 4):
            print('   ',[x for x in r][:40])
