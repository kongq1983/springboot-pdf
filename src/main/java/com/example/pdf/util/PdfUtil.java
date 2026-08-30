package com.example.pdf.util;

import com.example.pdf.model.User;
import org.apache.fontbox.ttf.TTFParser;
import org.apache.fontbox.ttf.TrueTypeCollection;
import org.apache.fontbox.ttf.TrueTypeFont;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * PDF 生成工具类（基于 Apache PDFBox，中文字体从系统字体加载）
 */
public final class PdfUtil {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final Color HEADER_BG = new Color(63, 81, 181);
    private static final Color ROW_ALT_BG = new Color(237, 240, 248);
    private static final Color GRID_COLOR = new Color(200, 200, 200);
    private static final Color TEXT_GRAY = new Color(128, 128, 128);

    private static final float MARGIN = 40f;

    private static final int ALIGN_LEFT = 0;
    private static final int ALIGN_CENTER = 1;
    private static final int ALIGN_RIGHT = 2;

    private PdfUtil() {
    }

    // ==================== 对外接口 ====================

    /**
     * 生成用户列表 PDF（A4 横向，自动分页）
     */
    public static byte[] generateUserListPdf(List<User> users) throws IOException {
        try (PDDocument doc = new PDDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PDType0Font font = loadChineseFont(doc);

            // A4 横向
            float pageW = 842f;
            float pageH = 595f;
            float[] colWidths = {45f, 90f, 80f, 55f, 55f, 110f, 140f, 105f, 82f};
            String[] headers = {"ID", "用户名", "姓名", "性别", "年龄", "部门", "职位", "入职日期", "月薪(元)"};
            float tableW = 0f;
            for (float w : colWidths) {
                tableW += w;
            }
            float headerH = 24f;
            float rowH = 20f;
            float titleBlock = 60f;
            int rowsPerPage = (int) ((pageH - MARGIN * 2 - titleBlock - headerH - 25f) / rowH);
            if (rowsPerPage < 1) {
                rowsPerPage = 1;
            }

            int rowIndex = 0;
            int pageIndex = 0;
            do {
                PDPage page = new PDPage(new PDRectangle(pageW, pageH));
                doc.addPage(page);
                try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                    float y = pageH - MARGIN;
                    if (pageIndex == 0) {
                        drawText(cs, "用户列表", font, 18f, Color.BLACK, MARGIN, y - 18f, tableW, ALIGN_CENTER);
                        y -= titleBlock;
                    } else {
                        y -= 20f;
                    }

                    // 表头行
                    float x = MARGIN;
                    for (int i = 0; i < headers.length; i++) {
                        fillRect(cs, x, y - headerH, colWidths[i], headerH, HEADER_BG);
                        drawText(cs, headers[i], font, 10f, Color.WHITE, x,
                                cellBaseline(y - headerH, headerH, 10f), colWidths[i], ALIGN_CENTER);
                        strokeRect(cs, x, y - headerH, colWidths[i], headerH);
                        x += colWidths[i];
                    }
                    y -= headerH;

                    // 数据行
                    int count = 0;
                    while (rowIndex < users.size() && count < rowsPerPage) {
                        User u = users.get(rowIndex);
                        String[] row = {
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
                        x = MARGIN;
                        for (int i = 0; i < row.length; i++) {
                            if (count % 2 == 1) {
                                fillRect(cs, x, y - rowH, colWidths[i], rowH, ROW_ALT_BG);
                            }
                            drawText(cs, row[i], font, 9f, Color.BLACK, x,
                                    cellBaseline(y - rowH, rowH, 9f), colWidths[i], ALIGN_CENTER);
                            strokeRect(cs, x, y - rowH, colWidths[i], rowH);
                            x += colWidths[i];
                        }
                        y -= rowH;
                        rowIndex++;
                        count++;
                    }

                    // 页脚
                    drawText(cs, "共 " + users.size() + " 条记录", font, 9f, TEXT_GRAY,
                            MARGIN, MARGIN, tableW, ALIGN_RIGHT);
                }
                pageIndex++;
            } while (rowIndex < users.size());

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
            float tableW = 430f;
            float labelW = 130f;
            float valueW = tableW - labelW;
            float rowH = 26f;

            PDPage page = new PDPage(new PDRectangle(pageW, pageH));
            doc.addPage(page);
            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                float x0 = (pageW - tableW) / 2;
                float y = pageH - MARGIN - 18f;

                drawText(cs, "用户详细信息", font, 18f, Color.BLACK, MARGIN, y, pageW - 2 * MARGIN, ALIGN_CENTER);
                y -= 45f;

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
                    float baseline = cellBaseline(y - rowH, rowH, 11f);
                    // 标签列
                    fillRect(cs, x0, y - rowH, labelW, rowH, HEADER_BG);
                    drawText(cs, pair[0], font, 11f, Color.WHITE, x0, baseline, labelW, ALIGN_CENTER);
                    strokeRect(cs, x0, y - rowH, labelW, rowH);
                    // 值列
                    drawText(cs, pair[1], font, 11f, Color.BLACK, x0 + labelW + 8f, baseline,
                            valueW - 8f, ALIGN_LEFT);
                    strokeRect(cs, x0 + labelW, y - rowH, valueW, rowH);

                    y -= rowH;
                }
            }

            doc.save(out);
            return out.toByteArray();
        }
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

    // ==================== 绘制辅助 ====================

    /**
     * 计算单元格内文字的基线 Y 坐标（垂直居中）
     */
    private static float cellBaseline(float cellBottom, float cellHeight, float fontSize) {
        return cellBottom + (cellHeight - fontSize) / 2 + fontSize * 0.3f;
    }

    /**
     * 绘制文本（支持水平对齐）
     */
    private static void drawText(PDPageContentStream cs, String text, PDFont font, float size,
                                 Color color, float x, float baselineY, float boxWidth, int align) throws IOException {
        float textWidth = font.getStringWidth(text) / 1000f * size;
        float drawX = x;
        if (align == ALIGN_CENTER) {
            drawX = x + (boxWidth - textWidth) / 2;
        } else if (align == ALIGN_RIGHT) {
            drawX = x + boxWidth - textWidth;
        }
        cs.beginText();
        cs.setFont(font, size);
        cs.setNonStrokingColor(color);
        cs.newLineAtOffset(Math.max(drawX, x), baselineY);
        cs.showText(text);
        cs.endText();
    }

    /**
     * 填充矩形背景
     */
    private static void fillRect(PDPageContentStream cs, float x, float y, float w, float h,
                                 Color color) throws IOException {
        cs.setNonStrokingColor(color);
        cs.addRect(x, y, w, h);
        cs.fill();
    }

    /**
     * 绘制矩形边框
     */
    private static void strokeRect(PDPageContentStream cs, float x, float y, float w, float h) throws IOException {
        cs.setStrokingColor(GRID_COLOR);
        cs.setLineWidth(0.5f);
        cs.addRect(x, y, w, h);
        cs.stroke();
    }
}
