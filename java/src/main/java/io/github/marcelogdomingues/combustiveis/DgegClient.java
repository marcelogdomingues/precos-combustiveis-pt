package io.github.marcelogdomingues.combustiveis;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.marcelogdomingues.combustiveis.model.Brand;
import io.github.marcelogdomingues.combustiveis.model.District;
import io.github.marcelogdomingues.combustiveis.model.Envelope;
import io.github.marcelogdomingues.combustiveis.model.FuelType;
import io.github.marcelogdomingues.combustiveis.model.Municipality;
import io.github.marcelogdomingues.combustiveis.model.Station;
import io.github.marcelogdomingues.combustiveis.model.StationDetail;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;
import java.util.stream.Collectors;

/**
 * Client for the DGEG "Preços dos Combustíveis" API (official Portuguese fuel prices).
 *
 * <p>Unofficial and community-maintained — not affiliated with DGEG. The API is free
 * and public; commercial use is prohibited by DGEG's terms.
 *
 * <pre>{@code
 * DgegClient dgeg = DgegClient.builder().build();
 * List<Station> stations = dgeg.searchStations(
 *     new SearchStationsParams().fuelTypeIds(List.of(Prices.GASOLINA_95)).districtId(11));
 * }</pre>
 */
public final class DgegClient {

    /** Default base URL of the DGEG fuel-prices API. */
    public static final String DEFAULT_BASE_URL = "https://precoscombustiveis.dgeg.gov.pt/api/PrecoComb";

    private final String baseUrl;
    private final Duration timeout;
    private final HttpClient http;
    private final ObjectMapper mapper;

    private DgegClient(Builder b) {
        this.baseUrl = stripTrailingSlashes(b.baseUrl != null ? b.baseUrl : DEFAULT_BASE_URL);
        this.timeout = b.timeout != null ? b.timeout : Duration.ofSeconds(15);
        this.http = b.http != null ? b.http
                : HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
        this.mapper = new ObjectMapper()
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public static Builder builder() {
        return new Builder();
    }

    /** Search fuel stations (one row per fuel at each station). */
    public List<Station> searchStations(SearchStationsParams params) {
        Map<String, String> q = new LinkedHashMap<>();
        q.put("qtdPorPagina", String.valueOf(params.pageSize));
        q.put("pagina", String.valueOf(params.page));
        if (params.fuelTypeIds != null && !params.fuelTypeIds.isEmpty()) {
            q.put("idsTiposComb", join(params.fuelTypeIds));
        }
        if (params.districtId != null) {
            q.put("idDistrito", String.valueOf(params.districtId));
        }
        if (params.municipalityIds != null && !params.municipalityIds.isEmpty()) {
            q.put("idsMunicipios", join(params.municipalityIds));
        }
        return get("/PesquisarPostos", q, listOf(Station.class));
    }

    /** Fetch the full detail of one station (schedule, services, coordinates). */
    public StationDetail stationDetail(long id) {
        return get("/GetDadosPosto", Map.of("id", String.valueOf(id)), type(StationDetail.class));
    }

    /** List continental districts. */
    public List<District> districts() {
        return get("/GetDistritos", Map.of(), listOf(District.class));
    }

    /** List the municipalities of a district. */
    public List<Municipality> municipalities(int districtId) {
        return get("/GetMunicipios", Map.of("idDistrito", String.valueOf(districtId)), listOf(Municipality.class));
    }

    /** List fuel types (with their ids). */
    public List<FuelType> fuelTypes() {
        return get("/GetTiposCombustiveis", Map.of(), listOf(FuelType.class));
    }

    /** List brands. */
    public List<Brand> brands() {
        return get("/GetMarcas", Map.of(), listOf(Brand.class));
    }

    /** Perform a raw GET, unwrap the DGEG envelope and return {@code resultado}. */
    public <T> T get(String path, Map<String, String> query, JavaType resultadoType) {
        URI uri = URI.create(baseUrl + (path.startsWith("/") ? path : "/" + path) + queryString(query));

        HttpRequest request = HttpRequest.newBuilder(uri)
                .timeout(timeout)
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .GET()
                .build();

        HttpResponse<String> response;
        try {
            response = http.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (Exception e) {
            throw new DgegException("DGEG request failed: GET " + path, 0, null, e.getMessage());
        }

        int status = response.statusCode();
        String body = response.body();
        if (status < 200 || status >= 300) {
            throw new DgegException("DGEG request failed: GET " + path + " -> " + status, status, null, body);
        }

        JavaType envelopeType = mapper.getTypeFactory().constructParametricType(Envelope.class, resultadoType);
        Envelope<T> envelope;
        try {
            envelope = mapper.readValue(body, envelopeType);
        } catch (Exception e) {
            throw new DgegException("Failed to parse DGEG response", 0, null, body);
        }
        if (!envelope.status) {
            throw new DgegException("DGEG API error: " + envelope.mensagem, 0, envelope.mensagem, body);
        }
        return envelope.resultado;
    }

    private static String join(List<Integer> ids) {
        return ids.stream().map(String::valueOf).collect(Collectors.joining(","));
    }

    private static String queryString(Map<String, String> query) {
        if (query == null || query.isEmpty()) {
            return "";
        }
        StringJoiner sj = new StringJoiner("&", "?", "");
        for (Map.Entry<String, String> e : query.entrySet()) {
            sj.add(enc(e.getKey()) + "=" + enc(e.getValue()));
        }
        return sj.toString();
    }

    private JavaType type(Class<?> clazz) {
        return mapper.getTypeFactory().constructType(clazz);
    }

    private JavaType listOf(Class<?> element) {
        return mapper.getTypeFactory().constructCollectionType(List.class, element);
    }

    private static String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    private static String stripTrailingSlashes(String s) {
        int end = s.length();
        while (end > 0 && s.charAt(end - 1) == '/') {
            end--;
        }
        return s.substring(0, end);
    }

    /** Builder for {@link DgegClient}. */
    public static final class Builder {
        private String baseUrl;
        private Duration timeout;
        private HttpClient http;

        public Builder baseUrl(String url) { this.baseUrl = url; return this; }
        public Builder timeout(Duration t) { this.timeout = t; return this; }
        public Builder httpClient(HttpClient c) { this.http = c; return this; }

        public DgegClient build() {
            return new DgegClient(this);
        }
    }
}
