package com.example.pdf.util;

import be.quodlibet.boxable.BaseTable;
import be.quodlibet.boxable.Cell;
import be.quodlibet.boxable.HorizontalAlignment;
import be.quodlibet.boxable.Row;
import be.quodlibet.boxable.VerticalAlignment;
import be.quodlibet.boxable.line.LineStyle;
import com.example.pdf.model.User;
import org.apache.fontbox.ttf.TTFParser;
import org.apache.fontbox.ttf.TrueTypeCollection;
import org.apache.fontbox.ttf.TrueTypeFont;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * PDF 生成工具类（基于 PDFBox + Boxable 表格库，中文字体从系统字体加载）
 */
public final class PdfUtil {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final Color HEADER_BG = new Color(63, 81, 181);
    private static final Color ROW_ALT_BG = new Color(237, 240, 248);
    private static final Color GRID_COLOR = new Color(200, 200, 200);
    private static final Color TEXT_GRAY = new Color(128, 128, 128);

    private static final float MARGIN = 40f;
    private static final float TITLE_BLOCK = 60f;
    private static final float FONT_TITLE = 18f;

    private PdfUtil() {
    }

    // ==================== 对外接口 ====================

    /**
     * 生成用户列表 PDF（A4 横向，表头跨页自动重复）
     */
    public static byte[] generateUserListPdf(List<User> users) throws IOException {
        try (PDDocument doc = new PDDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PDType0Font font = loadChineseFont(doc);

            // A4 横向
            float pageW = 842f;
            float pageH = 595f;
            PDRectangle pageSize = new PDRectangle(pageW, pageH);
            float tableWidth = pageW - MARGIN * 2;
            // 列宽为表格总宽的百分比（总和 100）
            float[] colWidths = {6f, 12f, 10.5f, 7f, 7f, 14.5f, 18.5f, 13.5f, 11f};
            String[] headers = {"ID", "用户名", "姓名", "性别", "年龄", "部门", "职位", "入职日期", "月薪(元)"};

            // 首页：绘制标题
            PDPage firstPage = new PDPage(pageSize);
            doc.addPage(firstPage);
            try (PDPageContentStream cs = new PDPageContentStream(doc, firstPage)) {
                drawCenteredText(cs, "用户列表", font, FONT_TITLE, pageW, pageH - MARGIN - FONT_TITLE);
            }

            // 表格（跨页自动分页并重复表头）
            BaseTable table = new BaseTable(
                    pageH - MARGIN - TITLE_BLOCK,  // yStart：首页表格起始位置（标题下方）
                    pageH - MARGIN - 15f,           // yStartNewPage：新页表格起始位置
                    MARGIN,                          // pageTopMargin
                    MARGIN,                          // bottomMargin
                    tableWidth,                      // 表格总宽度
                    MARGIN,                          // 左边距
                    doc,
                    firstPage,
                    true,                            // 绘制表格线
                    true);                           // 绘制单元格内容

            // 表头行
            Row<PDPage> headerRow = table.createRow(24f);
            for (int i = 0; i < headers.length; i++) {
                Cell<PDPage> cell = headerRow.createCell(colWidths[i], headers[i]);
                styleHeaderCell(cell, font, FONT_TITLE - 8f);
            }
            table.addHeaderRow(headerRow);

            // 数据行
            int index = 0;
            for (User u : users) {
                String[] values = {
                        String.valueOf(u.getId()),
                        u.getUsername(),
                        u.getName(),
                        u.getGender(),
                        String.valueOf(u.getAge()),
                        u.getDepartment(),
                        u.getPosition(),
                        u.getHireDate() != null ? u.getHireDate().format(DATE_FORMATTER) : "",
                        u.getSalary() != null ? String.format("%.2f", u.getSalary()) : ""
                };
                Row<PDPage> row = table.createRow(20f);
                for (int i = 0; i < values.length; i++) {
                    Cell<PDPage> cell = row.createCell(colWidths[i], values[i]);
                    styleBodyCell(cell, font, FONT_TITLE - 9f);
                    if (index % 2 == 1) {
                        cell.setFillColor(ROW_ALT_BG);
                    }
                }
                index++;
            }

            float yEnd = table.draw();

            // 页脚：记录总数
            PDPage lastPage = doc.getPage(doc.getNumberOfPages() - 1);
            try (PDPageContentStream cs = new PDPageContentStream(doc, lastPage)) {
                String footer = "共 " + users.size() + " 条记录";
                float size = 9f;
                float textWidth = font.getStringWidth(footer) / 1000f * size;
                float y = Math.max(yEnd - 18f, MARGIN);
                cs.beginText();
                cs.setFont(font, size);
                cs.setNonStrokingColor(TEXT_GRAY);
                cs.newLineAtOffset(pageW - MARGIN - textWidth, y);
                cs.showText(footer);
                cs.endText();
            }

            doc.save(out);
            return out.toByteArray();
        }
    }

    /**
     * 生成用户详细信息 PDF（A4 纵向）
     */
    public static byte[] generateUserDetailPdf(User user) throws IOException {
        try (PDDocument doc = new PDDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PDType0Font font = loadChineseFont(doc);

            // A4 纵向
            float pageW = 595f;
            float pageH = 842f;
            PDRectangle pageSize = new PDRectangle(pageW, pageH);
            float tableWidth = 430f;
            // 列宽为表格总宽的百分比（总和 100）
            float labelW = 30f;
            float valueW = 70f;
            float leftMargin = (pageW - tableWidth) / 2;

            // 首页：绘制标题
            PDPage firstPage = new PDPage(pageSize);
            doc.addPage(firstPage);
            try (PDPageContentStream cs = new PDPageContentStream(doc, firstPage)) {
                drawCenteredText(cs, "用户详细信息", font, FONT_TITLE, pageW, pageH - MARGIN - FONT_TITLE);
            }

            BaseTable table = new BaseTable(
                    pageH - MARGIN - TITLE_BLOCK,
                    pageH - MARGIN - 15f,
                    MARGIN,
                    MARGIN,
                    tableWidth,
                    leftMargin,
                    doc,
                    firstPage,
                    true,
                    true);

            String[][] details = {
                    {"ID", String.valueOf(user.getId())},
                    {"用户名", user.getUsername()},
                    {"姓名", user.getName()},
                    {"性别", user.getGender()},
                    {"年龄", String.valueOf(user.getAge())},
                    {"邮箱", user.getEmail()},
                    {"手机号", user.getPhone()},
                    {"部门", user.getDepartment()},
                    {"职位", user.getPosition()},
                    {"入职日期", user.getHireDate() != null ? user.getHireDate().format(DATE_FORMATTER) : ""},
                    {"月薪(元)", user.getSalary() != null ? String.format("%.2f", user.getSalary()) : ""},
                    {"住址", user.getAddress()}
            };

            for (String[] pair : details) {
                Row<PDPage> row = table.createRow(26f);

                Cell<PDPage> labelCell = row.createCell(labelW, pair[0]);
                styleHeaderCell(labelCell, font, 11f);

                Cell<PDPage> valueCell = row.createCell(valueW, pair[1]);
                styleBodyCell(valueCell, font, 11f);
                valueCell.setAlign(HorizontalAlignment.LEFT);
            }

            table.draw();

            doc.save(out);
            return out.toByteArray();
        }
    }

    // ==================== 样式辅助 ====================

    private static void styleHeaderCell(Cell<PDPage> cell, PDType0Font font, float fontSize) {
        cell.setFont(font);
        cell.setFontSize(fontSize);
        cell.setTextColor(Color.WHITE);
        cell.setFillColor(HEADER_BG);
        cell.setAlign(HorizontalAlignment.CENTER);
        cell.setValign(VerticalAlignment.MIDDLE);
        cell.setBorderStyle(new LineStyle(GRID_COLOR, 0.5f));
    }

    private static void styleBodyCell(Cell<PDPage> cell, PDType0Font font, float fontSize) {
        cell.setFont(font);
        cell.setFontSize(fontSize);
        cell.setTextColor(Color.BLACK);
        cell.setAlign(HorizontalAlignment.CENTER);
        cell.setValign(VerticalAlignment.MIDDLE);
        cell.setBorderStyle(new LineStyle(GRID_COLOR, 0.5f));
    }

    // ==================== 字体加载 ====================

    /**
     * 加载中文字体（按优先级尝试常见系统字体，嵌入子集）
     */
    private static PDType0Font loadChineseFont(PDDocument doc) throws IOException {
        // [0]=字体文件路径, [1]=TTC 内部字体名（仅 .ttc 需要）
        String[][] candidates = {
                {"C:\\Windows\\Fonts\\simhei.ttf"},
                {"C:\\Windows\\Fonts\\simsun.ttc", "SimSun"},
                {"C:\\Windows\\Fonts\\msyh.ttc", "Microsoft YaHei"},
                {"/usr/share/fonts/truetype/wqy/wqy-microhei.ttc", "WenQuanYi Micro Hei"},
                {"/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc", "Noto Sans CJK SC"},
                {"/System/Library/Fonts/PingFang.ttc", "PingFang SC"},
                {"/Library/Fonts/Arial Unicode.ttf"}
        };
        IOException lastError = null;
        for (String[] candidate : candidates) {
            File file = new File(candidate[0]);
            if (!file.exists()) {
                continue;
            }
            try {
                if (candidate.length == 1) {
                    TrueTypeFont ttf = new TTFParser().parse(file);
                    return PDType0Font.load(doc, ttf, true);
                }
                TrueTypeCollection collection = new TrueTypeCollection(file);
                TrueTypeFont ttf = collection.getFontByName(candidate[1]);
                if (ttf != null) {
                    return PDType0Font.load(doc, ttf, true);
                }
            } catch (IOException e) {
                lastError = e;
            }
        }
        throw new IOException("未找到可用的中文字体文件，请安装中文字体（如黑体/宋体）", lastError);
    }

    // ==================== 页面辅助 ====================

    /**
     * 在页面水平居中位置绘制文本
     */
    private static void drawCenteredText(PDPageContentStream cs, String text, PDType0Font font,
                                         float size, float pageWidth, float baselineY) throws IOException {
        float textWidth = font.getStringWidth(text) / 1000f * size;
        float x = (pageWidth - textWidth) / 2;
        cs.beginText();
        cs.setFont(font, size);
        cs.setNonStrokingColor(Color.BLACK);
        cs.newLineAtOffset(x, baselineY);
        cs.showText(text);
        cs.endText();
    }
}
