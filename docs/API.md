# springboot-pdf 接口文档

## 项目简介

Spring Boot 2 + Java 8 + FreeMarker + openhtmltopdf 1.2.9（PDFBox 3）的 PDF 导出演示项目。无需数据库，数据为硬编码。
FreeMarker 模板位于 `src/main/resources/templates/pdf/`，中文字体可通过 `pdf.font-path` 指定，或放入 `classpath:/fonts/`；未配置时回退到系统字体。
列表模板为 A4 横向，表格跨页自动分页并重复表头；详情模板为 A4 纵向。

- 服务地址：`http://localhost:8080`
- 所有接口均返回 UTF-8 编码

## 接口列表

### 1. 用户列表导出（PDF）

导出全部用户（或按姓名模糊筛选）的列表为 PDF 文件。

- **URL**: `GET /api/users/export/pdf`
- **参数**:

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| keyword | string | 否 | 按姓名模糊筛选，如 `keyword=张` |

- **返回**: `application/pdf` 文件流（附件下载，文件名 `用户列表.pdf`）

**调用示例（浏览器直接访问）**:

```
http://localhost:8080/api/users/export/pdf
http://localhost:8080/api/users/export/pdf?keyword=张
```

**curl 示例**:

```bash
# 导出全部用户
curl -o user-list.pdf "http://localhost:8080/api/users/export/pdf"

# 导出姓名含"张"的用户
curl -o zhang.pdf "http://localhost:8080/api/users/export/pdf?keyword=%E5%BC%A0"
```

### 2. 用户详细信息导出（PDF）

导出指定用户的详细信息为 PDF 文件。

- **URL**: `GET /api/users/{id}/export/pdf`
- **参数**:

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | long | 是 | 用户 ID（1~8） |

- **返回**: `application/pdf` 文件流（附件下载，文件名 `用户详细信息-{姓名}.pdf`）

**调用示例**:

```
http://localhost:8080/api/users/1/export/pdf
```

**curl 示例**:

```bash
curl -o user-1.pdf "http://localhost:8080/api/users/1/export/pdf"
```

### 3. 辅助接口（JSON，便于调试）

| 接口 | 说明 |
|------|------|
| `GET /api/users` | 用户列表 JSON，支持 `?keyword=` 筛选 |
| `GET /api/users/{id}` | 用户详情 JSON |

```bash
curl "http://localhost:8080/api/users"
curl "http://localhost:8080/api/users/1"
```

## 演示数据

| ID | 用户名 | 姓名 | 部门 | 职位 |
|----|--------|------|------|------|
| 1 | zhangsan | 张三 | 研发部 | 高级Java工程师 |
| 2 | lisi | 李四 | 研发部 | 前端工程师 |
| 3 | wangwu | 王五 | 产品部 | 产品经理 |
| 4 | zhaoliu | 赵六 | 人力资源部 | HR主管 |
| 5 | sunqi | 孙七 | 研发部 | 测试工程师 |
| 6 | zhouba | 周八 | 财务部 | 财务经理 |
| 7 | wujiu | 吴九 | 研发部 | 算法工程师 |
| 8 | zhengshi | 郑十 | 市场部 | 市场专员 |

## 启动与停止

```bash
# 启动（Windows，双击或命令行执行）
scripts\start.bat

# 停止
scripts\stop.bat
```

也可手动操作：

```bash
mvn clean package -DskipTests
java -jar target/springboot-pdf-1.0.0.jar
```
