<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
    <title>${title?html}</title>
    <style type="text/css">
        @page {
            size: A4 landscape;
            margin: 14mm 12mm 16mm 12mm;

            @top-center {
                content: "用户列表导出";
                font-family: "PdfChineseFont", sans-serif;
                font-size: 9pt;
                color: #888888;
            }
            @bottom-right {
                content: "第 " counter(page) " / " counter(pages) " 页";
                font-family: "PdfChineseFont", sans-serif;
                font-size: 9pt;
                color: #666666;
            }
        }

        body {
            font-family: "PdfChineseFont", sans-serif;
            font-size: 10pt;
            color: #222222;
            margin: 0;
        }
        h1 {
            font-size: 18pt;
            text-align: center;
            margin: 0 0 3mm 0;
        }
        .meta {
            font-size: 9pt;
            color: #666666;
            text-align: right;
            margin-bottom: 3mm;
        }
        table {
            width: 100%;
            border-collapse: collapse;
            -fs-table-paginate: paginate;
        }
        thead {
            display: table-header-group;
        }
        th, td {
            border: 0.5pt solid #bbbbbb;
            padding: 2mm 1.5mm;
            text-align: center;
            font-size: 9pt;
        }
        th {
            background-color: #3f51b5;
            color: #ffffff;
            font-weight: bold;
        }
        tr.alt td {
            background-color: #eef0f8;
        }
    </style>
</head>
<body>
    <h1>${title?html}</h1>
    <div class="meta">生成时间：${generatedAt?html}　共 ${total} 条记录</div>

    <table>
        <thead>
            <tr>
                <th>ID</th>
                <th>用户名</th>
                <th>姓名</th>
                <th>性别</th>
                <th>年龄</th>
                <th>部门</th>
                <th>职位</th>
                <th>入职日期</th>
                <th>月薪(元)</th>
            </tr>
        </thead>
        <tbody>
            <#list users as u>
            <tr<#if u_index % 2 == 1> class="alt"</#if>>
                <td>${u.id?html}</td>
                <td>${u.username?html}</td>
                <td>${u.name?html}</td>
                <td>${u.gender?html}</td>
                <td>${u.age?html}</td>
                <td>${u.department?html}</td>
                <td>${u.position?html}</td>
                <td>${u.hireDate?html}</td>
                <td>${u.salary?html}</td>
            </tr>
            </#list>
        </tbody>
    </table>
</body>
</html>
