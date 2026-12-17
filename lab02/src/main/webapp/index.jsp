<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!doctype html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Первый Maven Web-проект</title>
</head>
<body>
    <h1>Первый Maven Web-проект</h1>
    <p>Страница index.jsp из WAR lab02 обслуживается Apache Tomcat.</p>
    <p>Информация о сервере: <%= application.getServerInfo() %></p>
</body>
</html>
