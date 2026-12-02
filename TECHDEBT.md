# Tech Debt

## TD-002 — Migrate test suite from JUnit 4 to JUnit 5

### Description

The entire test suite — **1,456 test files across all modules** — uses JUnit 4. There is zero
JUnit 5 (Jupiter) usage. The project runs on Spring Boot 4.1.0 which ships JUnit 5 as the
default and excludes `junit-vintage-engine` from `spring-boot-starter-test`. To keep tests
running, `junit-vintage-engine` was explicitly re-added in two POMs with the comment
_"needed for JUnit4 execution"_. This is a bridging workaround, not a long-term solution.

**Why this is urgent:**
JUnit 4 support (`@RunWith(SpringRunner.class)`, `SpringJUnit4ClassRunner`, etc.) is
deprecated in Spring Framework 7 and is expected to be removed in Spring Framework 8.
Since this repo already runs on Spring Boot 4.1.0 (Spring Framework 7.x), the deprecation
is active now. When Spring 8 / Spring Boot 5 lands, the test suite will fail to compile
without this migration being done first.

**Current pain points:**
- `junit-vintage-engine` is not guaranteed to be maintained indefinitely; its removal in a
  future Spring Boot release would break the entire test suite at once.
- PowerMock 2.0.9 (used in the `spin` module) has no JUnit 5 native support and would need
  to be replaced with Mockito's `mockStatic`/`mockConstruction` API.
- A custom `ProcessEngineRuleRunner` extends `BlockJUnit4ClassRunner` — a JUnit 4 internal
  class with no JUnit 5 equivalent; it needs to be rewritten as a `@ExtendWith` extension.
- `@Rule`/`@ClassRule` (used in 573+ files, e.g. `RuleChain`) must be replaced with JUnit 5
  lifecycle annotations and extensions.
- `@RunWith(Parameterized.class)` (109 files) must be replaced with
  `@ParameterizedTest` + `@MethodSource` / `@CsvSource`.
- `@RunWith(SpringRunner.class)` / `@RunWith(SpringJUnit4ClassRunner.class)` (58 files) must
  be replaced with `@ExtendWith(SpringExtension.class)`.
- 2 `@Suite`-based test suites must be rewritten using `@Suite` from JUnit Platform.

**Module breakdown:**

| Module | JUnit 4 test files |
|---|---|
| `engine` | 1,096 |
| `engine-rest` | 135 |
| `spring-boot-starter` | 127 |
| `spin` | 45 |
| `clients` | 21 |
| `engine-spring` | 20 |
| `engine-plugins` | 10 |
| `test-utils` | 2 |
| **Total** | **1,456** |

### Acceptance Criteria

- `junit:junit` dependency is removed from all POMs.
- `junit-vintage-engine` is removed from all POMs.
- `spring-boot-starter-test` and `junit-vintage-engine` in `starter-test/pom.xml` are
  changed from `compile` scope to `test` scope, so test infrastructure is no longer
  leaked onto consumers' production compile classpaths.
- PowerMock is removed from all POMs; any static/constructor mocking is replaced with
  Mockito's `mockStatic` / `mockConstruction`.
- `ProcessEngineRuleRunner` is rewritten as a JUnit 5 `@ExtendWith` extension.
- All `@RunWith` annotations are replaced with the appropriate JUnit 5 equivalent
  (`@ExtendWith`, `@SpringBootTest`, `@ParameterizedTest`, etc.).
- All `@Rule` / `@ClassRule` usages are replaced with JUnit 5 lifecycle or extension equivalents.
- All parameterized tests use `@ParameterizedTest` with an appropriate source annotation.
- All test suites are rewritten using the JUnit Platform `@Suite` mechanism.
- The full test suite passes: `mvn test` green across all modules with no vintage engine.

### Estimation

**120–160 hours**

 > The wide range reflects uncertainty around the `engine` module (1,096 files, complex
> `@Rule` chains, parameterized tests) which is the dominant cost driver. The other
> modules (~360 files) are estimated at 30–40 hours. Recommend tackling module by module,
> starting with `engine-plugins` and `clients` as low-risk pilots (note: `test-utils` is
> removed as part of TD-003).
