# GenApp Functional Test Cases (50 Cases)

Derived from `docs/TECHNICAL_ANALYSIS_v1.0.0.md` (IBM CICS TS GenApp — Transactions `SSC1`, `SSP1`, `SSP2`, `SSP3`, `SSP4`).

## Pass Threshold
- Minimum required pass rate: **90%** (≥ 45 / 50 executable cases).
- All 50 test cases are automated in `modernized/backend/src/test/java/com/genapp/FunctionalTestSuite.java`.

## Test Case Matrix

| ID | Domain | Transaction / Rule | Scenario | Expected HTTP | Expected RC |
|----|--------|-------------------|----------|---------------|-------------|
| FT-01 | Health | System | `GET /api/v1/health` returns UP | 200 | `00` |
| FT-02 | Customer | `01ICUS` | Inquire seeded customer #1 (Andrew Pandy) | 200 | `00` |
| FT-03 | Customer | `01ICUS` | Inquire seeded customer #10 (Susan Stranks) | 200 | `00` |
| FT-04 | Customer | `01ICUS` | Inquire non-existent customer #999999 | 404 | `01` |
| FT-05 | Customer | `01ICUS` | Non-numeric customer ID returns validation error | 400 | `98` |
| FT-06 | Customer | `01ACUS` | Add valid customer assigns ID ≥ 1000001 | 201 | `00` |
| FT-07 | Customer | `01ACUS` | Add customer uppercases lowercase postcode | 201 | `00` |
| FT-08 | Customer | `01ACUS` | Add customer creates companion `customer_secure` row with legacy hash | 201 | `00` |
| FT-09 | Customer | `01ACUS` | First name > 10 chars rejected | 400 | `98` |
| FT-10 | Customer | `01ACUS` | Last name > 20 chars rejected | 400 | `98` |
| FT-11 | Customer | `01ACUS` | Missing date of birth rejected | 400 | `98` |
| FT-12 | Customer | `01ACUS` | Postcode > 8 chars rejected | 400 | `98` |
| FT-13 | Customer | `01UCUS` | Update existing customer fields and uppercase postcode | 200 | `00` |
| FT-14 | Customer | `01UCUS` | Update non-existent customer returns not found | 404 | `01` |
| FT-15 | Customer | `01ICUS` | Customer `numPolicies` reflects seeded policy count | 200 | `00` |
| FT-16 | Motor | `01IMOT` | Inquire seeded motor policy #1 (Cust #2, FORD KA) | 200 | `00` |
| FT-17 | Motor | `01IMOT` | Inquire seeded motor policy #3 (Cust #5) | 200 | `00` |
| FT-18 | Motor | `01IMOT` | Inquire motor policy with wrong customer returns RC 01 | 404 | `01` |
| FT-19 | Motor | `01AMOT` | Add motor policy for valid customer assigns ID ≥ 1000001 | 201 | `00` |
| FT-20 | Motor | `01AMOT` | Add motor policy for missing customer returns FK RC 70 | 422 | `70` |
| FT-21 | Motor | `01AMOT` | Motor registration > 7 chars rejected | 400 | `98` |
| FT-22 | Motor | `01AMOT` | Motor make > 15 chars rejected | 400 | `98` |
| FT-23 | Motor | `01UMOT` | Update motor policy with fresh `lastChanged` succeeds and rotates timestamp | 200 | `00` |
| FT-24 | Motor | `01UMOT` | Update motor policy with stale `lastChanged` returns RC 02 | 409 | `02` |
| FT-25 | Motor | `01UMOT` | Update motor policy with missing `lastChanged` returns RC 02 | 409 | `02` |
| FT-26 | Motor | `01DMOT` | Delete motor policy succeeds and subsequent inquire returns RC 01 | 200 / 404 | `00` / `01` |
| FT-27 | Motor | `01DMOT` | Delete non-existent motor policy returns RC 01 | 404 | `01` |
| FT-28 | Endowment | `01IEND` | Inquire seeded endowment policy #4 (Cust #8, LIONTMR) | 200 | `00` |
| FT-29 | Endowment | `01IEND` | Inquire seeded endowment policy #5 (Cust #3) | 200 | `00` |
| FT-30 | Endowment | `01IEND` | Cross-type lookup (motor policy #1 via endowment) returns RC 01 | 404 | `01` |
| FT-31 | Endowment | `01AEND` | Add endowment policy normalizes lowercase y/n flags to Y/N | 201 | `00` |
| FT-32 | Endowment | `01AEND` | Add endowment policy for missing customer returns RC 70 | 422 | `70` |
| FT-33 | Endowment | `01AEND` | Invalid `withProfits` flag (`X`) rejected | 400 | `98` |
| FT-34 | Endowment | `01UEND` | Update endowment policy with fresh `lastChanged` succeeds | 200 | `00` |
| FT-35 | Endowment | `01UEND` | Update endowment policy with stale `lastChanged` returns RC 02 | 409 | `02` |
| FT-36 | Endowment | `01DEND` | Delete endowment policy succeeds and subsequent inquire returns RC 01 | 200 / 404 | `00` / `01` |
| FT-37 | House | `01IHOU` | Inquire seeded house policy #6 (Cust #4) | 200 | `00` |
| FT-38 | House | `01IHOU` | Inquire seeded house policy #7 (Cust #6, HOME FARM — JCL quirk fixed) | 200 | `00` |
| FT-39 | House | `01AHOU` | Add house policy uppercases postcode and assigns ID ≥ 1000001 | 201 | `00` |
| FT-40 | House | `01AHOU` | Add house policy for missing customer returns RC 70 | 422 | `70` |
| FT-41 | House | `01UHOU` | Update house policy with fresh `lastChanged` succeeds | 200 | `00` |
| FT-42 | House | `01UHOU` | Update house policy with stale `lastChanged` returns RC 02 | 409 | `02` |
| FT-43 | House | `01DHOU` | Delete house policy succeeds and subsequent inquire returns RC 01 | 200 / 404 | `00` / `01` |
| FT-44 | Commercial | `01ICOM` | Exact inquire commercial policy #9 (Cust #5, TURF MOOR) | 200 | `00` |
| FT-45 | Commercial | `02ICOM` | Search commercial by policy number #10 only | 200 | `00` |
| FT-46 | Commercial | `03ICOM` | Search commercial by customer number #1 only | 200 | `00` |
| FT-47 | Commercial | `05ICOM` | Search commercial by lowercase postcode `bb104bx` (case-insensitive) | 200 | `00` |
| FT-48 | Commercial | `01ICOM` | Search commercial with no parameters returns RC 98 | 400 | `98` |
| FT-49 | Commercial | `01ACOM`/`01DCOM` | Add commercial policy (uppercases zipcode) and delete it cleanly | 201 / 200 | `00` |
| FT-50 | Commercial | `SSP4` | Commercial `PUT` update is unsupported and returns HTTP 405 / RC 99 | 405 | `99` |
