# 读取不同版本的简历 PDF，比较排版相关信息。
from pypdf import PdfReader
from collections import Counter
from pathlib import Path
import re
base=Path('output/pdf')
a=PdfReader(str(next(base.glob('*更新版.pdf')))); b=PdfReader(str(next(base.glob('*美化版.pdf'))))
x=re.sub(r'\s','',a.pages[0].extract_text()); y=re.sub(r'\s','',b.pages[0].extract_text())
assert Counter(x)==Counter(y), (Counter(x)-Counter(y),Counter(y)-Counter(x))
assert len(b.pages)==1
print('Text characters unchanged; one page.')
