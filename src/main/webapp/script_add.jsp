<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.example.model.User" %>
<%
    User user = (User) session.getAttribute("user");
    if (user == null || user.getRole() != 1) { response.sendRedirect("login.jsp"); return; }
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>添加剧本</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<div class="nav">
    <div>
        <a href="index.jsp">首页</a>
        <a href="script?action=list">剧本库</a>
        <a href="session?action=list">可约场次</a>
    </div>
    <div>
        <span style="color:#fff">你好，<%= user.getNickname() %></span>
        <a href="login?action=logout">退出</a>
    </div>
</div>
<div class="container">
    <div class="card">
        <h2>添加剧本</h2>
        <form action="script" method="post">
            <input type="hidden" name="action" value="add">
            <div class="form-group">
                <label>剧本名称</label>
                <input type="text" name="name" required>
            </div>
            <div class="form-group">
                <label>类型</label>
                <select name="type">
                    <option value="推理">推理</option>
                    <option value="情感">情感</option>
                    <option value="恐怖">恐怖</option>
                    <option value="欢乐">欢乐</option>
                </select>
            </div>
            <div class="form-group">
                <label>所需人数</label>
                <input type="number" name="playerCount" min="2" max="12" required>
            </div>
            <div class="form-group">
                <label>难度(1-5)</label>
                <input type="number" name="difficulty" min="1" max="5" required>
            </div>
            <div class="form-group">
                <label>价格(元/人)</label>
                <input type="number" name="price" step="0.01" required>
            </div>
            <div class="form-group">
                <label>剧本简介</label>
                <textarea name="description" rows="4"></textarea>
            </div>
            <button type="submit" class="btn">提交</button>
            <a href="script?action=list" class="btn">返回</a>
        </form>
    </div>
</div>
</body>
</html>
