# precos-combustiveis · Java

> Unofficial **Java** client for the **[DGEG "Preços dos Combustíveis"](https://precoscombustiveis.dgeg.gov.pt/)** API — official Portuguese fuel prices.

> The Java module of the multi-language [**precos-combustiveis-pt**](../) project. See also [`typescript/`](../typescript) and [`dotnet/`](../dotnet).

[![Java CI](https://github.com/marcelogdomingues/precos-combustiveis-pt/actions/workflows/java.yml/badge.svg)](https://github.com/marcelogdomingues/precos-combustiveis-pt/actions/workflows/java.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](./LICENSE)
[![Java 17+](https://img.shields.io/badge/Java-17%2B-orange.svg)](https://adoptium.net/)

> [!IMPORTANT]
> Unofficial — not affiliated with DGEG. Free/public API, but **commercial use is prohibited** by DGEG's terms.

## Install

```xml
<dependency>
  <groupId>io.github.marcelogdomingues</groupId>
  <artifactId>precos-combustiveis</artifactId>
  <version>0.1.0</version>
</dependency>
```

## Usage

```java
import io.github.marcelogdomingues.combustiveis.*;
import io.github.marcelogdomingues.combustiveis.model.*;
import java.util.*;

DgegClient dgeg = DgegClient.builder().build();

List<Station> stations = dgeg.searchStations(
    new SearchStationsParams()
        .fuelTypeIds(List.of(Prices.GASOLINA_95))
        .districtId(11)); // Lisboa
stations.sort(Comparator.comparingDouble(s -> Prices.parse(s.preco)));
Station cheapest = stations.get(0);
System.out.println(cheapest.nome + " " + cheapest.preco);

List<District> districts = dgeg.districts();
StationDetail detail = dgeg.stationDetail(cheapest.id);
```

- **One dependency** — Jackson; HTTP via the built-in `java.net.http.HttpClient`. Java 17+.
- Unwraps the DGEG envelope automatically; `Prices.parse("1,889 €") // 1.889`.
- Errors throw `DgegException` (`getStatus()`, `getApiMessage()`).

## License

[MIT](./LICENSE) © Marcelo Domingues · Data © DGEG (non-commercial use)
