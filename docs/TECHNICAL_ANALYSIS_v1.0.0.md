# GenApp Detailed Technical Analysis Document (v1.0.0)

- **Source Repository:** `https://github.com/hasit734-lang/cics-genapp.git`
- **Baseline Commit:** `f6f3f4b2580d31b7d8dcc31ce3e3676f4cceaaaa`
- **Document Version:** `v1.0.0`
- **Scope:** IBM CICS TS General Insurance Application (GenApp / SupportPac CB12)

---

## 1. Source Code Inventory

| Category | Location | Count | Key Artifacts |
| --- | --- | --- | --- |
| COBOL Programs | `base/src/*.cbl` | 31 | 5 presentation (`LGTESTC1`, `LGTESTP1`–`P4`), 7 business logic (`LG*US01`, `LG*OL01`), 8 Db2 access (`LG*DB01`, `LGACDB02`), 7 VSAM access (`LG*VS01`), 4 utility/stats (`LGSETUP`, `LGSTSQ`, `LGASTAT1`, `LGWEBST5`) |
| Copybooks | `base/src/*.cpy` | 13 | `LGCMAREA` (32,500-byte COMMAREA), `LGPOLICY` (DB2 host structs & lengths), `POLLOOK`/`POLLOO2`, `SOAIC01`, `SOAIP*1`, `SOAV*` |
| BMS Mapset | `base/src/ssmap.bms` | 1 | `SSMAP` (`SSMAPC1`, `SSMAPP1`, `SSMAPP2`, `SSMAPP3`, `SSMAPP4`) |
| JCL Jobs | `base/cntl/*.jcl` | 29 | `db2cre.jcl` (DDL + seed data), `adef121.jcl`, `cdef121`–`125`, `cobol.jcl`, `db2bind.jcl`, `wsa*.jcl` |
| REXX Scripts | `base/exec/*.rexx` | 2 | `cust1.rexx`, `mac1.rexx` |
| Seed Data | `base/data/*.txt` | 2 | `ksdscust.txt`, `ksdspoly.txt` |
| Event Bindings | `base/event-bindings/` | 1 | `Transaction_Counters.evbind` |
| Workload Simulator | `base/wsim/*.txt` | 36 | Automated 3270 test scripts (`ssc1*`, `ssp1*`–`ssp4*`) |

---

## 2. Program & Module Dependencies (3-Tier CICS Architecture)

GenApp enforces a strict 3-tier `EXEC CICS LINK` call hierarchy passing `DFHCOMMAREA` (`LGCMAREA`, 32,500 bytes):

```text
3270 Terminal (BMS SSMAP)
  ├── SSC1 → LGTESTC1 (Customer Menu)
  │     ├── Opt 1 (01ICUS) → LGICUS01 → LGICDB01 (Db2 SELECT customer)
  │     ├── Opt 2 (01ACUS) → LGACUS01 → LGACDB01 (Named Counter/Db2 INSERT customer)
  │     │                                ├── LGACVS01 (VSAM KSDSCUST write)
  │     │                                └── LGACDB02 (02ACUS → Db2 INSERT customer_secure)
  │     └── Opt 4 (01UCUS) → LGUCUS01 → LGUCDB01 (Db2 UPDATE customer)
  │                                      └── LGUCVS01 (VSAM KSDSCUST update)
  │
  ├── SSP1 → LGTESTP1 (Motor Policy Menu)
  ├── SSP2 → LGTESTP2 (Endowment Policy Menu)
  ├── SSP3 → LGTESTP3 (House Policy Menu)
  └── SSP4 → LGTESTP4 (Commercial Policy Menu — no Option 4 Update)
        ├── Opt 1 (01IMOT/01IEND/01IHOU / 01ICOM,02ICOM,03ICOM,05ICOM)
        │     → LGIPOL01 → LGIPDB01 (Db2 JOIN SELECT policy + subtype)
        ├── Opt 2 (01AMOT/01AEND/01AHOU/01ACOM)
        │     → LGAPOL01 → LGAPDB01 (Db2 INSERT policy + subtype) → LGAPVS01 (VSAM KSDSPOLY)
        ├── Opt 3 (01DMOT/01DEND/01DHOU/01DCOM)
        │     → LGDPOL01 → LGDPDB01 (Db2 DELETE policy CASCADE) → LGDPVS01 (VSAM KSDSPOLY)
        └── Opt 4 (01UMOT/01UEND/01UHOU only)
              → LGUPOL01 → LGUPDB01 (Db2 SELECT FOR UPDATE + lastChanged check + UPDATE)
                         → LGUPVS01 (VSAM KSDSPOLY)
```

Error logging in all layers links to `LGSTSQ` (writes formatted error messages + first 90 bytes of COMMAREA to TSQ `GENAERRS`). Customer adds also update TSQ `GENACNTL` with the customer number range.

---

## 3. Business Functionality, Transactions & Return Codes

### 3.1 CICS Transactions & Request IDs

| Transaction | Domain | Supported Operations | Request IDs |
| --- | --- | --- | --- |
| `SSC1` | Customers | Inquire (1), Add (2), Update (4) — **no Delete** | `01ICUS`, `01ACUS`, `02ACUS` (internal security), `01UCUS` |
| `SSP1` | Motor Policies | Inquire (1), Add (2), Delete (3), Update (4) | `01IMOT`, `01AMOT`, `01DMOT`, `01UMOT` |
| `SSP2` | Endowment Policies | Inquire (1), Add (2), Delete (3), Update (4) | `01IEND`, `01AEND`, `01DEND`, `01UEND` |
| `SSP3` | House Policies | Inquire (1), Add (2), Delete (3), Update (4) | `01IHOU`, `01AHOU`, `01DHOU`, `01UHOU` |
| `SSP4` | Commercial Policies | Inquire (1: 4 search modes), Add (2), Delete (3) — **no Update** | `01ICOM`, `02ICOM`, `03ICOM`, `05ICOM`, `01ACOM`, `01DCOM` |

### 3.2 Commercial Policy Inquiry Modes (`LGTESTP4` / `LGIPDB01`)
1. **`01ICOM`** — Customer Number + Policy Number provided → single exact match.
2. **`02ICOM`** — Policy Number only → single match by policy number.
3. **`03ICOM`** — Customer Number only → list of all commercial policies for that customer.
4. **`05ICOM`** — Postcode/Zipcode only → list of all commercial policies matching that postcode.

### 3.3 Standardized Return Codes (`CA-RETURN-CODE`)

| Code | Meaning | Trigger in COBOL | Modern HTTP Status |
| --- | --- | --- | --- |
| `00` | Success | Operation succeeded (`SQLCODE = 0`) | `200 OK` / `201 Created` |
| `01` | Record Not Found | `SQLCODE = 100` (or `-913` in `LGICDB01`) | `404 Not Found` |
| `02` | Optimistic Concurrency Conflict | `CA-LASTCHANGED <> DB2-LASTCHANGED` in `LGUPDB01` | `409 Conflict` |
| `70` | Referential Integrity Violation | `SQLCODE = -530` (missing customer FK on policy insert in `LGAPDB01`) | `400 Bad Request` / `422` |
| `90` | Database / SQL Error | Unexpected non-zero `SQLCODE` | `500 Internal Server Error` (or `404` for delete not found) |
| `98` | Invalid / Truncated Input | `EIBCALEN < WS-REQUIRED-CA-LEN` or validation failure | `400 Bad Request` |
| `99` | Unsupported Request ID | Unrecognized `CA-REQUEST-ID` | `400 Bad Request` |

### 3.4 Key Business Rules & Edge Cases
1. **Identity Allocation:** New `customer.customerNumber` and `policy.policyNumber` identities start at `1000001` (`INCREMENT BY 1`), while seeded records occupy IDs `1..10`.
2. **Postcode Uppercasing:** `LGTESTC1` uppercases `CA-POSTCODE` (`FUNCTION UPPER-CASE`) on both customer Add (`01ACUS`) and Update (`01UCUS`).
3. **Customer Security Record:** Every customer Add automatically inserts a companion row into `customer_secure` with `customerPass = '5732fec825535eeafb8fac50fee3a8aa'`, `state_indicator = 'N'`, `pass_changes = 0`.
4. **Two-Step Update Pattern:** In `LGTESTC1` and `LGTESTP1`–`P3`, Option 4 first inquiries the record to load current fields (and `lastChanged` for policies) before submitting the update.
5. **Optimistic Concurrency on Policy Update:** `LGUPDB01` compares incoming `lastChanged` against stored `policy.lastChanged`. If stale/mismatched, update is rejected with RC `02` and no rows are modified; if matched, `lastChanged` is updated to `CURRENT TIMESTAMP` and returned.
6. **Foreign Key Enforcement:** Adding a policy for a non-existent `customerNumber` must fail with RC `70`.
7. **Cascading Delete:** Deleting a policy from `policy` cascades (`ON DELETE CASCADE`) to `motor`, `endowment`, `house`, `commercial`, and `claim`.
8. **No Commercial Update / No Customer Delete:** Base GenApp intentionally omits `01UCOM` (Commercial update) and customer delete.
9. **Endowment Flags:** `withProfits`, `equities`, `managedFund` are single-character `'Y'`/`'N'` flags.
10. **Seed Data Quirk (`db2cre.jcl` line 901):** `db2cre.jcl` inserts Policy `7` (Customer `6`) with `policyType = 'C'`, while inserting its detail row into `house` (`propertyType = 'FARM'`, `bedrooms = 8`, `value = 3750000`, `houseName = 'HOME FARM'`, `houseNumber = '4'`, `postcode = 'SO529ED'`) and `base/Reference.md` lists Policy `7` as House. Modernized seed data sets Policy `7` `policyType = 'H'` so House inquiry works consistently.

---

## 4. Data Models & Field Constraints (`db2cre.jcl` + `LGCMAREA`)

### 4.1 `customer`
- `customerNumber`: INTEGER PK (seed `1..10`, generated identity from `1000001`)
- `firstName`: CHAR(10)
- `lastName`: CHAR(20)
- `dateOfBirth`: DATE (`yyyy-MM-dd`)
- `houseName`: CHAR(20)
- `houseNumber`: CHAR(4)
- `postcode`: CHAR(8) (uppercased on save)
- `phoneHome`: CHAR(20)
- `phoneMobile`: CHAR(20)
- `emailAddress`: CHAR(100)

### 4.2 `customer_secure`
- `customerNumber`: INTEGER PK/FK → `customer(customerNumber)` ON DELETE CASCADE
- `customerPass`: CHAR(32) (default `'5732fec825535eeafb8fac50fee3a8aa'`)
- `stateIndicator`: CHAR(1) (default `'N'`)
- `passChanges`: INTEGER (default `0`)

### 4.3 `policy`
- `policyNumber`: INTEGER PK (seed `1..10`, generated identity from `1000001`)
- `customerNumber`: INTEGER NOT NULL FK → `customer(customerNumber)` ON DELETE CASCADE
- `issueDate`: DATE (`yyyy-MM-dd`)
- `expiryDate`: DATE (`yyyy-MM-dd`)
- `policyType`: CHAR(1) (`M`, `E`, `H`, `C`)
- `lastChanged`: TIMESTAMP NOT NULL (microsecond precision `yyyy-MM-dd HH:mm:ss.SSSSSS`)
- `brokerId`: INTEGER (default `0`)
- `brokersReference`: CHAR(10) (default `''`)
- `payment`: INTEGER (default `0`)
- `commission`: SMALLINT (default `0`)

### 4.4 `motor` (`policyType = 'M'`)
- `policyNumber` PK/FK, `make` CHAR(15), `model` CHAR(15), `value` INTEGER (max 6 digits), `regNumber` CHAR(7), `colour` CHAR(8), `cc` SMALLINT (max 4 digits), `yearOfManufacture` DATE (`yyyy-MM-dd`), `premium` INTEGER (max 6 digits), `accidents` INTEGER (max 6 digits).

### 4.5 `endowment` (`policyType = 'E'`)
- `policyNumber` PK/FK, `withProfits` CHAR(1) (`Y`/`N`), `equities` CHAR(1) (`Y`/`N`), `managedFund` CHAR(1) (`Y`/`N`), `fundName` CHAR(10), `term` SMALLINT (max 2 digits), `sumAssured` INTEGER (max 6 digits), `lifeAssured` CHAR(31), `paddingData` VARCHAR(32606) (optional).

### 4.6 `house` (`policyType = 'H'`)
- `policyNumber` PK/FK, `propertyType` CHAR(15), `bedrooms` SMALLINT (max 3 digits), `value` INTEGER (max 8 digits), `houseName` CHAR(20), `houseNumber` CHAR(4), `postcode` CHAR(8).

### 4.7 `commercial` (`policyType = 'C'`)
- `policyNumber` PK/FK, `requestDate` TIMESTAMP, `startDate` DATE, `renewalDate` DATE, `address` CHAR(255), `zipcode` CHAR(8), `latitudeN` CHAR(11), `longitudeW` CHAR(11), `customer` CHAR(255), `propertyType` CHAR(255), `firePeril` SMALLINT, `firePremium` INTEGER, `crimePeril` SMALLINT, `crimePremium` INTEGER, `floodPeril` SMALLINT, `floodPremium` INTEGER, `weatherPeril` SMALLINT, `weatherPremium` INTEGER, `status` SMALLINT, `rejectionReason` CHAR(255).

### 4.8 `claim`
- `claimNumber` INTEGER PK (identity from `1000001`), `policyNumber` INTEGER NOT NULL FK → `policy(policyNumber)` ON DELETE CASCADE, `claimDate` DATE, `paid` INTEGER, `value` INTEGER, `cause` CHAR(255), `observations` CHAR(255).

---

## 5. Seed Data Inventory (10 Customers, 10 Policies)

### Customers (`1..10`)
1. `Andrew Pandy` (`1950-07-11`, House `#34`, `PI101OO`, Home `01962 811234`, Mobile `07799 123456`, `A.Pandy@beebhouse.com`)
2. `Scott Tracey` (`1965-09-30`, `Tracey Island`, `#1`, `TB14TV`, Home `001 911911`, `REFROOM@TBHOLDINGS.COM`)
3. `John Noakes` (`1934-03-06`, `#70`, `HX116BP`, Home `0207 325656`, Mobile `09008 329855`, `Noaksey@beebhouse.com`)
4. `Louis Pug` (`1969-09-06`, `Picnic Basket`, `#21`, `PP159DD`, Home `0208 344344`)
5. `Graham Cuthbert` (`1967-01-03`, `#55`, `TR68BK`, Home `0208 344344`, Mobile `01101 499787`, `A.Cut@CG.co.uk`)
6. `Brian Cant` (`1933-07-12`, `#58`, `IP221PL`, Home `01855 122134`, `CANT@beebhouse.com`)
7. `Troy Tempest` (`1964-10-04`, `The Ray`, `#48`, `ST106RY`, `TROYT@BUSCOMM.COM`)
8. `Johnny Morris` (`1961-06-20`, `#72`, `BS83HA`, Home `0345 245245`, Mobile `0345 245245`, `JM@ZOOLAND.CO.UK`)
9. `Micky Murphy` (`1966-01-03`, `#51`, `CA316RN`)
10. `Susan Stranks` (`1938-12-02`, `#68`, `W1A4WW`, Home `0207 845845`)

### Policies (`1..10`)
- **Motor (`M`):** Policy `1` (Cust `2`, `FORD KA`, `LL60LOO`, `ORANGE`, 1000cc, £8500, premium £450, 0 accidents), Policy `2` (Cust `10`, `VOLKSWAGEN BEETLE`, `A567WWR`, `PURPLE`, 1200cc, £600, premium £700, 1 accident), Policy `3` (Cust `5`, `DENNIS ENGINE`, `FIRE1`, `RED`, 5000cc, £23500, premium £2850, 12 accidents)
- **Endowment (`E`):** Policy `4` (Cust `8`, `LIONTMR`, `Y`/`Y`/`N`, term 5, sum assured 12500, `J. MORRIS`), Policy `5` (Cust `3`, `SHEPPA`, `N`/`N`/`N`, term 10, sum assured 50000, `Shep`)
- **House (`H`):** Policy `6` (Cust `4`, `HOUSE`, 5 bed, £1500000, `#5`, `SO211UP`), Policy `7` (Cust `6`, `FARM`, 8 bed, £3750000, `HOME FARM`, `#4`, `SO529ED`), Policy `8` (Cust `9`, `FLAT`, 1 bed, £260000, `#12b`, `E15WW`)
- **Commercial (`C`):** Policy `9` (Cust `5`, `TURF MOOR`, `BB104BX`, `Burnley Football Club`, `STADIUM`, perils 1/2/3/4, premiums 44000/25000/15000/6000, status 1, `ACTIVE`), Policy `10` (Cust `1`, `HURSLEY PARK`, `SO212JN`, `IBM`, `OFFICES`, perils 3/3/5/4, premiums 8000/25000/2000/5000, status 1, `ACTIVE`)

---

## 6. Modernization Risks, Constraints & Target Architecture

### 6.1 Risks & Constraints
- **VSAM Dual-Write & TSQs (`KSDSCUST`, `KSDSPOLY`, `GENACNTL`, `GENAERRS`):** IBM docs note these were included solely to demonstrate CICS two-phase commit and WSIM automation; in the modern stack, relational ACID transactions replace VSAM dual-write and structured logging replaces `GENAERRS`.
- **EBCDIC Fixed-Width Padding:** COBOL `CHAR(n)` fields are space-padded; REST JSON responses should trim trailing spaces while enforcing maximum field widths on input (RC `98` on violation).
- **Timestamp Format Consistency:** `lastChanged` must be formatted deterministically (e.g., `yyyy-MM-dd HH:mm:ss.SSSSSS`) so optimistic locking comparisons work reliably across REST clients.

### 6.2 Recommended Modern Architecture
- **Backend (`modernized/backend`):** Java 17 + Spring Boot 3.3 (Maven), Spring Web, Spring Data JPA, Spring Validation, H2 (embedded PostgreSQL-compatible mode for zero-dependency Cloud Run & local execution; PostgreSQL driver included for external Cloud SQL).
  - REST API under `/api/v1/`:
    - `GET /api/v1/health` (service health + status)
    - `GET /api/v1/customers/{customerNumber}`, `POST /api/v1/customers`, `PUT /api/v1/customers/{customerNumber}`
    - `GET /api/v1/policies/motor/{customerNumber}/{policyNumber}`, `POST /api/v1/policies/motor`, `PUT /api/v1/policies/motor/{customerNumber}/{policyNumber}`, `DELETE /api/v1/policies/motor/{customerNumber}/{policyNumber}`
    - Same CRUD endpoints for `/api/v1/policies/endowment` and `/api/v1/policies/house`
    - Commercial: `GET /api/v1/policies/commercial` (query params `customerNumber`, `policyNumber`, `postcode` supporting all 4 inquiry modes `01ICOM`/`02ICOM`/`03ICOM`/`05ICOM`), `GET /api/v1/policies/commercial/{customerNumber}/{policyNumber}`, `POST /api/v1/policies/commercial`, `DELETE /api/v1/policies/commercial/{customerNumber}/{policyNumber}` (no PUT — returns 405)
  - Every response includes `returnCode` (`00`, `01`, `02`, `70`, `90`, `98`, `99`) and `message` for full traceability to COBOL `CA-RETURN-CODE`.
- **Frontend (`modernized/frontend`):** React 18 + TypeScript + Vite, React Router, styled cleanly to match the provided Figma design, served in production by Nginx (with `/api/` reverse-proxied to the Cloud Run backend URL and `/health` endpoint).
- **Containerization & CI/CD:** Multi-stage Dockerfiles for backend and frontend, GitHub Actions CI/CD deploying both services to Google Cloud Run via `GCP_SA_KEY`, followed by autonomous post-deployment Playwright E2E verification (~20 scripts derived strictly from this document).
