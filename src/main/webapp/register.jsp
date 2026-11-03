<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>注册 - 剧本杀预约系统</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<div class="container login-box">
    <div class="card">
        <h2>用户注册</h2>
        <form action="login" method="post">
            <input type="hidden" name="action" value="register">
            <div class="form-group">
                <label>用户名</label>
                <input type="text" name="username" required>
            </div>
            <div class="form-group">
                <label>密码</label>
                <input type="password" name="password" required>
            </div>
            <div class="form-group">
                <label>昵称</label>
                <input type="text" name="nickname" required>
            </div>
            <div class="form-group">
                <label>手机号</label>
                <input type="text" name="phone">
            </div>
            <button type="submit" class="btn" style="width:100%">注册</button>
        </form>
        <p style="margin-top:15px;text-align:center">已有账号？<a href="login.jsp">去登录</a></p>
    </div>
</div>
</body>
</html>
