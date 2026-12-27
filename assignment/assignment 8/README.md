# HorizonHR — Assignment 8: Backend Testing and Code Quality

## 1. Assignment Objective

Demonstrate automated backend testing and static code quality analysis in a standalone Spring Boot project using:

- **JUnit 5** unit tests
- **Parameterized tests** (`@ParameterizedTest` with `@CsvSource` and `@ValueSource`)
- **Mockito** repository mocking and interaction verification
- **MockMvc** REST endpoint integration tests
- **JaCoCo** code coverage measurement
- **PMD** static code-quality scanning

## 2. HorizonHR Business Scenario

Instead of a Grade Calculator or Student Service, this assignment adapts the same boundary-value testing objective to a **HorizonHR Leave Eligibility Calculation Service**.

| Original Assignment Mark Boundary | HorizonHR Attendance Percentage (%) | Leave Eligibility Tier | Business Rule |
| --- | --- | --- | --- |
| `< 0` or `> 100` | `< 0` or `> 100` | *(Exception)* | Throws `IllegalArgumentException` |
| `0` – `49` | `0%` – `49%` | `INELIGIBLE` | Cannot request paid annual leave without HR exception (max 0 days) |
| `50` – `74` | `50%` – `74%` | `CONDITIONAL` | Max **5 days** per request; requires manager + HR review |
| `75` – `100` | `75%` – `100%` | `ELIGIBLE` | Up to available leave balance; standard manager approval |

## 3. Project Structure

```text
assignment 8/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/com/horizonhr/
    │   │   ├── Assignment8Application.java
    │   │   ├── controller/LeaveEligibilityController.java
    │   │   ├── dto/
    │   │   │   ├── LeaveEligibilityRequest.java
    │   │   │   ├── LeaveEligibilityResponse.java
    │   │   │   └── TierResponse.java
    │   │   ├── entity/
    │   │   │   ├── EmployeeLeaveRecord.java
    │   │   │   └── LeaveEligibilityTier.java
    │   │   ├── exception/
    │   │   │   ├── EmployeeNotFoundException.java
    │   │   │   └── GlobalExceptionHandler.java
    │   │   ├── repository/
    │   │   │   ├── EmployeeLeaveRepository.java
    │   │   │   └── InMemoryEmployeeLeaveRepository.java
    │   │   └── service/LeaveEligibilityService.java
    │   └── resources/application.properties
    └── test/java/com/horizonhr/
        ├── LeaveEligibilityControllerTest.java
        ├── LeaveEligibilityServiceMockitoTest.java
        └── LeaveEligibilityServiceTest.java
```

## 4. Technologies

- Java 21
- Spring Boot 3.4.2 (Web, Validation, Test)
- JUnit 5 & AssertJ
- Mockito (`@ExtendWith(MockitoExtension.class)`)
- Spring MockMvc (`@SpringBootTest` + `@AutoConfigureMockMvc`)
- JaCoCo Maven Plugin `0.8.12`
- Apache Maven PMD Plugin `3.25.0` (PMD `7.3.0`)

## 5. Test Cases Executed (26 Tests Total — 0 Failures, 0 Errors)

| Test Class | Tests Run | Focus |
| --- | ---: | --- |
| `LeaveEligibilityServiceTest` | 14 | `@CsvSource` boundaries (`0, 49, 50, 74, 75, 100`), `@ValueSource` invalid attendance (`-100, -1, 101, 150`), non-positive requested days (`0, -1, -5`), null/blank employee ID |
| `LeaveEligibilityServiceMockitoTest` | 7 | Mocked `EmployeeLeaveRepository` with stubbing and `verify(..., times(1))` / `verify(..., never())` for eligible, conditional, cap-exceeded, ineligible, insufficient balance, missing employee, and invalid input short-circuit |
| `LeaveEligibilityControllerTest` | 5 | MockMvc tests for `GET /api/leave-eligibility/tier` (`200`, `400`) and `POST /api/leave-eligibility/evaluate` (`200`, `404`, `400` with `fieldErrors`) |

## 6. How to Run Tests, Coverage & Code Quality Scan

```powershell
# Run tests + generate JaCoCo report (target/site/jacoco/index.html)
mvn test

# Run tests + JaCoCo + PMD static analysis (target/pmd.xml)
mvn test pmd:pmd
```

*(Generated `target/` artifacts are intentionally excluded from Git via `.gitignore`.)*

## 7. Actual JaCoCo Code Coverage Results

Measured from `target/site/jacoco/jacoco.csv` after running `mvn test pmd:pmd`:

| Metric | Covered | Total | Coverage |
| --- | ---: | ---: | ---: |
| **Instructions** | 469 | 481 | **97.51%** |
| **Branches** | 24 | 26 | **92.31%** |
| **Lines** | 96 | 100 | **96.00%** |
| **Methods** | 30 | 32 | **93.75%** |

### Highlight — Core Business Class (`LeaveEligibilityService`)

- Instructions: `149 / 149` (100%)
- Branches: `22 / 22` (100%)
- Lines: `35 / 35` (100%)
- Methods: `5 / 5` (100%)

Uncovered code comes from `Assignment8Application.main(...)`, unused getter `EmployeeLeaveRecord.getDepartment()`, the null guard in `InMemoryEmployeeLeaveRepository`, and the `ELIGIBLE` branch expression inside `LeaveEligibilityController.getTier`.

### What Code Coverage Does — and Does Not — Prove

- **What it proves:** Which bytecode instructions, lines, branches, and methods were executed at least once during the test run. It is useful for spotting untested paths (dead code, forgotten error branches).
- **What it does NOT prove:** That assertions are correct, that business rules match real HR requirements, that all edge cases (e.g., concurrency, leap years, holiday calendars) are handled, or that the code is free of bugs. High coverage is necessary confidence, never a guarantee of correctness.

## 8. Actual PMD Code-Quality Scan Results

Executed **PMD 7.3.0** (`bestpractices.xml`, `errorprone.xml`, `codestyle.xml`). Results from `target/pmd.xml`:

- **Total Violations:** `64`
- **Severity Breakdown:**
  - **High / Critical (Priority 1–2):** `0`
  - **Low / Style & Minor Error-Prone (Priority 3):** `64`

| Ruleset | Rule | Count | Severity | Meaning & Follow-Up |
| --- | --- | ---: | --- | --- |
| Error Prone | `UseLocaleWithCaseConversions` | 2 | Medium (worth fixing) | `toUpperCase()` without `Locale.ROOT` can behave unexpectedly under Turkish/other locales. |
| Error Prone | `MissingSerialVersionUID` | 1 | Low | `EmployeeNotFoundException` extends `RuntimeException` without a `serialVersionUID`. |
| Code Style | `MethodArgumentCouldBeFinal` | 28 | Low | Method parameters not reassigned; team-preference style rule. |
| Code Style | `LocalVariableCouldBeFinal` | 11 | Low | Local variables not reassigned; team-preference style rule. |
| Code Style | `LongVariable` | 11 | Low | Descriptive names like `leaveEligibilityService` exceed PMD's default 17-char threshold. |
| Code Style | `OnlyOneReturn` | 6 | Low | Early guard returns in `evaluateLeaveRequest` improve readability despite single-return rule. |
| Code Style | `ShortVariable` | 3 | Low | Short names like `ex` in exception handlers. |
| Code Style | `AtLeastOneConstructor` | 2 | Low | Utility/Spring classes relying on default constructor. |

> **SonarQube limitation:** SonarQube was not installed/running in this local environment, so PMD (`maven-pmd-plugin:3.25.0`) was used instead to produce actual, reproducible static analysis findings.

## 9. Limitations & Conclusions

- All 26 unit, parameterized, Mockito, and MockMvc tests pass.
- JaCoCo verified 100% line and branch coverage on `LeaveEligibilityService` and 97.51% instruction coverage overall.
- PMD reported zero Priority 1/2 defects; the single actionable production-hygiene finding is specifying `Locale.ROOT` on `toUpperCase()` calls.
- Because this project uses an in-memory repository, database persistence/transaction testing is covered separately in Days 32–33.
