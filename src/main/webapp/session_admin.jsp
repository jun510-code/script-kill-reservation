<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.example.model.User" %>
<%@ page import="com.example.model.Session" %>
<%@ page import="java.util.List" %>
<%
    User user = (User) session.getAttribute("user");
    if (user == null || user.getRole() != 1) { response.sendRedirect("login.jsp"); return; }
    List<Session> list = (List<Session>) request.getAttribute("list");
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>场次管理</title>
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
        <h2>场次管理 <a href="session?action=add" class="btn btn-success" style="float:right">添加场次</a></h2>
        <table>
            <tr>
                <th>剧本</th>
                <th>开场时间</th>
                <th>总人数</th>
                <th>已预约</th>
                <th>状态</th>
            </tr>
            <% for (Session s : list) { %>
            <tr>
                <td><%= s.getScriptName() %></td>
                <td><%= s.getSessionTime() %></td>
                <td><%= s.getMaxPlayers() %></td>
                <td><%= s.getBookedCount() %></td>
                <td>
                    <% if (s.getStatus() == 1) { %>
                        <span class="tag tag-green">可预约</span>
                    <% } else if (s.getStatus() == 2) { %>
                        <span class="tag tag-red">已满</span>
                    <% } else { %>
                        <span class="tag tag-blue">已结束</span>
                    <% } %>
                </td>
            </tr>
            <% } %>
        </table>
    </div>
</div>
</body>
</html>
