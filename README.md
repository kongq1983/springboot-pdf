# springboot-pdf

Spring Boot 2 + Java 8 PDF 导出演示项目（无数据库，硬编码数据）。

## 技术栈

- Spring Boot 2.7.18 (spring-boot-starter-web + spring-boot-starter-freemarker)
- Java 8
- openhtmltopdf 1.2.9（传递依赖 Apache PDFBox 3.0.8）：HTML/CSS → PDF
- FreeMarker 2.3.32：数据模型 → HTML 模板

PDF 生成链路：`User` 数据 → FreeMarker 模板 → HTML/CSS → openhtmltopdf → PDF 字节流。

## 功能

1. **用户列表导出**：`GET /api/users/export/pdf`（支持 `?keyword=` 按姓名筛选）
2. **用户详细信息导出**：`GET /api/users/{id}/export/pdf`
3. JSON 调试接口：`GET /api/users`、`GET /api/users/{id}`

- 接口说明：[docs/API.md](docs/API.md)
- PDF 方案、模板与字体说明：[docs/PDF-EXPORT.md](docs/PDF-EXPORT.md)

## 快速开始

```bash
# 启动（Windows 脚本，自动构建并后台启动）
scripts\start.bat

# 停止
scripts\stop.bat
```

或手动：

```bash
mvn clean package -DskipTests
java -jar target/springboot-pdf-1.0.0.jar
```

启动后访问 `http://localhost:8080/api/users/export/pdf` 即可下载用户列表 PDF。

## 项目结构

```
src/main/java/com/example/pdf/
├── PdfApplication.java             # 启动类
├── controller/UserController.java  # 接口层
├── service/UserService.java        # 硬编码数据与查询逻辑
├── model/User.java                 # 用户实体
└── util/PdfUtil.java               # FreeMarker 渲染 + openhtmltopdf 输出 PDF

src/main/resources/
├── application.yml
└── templates/pdf/
    ├── user-list.ftl               # 用户列表 PDF 模板（A4 横向，跨页重复表头）
    └── user-detail.ftl             # 用户详情 PDF 模板（A4 纵向）
```

## 中文字体

模板 CSS 统一使用 `font-family: "PdfChineseFont"`，由 `PdfUtil.PDF_FONT_FAMILY` 注册。字体按以下顺序查找：

1. 配置项 `pdf.font-path`（也可用环境变量 `PDF_FONT_PATH`）
2. `classpath:/fonts/` 下的 `NotoSansCJKsc-Regular.otf` / `simhei.ttf` 等
3. 常见系统字体路径（Windows / Linux / macOS）

生产环境推荐把 Noto Sans CJK SC 放进 `src/main/resources/fonts/`，避免容器缺少中文字体。
