# 生成使用统一序号的简历版本。
from reportlab.pdfgen import canvas
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.platypus import Paragraph
from reportlab.lib.styles import ParagraphStyle
import pypdf, pypdfium2
pdfmetrics.registerFont(TTFont('CN','C:/Windows/Fonts/msyh.ttc'))
pdfmetrics.registerFont(TTFont('Bold','C:/Windows/Fonts/msyhbd.ttc'))
out='D:/SmartService-Agent/output/pdf/杨昌和_Java后端开发简历_统一序号版.pdf'
c=canvas.Canvas(out,pagesize=(595.28,841.89)); c.setTitle('杨昌和 Java后端开发简历'); y=810
from reportlab.lib.colors import HexColor
import re
pdfmetrics.registerFontFamily('CN',normal='CN',bold='Bold')
style=ParagraphStyle('p',fontName='CN',fontSize=8.45,leading=12.1,textColor='#334155',wordWrap='CJK',splitLongWords=False)
item_number=0
def para(t,size=8.45,bold=False,space=3):
 global y, item_number
 if t.startswith("• "):
  item_number+=1
  t=str(item_number)+". "+t[2:]
 else:
  item_number=0
 if not bold:
  t=re.sub(r'^(技术栈：|项目描述：|[1-4]\. [^：]+：)',r'<b>\1</b>',t)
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
section('教育背景')
title('广东工业大学｜本科｜软件工程','2023.09 - 2027.06')
para('主修课程：数据结构、计算机网络、操作系统、数据库原理、Java 程序设计；证书：CET-4 / CET-6')
section('实习经历')
title('广州克里特科技有限公司｜Java 后端开发实习生','2026.05 - 2026.08')
title('秋舒严选代购电商系统')
para('技术栈：Spring Boot 3、MyBatis-Plus、MySQL、Redis、Sa-Token、微信小程序、微信支付、SSE')
para('项目描述：面向用户与商家的代购电商平台，包含商品、购物车、优惠券、订单交易及智能导购能力。')
for t in ['参与商品、购物车、优惠券、地址及订单接口开发，覆盖下单、支付、发货与确认收货流程。','基于 Spring Boot、MyBatis-Plus、MySQL 开发接口，结合 Sa-Token/JWT 实现登录鉴权与后台 RBAC 权限。','完成确认收货回调验签与状态校验，按 merchant_trade_no 定位订单，仅允许待签收→已收货，重复回调直接跳过。','对接微信订单与发货上报接口，access_token 失效时清理缓存并重试一次；重复上报按幂等成功处理，异常支持重试。']: para('• '+t)
section('项目经历')
title('知行云课堂在线教育平台','2026.01 - 2026.03')
para('技术栈：Spring Cloud Alibaba、Nacos、OpenFeign、Gateway、Redis、Caffeine、RabbitMQ、Elasticsearch、MySQL')
para('项目描述：基于 Spring Cloud Alibaba 的在线教育微服务项目，包含用户、课程、搜索、学习、交易、优惠券等模块。')
for t in ['完成 Gateway 鉴权和用户上下文透传链路，基于 Access Token、白名单、服务端拦截器和 Feign 请求头传递用户身份。','实现 Elasticsearch 课程检索的条件筛选、分页排序和高亮解析；结合 RabbitMQ 同步课程上下架索引，并使用 Redis + Caffeine 缓存热点分类数据。','基于 Redis Lua 脚本实现优惠券领取时的库存校验，并梳理优惠券核销、退还等状态流转，避免高并发领取场景下的超发风险。','围绕订单交易链路处理预下单与支付结果回调，使用 RabbitMQ 延迟消息处理超时订单，并通过消息 ID 和发送确认降低异步投递风险。']: para('• '+t)
title('SmartService-Agent｜基于 Spring AI 的企业智能客服与工单协同系统')
para('技术栈：Java 21、Spring Boot、Spring AI、MyBatis、MySQL、Redis、Milvus、Spring Security、RAG、Tool Calling')
para('项目描述：面向在线教育售后场景，基于 Spring AI 构建智能客服 Agent，结合 RAG 知识检索与 Tool Calling，实现自然语言驱动的订单查询、售后知识问答、多轮会话及工单自动化处理。')
for t in ['1. Agent 工具调用：基于 Spring AI ChatClient 和 @Tool 封装订单查询、知识检索、工单创建及状态查询等业务工具，通过 Tool Calling 实现大模型自主选择工具与多步骤业务执行。','2. RAG 知识检索：基于 Milvus 构建售后知识向量库，实现 Markdown 文档切分、Embedding 向量化、Top-K 相似度检索及来源引用，增强客服回答的准确性和可追溯性。','3. Redis 接口限流：基于 Redis + Lua 实现用户维度的大模型 API 限流，通过 Lua 脚本保证计数与过期时间设置的原子性，降低高频请求造成的模型调用成本风险。','4. 工单事务与幂等：设计工单状态机及用户确认机制，结合 MySQL 联合唯一索引、条件更新、乐观锁及 Spring 事务，实现工单创建幂等、并发状态控制和操作审计；基于 Spring Security 实现用户身份认证与数据权限隔离。']: para(t)
section('专业技能')
for t in ['Java 基础：熟悉集合、异常、多线程与线程池；了解 JVM 内存结构、类加载机制与垃圾回收。','数据库与缓存：熟悉 MySQL 索引、事务、锁机制和常见 SQL 优化；熟悉 Redis 常用数据结构及缓存穿透、击穿、雪崩的处理思路。','框架与中间件：熟悉 Spring Boot、MyBatis / MyBatis-Plus；在项目中使用过 Nacos、OpenFeign、Gateway、RabbitMQ、Elasticsearch、Milvus、Spring AI、Spring Security。','工程工具：熟悉 Git、Maven，能够搭建 MySQL、Redis、RabbitMQ、Nacos、Milvus 等本地开发环境。']: para('• '+t)
print('bottom',y); assert y>25
c.save()
d=pypdfium2.PdfDocument(out); d[0].render(scale=1.6).to_pil().save('D:/SmartService-Agent/tmp/pdfs/numbered.png')
print(out)
