# Changes log

Document **every starter defect you fixed** and **material refactors**. Evaluators use this to verify debugging skill—not just final green tests.

---

## Template (copy per fix)

### Fix N: [short title]

| Field | Your notes |
|-------|------------|
| **Symptom** | Which public test or behaviour failed |
| **Root cause** | What was wrong in the starter |
| **Fix** | What you changed |
| **Files** | Paths / classes |

---

## Fixes

### Fix 1: Trade listing order

| Field | Your notes |
|-------|------------|
| **Symptom** | `CONTRACT_PUBLIC.md` requires `/trades` sorted by id ascending |
| **Root cause** | `TradeService.getAllTrades` sorted descending in memory |
| **Fix** | Delegate ascending order to the repository using Spring Data `Sort` |
| **Files** | `TradeService.java` |

### Fix 2: Inclusive end dates

| Field | Your notes |
|-------|------------|
| **Symptom** | Trades later than midnight on the requested end date were excluded |
| **Root cause** | The `Between` query ended at `end.atStartOfDay()` |
| **Fix** | Query from start-of-day inclusive to the day after end exclusive |
| **Files** | `TradeRepository.java`, `TradeService.java`, `StockPriceService.java` |

### Fix 3: Duplicate trade IDs

| Field | Your notes |
|-------|------------|
| **Symptom** | Posting an existing ID could update it instead of returning 400 |
| **Root cause** | `save` with an assigned ID may merge an existing entity |
| **Fix** | Reject missing or already-persisted IDs before saving with HTTP 400 |
| **Files** | `TradeService.java` |

### Fix 4: Stock price endpoint was unimplemented

| Field | Your notes |
|-------|------------|
| **Symptom** | Every stock price request returned 501 |
| **Root cause** | `StockPriceService.getPriceRange` was a stub |
| **Fix** | Aggregate min/max prices for the inclusive range; preserve the contract's empty-range message and 404 for unknown symbols |
| **Files** | `TradeRepository.java`, `StockPriceService.java`, `StockPriceResponse.java`, `TradeController.java` |

### Fix 5: Invalid date range

| Field | Your notes |
|-------|------------|
| **Symptom** | A start date after the end date was not explicitly rejected |
| **Root cause** | The controller passed reversed ranges to the services |
| **Fix** | Return HTTP 400 for reversed ranges |
| **Files** | `TradeController.java` |

### Fix 6: Maven built the demo module instead of the API

| Field | Your notes |
|-------|------------|
| **Symptom** | Root `mvn test` did not compile the API sources or run its contract tests |
| **Root cause** | The root project was a `pom` aggregator that selected only the unrelated `demo` module |
| **Fix** | Make the root project a JAR so Maven compiles `src/main/java` and `src/test/java` |
| **Files** | `pom.xml` |

## Starter code kept intentionally

- Kept the existing route paths, trade JSON shape, and error response bodies to honor the Phase A contract.
- Kept `IllegalArgumentException` handling for existing not-found cases; duplicate IDs and invalid date ranges use explicit 400 responses.

---

## Phase B notes

- `PortfolioService.getPortfolio` derives holdings from user trades using FIFO lots ordered by timestamp and trade ID.
- Sells larger than available lots return 422; closed positions are omitted, and average cost uses `HALF_UP` at four decimal places.
- `PortfolioServiceTest` covers FIFO, rounding, closed positions, empty portfolios, oversells, and symbol ordering; `PortfolioControllerTest` covers empty and malformed-ID responses.
- `azure-pipelines.yml` selects Java 21, runs `mvn -B clean test`, and publishes JUnit results on `main`; Azure Repos PR validation is configured through a Build validation branch policy.

## Containerization

- Added a multi-stage Java 21 image, Compose service, and Kubernetes Deployment/Service/ConfigMap.
- Kept one Kubernetes replica with a `Recreate` strategy because H2 is in-memory and replicas would otherwise have separate trade data.
- The runtime uses a non-root UID, a read-only root filesystem, a writable temporary volume, and HTTP health probes on `/trades`.
