<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    // JSP получает снимок состояния из текущего запроса после forward.
    String color = (String) request.getAttribute("displayColor");
    String name = (String) request.getAttribute("displayName");
    String previous = (String) request.getAttribute("previousVisit");
    String current = (String) request.getAttribute("currentVisit");
    Integer count = (Integer) request.getAttribute("visitCount");
    String title = java.util.Map.of("blue", "Голубой", "green", "Зеленый",
                                   "peach", "Персиковый").get(color);
%>
<!doctype html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Данные Cookie и сессии</title>
    <link rel="stylesheet" href="style.css">
</head>
<body class="<%= color %>">
<main>
    <h1>Данные Cookie и сессии</h1>
    <dl>
        <dt>Имя</dt><dd id="name"><%= name %></dd>
        <dt>Цвет</dt><dd id="color"><%= title %></dd>
        <dt>Обращений в этой сессии</dt><dd id="count"><%= count %></dd>
        <dt>Последнее обращение</dt><dd id="current"><%= current %></dd>
        <dt>Предыдущее обращение</dt>
        <dd id="previous"><%= previous == null ? "Первый запрос" : previous %></dd>
    </dl>
    <p><a href="./">Изменить имя и цвет</a></p>
</main>
</body>
</html>
