package leti.web.lab08.client;

import com.google.gwt.user.client.rpc.AsyncCallback;

/** Клиентское представление контракта FareService. */
public interface FareServiceAsync {
    /**
     * Передает параметры на сервер и сообщает о завершении через callback.
     * @param distance расстояние, км
     * @param minutes длительность, мин
     * @param callback получатель результата или исключения
     */
    void quote(String distance, String minutes, AsyncCallback<String> callback);
}
