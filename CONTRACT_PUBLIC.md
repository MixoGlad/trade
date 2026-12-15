# Phase A — Public verification contract

This document defines **observable API behaviour for Phase A only**. It matches the **public** verification suite shipped in `src/test/java`. Phase B is specified separately in [PHASE_B.md](PHASE_B.md) and **your** [API.md](API.md).

Paths are relative to `assessment.api.base-path` (empty = root).

---

## Trade JSON

```json
{
  "id": 1,
  "type": "buy",
  "user": { "id": 1, "name": "David" },
  "symbol": "AC",
  "shares": 28,
  "price": 162.17,
  "timestamp": "2014-06-14 13:13:13"
}
```

- `type`: `"buy"` or `"sell"`
- `timestamp`: `yyyy-MM-dd HH:mm:ss` (**GMT**)
- Query dates: `yyyy-MM-dd`, **inclusive**

---

## Endpoints (Phase A)

| # | Method | Path | Success | Error |
|---|--------|------|---------|-------|
| 1 | DELETE | `/erase` | 200 | — |
| 2 | POST | `/trades` | 201 | 400 duplicate id |
| 3 | GET | `/trades/{id}` | 200 + trade | 404 |
| 4 | GET | `/trades` | 200 + array, **sorted by id asc** | — |
| 5 | GET | `/trades/users/{userId}` | 200 + array | 404 if no trades |
| 6 | GET | `/trades/stocks/{symbol}?type=&start=&end=` | 200 + array (may be `[]`) | 404 if symbol never traded |
| 7 | GET | `/stocks/{symbol}/price?start=&end=` | see below | 404 if symbol never traded |

### Price endpoint (endpoint 7)

**Trades in range:** 200 + `{ "symbol", "highest", "lowest" }`

**No trades in range (symbol exists):** 200 + `{ "message": "There are no trades in the given date range" }`

**Symbol never traded:** 404

---

## Notes

- Fix the **starter** until this contract and `mvn clean test` pass.
- Do **not** paste this file into `APPROACH.md` — explain **your** decisions instead.
