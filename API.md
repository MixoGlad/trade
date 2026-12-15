# Stock Portfolio API

## Endpoint

| Field | Value |
|-------|-------|
| Method | `GET` |
| Path | `/trades/users/{userId}/portfolio` |
| Description | Derive the user's current long holdings and FIFO average cost basis from stored trades. |

`userId` is a required integer path parameter. No authentication or market-price lookup is performed.

## Success response

**Status:** `200 OK`

```json
{
  "userId": 24,
  "totalSymbolsHeld": 1,
  "totalTradesCount": 3,
  "holdings": [
    {
      "symbol": "ACME",
      "netShares": 8,
      "averageCost": 20.0000
    }
  ]
}
```

`totalTradesCount` is the number of the user's stored trades considered in the calculation, including sells and trades for positions now fully closed. `totalSymbolsHeld` is the number of returned holdings.

## Error responses

| Status | When | Body |
|--------|------|------|
| `400 Bad Request` | `userId` is not an integer | Standard Spring error response |
| `422 Unprocessable Entity` | A trade has incomplete/invalid data, an unsupported type, or a sell exceeds the available FIFO lots | Empty |

The application has no independent user table, so it cannot distinguish an unknown user from a user who has never traded. Both return `200 OK` with an empty portfolio:

```json
{
  "userId": 999,
  "totalSymbolsHeld": 0,
  "totalTradesCount": 0,
  "holdings": []
}
```

## Domain rules

- Trades are processed in ascending `timestamp`, then ascending trade `id` for deterministic ordering.
- Buys create cost lots. A sell consumes the oldest open buy lots first (FIFO); partial lots retain their original per-share price.
- This endpoint represents long holdings only. A sell that cannot be covered by prior buy lots returns `422`; short-position accounting is not inferred.
- A symbol is returned only if its remaining share count is positive. Fully closed positions are omitted.
- `averageCost` is remaining lot cost divided by remaining shares, serialized as a decimal rounded to four places using `HALF_UP`.
- Holdings are returned in alphabetical symbol order.

## Worked example

Given `BUY 10 ACME @ 10.00`, `BUY 10 ACME @ 20.00`, then `SELL 12 ACME`, FIFO removes the first 10-share lot and 2 shares from the second. The response reports 8 shares at `20.0000` average cost.
