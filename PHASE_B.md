# Phase B — User portfolio requirements

**No verification tests are provided for this phase.** You must interpret the requirement, write **`API.md`**, implement the API, and supply **your own tests**.

---

## Business context

Brokers need a read-only view of a client's **current portfolio**, calculated from their stored trades.

For each stock symbol:

- **Net shares** = total shares bought minus total shares sold.
- Include the symbol only when the user still owns shares (`net shares > 0`).
- **Average cost** = total cost of the remaining shares divided by the number of remaining shares.

Candidates must decide how sell trades reduce shares and their associated cost, such as using FIFO or proportional reduction. Document this decision in **`API.md`** and **`APPROACH.md`**.

---

## Required capability

Expose an HTTP endpoint that returns the portfolio for a given user:

- Input: user identifier (you choose path shape and parameter name).
- Output: JSON listing each held symbol with at least:
  - `symbol` (string)
  - `netShares` (integer &gt; 0)
  - `averageCost` (decimal, rounded **HALF_UP** to **4 decimal places** in JSON)
- Include aggregate fields at the portfolio level (you design names):
  - total number of distinct symbols held
  - total number of trades contributing to the portfolio (definition is yours — document it)

---

## Behaviour you must define in `API.md`

Because this is intentionally under-specified, **your spec is part of the submission**. At minimum document:

1. **URL, method, and status codes** (including behaviour when a user has no trades or an empty portfolio — justify your choices).
2. **Full response JSON** with example.
3. **Error cases** (unknown user? user exists but never traded? malformed id?).
4. Confirm that `averageCost` is rounded **HALF_UP** to **4 decimal places** in JSON.
5. **How sells reduce** cost basis (assumption statement).

---

## Evaluation criteria (what reviewers look for)

| Signal | Strong | Weak |
|--------|--------|------|
| REST design | Clear, consistent with Phase A style | Awkward paths or status codes |
| Spec ↔ code | `API.md` matches running service | Drift or undocumented behaviour |
| Domain logic | Correct net shares & sensible cost basis | Wrong maths, ignores sells |
| Tests | ≥5 meaningful cases you wrote | Missing, trivial, or only happy path |
| Reasoning | `APPROACH.md` defends ambiguities | Silent or generic |

---

## Out of scope

- Authentication / authorization
- Real-time prices or P&amp;L vs market
- Persisting portfolio separately (derive from trades)
