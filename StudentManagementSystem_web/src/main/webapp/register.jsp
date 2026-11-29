<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
    import="com.src.util.HtmlUtil"%>
<%
    request.setAttribute("formAction", "addstudent");
    request.setAttribute("submitLabel", "Add Student");
    request.setAttribute("idReadOnly", Boolean.FALSE);
    request.setAttribute("vId", HtmlUtil.escape(request.getParameter("stdid")));
    request.setAttribute("vName", HtmlUtil.escape(request.getParameter("stdname")));
    request.setAttribute("vMob", HtmlUtil.escape(request.getParameter("stdmob")));
    request.setAttribute("vEmail", HtmlUtil.escape(request.getParameter("stdemailid")));
    request.setAttribute("vM1", HtmlUtil.escape(request.getParameter("stdm1marks")));
    request.setAttribute("vM2", HtmlUtil.escape(request.getParameter("stdm2marks")));
    request.setAttribute("vM3", HtmlUtil.escape(request.getParameter("stdm3marks")));
%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Add Student | Student Management System</title>
<link rel="stylesheet" href="css/style.css">
<script src="js/validation.js" defer></script>
</head>
<body>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<main class="container">
  <div class="card">
    <h1>Student Registration</h1>
    <%@ include file="/WEB-INF/jspf/student-form.jspf" %>
  </div>
</main>
</body>
</html>
