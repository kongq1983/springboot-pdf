# springboot-pdf

Spring Boot 2 + Java 8 PDF 导出演示项目（无数据库，硬编码数据）。

## 技术栈

- Spring Boot 2.7.18 (spring-boot-starter-web)
- Java 8
- Apache PDFBox 2.0.31 + Boxable 1.7.0（表格库；中文字体从系统字体加载并嵌入子集）

## 功能

1. **用户列表导出**：`GET /api/users/export/pdf`（支持 `?keyword=` 按姓名筛选）
2. **用户详细信息导出**：`GET /api/users/{id}/export/pdf`
3. JSON 调试接口：`GET /api/users`、`GET /api/users/{id}`

详细接口说明见 [docs/API.md](docs/API.md)。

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
├── PdfApplication.java       # 启动类
├── controller/UserController.java  # 接口层
├── service/UserService.java        # 硬编码数据与查询逻辑
├── model/User.java                 # 用户实体
└── util/PdfUtil.java               # PDF 生成工具（PDFBox + Boxable 表格库）
```
