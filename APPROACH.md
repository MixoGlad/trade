# Approach

## Structure

| Layer | Responsibility | Classes |
|-------|----------------|---------|
| HTTP | Map API routes, validate date ordering, return response DTOs | `TradeController` |
| Application/domain services | Apply trade operations and derive price/portfolio summaries | `TradeService`, `StockPriceService`, `PortfolioService` |
| Persistence | Query trades with explicit ordering and date bounds | `TradeRepository` |
| Response models | Keep API response shape separate from persisted trades | `StockPriceResponse`, `PortfolioResponse`, `PortfolioHolding` |

## Starter defects and fixes

The Phase A defect symptoms, root causes, and fixes are listed in [CHANGES.md](./CHANGES.md). Notable fixes include ascending trade listing, exclusive-next-day date bounds for inclusive date filters, duplicate-ID rejection, and the stock-price aggregation.

## Trade-offs

### FIFO rather than proportional average-cost reduction

FIFO consumes the oldest purchase lots first. This makes the remaining cost basis explainable from timestamped trades and gives partial sells deterministic behavior. It requires retaining a small in-memory lot queue during each calculation. Trades are ordered by timestamp and then ID to break ties.

### Derived portfolio rather than persisted portfolio state

The portfolio is computed from trades on each request. This avoids stale duplicated state when trades change and keeps the trades as the single source of truth. The cost is work proportional to the user's trade history on each request; pagination, caching, and pre-aggregation are not introduced for this assessment.

### Long-only result and oversells

The API does not attempt to infer short positions. If a sell cannot be matched against open buy lots, the calculation returns `422`. This avoids silently discarding excess shares or inventing a short-cost policy outside the requirement.

## Rejected approach

Proportional reduction of a single blended cost basis would be simpler, but it does not preserve purchase-lot history. FIFO was selected because it is deterministic and auditable for timestamped trade records.

## Phase B design

`GET /trades/users/{userId}/portfolio` is documented in [API.md](./API.md) and implemented by `TradeController.getPortfolio` and `PortfolioService.getPortfolio`. Because there is no user master table, a user with no matching trades gets a `200` response with empty holdings; an unknown ID cannot be distinguished from that case. `totalTradesCount` counts every matching stored trade processed, including sells and positions that end fully closed. Average cost is rounded to four decimal places with `HALF_UP`.

## Validation and errors

Spring converts malformed integer path values to `400`. `TradeController` rejects reversed date ranges with `400`. `PortfolioService` returns `422` for invalid history and sells larger than available FIFO lots; the controller's `ResponseStatusException` handler preserves those status codes. Existing `IllegalArgumentException` handling remains for Phase A not-found endpoints.

## Testing

The public `TestSuite` checks Phase A contract behavior. `StockPriceServiceTest` covers normal, empty-range, one-trade, and unknown-symbol cases. Candidate tests cover FIFO partial sells, half-up rounding, fully closed positions and counts, empty users, oversells, deterministic symbol order, and the HTTP empty/malformed-ID behavior.

## Code references

1. `TradeService.getAllTrades` and inclusive query range: [TradeService.java:49](./src/main/java/com/dvtsoftware/stocktrade/service/TradeService.java#L49), [TradeService.java:68](./src/main/java/com/dvtsoftware/stocktrade/service/TradeService.java#L68).
2. Price-range aggregation: [StockPriceService.java:22](./src/main/java/com/dvtsoftware/stocktrade/service/StockPriceService.java#L22).
3. FIFO lot accounting and `HALF_UP` rounding: [PortfolioService.java:31](./src/main/java/com/dvtsoftware/stocktrade/service/PortfolioService.java#L31), [PortfolioService.java:58](./src/main/java/com/dvtsoftware/stocktrade/service/PortfolioService.java#L58).
4. Portfolio route and HTTP status handling: [TradeController.java:70](./src/main/java/com/dvtsoftware/stocktrade/controller/TradeController.java#L70), [TradeController.java:106](./src/main/java/com/dvtsoftware/stocktrade/controller/TradeController.java#L106).
