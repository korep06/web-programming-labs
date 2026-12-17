<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.math.BigDecimal, leti.web.fare.Fare" %>
<%
    BigDecimal total = null;
    if ("POST".equals(request.getMethod())) {
        request.setCharacterEncoding("UTF-8");
        try {
            total = Fare.quote(request.getParameter("distance"), request.getParameter("minutes"),
                    new BigDecimal("150"), new BigDecimal("35"), new BigDecimal("8"));
        } catch (IllegalArgumentException invalidInput) {
            response.setStatus(400);
            request.getRequestDispatcher("/WEB-INF/invalid.jsp").forward(request, response);
            return;
        }
    }
%>
<!doctype html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Расчет стоимости поездки</title>
    <link rel="stylesheet" href="style.css">
</head>
<body>
<main>
    <h1>Стоимость поездки на такси</h1>
    <p>Укажите расстояние от 0,1 до 500 км и время от 0 до 180 минут.</p>
    <form method="post" action="./">
    <label>Расстояние, км <input name="distance" inputmode="decimal" required></label>
    <label>Время, мин <input name="minutes" inputmode="numeric" required></label>
        <button type="submit">Рассчитать</button>
    </form>
    <% if (total != null) { %>
        <p id="result">Стоимость поездки: <%= total.toPlainString().replace('.', ',') %> руб.</p>
    <% } %>
</main>
</body>
</html>
