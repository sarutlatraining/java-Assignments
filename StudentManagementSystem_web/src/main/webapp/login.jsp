<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
    import="com.src.util.HtmlUtil"%>
<%
    if (session.getAttribute("user") != null) {
        response.sendRedirect("main.jsp");
        return;
    }
    String error = (String) request.getAttribute("error");
    boolean loggedOut = "1".equals(request.getParameter("logout"));
%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Login | Student Management System</title>
<link rel="stylesheet" href="css/style.css">
</head>
<body class="center-page">
<main class="card narrow">
  <h1>Student Management System</h1>
  <h2>Login</h2>

  <% if (error != null) { %>
    <div class="alert error"><%= HtmlUtil.escape(error) %></div>
  <% } %>
  <% if (loggedOut) { %>
    <div class="alert success">You have been logged out.</div>
  <% } %>

  <form method="post" action="login" class="form" autocomplete="off">
    <label for="uname">Username</label>
    <input type="text" id="uname" name="uname" value="<%= HtmlUtil.escape(request.getParameter("uname")) %>" required autofocus>

    <label for="pwd">Password</label>
    <input type="password" id="pwd" name="pwd" required>

    <div class="actions">
      <button type="reset" class="btn secondary">Clear</button>
      <button type="submit" class="btn">Login</button>
    </div>
  </form>
</main>
</body>
</html>
