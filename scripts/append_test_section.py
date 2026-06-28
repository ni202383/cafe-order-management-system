from pathlib import Path

from docx import Document
from docx.enum.table import WD_ALIGN_VERTICAL
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_LINE_SPACING
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Inches, Pt, RGBColor
from PIL import Image


ROOT = Path(__file__).resolve().parents[1]
REPORT_DIR = ROOT / "report"
SCREENSHOT_DIR = ROOT / "screenshots" / "test-results"

CH_FONT = "宋体"
EN_FONT = "Times New Roman"
BLUE = "4F81BD"
LIGHT_BLUE = "B8CCE4"


def find_target_docx() -> Path:
    docs = sorted(REPORT_DIR.glob("*.docx"), key=lambda p: p.stat().st_mtime, reverse=True)
    if not docs:
        raise FileNotFoundError("No docx found in report directory")
    return docs[0]


def set_run_font(run, size=10.5, bold=False, color=None):
    run.font.name = EN_FONT
    run.font.size = Pt(size)
    run.bold = bold
    if color:
        run.font.color.rgb = RGBColor(*color)
    rpr = run._element.get_or_add_rPr()
    rfonts = rpr.rFonts
    if rfonts is None:
        rfonts = OxmlElement("w:rFonts")
        rpr.append(rfonts)
    rfonts.set(qn("w:ascii"), EN_FONT)
    rfonts.set(qn("w:hAnsi"), EN_FONT)
    rfonts.set(qn("w:eastAsia"), CH_FONT)


def set_para(paragraph, first_indent=True, align=None, size=10.5, bold=False, exact=True):
    pf = paragraph.paragraph_format
    pf.space_before = Pt(0)
    pf.space_after = Pt(0)
    if exact:
        pf.line_spacing = Pt(20)
        pf.line_spacing_rule = WD_LINE_SPACING.EXACTLY
    else:
        pf.line_spacing = 1
        pf.line_spacing_rule = WD_LINE_SPACING.SINGLE
    pf.first_line_indent = Pt(21) if first_indent else Pt(0)
    if align is not None:
        paragraph.alignment = align
    for run in paragraph.runs:
        set_run_font(run, size=size, bold=bold)


def set_cell_shading(cell, fill):
    tc_pr = cell._tc.get_or_add_tcPr()
    shd = tc_pr.find(qn("w:shd"))
    if shd is None:
        shd = OxmlElement("w:shd")
        tc_pr.append(shd)
    shd.set(qn("w:fill"), fill)


def set_cell_borders(cell, color=LIGHT_BLUE):
    tc_pr = cell._tc.get_or_add_tcPr()
    borders = tc_pr.first_child_found_in("w:tcBorders")
    if borders is None:
        borders = OxmlElement("w:tcBorders")
        tc_pr.append(borders)
    for edge in ("top", "left", "bottom", "right"):
        element = borders.find(qn(f"w:{edge}"))
        if element is None:
            element = OxmlElement(f"w:{edge}")
            borders.append(element)
        element.set(qn("w:val"), "single")
        element.set(qn("w:sz"), "4")
        element.set(qn("w:space"), "0")
        element.set(qn("w:color"), color)


def set_cell_text(cell, text, header=False, align=WD_ALIGN_PARAGRAPH.LEFT):
    cell.vertical_alignment = WD_ALIGN_VERTICAL.CENTER
    p = cell.paragraphs[0]
    p.text = ""
    p.alignment = align
    p.paragraph_format.first_line_indent = Pt(0)
    p.paragraph_format.space_before = Pt(0)
    p.paragraph_format.space_after = Pt(0)
    p.paragraph_format.line_spacing = 1
    p.paragraph_format.line_spacing_rule = WD_LINE_SPACING.SINGLE
    run = p.add_run(text)
    set_run_font(run, size=9.2, bold=header, color=(255, 255, 255) if header else None)


def set_table_widths(table, widths):
    table.autofit = False
    for row in table.rows:
        for idx, cell in enumerate(row.cells):
            cell.width = Inches(widths[idx])


def add_paragraph_before(doc, anchor, text="", first_indent=True, align=None, size=10.5, bold=False, style=None):
    p = doc.add_paragraph(style=style)
    if text:
        p.add_run(text)
    set_para(p, first_indent=first_indent, align=align, size=size, bold=bold)
    anchor._p.addprevious(p._p)
    return p


def add_table_before(doc, anchor, caption, headers, rows, widths):
    add_paragraph_before(doc, anchor, caption, first_indent=False, align=WD_ALIGN_PARAGRAPH.CENTER, size=9)
    table = doc.add_table(rows=1, cols=len(headers))
    try:
        table.style = "Table Grid"
    except KeyError:
        pass
    set_table_widths(table, widths)
    for idx, header in enumerate(headers):
        cell = table.rows[0].cells[idx]
        set_cell_shading(cell, BLUE)
        set_cell_borders(cell, BLUE)
        set_cell_text(cell, header, header=True, align=WD_ALIGN_PARAGRAPH.CENTER)
    tr_pr = table.rows[0]._tr.get_or_add_trPr()
    tbl_header = OxmlElement("w:tblHeader")
    tbl_header.set(qn("w:val"), "true")
    tr_pr.append(tbl_header)
    for row in rows:
        cells = table.add_row().cells
        for idx, value in enumerate(row):
            set_cell_borders(cells[idx])
            align = WD_ALIGN_PARAGRAPH.CENTER if idx in (0, len(row) - 1) else WD_ALIGN_PARAGRAPH.LEFT
            set_cell_text(cells[idx], value, header=False, align=align)
    anchor._p.addprevious(table._tbl)
    return table


def add_picture_before(doc, anchor, image_name, caption):
    image_path = SCREENSHOT_DIR / image_name
    if not image_path.exists():
        raise FileNotFoundError(image_path)
    with Image.open(image_path) as image:
        w, h = image.size
    max_width = 5.55
    max_height = 3.75
    width = min(max_width, max_height * w / h)
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.first_line_indent = Pt(0)
    p.paragraph_format.space_before = Pt(0)
    p.paragraph_format.space_after = Pt(0)
    p.paragraph_format.line_spacing = 1
    p.paragraph_format.line_spacing_rule = WD_LINE_SPACING.SINGLE
    p.add_run().add_picture(str(image_path), width=Inches(width))
    anchor._p.addprevious(p._p)
    add_paragraph_before(doc, anchor, caption, first_indent=False, align=WD_ALIGN_PARAGRAPH.CENTER, size=9)


def remove_existing_added_section(doc):
    start = None
    end = None
    for idx, paragraph in enumerate(doc.paragraphs):
        text = paragraph.text.strip()
        if text == "5.3 系统测试用例及关键功能测试结果":
            start = idx
        elif start is not None and text.startswith("6. "):
            end = idx
            break
    if start is None or end is None:
        return
    start_el = doc.paragraphs[start]._p
    end_el = doc.paragraphs[end]._p
    parent = start_el.getparent()
    removing = False
    for child in list(parent):
        if child is start_el:
            removing = True
        if child is end_el:
            break
        if removing:
            parent.remove(child)


def main():
    path = find_target_docx()
    doc = Document(path)
    remove_existing_added_section(doc)
    anchor = None
    for paragraph in doc.paragraphs:
        if paragraph.text.strip().startswith("6. "):
            anchor = paragraph
            break
    if anchor is None:
        raise RuntimeError("Could not find section 6 anchor")

    add_paragraph_before(doc, anchor, "5.3 系统测试用例及关键功能测试结果", first_indent=False, size=14, bold=True, style="Heading 2")
    add_paragraph_before(
        doc,
        anchor,
        "测试时同时启动后端 Spring Boot 服务和前端 Vite 服务，围绕登录、点单、订单、库存和统计等主流程进行黑盒验证。测试数据来自 MySQL 当前库表，页面截图来自真实运行界面；为避免画面干扰，插图使用无鼠标箭头的局部截图。",
    )

    cases = [
        ("TC01", "登录与权限", "输入管理员账号登录，并尝试错误账号", "正确账号进入经营首页，错误账号不能进入系统", "通过"),
        ("TC02", "首页统计", "登录后打开经营首页", "营收、订单、在售商品和低库存卡片正常加载", "通过"),
        ("TC03", "点单购物车", "选择多个商品、填写顾客信息和支付方式", "购物车明细、数量和合计金额同步更新", "通过"),
        ("TC04", "订单管理", "打开订单列表并查看订单状态", "订单号、顾客、金额、状态和操作按钮正常显示", "通过"),
        ("TC05", "商品维护", "进入商品列表并打开编辑窗口", "商品分类、价格、库存和上下架状态可维护", "通过"),
        ("TC06", "库存预警", "打开库存页面并查看低库存商品", "低于阈值的商品出现在库存预警表中", "通过"),
        ("TC07", "销售统计", "打开统计页面查看图表", "分类营收和订单状态图表正常渲染", "通过"),
        ("TC08", "数据一致性", "执行 SQL 冒烟检查并访问统计接口", "订单金额与明细金额一致，接口返回 success=true", "通过"),
    ]
    add_table_before(
        doc,
        anchor,
        "表14 系统测试用例",
        ["编号", "测试功能", "测试操作", "预期结果", "实际结果"],
        cases,
        [0.55, 1.05, 1.8, 2.0, 0.7],
    )

    add_paragraph_before(
        doc,
        anchor,
        "关键功能测试结果表明，系统主流程可以从登录进入首页，再完成点单、订单查询、库存预警查看和统计图表展示。数据库冒烟检查中，用户、分类、商品、订单、订单明细和库存流水均能查到有效记录，订单头金额与订单明细汇总金额保持一致。",
    )

    results = [
        ("登录入口", "账号和密码输入框、登录按钮正常显示", "图12", "通过"),
        ("经营首页", "统计卡片和库存预警区域能够加载业务数据", "图13", "通过"),
        ("点单流程", "购物车中商品数量、支付方式、备注和合计金额能够同步显示", "图14", "通过"),
        ("订单查询", "订单列表展示订单号、顾客、状态、金额、操作员和创建时间", "图15", "通过"),
        ("库存预警", "低库存商品按照库存和阈值展示，便于补货判断", "图16", "通过"),
        ("销售统计", "ECharts 分类营收图表能够正常渲染", "图17", "通过"),
    ]
    add_table_before(
        doc,
        anchor,
        "表15 关键功能测试结果汇总",
        ["功能点", "验证内容", "截图依据", "结果"],
        results,
        [1.1, 3.1, 1.0, 0.75],
    )

    add_picture_before(doc, anchor, "test-01-login-form-nocursor.png", "图12 登录入口测试结果")
    add_picture_before(doc, anchor, "test-02-dashboard-nocursor.png", "图13 经营首页数据加载测试结果")
    add_picture_before(doc, anchor, "test-03-order-cart-nocursor.png", "图14 点单购物车金额计算测试结果")
    add_picture_before(doc, anchor, "test-04-orders-list-nocursor.png", "图15 订单列表查询测试结果")
    add_picture_before(doc, anchor, "test-05-inventory-warning-nocursor.png", "图16 库存预警测试结果")
    add_picture_before(doc, anchor, "test-06-stats-charts-nocursor.png", "图17 销售统计图表测试结果")

    doc.save(path)
    print(path)


if __name__ == "__main__":
    main()
