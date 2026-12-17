package leti.web.lab03;

import java.io.PrintWriter;
import java.io.StringWriter;
import javax.servlet.ServletConfig;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FareServletTest {
    private FareServlet servlet;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private StringWriter body;

    @BeforeEach
    void setUp() throws Exception {
        ServletConfig config = mock(ServletConfig.class);
        when(config.getInitParameter("baseFee")).thenReturn("150");
        when(config.getInitParameter("kmRate")).thenReturn("35");
        when(config.getInitParameter("minuteRate")).thenReturn("8");
        servlet = new FareServlet();
        servlet.init(config);

        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        body = new StringWriter();
        when(response.getWriter()).thenReturn(new PrintWriter(body));
    }

    @ParameterizedTest
    @CsvSource({"12.5,18,'731,50'", "'3,2',0,'262,00'", "0.1,0,'153,50'",
                "500,180,'19090,00'"})
    void returnsFareForValidInput(String km, String minutes, String expected)
            throws Exception {
        when(request.getParameter("distance")).thenReturn(km);
        when(request.getParameter("minutes")).thenReturn(minutes);

        servlet.doGet(request, response);

        assertTrue(body.toString().contains(expected + " руб."));
        verify(response).setContentType("text/html;charset=UTF-8");
        verify(response, never()).setStatus(HttpServletResponse.SC_BAD_REQUEST);
    }

    @ParameterizedTest
    @CsvSource({"'',20", "abc,20", "0,20", "501,20", "5,-1", "5,181", "5,2.5"})
    void returnsBadRequestForInvalidInput(String km, String minutes) throws Exception {
        when(request.getParameter("distance")).thenReturn(km);
        when(request.getParameter("minutes")).thenReturn(minutes);

        servlet.doGet(request, response);

        verify(response).setStatus(HttpServletResponse.SC_BAD_REQUEST);
        assertTrue(body.toString().contains("Ошибка:"));
    }

    @Test
    void returnsBadRequestWhenParametersAreMissing() throws Exception {
        servlet.doGet(request, response);

        verify(response).setStatus(HttpServletResponse.SC_BAD_REQUEST);
        assertTrue(body.toString().contains("Ошибка:"));
    }
}
