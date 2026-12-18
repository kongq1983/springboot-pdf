package com.example.pdf.util;

import com.example.pdf.model.User;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.StringWriter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * PDF 生成工具：FreeMarker 渲染 HTML 模板 + openhtmltopdf 将 HTML/CSS 转成 PDF。
 * 中文字体通过 useFont 显式嵌入，CSS 中统一使用 {@link #PDF_FONT_FAMILY} 作为 font-family。
 */
@Component
public class PdfUtil {

    /** 模板 CSS 中使用的中文字体别名，必须与 builder.useFont(..., PDF_FONT_FAMILY) 一致。 */
    public static final String PDF_FONT_FAMILY = "PdfChineseFont";

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** 推荐把字体放进 classpath:/fonts/，这样容器无需预装中文字体。 */
    private static final String[] CLASSPATH_FONTS = {
            "fonts/NotoSansCJKsc-Regular.otf",
            "fonts/NotoSansCJK-Regular.ttc",
            "fonts/simhei.ttf",
            "fonts/msyh.ttc"
    };

    /** 未打包字体时，按常见系统字体路径回退。 */
    private static final String[] SYSTEM_FONTS = {
            "C:/Windows/Fonts/simhei.ttf",
            "C:/Windows/Fonts/msyh.ttc",
            "C:/Windows/Fonts/simsun.ttc",
            "/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc",
            "/usr/share/fonts/truetype/wqy/wqy-microhei.ttc",
            "/System/Library/Fonts/PingFang.ttc"
    };

    private final Configuration freemarkerConfig;
    private final File chineseFontFile;

    public PdfUtil(Configuration freemarkerConfig,
                   @Value("${pdf.font-path:}") String configuredFontPath) throws IOException {
        this.freemarkerConfig = freemarkerConfig;
        this.chineseFontFile = resolveChineseFont(configuredFontPath);
    }

    /**
     * 生成用户列表 PDF（A4 横向，表头跨页自动重复）。
     */
    public byte[] generateUserListPdf(List<User> users) throws IOException {
        Map<String, Object> model = new HashMap<>();
        model.put("title", "用户列表");
        model.put("generatedAt", LocalDateTime.now().format(DATE_TIME_FORMATTER));
        model.put("total", users.size());
        model.put("users", toListRows(users));
        return render("pdf/user-list.ftl", model);
    }

    /**
     * 生成用户详细信息 PDF（A4 纵向）。
     */
    public byte[] generateUserDetailPdf(User user) throws IOException {
        Map<String, Object> model = new HashMap<>();
        model.put("title", "用户详细信息");
        model.put("user", toDetailRow(user));
        return render("pdf/user-detail.ftl", model);
    }

    // ==================== 渲染核心 ====================

    private byte[] render(String templateName, Map<String, Object> model) throws IOException {
        String html;
        try (StringWriter writer = new StringWriter()) {
            Template template = freemarkerConfig.getTemplate(templateName, "UTF-8");
            template.process(model, writer);
            html = writer.toString();
        } catch (TemplateException e) {
            throw new IOException("渲染 FreeMarker 模板失败: " + templateName, e);
        }

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFont(chineseFontFile, PDF_FONT_FAMILY);
            builder.withHtmlContent(html, "");
            builder.toStream(out);
            builder.run();
            return out.toByteArray();
        }
    }

    // ==================== 数据模型转换 ====================

    private List<Map<String, String>> toListRows(List<User> users) {
        List<Map<String, String>> rows = new ArrayList<>();
        for (User user : users) {
            Map<String, String> row = new HashMap<>();
            row.put("id", String.valueOf(user.getId()));
            row.put("username", nullToEmpty(user.getUsername()));
            row.put("name", nullToEmpty(user.getName()));
            row.put("gender", nullToEmpty(user.getGender()));
            row.put("age", user.getAge() == null ? "" : String.valueOf(user.getAge()));
            row.put("department", nullToEmpty(user.getDepartment()));
            row.put("position", nullToEmpty(user.getPosition()));
            row.put("hireDate", formatDate(user.getHireDate()));
            row.put("salary", formatMoney(user.getSalary()));
            rows.add(row);
        }
        return rows;
    }

    private Map<String, String> toDetailRow(User user) {
        Map<String, String> row = new HashMap<>();
        row.put("id", String.valueOf(user.getId()));
        row.put("username", nullToEmpty(user.getUsername()));
        row.put("name", nullToEmpty(user.getName()));
        row.put("gender", nullToEmpty(user.getGender()));
        row.put("age", user.getAge() == null ? "" : String.valueOf(user.getAge()));
        row.put("email", nullToEmpty(user.getEmail()));
        row.put("phone", nullToEmpty(user.getPhone()));
        row.put("department", nullToEmpty(user.getDepartment()));
        row.put("position", nullToEmpty(user.getPosition()));
        row.put("hireDate", formatDate(user.getHireDate()));
        row.put("salary", formatMoney(user.getSalary()));
        row.put("address", nullToEmpty(user.getAddress()));
        return row;
    }

    private static String formatDate(LocalDate date) {
        return date == null ? "" : date.format(DATE_FORMATTER);
    }

    private static String formatMoney(Double value) {
        return value == null ? "" : String.format(Locale.ROOT, "%.2f", value);
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    // ==================== 字体解析 ====================

    /**
     * 字体优先级：pdf.font-path 配置 > classpath:/fonts/ > 常见系统字体。
     */
    private File resolveChineseFont(String configuredFontPath) throws IOException {
        if (StringUtils.hasText(configuredFontPath)) {
            File file = new File(configuredFontPath.trim());
            if (!file.isFile()) {
                throw new IOException("pdf.font-path 指向的字体文件不存在: " + configuredFontPath);
            }
            return file;
        }

        for (String path : CLASSPATH_FONTS) {
            ClassPathResource resource = new ClassPathResource(path);
            if (resource.exists()) {
                return copyToTempFile(resource, path);
            }
        }

        for (String path : SYSTEM_FONTS) {
            File file = new File(path);
            if (file.isFile()) {
                return file;
            }
        }

        throw new IOException("未找到可嵌入的中文字体。请通过 pdf.font-path 指定字体文件，" +
                "或把 Noto Sans CJK / 黑体等字体放到 classpath:/fonts/ 下。");
    }

    private File copyToTempFile(ClassPathResource resource, String path) throws IOException {
        String suffix = ".ttf";
        int dot = path.lastIndexOf('.');
        if (dot > 0) {
            suffix = path.substring(dot);
        }
        File temp = File.createTempFile("pdf-font-", suffix);
        temp.deleteOnExit();
        try (InputStream in = resource.getInputStream();
             OutputStream out = new FileOutputStream(temp)) {
            byte[] buffer = new byte[8192];
            int len;
            while ((len = in.read(buffer)) != -1) {
                out.write(buffer, 0, len);
            }
        }
        return temp;
    }
}
