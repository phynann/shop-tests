# Lab-06 notes

Fill this file in while you work. The grader reads it.

## Bugs found in `src/main` (Tasks 1 to 5)

Do not fix them yet: write down the class, what you expected and what happened. The challenge is where you fix bugs.

-

## Task 3: the strict-stubs failure

Paste the `UnnecessaryStubbingException` message here, then say how you fixed the test.

```text
[ERROR] ProductServiceTest.getReturnsExistingProduct
org.mockito.exceptions.misusing.UnnecessaryStubbingException:
Unnecessary stubbings detected.
Clean & maintainable test code requires zero unnecessary code.
Following stubbings are unnecessary (click to navigate to relevant line of code):
  1. -> at edu.itc.shop.service.ProductServiceTest.getReturnsExistingProduct(ProductServiceTest.java:61)
Please remove unnecessary stubbings or use 'lenient' strictness. More info: javadoc for UnnecessaryStubbingException class.
```

Fixed by removing the unnecessary stubbing of `prices.currentPrice(...)` from `getReturnsExistingProduct()` — `get()` never calls the price client, so the stub was dead code. After removal, all 7 tests pass.

## Task 4: how long do the tests take?

| Test class | Kind | Time |
|------------|------|------|
| MoneyTest | unit | 0.004 s (added in Task 5; no Task 1 baseline is present) |
| ProductControllerTest | web slice | 0.222 s |
| ProductRepositoryTest | JPA slice | 0.209 s |
| ProductQueryTest | JPA slice with SQL fixture | 1.366 s |
| JwtFilterTest | web slice with security | 1.802 s |

The slice-test timings are Surefire's per-class elapsed times. A direct timing comparison
with Task 1 is not possible because its original `MoneyTest` and test report are not present here.

## Task 5: coverage

Line coverage of the whole project: 96.3 %

The three classes with the lowest coverage:

1. `JwtService` — 83.9 %
2. `PriceClient` — 87.5 %
3. `ProductController` — 90.0 %

## Other observations

-
