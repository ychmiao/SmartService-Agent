# 基于排版脚本生成统一序号版本的脚本。
from pathlib import Path
s=Path('tmp/pdfs/style_resume.py').read_text(encoding='utf-8')
s=s.replace('简历_美化版.pdf','简历_统一序号版.pdf').replace('tmp/pdfs/styled.png','tmp/pdfs/numbered.png')
s=s.replace('def para(t,size=8.45,bold=False,space=3):\n global y','item_number=0\ndef para(t,size=8.45,bold=False,space=3):\n global y, item_number\n if t.startswith("• "):\n  item_number+=1\n  t=str(item_number)+". "+t[2:]\n else:\n  item_number=0')
Path('tmp/pdfs/numbered_resume.py').write_text(s,encoding='utf-8')
