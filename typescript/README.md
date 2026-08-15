# precos-combustiveis · TypeScript / Node

> Unofficial, zero-dependency **TypeScript / Node** client for the **[DGEG "Preços dos Combustíveis"](https://precoscombustiveis.dgeg.gov.pt/)** API — official Portuguese fuel prices.

> The Node package of the multi-language [**precos-combustiveis-pt**](../) project. See also [`java/`](../java) and [`dotnet/`](../dotnet).

[![TypeScript CI](https://github.com/marcelogdomingues/precos-combustiveis-pt/actions/workflows/typescript.yml/badge.svg)](https://github.com/marcelogdomingues/precos-combustiveis-pt/actions/workflows/typescript.yml)
[![npm](https://img.shields.io/npm/v/precos-combustiveis.svg)](https://www.npmjs.com/package/precos-combustiveis)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](./LICENSE)

> [!IMPORTANT]
> Unofficial — not affiliated with DGEG. Free/public API, but **commercial use is prohibited** by DGEG's terms.

## Install

```bash
npm install precos-combustiveis
```

## Usage

```ts
import { DgegClient, FuelTypeId, parsePrice } from "precos-combustiveis";

const dgeg = new DgegClient();

// Cheapest 95 in Lisboa (district 11)
const stations = await dgeg.searchStations({
  fuelTypeIds: [FuelTypeId.Gasolina95],
  districtId: 11,
});
const cheapest = stations.sort((a, b) => parsePrice(a.Preco) - parsePrice(b.Preco))[0];
console.log(cheapest.Nome, cheapest.Preco, cheapest.Latitude, cheapest.Longitude);

// Reference data
await dgeg.districts();      // District[]
await dgeg.municipalities(11);
await dgeg.fuelTypes();      // FuelType[] (with ids)
await dgeg.brands();

// Full detail (schedule, services, coordinates)
await dgeg.stationDetail(cheapest.Id);
```

- **Zero runtime dependencies** — native `fetch`. Node ≥ 18.
- Unwraps the `{ status, mensagem, resultado }` envelope automatically.
- `parsePrice("1,889 €") // 1.889`.
- Errors throw a typed `DgegError` (`.status`, `.apiMessage`).

## License

[MIT](./LICENSE) © Marcelo Domingues · Data © DGEG (non-commercial use)
