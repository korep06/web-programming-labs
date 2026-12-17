<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.net.URLDecoder, java.net.URLEncoder, java.nio.charset.StandardCharsets" %>
<%@ page import="java.time.ZonedDateTime, java.time.format.DateTimeFormatter, java.util.Set" %>
<%!
    private static final Set<String> COLORS = Set.of("blue", "green", "peach");

    private static boolean validName(String value) {
        return value != null && value.matches("[\\p{L}\\p{M} -]{1,40}") && !value.isBlank();
    }
%>
<%
    request.setCharacterEncoding("UTF-8");
    String name = "";
    String color = "blue";
    // Параметры прошлого обращения приходят в заголовке Cookie.
    Cookie[] cookies = request.getCookies();
    if (cookies != null) {
        for (Cookie cookie : cookies) {
            if ("lab07_name".equals(cookie.getName())) {
                try {
                    String decoded = URLDecoder.decode(cookie.getValue(), StandardCharsets.UTF_8);
                    if (validName(decoded)) {
                        name = decoded;
                    }
                } catch (IllegalArgumentException ignored) {
                    // Поврежденное значение не заполняет поле.
                }
            }
            if ("lab07_color".equals(cookie.getName()) && COLORS.contains(cookie.getValue())) {
                color = cookie.getValue();
            }
        }
    }

    String error = "";
    if ("POST".equals(request.getMethod())) {
        String submittedName = request.getParameter("name");
        String submittedColor = request.getParameter("color");
        if (validName(submittedName) && submittedColor != null && COLORS.contains(submittedColor)) {
            name = submittedName.strip();
            color = submittedColor;
            // Новые значения браузер получит через Set-Cookie этого ответа.
            Cookie nameCookie = new Cookie("lab07_name",
                    URLEncoder.encode(name, StandardCharsets.UTF_8));
            Cookie colorCookie = new Cookie("lab07_color", color);
            for (Cookie cookie : new Cookie[] {nameCookie, colorCookie}) {
                cookie.setPath(request.getContextPath());
                cookie.setMaxAge(7 * 24 * 60 * 60);
                cookie.setHttpOnly(true);
                response.addCookie(cookie);
            }
            String now = ZonedDateTime.now().format(
                    DateTimeFormatter.ofPattern("dd.MM.uuuu HH:mm:ss z"));
            synchronized (session) {
                Integer count = (Integer) session.getAttribute("count");
                // Сохраняем прежнее время для текущего показа и обновляем сессию.
                request.setAttribute("previousVisit", session.getAttribute("lastVisit"));
                session.setAttribute("lastVisit", now);
                int currentCount = count == null ? 1 : count + 1;
                session.setAttribute("count", currentCount);
                request.setAttribute("visitCount", currentCount);
            }
            request.setAttribute("currentVisit", now);
            // Cookie из ответа еще не вернулись с запросом; передаем значения напрямую.
            request.setAttribute("displayName", name);
            request.setAttribute("displayColor", color);
            request.getRequestDispatcher("/WEB-INF/result.jsp").forward(request, response);
            return;
        }
        response.setStatus(400);
        error = "Допустимы буквы, пробел и дефис. Выберите один из доступных цветов.";
    }
%>
<!doctype html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Имя и цвет страницы</title>
    <link rel="stylesheet" href="style.css">
</head>
<body>
<main>
    <h1>Имя и цвет страницы</h1>
    <% if (!error.isEmpty()) { %><p role="alert"><%= error %></p><% } %>
    <form method="post" action="./">
        <label>Имя <input name="name" maxlength="40" value="<%= name %>" required></label>
        <label>Цвет
            <select name="color">
                <option value="blue" <%= "blue".equals(color) ? "selected" : "" %>>Голубой</option>
                <option value="green" <%= "green".equals(color) ? "selected" : "" %>>Зеленый</option>
                <option value="peach" <%= "peach".equals(color) ? "selected" : "" %>>Персиковый</option>
            </select>
        </label>
        <button type="submit">Сохранить</button>
    </form>
</main>
</body>
</html>
