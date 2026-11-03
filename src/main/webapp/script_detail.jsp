<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.example.model.User" %>
<%@ page import="com.example.model.Script" %>
<%@ page import="com.example.model.Review" %>
<%@ page import="java.util.List" %>
<%
    User user = (User) session.getAttribute("user");
    if (user == null) { response.sendRedirect("login.jsp"); return; }
    Script s = (Script) request.getAttribute("script");
    List<Review> reviews = (List<Review>) request.getAttribute("reviews");
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title><%= s.getName() %> - 剧本详情</title>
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
        <h2><%= s.getName() %></h2>
        <p>
            <span class="tag tag-blue"><%= s.getType() %></span>
            <span class="tag tag-green"><%= s.getPlayerCount() %>人</span>
            <span class="tag tag-orange">难度<%= s.getDifficulty() %>/5</span>
        </p>
        <p style="margin:15px 0;line-height:1.8"><%= s.getDescription() %></p>
        <p style="color:#e74c3c;font-size:20px;font-weight:bold">¥<%= s.getPrice() %>/人</p>
        <a href="session?action=list" class="btn btn-success">去预约场次</a>
    </div>

    <div class="card">
        <h2>玩家评价</h2>
        <% if (reviews != null && !reviews.isEmpty()) { %>
            <% for (Review r : reviews) { %>
            <div style="border-bottom:1px solid #eee;padding:10px 0">
                <p><strong><%= r.getUsername() %></strong>
                    <span class="score">
                        <% for (int i = 0; i < r.getScore(); i++) { %>★<% } %>
                    </span>
                </p>
                <p style="color:#666;margin:5px 0"><%= r.getContent() %></p>
                <p style="color:#999;font-size:12px"><%= r.getCreateTime() %></p>
            </div>
            <% } %>
        <% } else { %>
            <p style="color:#999">暂无评价</p>
        <% } %>

        <h3 style="margin-top:20px">发表评价</h3>
        <form action="review" method="get">
            <input type="hidden" name="action" value="add">
            <input type="hidden" name="scriptId" value="<%= s.getId() %>">
            <div class="form-group">
                <label>评分</label>
                <select name="score">
                    <option value="5">★★★★★ 非常好</option>
                    <option value="4">★★★★ 很好</option>
                    <option value="3">★★★ 一般</option>
                    <option value="2">★★ 较差</option>
                    <option value="1">★ 很差</option>
                </select>
            </div>
            <div class="form-group">
                <label>评价内容</label>
                <textarea name="content" rows="3" required></textarea>
            </div>
            <button type="submit" class="btn">提交评价</button>
        </form>
    </div>
</div>
</body>
</html>
