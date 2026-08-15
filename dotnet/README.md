# precos-combustiveis · .NET / C#

> Unofficial **.NET / C#** client for the **[DGEG "Preços dos Combustíveis"](https://precoscombustiveis.dgeg.gov.pt/)** API — official Portuguese fuel prices.

> The .NET module of the multi-language [**precos-combustiveis-pt**](../) project. See also [`typescript/`](../typescript) and [`java/`](../java).

[![.NET CI](https://github.com/marcelogdomingues/precos-combustiveis-pt/actions/workflows/dotnet.yml/badge.svg)](https://github.com/marcelogdomingues/precos-combustiveis-pt/actions/workflows/dotnet.yml)
[![NuGet](https://img.shields.io/nuget/v/PrecosCombustiveis.svg)](https://www.nuget.org/packages/PrecosCombustiveis/)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](./LICENSE)

> [!IMPORTANT]
> Unofficial — not affiliated with DGEG. Free/public API, but **commercial use is prohibited** by DGEG's terms.

## Install

```bash
dotnet add package PrecosCombustiveis
```

## Usage

```csharp
using PrecosCombustiveis;
using PrecosCombustiveis.Models;

var dgeg = new DgegClient();

var stations = await dgeg.SearchStationsAsync(new SearchStationsOptions
{
    FuelTypeIds = new[] { Prices.Gasolina95 },
    DistrictId = 11, // Lisboa
});
var cheapest = stations.OrderBy(s => Prices.Parse(s.Preco)).First();
Console.WriteLine($"{cheapest.Nome} {cheapest.Preco}");

var districts = await dgeg.DistrictsAsync();
var detail = await dgeg.StationDetailAsync(cheapest.Id);
```

- **Zero external dependencies** — `System.Net.Http` + `System.Text.Json`. net8.0.
- **Async**; unwraps the DGEG envelope; `Prices.Parse("1,889 €") // 1.889`.
- Errors throw `DgegException` (`.Status`, `.ApiMessage`).

## License

[MIT](./LICENSE) © Marcelo Domingues · Data © DGEG (non-commercial use)
