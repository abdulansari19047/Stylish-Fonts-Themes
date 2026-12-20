from PIL import Image, ImageDraw, ImageFilter, ImageFont
import random, os, colorsys
ASSETS=os.path.expanduser('~/workspace/font-keyboard-app/phase1/StylishFontsThemes/app/src/main/assets')
colors=[("Plush Pink","#F7A8C4"),("Plush Baby Pink","#FBD3E0"),("Plush Hot Pink","#EC407A"),("Plush Cream","#F5EEDD"),("Plush Mint","#A8E6CF"),("Plush Sky Blue","#8ECDF0"),("Plush Lavender","#B79CED"),("Plush Red","#D32F2F"),("Plush Deep Green","#1B6B3A"),("Plush Navy","#24457E"),("Plush Peach","#F7BE98"),("Plush White","#FAF7F0"),("Plush Rose","#E8B4A6"),("Plush Coral","#F8836B"),("Plush Turquoise","#2BB3A3"),("Plush Purple","#7C3AED"),("Plush Chocolate","#6D4C41"),("Plush Grey","#9AA0A6"),("Plush Yellow","#F2D24B"),("Plush Black","#2A2A33")]
def rgb(h): return tuple(int(h[i:i+2],16) for i in (1,3,5))
def shade(c,f): return tuple(max(0,min(255,int(x*f))) for x in c)
def fur(base,seed):
    random.seed(seed); W,H=900,560
    im=Image.new('RGB',(W,H),base); d=ImageDraw.Draw(im,'RGBA')
    # soft blotches
    for _ in range(120):
        x,y=random.uniform(-100,W),random.uniform(-60,H); r=random.uniform(60,220)
        c=shade(base,random.uniform(.88,1.12))
        d.ellipse([x-r,y-r*.6,x+r,y+r*.6],fill=c+(28,))
    im=im.filter(ImageFilter.GaussianBlur(18)); d=ImageDraw.Draw(im,'RGBA')
    # fur strokes downward wavy
    for _ in range(42000):
        x=random.uniform(0,W); y=random.uniform(-10,H); l=random.uniform(7,20)
        dx=random.uniform(-6,6); f=random.uniform(.72,1.30)
        c=shade(base,f); a=random.randint(35,95)
        d.line([x,y,x+dx,y+l],fill=c+(a,),width=random.choice([2,2,3]))
    im=im.filter(ImageFilter.GaussianBlur(1.3))
    # vignette edges
    v=Image.new('L',(W,H),0); vd=ImageDraw.Draw(v); vd.rounded_rectangle([30,25,W-30,H-25],60,fill=255)
    v=v.filter(ImageFilter.GaussianBlur(45))
    dark=Image.new('RGB',(W,H),shade(base,.78))
    im=Image.composite(im,dark,v)
    return im
for i,(name,hexv) in enumerate(colors,1):
    im=fur(rgb(hexv),100+i)
    im.save(os.path.join(ASSETS,f'plushbg_{i:02d}.webp'),quality=82)
    print(i,name,os.path.getsize(os.path.join(ASSETS,f'plushbg_{i:02d}.webp')))
# live sim 4 colours: keyboard with real keys over plush bg
def font(sz):
    for p in ['/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf']:
        if os.path.exists(p): return ImageFont.truetype(p,sz)
    return ImageFont.load_default()
rows=["1234567890","QWERTYUIOP","ASDFGHJKL","ZXCVBNM"]
sheet=Image.new('RGB',(1200,1080),(245,243,250)); sd=ImageDraw.Draw(sheet)
picks=[0,2,5,8]
for idx,pi in enumerate(picks):
    name,hexv=colors[pi]; bg=Image.open(os.path.join(ASSETS,f'plushbg_{pi+1:02d}.webp')).resize((580,500))
    x0=10+(idx%2)*600; y0=10+(idx//2)*540
    sheet.paste(bg,(x0,y0)); d=ImageDraw.Draw(sheet,'RGBA')
    d.rounded_rectangle([x0+14,y0+10,x0+300,y0+44],17,fill=(255,255,255,210))
    d.text((x0+28,y0+16),name,fill=(40,40,50),font=font(20))
    # toolbar
    d.rounded_rectangle([x0+16,y0+56,x0+564,y0+92],16,fill=(255,255,255,190))
    d.text((x0+34,y0+62),"Aa    ✕        🌸 ✨        ✦",fill=(60,60,70),font=font(20))
    ky=y0+104
    for r,row in enumerate(rows):
        n=len(row); kw=(548-(n-1)*8)/n; kh=76 if r==0 else 84
        kx=x0+16+(548-(n*kw+(n-1)*8))/2
        for ch in row:
            cream=(255,248,238,242) if (ord(ch)+r)%3 else (255,255,255,225)
            d.rounded_rectangle([kx+2,ky+4,kx+kw+2,ky+kh+4],14,fill=(0,0,0,55))
            d.rounded_rectangle([kx,ky,kx+kw,ky+kh],14,fill=cream,outline=(255,255,255,255),width=2)
            tw=d.textlength(ch,font=font(30)); d.text((kx+(kw-tw)/2,ky+kh/2-19),ch,fill=(45,45,55),font=font(30))
            kx+=kw+8
        ky+=kh+10
    # space row
    d.rounded_rectangle([x0+16,ky,x0+110,ky+70],14,fill=(255,248,238,242)); d.text((x0+38,ky+20),"?123",fill=(45,45,55),font=font(24))
    d.rounded_rectangle([x0+126,ky,x0+454,ky+70],14,fill=(255,248,238,242)); d.text((x0+255,ky+20),"space",fill=(45,45,55),font=font(24))
    d.rounded_rectangle([x0+470,ky,x0+564,ky+70],14,fill=(255,248,238,242)); d.text((x0+500,ky+18),"⏎",fill=(45,45,55),font=font(28))
out=os.path.expanduser('~/workspace/font-keyboard-app/plush-assets/plush-bg-v27-live-sim.jpg')
sheet.save(out,quality=90); print(out)
