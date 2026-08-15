package io.github.marcelogdomingues.combustiveis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import io.github.marcelogdomingues.combustiveis.model.District;
import io.github.marcelogdomingues.combustiveis.model.Station;
import io.github.marcelogdomingues.combustiveis.model.StationDetail;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DgegClientTest {

    private HttpServer server;
    private String baseUrl;
    private final Deque<int[]> statuses = new ArrayDeque<>();
    private final Deque<String> bodies = new ArrayDeque<>();
    private volatile String lastPath;
    private volatile String lastQuery;

    @BeforeEach
    void setUp() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", this::handle);
        server.start();
        baseUrl = "http://127.0.0.1:" + server.getAddress().getPort() + "/api/PrecoComb";
    }

    @AfterEach
    void tearDown() {
        server.stop(0);
    }

    private void handle(HttpExchange ex) throws IOException {
        lastPath = ex.getRequestURI().getPath();
        lastQuery = ex.getRequestURI().getQuery();
        int status = statuses.isEmpty() ? 200 : statuses.poll()[0];
        String body = bodies.isEmpty() ? "{}" : bodies.poll();
        byte[] out = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(status, out.length);
        ex.getResponseBody().write(out);
        ex.close();
    }

    private DgegClient client() {
        return DgegClient.builder().baseUrl(baseUrl).build();
    }

    @Test
    void searchesStationsAndBuildsQuery() {
        statuses.add(new int[] {200});
        bodies.add("{\"status\":true,\"mensagem\":\"sucesso\",\"token\":null,\"resultado\":"
                + "[{\"Id\":1,\"Nome\":\"PRIO Arroios\",\"Marca\":\"PRIO\",\"Combustivel\":\"Gasolina simples 95\","
                + "\"Preco\":\"1,889 \\u20ac\",\"Latitude\":38.7,\"Longitude\":-9.1}]}");

        List<Station> res = client().searchStations(
                new SearchStationsParams().fuelTypeIds(List.of(Prices.GASOLINA_95)).districtId(11).pageSize(10));

        assertEquals("/api/PrecoComb/PesquisarPostos", lastPath);
        assertTrue(lastQuery.contains("idsTiposComb=3201"));
        assertTrue(lastQuery.contains("idDistrito=11"));
        assertTrue(lastQuery.contains("qtdPorPagina=10"));
        assertEquals("PRIO", res.get(0).marca);
        assertEquals(1.889, Prices.parse(res.get(0).preco), 1e-9);
    }

    @Test
    void unwrapsEnvelopeForDistricts() {
        statuses.add(new int[] {200});
        bodies.add("{\"status\":true,\"mensagem\":\"sucesso\",\"token\":null,\"resultado\":[{\"Descritivo\":\"Lisboa\",\"Id\":11}]}");

        List<District> d = client().districts();
        assertEquals("Lisboa", d.get(0).descritivo);
        assertEquals(11, d.get(0).id);
    }

    @Test
    void fetchesStationDetail() {
        statuses.add(new int[] {200});
        bodies.add("{\"status\":true,\"mensagem\":\"sucesso\",\"token\":null,\"resultado\":"
                + "{\"Nome\":\"PRIO\",\"Marca\":\"PRIO\",\"TipoPosto\":\"Outro\","
                + "\"Morada\":{\"Latitude\":38.7,\"Longitude\":-9.1},"
                + "\"Combustiveis\":[{\"TipoCombustivel\":\"Gasolina simples 95\",\"Preco\":\"1,889 \\u20ac/litro\"}],"
                + "\"DataAtualizacao\":\"14-08-2026 00:20\"}}");

        StationDetail res = client().stationDetail(93198L);
        assertEquals("/api/PrecoComb/GetDadosPosto", lastPath);
        assertTrue(lastQuery.contains("id=93198"));
        assertEquals("Gasolina simples 95", res.combustiveis.get(0).tipoCombustivel);
        assertEquals(38.7, res.morada.latitude, 1e-9);
    }

    @Test
    void throwsWhenStatusFalse() {
        statuses.add(new int[] {200});
        bodies.add("{\"status\":false,\"mensagem\":\"par\\u00e2metros inv\\u00e1lidos\",\"token\":null,\"resultado\":null}");

        DgegException err = assertThrows(DgegException.class, () -> client().districts());
        assertEquals("parâmetros inválidos", err.getApiMessage());
    }

    @Test
    void throwsOnHttpError() {
        statuses.add(new int[] {500});
        bodies.add("nope");

        DgegException err = assertThrows(DgegException.class, () -> client().districts());
        assertEquals(500, err.getStatus());
    }
}
