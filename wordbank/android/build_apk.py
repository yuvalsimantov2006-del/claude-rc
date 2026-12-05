import struct, zipfile, os, sys
from PIL import Image, ImageDraw
A='http://schemas.android.com/apk/res/android'
RID={'theme':0x01010000,'label':0x01010001,'icon':0x01010002,'name':0x01010003,'exported':0x01010010,'launchMode':0x0101001d,'configChanges':0x0101001f,
 'minSdkVersion':0x0101020c,'versionCode':0x0101021b,'versionName':0x0101021c,'windowSoftInputMode':0x0101022b,'targetSdkVersion':0x01010270,
 'allowBackup':0x01010280,'required':0x0101028e,'hardwareAccelerated':0x010102d3,'usesCleartextTraffic':0x010104ec}
T_REF,T_STR,T_DEC,T_HEX,T_BOOL=0x01,0x03,0x10,0x11,0x12
ICON_ID=0x7f010000
# (tag, [(ns_is_android, name, type, value)], children)
def el(tag, attrs, kids=()): return (tag, attrs, list(kids))
S=lambda n,v:(True,n,T_STR,v)
manifest=el('manifest',[(True,'versionCode',T_DEC,37),(True,'versionName',T_STR,'3.5.1'),(False,'package',T_STR,'com.wordbank.app')],[
 el('uses-sdk',[(True,'minSdkVersion',T_DEC,21),(True,'targetSdkVersion',T_DEC,28)]),
 el('uses-permission',[S('name','android.permission.INTERNET')]),
 el('uses-permission',[S('name','android.permission.RECORD_AUDIO')]),
 el('uses-permission',[S('name','android.permission.CAMERA')]),
 el('uses-permission',[S('name','android.permission.MODIFY_AUDIO_SETTINGS')]),
 el('uses-feature',[S('name','android.hardware.camera'),(True,'required',T_BOOL,False)]),
 el('uses-feature',[S('name','android.hardware.microphone'),(True,'required',T_BOOL,False)]),
 el('application',[(True,'theme',T_REF,16974382),S('label','WordBank'),(True,'icon',T_REF,ICON_ID),(True,'allowBackup',T_BOOL,True),(True,'hardwareAccelerated',T_BOOL,True),(True,'usesCleartextTraffic',T_BOOL,True)],[
   el('activity',[S('name','com.wordbank.app.MainActivity'),S('label','WordBank'),(True,'exported',T_BOOL,True),(True,'launchMode',T_DEC,2),
                  (True,'configChanges',T_HEX,0x80|0x400|0x20|0x10|0x100|0x200),(True,'windowSoftInputMode',T_HEX,0x10)],[
     el('intent-filter',[],[el('action',[S('name','android.intent.action.MAIN')]),el('category',[S('name','android.intent.category.LAUNCHER')])])])])])

def strpool(strings):
    offs=[];data=b''
    for s in strings:
        offs.append(len(data)); u=s.encode('utf-16-le'); data+=struct.pack('<H',len(s))+u+b'\0\0'
    while len(data)%4: data+=b'\0'
    hdr=28; start=hdr+4*len(strings)
    body=b''.join(struct.pack('<I',o) for o in offs)+data
    return struct.pack('<HHIIIIII',0x0001,hdr,hdr+len(body),len(strings),0,0,start,0)+body

def axml(root):
    # attribute names with resource ids first
    names=[]
    def walk(e):
        for a in e[1]:
            if a[0] and a[1] not in names: names.append(a[1])
        for k in e[2]: walk(k)
    walk(root); names.sort(key=lambda n:RID[n])
    strings=list(names)
    def si(s):
        if s not in strings: strings.append(s)
        return strings.index(s)
    si('android'); si(A)
    chunks=[]
    def attrbytes(a):
        isA,name,t,v=a
        ns=si(A) if isA else 0xffffffff; nm=si(name)
        if t==T_STR: raw=si(v); data=raw
        elif t==T_BOOL: raw=0xffffffff; data=0xffffffff if v else 0
        else: raw=0xffffffff; data=v
        return (RID.get(name,0) if isA else 0, struct.pack('<IIIHBBI',ns,nm,raw,8,0,t,data))
    chunks.append(struct.pack('<HHIIIII',0x0100,16,24,1,0xffffffff,si('android'),si(A)))
    def emit(e):
        tag,attrs,kids=e
        ab=sorted((attrbytes(a) for a in attrs),key=lambda x:(x[0]==0,x[0]))
        body=b''.join(x[1] for x in ab)
        chunks.append(struct.pack('<HHIII',0x0102,16,36+len(body),1,0xffffffff)+struct.pack('<IIHHHHHH',0xffffffff,si(tag),20,20,len(ab),0,0,0)+body)
        for k in kids: emit(k)
        chunks.append(struct.pack('<HHIIIII',0x0103,16,24,1,0xffffffff,0xffffffff,si(tag)))
    emit(root)
    chunks.append(struct.pack('<HHIIIII',0x0101,16,24,1,0xffffffff,si('android'),si(A)))
    sp=strpool(strings)
    rm=struct.pack('<HHI',0x0180,8,8+4*len(names))+b''.join(struct.pack('<I',RID[n]) for n in names)
    body=sp+rm+b''.join(chunks)
    return struct.pack('<HHI',0x0003,8,8+len(body))+body

def arsc():
    gpool=strpool(['res/mipmap/ic_launcher.png'])
    tpool=strpool(['mipmap']); kpool=strpool(['ic_launcher'])
    spec=struct.pack('<HHIBBHI',0x0202,16,16+4,1,0,0,1)+struct.pack('<I',0)
    cfg=struct.pack('<I',64)+b'\0'*60
    entry=struct.pack('<HHI',8,0,0)+struct.pack('<HBBI',8,0,T_STR,0)
    thdr=20+len(cfg); estart=thdr+4
    typ=struct.pack('<HHIBBHII',0x0201,thdr,estart+len(entry),1,0,0,1,estart)+cfg+struct.pack('<I',0)+entry
    name='com.wordbank.app'.encode('utf-16-le').ljust(256,b'\0')
    phdr=288
    pbody=tpool+kpool+spec+typ
    pkg=struct.pack('<HHII',0x0200,phdr,phdr+len(pbody),0x7f)+name+struct.pack('<IIIII',phdr,1,phdr+len(tpool),1,0)+pbody
    body=gpool+pkg
    return struct.pack('<HHII',0x0002,12,12+len(body),1)+body

def icon(size=192):
    im=Image.new('RGBA',(size,size),(0,0,0,0)); d=ImageDraw.Draw(im)
    for y in range(size):
        t=y/size; c=(int(255),int(214-90*t),int(110-60*t),255)
        d.line([(0,y),(size,y)],fill=c)
    mask=Image.new('L',(size,size),0); ImageDraw.Draw(mask).rounded_rectangle([0,0,size-1,size-1],radius=int(size*.23),fill=255)
    im.putalpha(mask); d=ImageDraw.Draw(im)
    m=int(size*.24); d.rounded_rectangle([m,m,size-m,size-m],radius=int(size*.06),outline=(40,20,10,255),width=max(6,size//22))
    r=int(size*.13); c=size//2
    d.ellipse([c-r,c-r,c+r,c+r],outline=(40,20,10,255),width=max(6,size//22))
    for dx,dy in [(0,-1),(0,1),(-1,0),(1,0)]:
        d.line([(c+dx*(r+size*.02),c+dy*(r+size*.02)),(c+dx*(r+size*.07),c+dy*(r+size*.07))],fill=(40,20,10,255),width=max(5,size//30))
    return im

html_src,out=sys.argv[1],sys.argv[2]
html=open(html_src,encoding='utf8').read()
k=html.find('<script>'); html=html[:k]+open('bridge.js',encoding='utf8').read()+html[k:]
icon().save('ic_launcher.png')
with zipfile.ZipFile(out,'w') as z:
    z.writestr(zipfile.ZipInfo('AndroidManifest.xml'),axml(manifest),compress_type=zipfile.ZIP_DEFLATED)
    z.writestr('resources.arsc',arsc(),compress_type=zipfile.ZIP_STORED)
    z.write('classes.dex','classes.dex',compress_type=zipfile.ZIP_DEFLATED)
    z.write('ic_launcher.png','res/mipmap/ic_launcher.png',compress_type=zipfile.ZIP_STORED)
    z.writestr('assets/index.html',html.encode('utf8'),compress_type=zipfile.ZIP_DEFLATED)
print('ok',os.path.getsize(out))
