# PDF 导出方案与 openhtmltopdf 使用说明

本文记录本项目的 PDF 导出选型、实现结构、模板约定、字体处理和排错方法。接口清单见 [API.md](API.md)。

## 1. 结论速览

Java 生成 PDF 没有“唯一最优”方案，按模板复杂度和授权要求选型：

| 场景 | 推荐方案 | 许可 | 关键取舍 |
|---|---|---|---|
| 后端 HTML 模板生成发票、合同、清单 | **openhtmltopdf + FreeMarker/Thymeleaf** | LGPL 2.1+ | 纯 JVM、无外部进程、性能好；仅 CSS 2.1 + 部分 CSS3 |
| 需要现代 CSS、JS 图表、浏览器级还原 | Playwright for Java / Chromium sidecar / Gotenberg | Apache 2.0 / MIT | 还原度最高；多一个浏览器进程，内存和运维成本上升 |
| 需要数字签名、PDF/A、PDF/UA、AcroForm | iText 9 + pdfHTML | AGPLv3 / 商业 | 功能最全；闭源商用需购买授权，附加模块闭源 |
| 代码直接绘制或填充模板 | Apache PDFBox 3.x / OpenPDF 3.x | Apache 2.0 / LGPL+MPL | 稳定轻量；排版要自己写 |
| 复杂统计报表、分组、交叉表 | JasperReports 7.x | LGPLv3 | 报表引擎，JRXML 设计；学习成本较高 |
| 归档出版级 XSL-FO 排版 | Apache FOP 2.x | Apache 2.0 | 成熟但迭代慢，XSL-FO 学习成本高 |

**不推荐新项目使用 wkhtmltopdf**：项目 2023 年已归档，底层 QtWebKit 冻结在十多年前，不支持现代 CSS/JS，且存在未修复的 CVE。所有 Java wrapper 都只是调用这个二进制，问题会一并继承。

本项目选择 **openhtmltopdf**，原因是：常规业务模板用 CSS 2.1 + 表格布局足够；纯 JVM 部署简单；许可证友好；不需要引入 Chromium；性能比浏览器方案高一个量级。

## 2. 官方与版本信息

`io.github.openhtmltopdf` 不是传统公司官网，而是 GitHub 组织和 Maven groupId。

| 用途 | 地址 |
|---|---|
| 官方主仓库（事实官网） | https://github.com/openhtmltopdf/openhtmltopdf |
| Maven Central 命名空间 | https://central.sonatype.com/namespace/io.github.openhtmltopdf |
| 文档 Wiki（仍在旧仓库） | https://github.com/danfickle/openhtmltopdf/wiki |
| 在线 Sandbox | https://sandbox.openhtmltopdf.com/ |
| 配套模板站 | https://danfickle.github.io/pdf-templates/index.html |
| 版本 Tag / Changelog | https://github.com/openhtmltopdf/openhtmltopdf/tags |

版本沿革：旧版本 groupId 是 `com.openhtmltopdf`，1.1.5 之后 community fork 改为 `io.github.openhtmltopdf`。`com.openhtmltopdf` 最后停在 1.0.10（2021 年），新项目应使用新坐标。

本项目当前版本：

- openhtmltopdf `1.2.9`
- Apache PDFBox `3.0.8`（由 openhtmltopdf 传递引入）
- FreeMarker `2.3.32`
- Spring Boot `2.7.18` / Java `8`

## 3. 本项目实现

### 3.1 依赖配置

见 `pom.xml`。关键片段：

```xml
<properties>
    <pdfbox.version>3.0.8</pdfbox.version>
</properties>

<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-freemarker</artifactId>
</dependency>
<dependency>
    <groupId>io.github.openhtmltopdf</groupId>
    <artifactId>openhtmltopdf-pdfbox</artifactId>
    <version>1.2.9</version>
</dependency>
```

必须显式覆盖 `pdfbox.version`：Spring Boot 2.7 的默认 BOM 管理的是 PDFBox 2.x，如果不覆盖，传递依赖会被拉回 PDFBox 2，导致 openhtmltopdf 1.2.x 运行失败。可用以下命令确认：

```bash
mvn dependency:tree -Dincludes=org.apache.pdfbox,io.github.openhtmltopdf,org.freemarker
```

预期看到 `pdfbox:3.0.8`、`fontbox:3.0.8`、`openhtmltopdf-pdfbox:1.2.9`。

### 3.2 渲染链路

```text
User 数据
  → Java 转换成 Map 模型
  → FreeMarker 渲染 templates/pdf/*.ftl
  → HTML/CSS 字符串
  → PdfRendererBuilder.useFont(...).withHtmlContent(...).run()
  → PDF byte[]
  → ResponseEntity<byte[]>（application/pdf）
```

核心代码在 `src/main/java/com/example/pdf/util/PdfUtil.java`：

| 位置 | 说明 |
|---|---|
| `PdfUtil.PDF_FONT_FAMILY` | 模板 CSS 使用的中文字体别名 `PdfChineseFont` |
| `generateUserListPdf(...)` | 组装列表模型并渲染 `user-list.ftl` |
| `generateUserDetailPdf(...)` | 组装详情模型并渲染 `user-detail.ftl` |
| `render(...)` | FreeMarker → HTML → PDF 的公共出口 |
| `resolveChineseFont(...)` | 按优先级解析要嵌入的字体文件 |

`PdfUtil` 是 Spring `@Component`，由 `UserController` 构造注入；对外接口路径保持不变。

### 3.3 目录结构

```text
src/main/java/com/example/pdf/
├── controller/UserController.java
├── service/UserService.java
├── model/User.java
└── util/PdfUtil.java

src/main/resources/
├── application.yml
└── templates/pdf/
    ├── user-list.ftl
    └── user-detail.ftl

src/test/java/com/example/pdf/
└── PdfExportIntegrationTest.java
```

## 4. FreeMarker 模板约定

### 4.1 数据传入

Java 侧统一把 `LocalDate`、金额等格式化成 `String` 再放进 Map，模板只负责展示：

```java
Map<String, Object> model = new HashMap<>();
model.put("title", "用户列表");
model.put("users", toListRows(users));   // List<Map<String, String>>
model.put("total", users.size());
return render("pdf/user-list.ftl", model);
```

模板中输出一律使用 `?html` 转义，避免特殊字符破坏 HTML：

```ftl
<td>${u.name?html}</td>
<td>${u.salary?html}</td>
```

### 4.2 CSS 支持边界

openhtmltopdf 支持 CSS 2.1 + 部分 CSS3（Paged Media、SVG、`@font-face`、CSS3 transform 等），但**不支持**：

- Flexbox / Grid 布局
- JavaScript 执行
- 透明度 / alpha 通道（需要写成明确的 RGB/HSL 颜色）

因此模板应使用 table 布局或浮动内联块。不要把浏览器里用 Flexbox 写好的页面直接丢给这个引擎。

如果输入是外部 HTML5，推荐先用 jsoup 转成 W3C DOM 再交给渲染器；本项目模板由 FreeMarker 直接生成，结构受控，暂不需要 jsoup。

### 4.3 分页与页码

列表模板 `user-list.ftl` 使用：

```css
@page {
    size: A4 landscape;
    margin: 14mm 12mm 16mm 12mm;

    @bottom-right {
        content: "第 " counter(page) " / " counter(pages) " 页";
        font-family: "PdfChineseFont", sans-serif;
        font-size: 9pt;
    }
}

table {
    -fs-table-paginate: paginate;
}
thead {
    display: table-header-group;
}
```

`-fs-table-paginate: paginate` 配合 `thead { display: table-header-group; }` 实现跨页表格自动分页并重复表头。

详情模板 `user-detail.ftl` 使用 `size: A4 portrait;`，布局为键值表格。

## 5. 字体与中文

### 5.1 字体别名机制

模板 CSS 统一写：

```css
body {
    font-family: "PdfChineseFont", sans-serif;
}
```

Java 侧通过 `useFont` 把实际字体文件映射成这个别名：

```java
builder.useFont(chineseFontFile, PdfUtil.PDF_FONT_FAMILY);
```

**两边名字必须完全一致**，否则中文会回退到 PDF 标准 14 字体，表现为空白或乱码。

### 5.2 字体查找顺序

`PdfUtil.resolveChineseFont(...)` 按以下优先级：

1. 配置项 `pdf.font-path`（可用环境变量 `PDF_FONT_PATH` 覆盖）
2. `classpath:/fonts/` 下的候选文件
3. 常见系统字体路径（Windows 黑体/雅黑、Linux Noto/文泉驿、macOS 苹方）

配置示例：

```yaml
pdf:
  font-path: ${PDF_FONT_PATH:}
```

### 5.3 生产建议

- 推荐把字体文件放进 `src/main/resources/fonts/`，避免容器或服务器缺少中文字体。
- 优先使用 TrueType（`.ttf` / `.ttc`）。官方 README 标注对 OpenType（CFF）支持有限，`.otf` 需实测；Noto Sans CJK 的 TTC/OTF 版本都常见，上线前用文本提取测试验证。
- 生僻字（姓名、地名、扩展区汉字）应使用 Noto Sans CJK SC / 思源系列，SimSun 只覆盖 GBK 常用字。
- `.woff` / `.woff2` 和可变字体（VF）不能直接用于 Java PDF 库。
- 不要依赖 `STSong-Light` 这类不嵌入的 CID 字体，换机器会乱码。

验证字体是否真的嵌入：测试中用 PDFBox 的 `PDFTextStripper` 提取文本，中文能被提取出来即说明字体映射和嵌入正常。

## 6. 新增一个 PDF 导出

以新增“部门汇总 PDF”为例：

1. 新建模板 `src/main/resources/templates/pdf/department-summary.ftl`，CSS 中 `font-family: "PdfChineseFont"`。
2. 在 `PdfUtil` 中新增方法，组装 Map 模型并调用 `render("pdf/department-summary.ftl", model)`。
3. 在 `UserController` 中新增接口，注入的 `pdfUtil` 已是 Spring Bean，直接调用即可。
4. 在 `PdfExportIntegrationTest` 中加一条断言：响应为 PDF，且提取文本包含关键中文。

最小渲染代码：

```java
public byte[] generateDepartmentSummaryPdf(List<Map<String, String>> rows) throws IOException {
    Map<String, Object> model = new HashMap<>();
    model.put("title", "部门汇总");
    model.put("rows", rows);
    return render("pdf/department-summary.ftl", model);
}
```

## 7. 构建与验证

```bash
# 全量测试（含两个 PDF 接口 + 中文文本提取断言）
mvn clean test

# 打包运行
mvn clean package -DskipTests
java -jar target/springboot-pdf-1.0.0.jar
```

接口验证：

```bash
curl -o user-list.pdf "http://localhost:8080/api/users/export/pdf"
curl -o user-1.pdf "http://localhost:8080/api/users/1/export/pdf"
```

集成测试 `src/test/java/com/example/pdf/PdfExportIntegrationTest.java` 会：

1. MockMvc 请求两个接口，断言 `application/pdf` 和 `%PDF` 文件头；
2. 用 PDFBox 3 提取文本，断言包含“用户列表”“用户详细信息”“张三”等中文。

## 8. 排错清单

| 现象 | 常见原因 | 处理 |
|---|---|---|
| 中文显示为空白或方框 | 字体没嵌入；CSS `font-family` 与注册名不一致 | 检查 `useFont(..., "PdfChineseFont")` 和模板 CSS；用文本提取测试确认 |
| 启动报 `NoSuchMethodError` / 类型转换异常 | classpath 同时存在 PDFBox 2 和 3 | 检查 `mvn dependency:tree`，确认只有 3.0.8，移除旧依赖 |
| 模板找不到 | `template-loader-path` 或文件名不对 | 默认 `classpath:/templates/`，`getTemplate("pdf/xxx.ftl")` 要写完整相对路径 |
| 样式不生效或布局错乱 | 用了 Flexbox/Grid/JS/透明度 | 改成 table 布局或浮动内联块 |
| 跨页没有重复表头 | 缺少分页 CSS | 加 `-fs-table-paginate: paginate` 和 `thead { display: table-header-group; }` |
| 容器里生成失败，本机正常 | 容器缺中文字体 | 把字体放进 `classpath:/fonts/`，或设置 `PDF_FONT_PATH` |
| 生僻字缺失 | 字体字形覆盖不足 | 换 Noto Sans CJK SC / 思源系列 |
| 并发下异常 | 共享了同一个 renderer/document | 每个请求新建 renderer/document；本项目 `render()` 每次新建 builder |

## 9. 迁移记录

本项目从 `PDFBox 2.0.31 + Boxable 1.7.0` 手绘表格迁移到当前方案，原因：

- Boxable 方案排版代码与业务数据耦合，改样式要改 Java 代码；
- 旧 `com.openhtmltopdf:1.0.10` 坐标已停更多年，新版社区 fork 已迁移到 `io.github.openhtmltopdf`；
- PDFBox 3 是当前维护分支，openhtmltopdf 1.2.x 基于它；
- FreeMarker 模板可由前端/设计人员独立维护，Java 侧只传数据。

接口路径和返回格式未发生变化，调用方无需改动。

## 10. 参考

- openhtmltopdf README：https://github.com/openhtmltopdf/openhtmltopdf
- Integration Guide：https://github.com/openhtmltopdf/openhtmltopdf/wiki/Integration-Guide
- Maven Central：https://central.sonatype.com/namespace/io.github.openhtmltopdf
- Apache PDFBox：https://pdfbox.apache.org/
- FreeMarker 手册：https://freemarker.apache.org/docs/
