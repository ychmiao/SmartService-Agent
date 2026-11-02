# 基于已有脚本调整字体和样式设置。
from pathlib import Path
p=Path('tmp/pdfs/edit_resume.py')
s=p.read_text(encoding='utf-8-sig').replace("'C:/Windows/Fonts/simsun.ttc'","'C:/Windows/Fonts/msyh.ttc'").replace("'C:/Windows/Fonts/simhei.ttf'","'C:/Windows/Fonts/msyhbd.ttc'").replace('简历_更新版.pdf','简历_美化版.pdf').replace("tmp/pdfs/final.png","tmp/pdfs/styled.png")
a=s.index("style=ParagraphStyle")
b=s.index("section('教育背景')")
s=s[:a]+'''from reportlab.lib.colors import HexColor
import re
pdfmetrics.registerFontFamily('CN',normal='CN',bold='Bold')
style=ParagraphStyle('p',fontName='CN',fontSize=8.45,leading=12.1,textColor='#334155',wordWrap='CJK',splitLongWords=False)
def para(t,size=8.45,bold=False,space=3):
 global y
 if not bold:
  t=re.sub(r'^(技术栈：|项目描述：|[1-4]\\. [^：]+：)',r'<b>\\1</b>',t)
 s=ParagraphStyle('x',parent=style,fontSize=size,leading=size+3.65,fontName='Bold' if bold else 'CN')
 p=Paragraph(t,s); w,h=p.wrap(523,800); p.drawOn(c,36,y-h); y-=h+space

def section(t):
 global y
 y-=7
 c.setFillColor(HexColor('#eff5f8')); c.roundRect(30,y-22,535,23,3,fill=1,stroke=0)
 c.setFillColor(HexColor('#168b94')); c.roundRect(30,y-19,3,17,1,fill=1,stroke=0)
 c.setFillColor(HexColor('#15344b')); c.setFont('Bold',12); c.drawString(40,y-15,t)
 y-=29

def title(t,date=''):
 global y
 if date:
  c.setFont('CN',8.4); c.setFillColor(HexColor('#64748b')); c.drawRightString(559,y-11,date)
 para(t,10,True,4)

c.setFillColor(HexColor('#15344b')); c.rect(0,835,595.28,7,fill=1,stroke=0)
c.setFillColor(HexColor('#15344b')); c.setFont('Bold',21); c.drawString(36,791,'杨昌和')
c.setFont('Bold',14); c.drawRightString(559,793,'Java 后端开发工程师')
c.setFont('CN',8.6); c.setFillColor(HexColor('#64748b')); c.drawString(36,771,'男｜21 岁｜手机：19896867243｜邮箱：YCH7243@outlook.com')
c.setStrokeColor(HexColor('#168b94')); c.setLineWidth(1.2); c.line(36,760,559,760)
y=753
''' +s[b:]
Path('tmp/pdfs/style_resume.py').write_text(s,encoding='utf-8')
