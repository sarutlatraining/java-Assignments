<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true"%>
<%
    Object code = request.getAttribute("jakarta.servlet.error.status_code");
    boolean notFound = code != null && "404".equals(code.toString());
%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Error | Student Management System</title>
<link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body class="center-page">
<main class="card narrow text-center">
  <h1><%= notFound ? "Page not found" : "Something went wrong" %></h1>
  <p class="muted"><%= notFound
      ? "The page you asked for does not exist."
      : "The request could not be completed. Please go back and try again." %></p>
  <a class="btn" href="<%= request.getContextPath() %>/main.jsp">Back to students</a>
</main>
</body>
</html>
