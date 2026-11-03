<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.example.model.User" %>
<%@ page import="com.example.model.Session" %>
<%@ page import="java.util.List" %>
<%
    User user = (User) session.getAttribute("user");
    if (user == null) { response.sendRedirect("login.jsp"); return; }
    List<Session> list = (List<Session>) request.getAttribute("list");
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>可约场次</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<div class="nav">
    <div>
        <a href="index.jsp">首页</a>
        <a href="script?action=list">剧本库</a>
        <a href="session?action=list">可约场次</a>
        <a href="reservation?action=my">我的预约</a>
    </div>
    <div>
        <span style="color:#fff">你好，<%= user.getNickname() %></span>
        <a href="login?action=logout">退出</a>
    </div>
</div>
<div class="container">
    <div class="card">
        <h2>可预约场次</h2>
        <% if (request.getAttribute("error") != null) { %>
            <p class="error"><%= request.getAttribute("error") %></p>
        <% } %>
        <table>
            <tr>
                <th>剧本</th>
                <th>开场时间</th>
                <th>总人数</th>
                <th>已预约</th>
                <th>剩余</th>
                <th>操作</th>
            </tr>
            <% for (Session s : list) { %>
            <tr>
                <td><%= s.getScriptName() %></td>
                <td><%= s.getSessionTime() %></td>
                <td><%= s.getMaxPlayers() %></td>
                <td><%= s.getBookedCount() %></td>
                <td><%= s.getMaxPlayers() - s.getBookedCount() %></td>
                <td>
                    <form action="reservation" method="get" style="display:inline">
                        <input type="hidden" name="action" value="add">
                        <input type="hidden" name="sessionId" value="<%= s.getId() %>">
                        <select name="playerCount" style="width:60px">
                            <% for (int i = 1; i <= s.getMaxPlayers() - s.getBookedCount(); i++) { %>
                                <option value="<%= i %>"><%= i %></option>
                            <% } %>
                        </select>
                        <button type="submit" class="btn btn-success">预约</button>
                    </form>
                </td>
            </tr>
            <% } %>
        </table>
    </div>
</div>
</body>
</html>
