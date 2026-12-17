package leti.web.lab08.client;

import com.google.gwt.core.client.EntryPoint;
import com.google.gwt.core.client.GWT;
import com.google.gwt.user.client.rpc.AsyncCallback;
import com.google.gwt.user.client.ui.Button;
import com.google.gwt.user.client.ui.HTML;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.RootPanel;
import com.google.gwt.user.client.ui.TextBox;

/** Создает форму GWT и вызывает RPC-сервис после нажатия кнопки. */
public final class TaxiEntryPoint implements EntryPoint {
    private final FareServiceAsync service = GWT.create(FareService.class);

    /** Строит форму и подключает асинхронный обработчик расчета. */
    @Override
    public void onModuleLoad() {
        RootPanel root = RootPanel.get("app");
        root.add(new HTML("<h1>Стоимость поездки на такси</h1>"
                + "<p>Укажите расстояние от 0,1 до 500 км и время от 0 до 180 минут.</p>"));
        TextBox distance = new TextBox();
        distance.getElement().setId("distance");
        TextBox minutes = new TextBox();
        minutes.getElement().setId("minutes");
        root.add(new HTML("<label for='distance'>Расстояние, км</label>"));
        root.add(distance);
        root.add(new HTML("<label for='minutes'>Время, мин</label>"));
        root.add(minutes);
        Label result = new Label();
        result.getElement().setId("result");
        Button calculate = new Button("Рассчитать");
        calculate.addClickHandler(event -> {
            calculate.setEnabled(false);
            result.setText("Выполняется расчет…");
            service.quote(distance.getText(), minutes.getText(), new AsyncCallback<String>() {
                @Override
                public void onSuccess(String reply) {
                    result.setText(reply);
                    calculate.setEnabled(true);
                }

                @Override
                public void onFailure(Throwable failure) {
                    result.setText("Не удалось получить ответ от сервера.");
                    calculate.setEnabled(true);
                }
            });
        });
        root.add(new HTML("<p></p>"));
        root.add(calculate);
        root.add(result);
    }
}
