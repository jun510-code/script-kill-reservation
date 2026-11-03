<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.example.model.User" %>
<%
    User user = (User) session.getAttribute("user");
    if (user == null) {
        response.sendRedirect("login.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>首页 - 剧本杀预约系统</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<div class="nav">
    <div>
        <a href="index.jsp">首页</a>
        <a href="script?action=list">剧本库</a>
        <a href="session?action=list">可约场次</a>
        <a href="reservation?action=my">我的预约</a>
        <% if (user.getRole() == 1) { %>
            <a href="script?action=add">添加剧本</a>
            <a href="session?action=all">场次管理</a>
            <a href="reservation?action=all">预约管理</a>
            <a href="review?action=all">评价管理</a>
        <% } %>
    </div>
    <div>
        <span style="color:#fff">你好，<%= user.getNickname() %></span>
        <a href="login?action=logout">退出</a>
    </div>
</div>
<div class="container">
    <div class="card">
        <h2>欢迎来到剧本杀预约系统</h2>
        <p>在这里你可以浏览剧本、预约场次、管理你的预约记录，以及对玩过的剧本进行评价。</p>
        <br>
        <a href="script?action=list" class="btn">浏览剧本库</a>
        <a href="session?action=list" class="btn btn-success">查看可约场次</a>
    </div>
</div>
</body>
</html>
