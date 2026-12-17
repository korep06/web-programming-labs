package leti.web.lab08.server;

import java.math.BigDecimal;
import com.google.gwt.user.server.rpc.RemoteServiceServlet;
import leti.web.fare.Fare;
import leti.web.lab08.client.FareService;

/** Серверный обработчик GWT RPC, использующий правила расчета из лабораторной № 3. */
public final class FareServiceImpl extends RemoteServiceServlet implements FareService {
    private BigDecimal baseFee;
    private BigDecimal kmRate;
    private BigDecimal minuteRate;

    /** Считывает параметры тарифа из дескриптора приложения. */
    @Override
    public void init() {
        baseFee = new BigDecimal(getInitParameter("baseFee"));
        kmRate = new BigDecimal(getInitParameter("kmRate"));
        minuteRate = new BigDecimal(getInitParameter("minuteRate"));
    }

    /**
     * Проверяет параметры на сервере и оформляет ответ для виджета.
     * @param distance расстояние, км
     * @param minutes длительность, мин
     * @return сумма или текст ошибки ввода
     */
    @Override
    public String quote(String distance, String minutes) {
        try {
            BigDecimal total = Fare.quote(distance, minutes, baseFee, kmRate, minuteRate);
            return "Стоимость поездки: " + total.toPlainString().replace('.', ',') + " руб.";
        } catch (IllegalArgumentException invalidInput) {
            return "Ошибка: расстояние 0,1–500 км, время — целое число от 0 до 180.";
        }
    }
}
