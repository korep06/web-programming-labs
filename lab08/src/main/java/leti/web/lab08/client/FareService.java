package leti.web.lab08.client;

import com.google.gwt.user.client.rpc.RemoteService;
import com.google.gwt.user.client.rpc.RemoteServiceRelativePath;

/** Синхронный контракт удаленного расчета. */
@RemoteServiceRelativePath("fare")
public interface FareService extends RemoteService {
    /**
     * Возвращает результат расчета для отображения в браузере.
     * @param distance расстояние, км
     * @param minutes длительность, мин
     * @return отформатированная сумма или сообщение об ошибке ввода
     */
    String quote(String distance, String minutes);
}
