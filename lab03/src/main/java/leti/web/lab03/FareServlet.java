package leti.web.lab03;

import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import leti.web.fare.Fare;

/** Отвечает на GET-запросы с параметрами поездки. */
public class FareServlet extends HttpServlet {
    private BigDecimal baseFee;
    private BigDecimal kmRate;
    private BigDecimal minuteRate;

    /** Считывает три ставки из параметров инициализации в web.xml. */
    @Override
    public void init() {
        baseFee = new BigDecimal(getInitParameter("baseFee"));
        kmRate = new BigDecimal(getInitParameter("kmRate"));
        minuteRate = new BigDecimal(getInitParameter("minuteRate"));
    }

    /**
     * Возвращает HTML с расчетом или ответ 400 при ошибке ввода.
     * @param request запрос с параметрами distance и minutes
     * @param response ответ с типом text/html и кодировкой UTF-8
     * @throws IOException при ошибке вывода ответа
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String message;
        try {
            BigDecimal total = Fare.quote(request.getParameter("distance"),
                    request.getParameter("minutes"), baseFee, kmRate, minuteRate);
            message = "Стоимость поездки: " + total.toPlainString().replace('.', ',') + " руб.";
        } catch (IllegalArgumentException invalidInput) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            message = "Ошибка: расстояние 0,1–500 км, время — целое число от 0 до 180.";
        }
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.println("<!doctype html><html lang='ru'><meta charset='utf-8'>");
        out.println("<title>Результат расчета</title><link rel='stylesheet' href='style.css'>");
        out.println("<main><h1>Результат расчета</h1><p id='result'>" + message + "</p>");
        out.println("<p>Подача: " + baseFee + " руб.; километр: " + kmRate
                + " руб.; минута: " + minuteRate + " руб.</p>");
        out.println("<a href='./'>Вернуться к форме</a></main></html>");
    }
}
