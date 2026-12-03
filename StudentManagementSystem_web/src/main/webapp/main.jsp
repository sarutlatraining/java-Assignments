<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
    import="java.util.List,java.util.Collections,com.src.model.Student,com.src.service.StudentServiceImpl,com.src.exception.StudentException,com.src.util.HtmlUtil"%>
<%
    String message = (String) session.getAttribute("message");
    String error = (String) session.getAttribute("error");
    session.removeAttribute("message");
    session.removeAttribute("error");

    List<Student> stds = Collections.emptyList();
    try {
        stds = new StudentServiceImpl().display();
    } catch (StudentException e) {
        error = e.getMessage();
    }

    double classAverage = 0;
    for (Student s : stds) {
        classAverage += s.getStdpercentage();
    }
    if (!stds.isEmpty()) {
        classAverage = classAverage / stds.size();
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Students | Student Management System</title>
<link rel="stylesheet" href="css/style.css">
<script src="js/validation.js" defer></script>
</head>
<body>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<main class="container">
  <% if (message != null) { %>
    <div class="alert success"><%= HtmlUtil.escape(message) %></div>
  <% } %>
  <% if (error != null) { %>
    <div class="alert error"><%= HtmlUtil.escape(error) %></div>
  <% } %>

  <div class="toolbar">
    <h1>Students</h1>
    <div class="toolbar-actions">
      <input type="search" id="search" placeholder="Search by name, email or ID" oninput="filterTable(this.value)">
      <a class="btn" href="register.jsp">+ Add Student</a>
    </div>
  </div>

  <div class="stats">
    <div class="stat"><span class="stat-value"><%= stds.size() %></span><span class="stat-label">Total students</span></div>
    <div class="stat"><span class="stat-value"><%= String.format("%.2f", classAverage) %>%</span><span class="stat-label">Class average</span></div>
  </div>

  <% if (stds.isEmpty()) { %>
    <p class="empty">No students yet. <a href="register.jsp">Add the first student</a>.</p>
  <% } else { %>
  <div class="table-wrap">
    <table id="students">
      <thead>
        <tr>
          <th>ID</th>
          <th>Name</th>
          <th>Mobile No</th>
          <th>Email ID</th>
          <th class="num">M1</th>
          <th class="num">M2</th>
          <th class="num">M3</th>
          <th class="num">Total</th>
          <th class="num">Percentage</th>
          <th>Grade</th>
          <th>Actions</th>
        </tr>
      </thead>
      <tbody>
      <% for (Student s : stds) { %>
        <tr>
          <td><%= s.getStdid() %></td>
          <td><%= HtmlUtil.escape(s.getStdname()) %></td>
          <td><%= s.getStdmobileno() %></td>
          <td><%= HtmlUtil.escape(s.getStdemailid()) %></td>
          <td class="num"><%= s.getStdm1marks() %></td>
          <td class="num"><%= s.getStdm2marks() %></td>
          <td class="num"><%= s.getStdm3marks() %></td>
          <td class="num"><%= s.getStdsecuredmarks() %> / <%= Student.getStdtotalmarks() %></td>
          <td class="num"><%= String.format("%.2f", s.getStdpercentage()) %>%</td>
          <td><span class="grade grade-<%= s.getStdgrade() %>"><%= s.getStdgrade() %></span></td>
          <td class="row-actions">
            <a class="btn small secondary" href="updatestudent.jsp?id=<%= s.getStdid() %>">Edit</a>
            <form method="post" action="deletestudent" class="inline"
                  data-name="<%= HtmlUtil.escape(s.getStdname()) %>" onsubmit="return confirmDelete(this);">
              <input type="hidden" name="id" value="<%= s.getStdid() %>">
              <button type="submit" class="btn small danger">Delete</button>
            </form>
          </td>
        </tr>
      <% } %>
      </tbody>
    </table>
  </div>
  <p id="no-match" class="empty" hidden>No students match your search.</p>
  <% } %>
</main>
</body>
</html>
