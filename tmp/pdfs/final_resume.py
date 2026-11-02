# 按最终版布局生成简历。
from reportlab.pdfgen import canvas
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.platypus import Paragraph
from reportlab.lib.styles import ParagraphStyle
from reportlab.lib.colors import HexColor
import pypdfium2

pdfmetrics.registerFont(TTFont('CN', 'C:/Windows/Fonts/msyh.ttc'))
pdfmetrics.registerFont(TTFont('Bold', 'C:/Windows/Fonts/msyhbd.ttc'))
pdfmetrics.registerFontFamily('CN', normal='CN', bold='Bold')

OUT = 'D:/SmartService-Agent/output/pdf/杨昌和_Java后端开发简历_真实参数版.pdf'
PREVIEW = 'D:/SmartService-Agent/tmp/pdfs/resume_real_params.png'
c = canvas.Canvas(OUT, pagesize=(595.28, 841.89))
c.setTitle('杨昌和 Java后端开发简历')
y = 818

body = ParagraphStyle('body', fontName='CN', fontSize=8.15, leading=11.35,
                      textColor='#334155', wordWrap='CJK', splitLongWords=False)

def para(text, size=8.15, bold=False, gap=2.0, indent=0):
    global y
    style = ParagraphStyle('x', parent=body, fontName='Bold' if bold else 'CN',
                           fontSize=size, leading=size + 3.2,
                           leftIndent=indent, firstLineIndent=0)
    p = Paragraph(text, style)
    _, h = p.wrap(523 - indent, 800)
    p.drawOn(c, 36, y - h)
    y -= h + gap

def section(text):
    global y
    y -= 4
    c.setFillColor(HexColor('#eff5f8'))
    c.roundRect(30, y - 19, 535, 20, 3, fill=1, stroke=0)
    c.setFillColor(HexColor('#168b94'))
    c.roundRect(30, y - 17, 3, 15, 1, fill=1, stroke=0)
    c.setFillColor(HexColor('#15344b'))
    c.setFont('Bold', 10.7)
    c.drawString(40, y - 14, text)
    y -= 25

def heading(text, date=''):
    global y
    if date:
        c.setFont('CN', 7.8)
        c.setFillColor(HexColor('#64748b'))
        c.drawRightString(559, y - 9, date)
    para(text, 9.25, True, 2.5)

def label_line(label, text, gap=1.8):
    para(f'<b>{label}</b>{text}', gap=gap)

def numbered(items):
    for i, item in enumerate(items, 1):
        para(f'{i}. {item}', gap=1.5)

# Header
c.setFillColor(HexColor('#15344b'))
c.rect(0, 835, 595.28, 7, fill=1, stroke=0)
c.setFont('Bold', 20)
c.drawString(36, 795, '杨昌和')
c.setFont('Bold', 10.4)
c.drawRightString(559, 797, '求职意向：Java 后端开发工程师 / AI 应用开发工程师')
c.setFont('CN', 7.8)
c.setFillColor(HexColor('#64748b'))
c.drawString(36, 776, '手机：19896867243 ｜ 邮箱：YCH7243@outlook.com ｜ 2027 届')
c.setStrokeColor(HexColor('#168b94'))
c.setLineWidth(1.1)
c.line(36, 765, 559, 765)
y = 758

section('教育背景')
heading('广东工业大学｜本科｜软件工程', '2023.09—2027.06')
label_line('主修课程：', '数据结构、计算机网络、操作系统、数据库原理、Java 程序设计')
label_line('英语：', 'CET-4 / CET-6')

section('实习经历')
heading('广州克里特科技有限公司｜Java 后端开发实习生', '2026.05—2026.08')
heading('项目：秋舒严选代购电商系统')
label_line('技术栈：', 'Spring Boot 3、MyBatis-Plus、MySQL、Redis、Sa-Token、微信支付')
numbered([
    '参与商品、购物车、优惠券、地址及订单核心模块开发，覆盖下单、支付、发货、确认收货等业务流程。',
    '基于 Spring Boot、MyBatis-Plus 开发业务接口，使用 Sa-Token 实现用户身份认证及后台 RBAC 权限控制。',
    '实现确认收货回调验签与订单状态校验，通过 merchant_trade_no 定位订单，结合订单状态判断实现重复回调幂等处理。',
    '对接微信订单及发货上报接口，实现 access_token 缓存管理、失效清理及重试机制，对重复上报进行幂等处理。',
])

section('项目经历')
heading('天机学堂在线教育平台', '2026.01—2026.03')
label_line('技术栈：', 'Spring Cloud Alibaba、Nacos、OpenFeign、Gateway、Redis、Caffeine、RabbitMQ、Elasticsearch、MySQL')
label_line('项目描述：', '基于 Spring Cloud Alibaba 构建的在线教育微服务平台，包含用户、课程、搜索、学习、交易及优惠券等业务模块。')
numbered([
    '<b>微服务鉴权：</b>基于 Spring Cloud Gateway 实现统一身份认证，通过白名单过滤、Token 校验及用户上下文透传，结合服务端拦截器和 OpenFeign 请求头传递用户身份。',
    '<b>课程搜索：</b>基于 Elasticsearch 实现课程多条件检索、分页排序及关键词高亮；通过 RabbitMQ 异步同步课程上下架索引，使用 Redis + Caffeine 两级缓存优化热点分类数据读取。',
    '<b>优惠券高并发：</b>基于 Redis Lua 脚本实现优惠券领取时的库存校验，通过原子化操作控制库存扣减，并梳理优惠券核销与退还状态流转，降低超发风险。',
    '<b>订单交易：</b>参与订单预下单及支付结果回调处理，使用 RabbitMQ 延迟消息处理超时订单，通过消息 ID 和生产者发送确认机制降低异步消息投递风险。',
])

heading('SmartService-Agent｜基于 Spring AI 的企业智能客服与工单协同系统')
label_line('项目时间：', '[请补充实际开发时间]')
label_line('技术栈：', 'Java 21、Spring Boot、Spring AI、MyBatis、MySQL、Redis、Milvus、Spring Security')
label_line('项目描述：', '面向在线教育售后场景，基于 Spring AI 构建智能客服 Agent，结合 RAG 知识检索与 Tool Calling，实现订单查询、售后知识问答、多轮会话及工单自动化处理。')
numbered([
    '<b>Agent 工具调用：</b>基于 Spring AI ChatClient 与 @Tool 封装订单查询、知识检索、工单创建及状态查询等业务工具，由大模型自主选择工具并完成多步骤业务执行；对工具参数进行格式与长度校验，用户身份仅从可信 ToolContext 获取，并由 Service 层再次校验数据归属，防止水平越权。',
    '<b>RAG 知识检索：</b>基于 Milvus 构建售后知识向量库，采用 900 字符固定窗口与 120 字符重叠切分 Markdown 文档，使用 text-embedding-v4（1024 维）向量化，通过 Top-K（K=5）及 0.65 相似度阈值检索并返回来源引用。',
    '<b>大模型接口限流：</b>基于 Redis + Lua 实现用户维度限流，Lua 脚本保证请求计数与过期时间设置的原子性，控制高频请求带来的模型调用成本；采用 60 秒固定窗口，默认阈值为每用户 20 次/分钟。',
    '<b>工单状态机与幂等：</b>设计工单状态机与用户确认机制；联合唯一索引保证创建幂等，条件更新与乐观锁控制并发状态流转，Spring 事务保证一致性并记录操作审计；基于 Spring Security 实现身份认证与数据权限隔离。',
])

section('专业技能')
numbered([
    '<b>Java 基础：</b>熟悉 Java 集合框架、异常处理、多线程及线程池，了解 JVM 内存结构、类加载机制与垃圾回收。',
    '<b>Spring 框架：</b>熟悉 Spring Boot、MyBatis、MyBatis-Plus，使用过 Spring Security、Spring AI。',
    '<b>数据库与中间件：</b>熟悉 MySQL 索引、事务、锁机制及常见 SQL 优化；熟悉 Redis 常用数据结构及缓存问题处理；使用过 RabbitMQ、Elasticsearch、Nacos、OpenFeign、Gateway。',
    '<b>AI 应用开发：</b>使用 Spring AI 开发 Agent 应用，了解 RAG、Embedding、Milvus 向量检索及 Tool Calling。',
    '<b>开发工具：</b>熟悉 Git、Maven，能够搭建 MySQL、Redis、RabbitMQ、Nacos、Milvus 等本地开发环境。',
])

assert y > 24, f'Content overflow: bottom={y}'
c.save()
doc = pypdfium2.PdfDocument(OUT)
assert len(doc) == 1
doc[0].render(scale=1.7).to_pil().save(PREVIEW)
print(f'bottom={y:.1f}')
print(OUT)
