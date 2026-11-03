<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.example.model.User" %>
<%@ page import="com.example.model.Script" %>
<%@ page import="java.util.List" %>
<%
    User user = (User) session.getAttribute("user");
    if (user == null || user.getRole() != 1) { response.sendRedirect("login.jsp"); return; }
    List<Script> scripts = (List<Script>) request.getAttribute("scripts");
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>添加场次</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<div class="nav">
    <div>
        <a href="index.jsp">首页</a>
        <a href="script?action=list">剧本库</a>
        <a href="session?action=all">场次管理</a>
    </div>
    <div>
        <span style="color:#fff">你好，<%= user.getNickname() %></span>
        <a href="login?action=logout">退出</a>
    </div>
</div>
<div class="container">
    <div class="card">
        <h2>添加场次</h2>
        <form action="session" method="post">
            <input type="hidden" name="action" value="add">
            <div class="form-group">
                <label>选择剧本</label>
                <select name="scriptId" required>
                    <% for (Script s : scripts) { %>
                        <option value="<%= s.getId() %>"><%= s.getName() %></option>
                    <% } %>
                </select>
            </div>
            <div class="form-group">
                <label>开场时间</label>
                <input type="datetime-local" name="sessionTime" required>
            </div>
            <div class="form-group">
                <label>最大人数</label>
                <input type="number" name="maxPlayers" min="2" max="12" required>
            </div>
            <button type="submit" class="btn">提交</button>
            <a href="session?action=all" class="btn">返回</a>
        </form>
    </div>
</div>
</body>
</html>
