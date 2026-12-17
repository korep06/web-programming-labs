package leti.web.lab04;

import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.ResourceBundle;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import leti.web.fare.Fare;

/** Формирует форму и результат расчета на русском или английском языке. */
public class LocalizedFareServlet extends HttpServlet {
    private BigDecimal baseFee;
    private BigDecimal kmRate;
    private BigDecimal minuteRate;

    /** Загружает параметры тарифа из web.xml. */
    @Override
    public void init() {
        baseFee = new BigDecimal(getInitParameter("baseFee"));
        kmRate = new BigDecimal(getInitParameter("kmRate"));
        minuteRate = new BigDecimal(getInitParameter("minuteRate"));
    }

    /**
     * Выбирает локаль по lang, загружает строки и при наличии данных выводит стоимость.
     * @param request запрос с параметрами lang, distance и minutes
     * @param response HTML-документ в UTF-8
     * @throws IOException при ошибке вывода ответа
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        boolean english = "en".equals(request.getParameter("lang"));
        Locale locale = english ? Locale.ENGLISH : Locale.forLanguageTag("ru");
        ResourceBundle bundle = ResourceBundle.getBundle("messages", locale);
        String language = locale.getLanguage();
        String distance = request.getParameter("distance");
        String minutes = request.getParameter("minutes");
        String message = "";
        if (distance != null || minutes != null) {
            try {
                BigDecimal total = Fare.quote(distance, minutes, baseFee, kmRate, minuteRate);
                NumberFormat format = NumberFormat.getNumberInstance(locale);
                format.setMinimumFractionDigits(2);
                format.setMaximumFractionDigits(2);
                message = bundle.getString("result") + " " + format.format(total)
                        + " " + bundle.getString("currency");
            } catch (IllegalArgumentException invalidInput) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                message = bundle.getString("error");
            }
        }
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.println("<!doctype html><html lang='" + language + "'><meta charset='utf-8'>");
        out.println("<title>" + bundle.getString("title") + "</title>");
        out.println("<link rel='stylesheet' href='style.css'><main>");
        out.println("<nav><a href='quote?lang=ru' lang='ru'>Русский</a> · "
                + "<a href='quote?lang=en' lang='en'>English</a></nav>");
        out.println("<h1>" + bundle.getString("title") + "</h1>");
        out.println("<form action='quote' method='get'>");
        out.println("<input type='hidden' name='lang' value='" + language + "'>");
        out.println("<label>" + bundle.getString("distance")
                + " <input name='distance' inputmode='decimal' required></label>");
        out.println("<label>" + bundle.getString("minutes")
                + " <input name='minutes' inputmode='numeric' required></label>");
        out.println("<button>" + bundle.getString("submit") + "</button></form>");
        out.println("<p id='result'>" + message + "</p></main></html>");
    }
}
