<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.example.model.User" %>
<%@ page import="com.example.model.Script" %>
<%@ page import="java.util.List" %>
<%
    User user = (User) session.getAttribute("user");
    if (user == null) { response.sendRedirect("login.jsp"); return; }
    List<Script> list = (List<Script>) request.getAttribute("list");
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>剧本库</title>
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
        <h2>剧本库</h2>
        <div class="script-grid">
            <% for (Script s : list) { %>
            <div style="border:1px solid #eee;border-radius:8px;padding:15px">
                <h3><%= s.getName() %></h3>
                <p>
                    <span class="tag tag-blue"><%= s.getType() %></span>
                    <span class="tag tag-green"><%= s.getPlayerCount() %>人</span>
                    <span class="tag tag-orange">难度<%= s.getDifficulty() %>/5</span>
                </p>
                <p style="margin:10px 0;color:#666"><%= s.getDescription() %></p>
                <p style="color:#e74c3c;font-size:18px;font-weight:bold">¥<%= s.getPrice() %>/人</p>
                <a href="script?action=detail&id=<%= s.getId() %>" class="btn">查看详情</a>
                <% if (user.getRole() == 1) { %>
                    <a href="script?action=delete&id=<%= s.getId() %>" class="btn btn-danger" onclick="return confirm('确认删除？')">删除</a>
                <% } %>
            </div>
            <% } %>
        </div>
    </div>
</div>
</body>
</html>
