<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.example.model.User" %>
<%@ page import="com.example.model.Review" %>
<%@ page import="java.util.List" %>
<%
    User user = (User) session.getAttribute("user");
    if (user == null || user.getRole() != 1) { response.sendRedirect("login.jsp"); return; }
    List<Review> list = (List<Review>) request.getAttribute("list");
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>评价管理</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<div class="nav">
    <div>
        <a href="index.jsp">首页</a>
        <a href="script?action=list">剧本库</a>
        <a href="session?action=all">场次管理</a>
        <a href="reservation?action=all">预约管理</a>
        <a href="review?action=all">评价管理</a>
    </div>
    <div>
        <span style="color:#fff">你好，<%= user.getNickname() %></span>
        <a href="login?action=logout">退出</a>
    </div>
</div>
<div class="container">
    <div class="card">
        <h2>评价管理</h2>
        <table>
            <tr>
                <th>用户</th>
                <th>剧本</th>
                <th>评分</th>
                <th>评价内容</th>
                <th>时间</th>
            </tr>
            <% for (Review r : list) { %>
            <tr>
                <td><%= r.getUsername() %></td>
                <td><%= r.getScriptName() %></td>
                <td>
                    <span class="score">
                        <% for (int i = 0; i < r.getScore(); i++) { %>★<% } %>
                    </span>
                </td>
                <td><%= r.getContent() %></td>
                <td><%= r.getCreateTime() %></td>
            </tr>
            <% } %>
        </table>
    </div>
</div>
</body>
</html>
