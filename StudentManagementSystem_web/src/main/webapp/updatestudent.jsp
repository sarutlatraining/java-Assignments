<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
    import="com.src.model.Student,com.src.service.StudentServiceImpl,com.src.exception.StudentException,com.src.util.HtmlUtil"%>
<%
    request.setAttribute("formAction", "updatestudent");
    request.setAttribute("submitLabel", "Update Student");
    request.setAttribute("idReadOnly", Boolean.TRUE);

    if (request.getAttribute("error") != null) {
        request.setAttribute("vId", HtmlUtil.escape(request.getParameter("stdid")));
        request.setAttribute("vName", HtmlUtil.escape(request.getParameter("stdname")));
        request.setAttribute("vMob", HtmlUtil.escape(request.getParameter("stdmob")));
        request.setAttribute("vEmail", HtmlUtil.escape(request.getParameter("stdemailid")));
        request.setAttribute("vM1", HtmlUtil.escape(request.getParameter("stdm1marks")));
        request.setAttribute("vM2", HtmlUtil.escape(request.getParameter("stdm2marks")));
        request.setAttribute("vM3", HtmlUtil.escape(request.getParameter("stdm3marks")));
    } else {
        Student s;
        try {
            s = new StudentServiceImpl().display(Integer.parseInt(request.getParameter("id")));
        } catch (NumberFormatException e) {
            s = null;
        } catch (StudentException e) {
            session.setAttribute("error", e.getMessage());
            response.sendRedirect("main.jsp");
            return;
        }
        if (s == null) {
            session.setAttribute("error", "Student not found.");
            response.sendRedirect("main.jsp");
            return;
        }
        request.setAttribute("vId", String.valueOf(s.getStdid()));
        request.setAttribute("vName", HtmlUtil.escape(s.getStdname()));
        request.setAttribute("vMob", String.valueOf(s.getStdmobileno()));
        request.setAttribute("vEmail", HtmlUtil.escape(s.getStdemailid()));
        request.setAttribute("vM1", String.valueOf(s.getStdm1marks()));
        request.setAttribute("vM2", String.valueOf(s.getStdm2marks()));
        request.setAttribute("vM3", String.valueOf(s.getStdm3marks()));
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Update Student | Student Management System</title>
<link rel="stylesheet" href="css/style.css">
<script src="js/validation.js" defer></script>
</head>
<body>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<main class="container">
  <div class="card">
    <h1>Update Student</h1>
    <%@ include file="/WEB-INF/jspf/student-form.jspf" %>
  </div>
</main>
</body>
</html>
