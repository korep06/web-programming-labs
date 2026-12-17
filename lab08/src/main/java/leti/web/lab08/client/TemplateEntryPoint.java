package leti.web.lab08.client;

import com.google.gwt.core.client.EntryPoint;
import com.google.gwt.user.client.ui.Button;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.RootPanel;

/** Стартовый модуль для проверки загрузки JavaScript, созданного GWT. */
public final class TemplateEntryPoint implements EntryPoint {
    /** Добавляет кнопку и меняет текст при нажатии. */
    @Override
    public void onModuleLoad() {
        RootPanel root = RootPanel.get("app");
        Label status = new Label("Шаблон GWT загружен.");
        Button button = new Button("Нажать");
        button.addClickHandler(event -> status.setText("Кнопка GWT сработала."));
        root.add(status);
        root.add(button);
    }
}
