<p align="center">
  <img src="./.github/assets/banner.svg" alt="precos-combustiveis — unofficial DGEG fuel-prices client SDKs" width="100%">
</p>

<p align="center">
  <b>Unofficial, multi-language client SDKs for the <a href="https://precoscombustiveis.dgeg.gov.pt/">DGEG "Preços dos Combustíveis"</a> API (official Portuguese fuel prices).</b><br>
  Search <b>stations</b> and <b>prices</b> by fuel type, district and municipality — plus fuel types and brands. Free API, no key required.
</p>

<p align="center">
  <a href="https://github.com/marcelogdomingues/precos-combustiveis-pt/actions/workflows/typescript.yml"><img src="https://github.com/marcelogdomingues/precos-combustiveis-pt/actions/workflows/typescript.yml/badge.svg" alt="TypeScript CI"></a>
  <a href="https://github.com/marcelogdomingues/precos-combustiveis-pt/actions/workflows/java.yml"><img src="https://github.com/marcelogdomingues/precos-combustiveis-pt/actions/workflows/java.yml/badge.svg" alt="Java CI"></a>
  <a href="https://github.com/marcelogdomingues/precos-combustiveis-pt/actions/workflows/dotnet.yml"><img src="https://github.com/marcelogdomingues/precos-combustiveis-pt/actions/workflows/dotnet.yml/badge.svg" alt=".NET CI"></a>
  <a href="./LICENSE"><img src="https://img.shields.io/badge/License-MIT-blue.svg" alt="License: MIT"></a>
  <img src="https://img.shields.io/badge/languages-TypeScript%20%C2%B7%20Java%20%C2%B7%20.NET-informational" alt="Languages">
</p>

<p align="center"><a href="https://marcelogdomingues.github.io/precos-combustiveis-pt/"><b>📖 Documentation site</b></a></p>

> [!IMPORTANT]
> This is an **unofficial** community project. It is **not** affiliated with, endorsed by, or supported by DGEG. The API is free and public, but **commercial use is prohibited** by DGEG's terms — respect them.

---

## Contents

- [Why this exists](#why-this-exists)
- [Languages](#languages)
- [Quick start](#quick-start)
- [What it covers](#what-it-covers)
- [Prices are strings](#prices-are-strings)
- [FAQ](#faq)
- [Roadmap](#roadmap)
- [License](#license)

---

## Why this exists

Everyone in Portugal wants to compare fuel prices, and DGEG publishes them — but
the API wraps everything in a `{ status, mensagem, resultado }` envelope, prices
come back as localized strings (`"1,889 €"`), and the endpoint names aren't
documented. These SDKs give you **typed models**, unwrap the envelope, and add a
**price parser** — the same clean API in three languages.

```diff
- const r = await fetch(".../PesquisarPostos?idDistrito=11&..."); // unwrap envelope, parse "1,889 €"…
+ const stations = await dgeg.searchStations({ districtId: 11, fuelTypeIds: [FuelTypeId.Gasolina95] });
```

---

## Languages

| Language | Folder | Install | Runtime | Docs |
| --- | --- | --- | --- | --- |
| 🟦 **TypeScript / Node** | [`typescript/`](./typescript) | `npm install precos-combustiveis` | Node ≥ 18, zero deps | [README](./typescript/README.md) |
| ☕ **Java** | [`java/`](./java) | `io.github.marcelogdomingues:precos-combustiveis` | Java 17+ | [README](./java/README.md) |
| 🟣 **.NET / C#** | [`dotnet/`](./dotnet) | `dotnet add package PrecosCombustiveis` | net8.0 | [README](./dotnet/README.md) |

All three expose the **same API surface**.

---

## Quick start

<table>
<tr><th>TypeScript</th><th>Java</th><th>C#</th></tr>
<tr valign="top">
<td>

```ts
import { DgegClient, FuelTypeId, parsePrice } from "precos-combustiveis";

const dgeg = new DgegClient();
const stations = await dgeg.searchStations({
  fuelTypeIds: [FuelTypeId.Gasolina95],
  districtId: 11, // Lisboa
});
const cheapest = stations
  .sort((a, b) => parsePrice(a.Preco) - parsePrice(b.Preco))[0];
console.log(cheapest.Nome, cheapest.Preco);
```

</td>
<td>

```java
DgegClient dgeg = DgegClient.builder().build();
List<Station> stations = dgeg.searchStations(
  new SearchStationsParams()
    .fuelTypeIds(List.of(Prices.GASOLINA_95))
    .districtId(11));
stations.sort(Comparator.comparingDouble(
  s -> Prices.parse(s.preco)));
```

</td>
<td>

```csharp
var dgeg = new DgegClient();
var stations = await dgeg.SearchStationsAsync(
  new SearchStationsOptions {
    FuelTypeIds = new[] { Prices.Gasolina95 },
    DistrictId = 11,
  });
var cheapest = stations
  .OrderBy(s => Prices.Parse(s.Preco)).First();
```

</td>
</tr>
</table>

---

## What it covers

Wraps the DGEG API (`https://precoscombustiveis.dgeg.gov.pt/api/PrecoComb`):

| Area | Methods | Endpoint |
| --- | --- | --- |
| Stations (search) | `searchStations(params)` | `PesquisarPostos` |
| Station detail | `stationDetail(id)` | `GetDadosPosto` |
| Districts | `districts()` | `GetDistritos` |
| Municipalities | `municipalities(districtId)` | `GetMunicipios` |
| Fuel types | `fuelTypes()` | `GetTiposCombustiveis` |
| Brands | `brands()` | `GetMarcas` |

Common fuel-type ids are provided as constants (`FuelTypeId` / `Prices.GASOLINA_95` / `Prices.Gasolina95`).

---

## Prices are strings

DGEG returns prices as localized strings — `"1,889 €"` or `"1,889 €/litro"`. Each
SDK ships a parser:

```ts
parsePrice("1,889 €");        // 1.889   (TypeScript)
```
```java
Prices.parse("1,889 €/litro"); // 1.889   (Java)
```
```csharp
Prices.Parse("1,889 €");       // 1.889   (C#)
```

Errors throw `DgegError` / `DgegException`, which also surfaces the API's
`mensagem` on a `status: false` envelope.

---

## FAQ

<details>
<summary><b>Do I need an API key?</b></summary>

No — the DGEG API is free and public. But **commercial use is prohibited** by DGEG's terms of use. This is a thin client; you are responsible for how you use the data.
</details>

<details>
<summary><b>How do I find fuel-type or district ids?</b></summary>

Call <code>fuelTypes()</code> and <code>districts()</code>. Common fuel ids are also exposed as constants (e.g. <code>Gasolina95 = 3201</code>, <code>GasoleoSimples = 2101</code>).
</details>

<details>
<summary><b>Is this affiliated with DGEG?</b></summary>

No — it's an independent community client.
</details>

---

## Roadmap

- [x] TypeScript, Java and .NET clients with parity
- [x] Stations · detail · districts · municipalities · fuel types · brands
- [x] Price-string parser + fuel-type constants
- [ ] Publish to npm / Maven Central / NuGet
- [ ] Helper to fetch "cheapest near me" (coordinates + radius)

---

## License

[MIT](./LICENSE) © Marcelo Domingues · Data © DGEG (non-commercial use)
