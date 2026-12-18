<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
    <title>${title?html}</title>
    <style type="text/css">
        @page {
            size: A4 portrait;
            margin: 18mm;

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
            margin: 0 0 8mm 0;
        }
        table.detail {
            width: 100%;
            border-collapse: collapse;
        }
        th, td {
            border: 0.5pt solid #bbbbbb;
            padding: 3mm;
            font-size: 10pt;
            vertical-align: middle;
        }
        th {
            width: 28%;
            background-color: #3f51b5;
            color: #ffffff;
            text-align: right;
            font-weight: bold;
        }
        td {
            text-align: left;
        }
        td.address {
            line-height: 1.6;
        }
    </style>
</head>
<body>
    <h1>${title?html}</h1>
    <table class="detail">
        <tr><th>ID</th><td>${user.id?html}</td></tr>
        <tr><th>用户名</th><td>${user.username?html}</td></tr>
        <tr><th>姓名</th><td>${user.name?html}</td></tr>
        <tr><th>性别</th><td>${user.gender?html}</td></tr>
        <tr><th>年龄</th><td>${user.age?html}</td></tr>
        <tr><th>邮箱</th><td>${user.email?html}</td></tr>
        <tr><th>手机号</th><td>${user.phone?html}</td></tr>
        <tr><th>部门</th><td>${user.department?html}</td></tr>
        <tr><th>职位</th><td>${user.position?html}</td></tr>
        <tr><th>入职日期</th><td>${user.hireDate?html}</td></tr>
        <tr><th>月薪(元)</th><td>${user.salary?html}</td></tr>
        <tr><th>住址</th><td class="address">${user.address?html}</td></tr>
    </table>
</body>
</html>
