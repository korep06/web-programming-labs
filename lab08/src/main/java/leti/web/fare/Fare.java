package leti.web.fare;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Разбирает параметры поездки и рассчитывает ее стоимость.
 * Допустимое расстояние — от 0,1 до 500 км, длительность — от 0 до 180 мин.
 */
public final class Fare {
    private Fare() {
    }

    /**
     * Рассчитывает сумму по формуле «подача + километры × ставка + минуты × ставка».
     * @param distance расстояние с десятичной точкой или запятой
     * @param minutes целое количество минут
     * @param baseFee стоимость подачи
     * @param kmRate стоимость одного километра
     * @param minuteRate стоимость одной минуты
     * @return стоимость с двумя десятичными знаками
     * @throws IllegalArgumentException если ввод отсутствует или выходит за допустимый диапазон
     */
    public static BigDecimal quote(String distance, String minutes, BigDecimal baseFee,
                                   BigDecimal kmRate, BigDecimal minuteRate) {
        if (distance == null || minutes == null) {
            throw new IllegalArgumentException("Missing trip parameters");
        }
        String kmText = distance.trim().replace(',', '.');
        String minuteText = minutes.trim();
        if (!kmText.matches("[0-9]{1,3}([.][0-9]{1,2})?")
                || !minuteText.matches("[0-9]{1,3}")) {
            throw new IllegalArgumentException("Invalid number format");
        }
        BigDecimal km = new BigDecimal(kmText);
        int min = Integer.parseInt(minuteText);
        if (km.compareTo(new BigDecimal("0.1")) < 0
                || km.compareTo(new BigDecimal("500")) > 0 || min > 180) {
            throw new IllegalArgumentException("Value out of range");
        }
        return baseFee.add(km.multiply(kmRate))
                      .add(BigDecimal.valueOf(min).multiply(minuteRate))
                      .setScale(2, RoundingMode.HALF_UP);
    }
}
