<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>登录 - 剧本杀预约系统</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<div class="container login-box">
    <div class="card">
        <h2>剧本杀预约系统</h2>
        <% if (request.getAttribute("error") != null) { %>
            <p class="error"><%= request.getAttribute("error") %></p>
        <% } %>
        <% if (request.getParameter("reg") != null) { %>
            <p class="tag-green">注册成功，请登录</p>
        <% } %>
        <form action="login" method="post">
            <input type="hidden" name="action" value="login">
            <div class="form-group">
                <label>用户名</label>
                <input type="text" name="username" required>
            </div>
            <div class="form-group">
                <label>密码</label>
                <input type="password" name="password" required>
            </div>
            <button type="submit" class="btn" style="width:100%">登录</button>
        </form>
        <p style="margin-top:15px;text-align:center">还没有账号？<a href="register.jsp">立即注册</a></p>
    </div>
</div>
</body>
</html>
