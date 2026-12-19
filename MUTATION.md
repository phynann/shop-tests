# Mutation Testing Analysis (`edu.itc.shop.domain` and `edu.itc.shop.service`)

Executed with PIT (`org.pitest:pitest-maven:1.31.0` + `org.pitest:pitest-junit5-plugin:1.2.3`) via:

```bash
./mvnw test-compile org.pitest:pitest-maven:mutationCoverage
```

## Mutation Score: Before vs. After

| Metric | Before | After |
|---|---|---|
| Line Coverage (mutated classes) | 137 / 140 (98%) | 137 / 140 (98%) |
| Generated Mutants | 69 | 69 |
| Killed Mutants | 61 | 69 |
| Surviving / No Coverage | 8 (4 survived, 4 no coverage) | 0 |
| Mutation Score | **88%** | **100%** |
| Test Strength | **94%** | **100%** |

## Surviving & Uncovered Mutants Analyzed (All 8 Killed)

| # | Class | Line | Mutator | Why It Survived | What Changed |
|---|---|---|---|---|---|
| 1 | `edu.itc.shop.service.ProductService` | 70 | `InvertNegsMutator` (removed `-` from `-delta` in `InsufficientStockException`) | Missing assertion: `ProductServiceTest` and `Bug101RestockRegressionTest` only checked `.isInstanceOf(InsufficientStockException.class)` and never verified the exception message containing the requested removal quantity (`-delta`). | Asserted `.hasMessage("Product 1 has 0 in stock, cannot remove 2")` in `ProductServiceTest#restocksAndRejectsShortageOrMissingProduct`. |
| 2 | `edu.itc.shop.domain.Product` | 61 | `ConditionalsBoundaryMutator` (`priceCents < 0` -> `priceCents <= 0`) | Untested boundary: `ProductTest` tested `-1` (rejected) and positive prices (`10`, `4990`), never the `0` boundary. | Constructed `new Product("KB-01", "Keyboard", 0)` and asserted `product.priceCents()` is `0` in `ProductTest#recordsCreationTimeAndChangesStock`. |
| 3 | `edu.itc.shop.domain.Product` | 75 | `EmptyObjectReturnValsMutator` (`Product.id()` returning `0L` instead of `null`) | Missing assertion: no unit test checked `product.id()` on an unsaved `Product` instance (expecting `null`). | Added `assertThat(product.id()).isNull()` in `ProductTest#recordsCreationTimeAndChangesStock`. |
| 4 | `edu.itc.shop.domain.Money` | 33 | `ConditionalsBoundaryMutator` (`amount.signum() < 0` -> `amount.signum() <= 0`) | Untested boundary: `Money.ZERO` is initialized in `<clinit>` before tests run, and no `@Test` method ever constructed `Money.of("0")`. | Added `MoneyTest#zeroAmountIsAllowed` calling `Money.of("0")` and asserting `0.00` / `Money.ZERO`. |
| 5 | `edu.itc.shop.service.PricingService` | 54 | `ConditionalsBoundaryMutator` (`off.value() < 100` -> `off.value() <= 100`) | Untested branch (`NO_COVERAGE`): `PricingServiceTest` had no test covering `discounted()` when `reduced.signum() == 0` at `100 %` discount. | Added `PricingServiceTest#discountedHandlesRoundingAndBoundaries` asserting `discounted(Money.of("10.00"), Percent.of(100))` returns `Money.ZERO` (not `0.01`). |
| 6 | `edu.itc.shop.service.PricingService` | 54 | `ConditionalsBoundaryMutator` (`net.amount().signum() > 0` -> `>= 0`) | Untested branch (`NO_COVERAGE`): `discounted()` was never called with `Money.ZERO` and a discount `< 100 %`. | Asserted `discounted(Money.ZERO, Percent.of(50))` returns `Money.ZERO` (not `0.01`) in `PricingServiceTest#discountedHandlesRoundingAndBoundaries`. |
| 7 | `edu.itc.shop.service.PricingService` | 54 | `NegateConditionalsMutator` (`off.value() < 100` -> `>= 100`) | Untested branch (`NO_COVERAGE`): the minimum-cent floor (`0.01`) for non-free items rounded to zero (`0.01` at `50 %`) was not tested. | Asserted `discounted(Money.of("0.01"), Percent.of(50))` stays `Money.of("0.01")` in `PricingServiceTest#discountedHandlesRoundingAndBoundaries`. |
| 8 | `edu.itc.shop.service.PricingService` | 54 | `NegateConditionalsMutator` (`net.amount().signum() > 0` -> `<= 0`) | Untested branch (`NO_COVERAGE`): the `net.amount().signum() > 0` guard in `freeByRounding` was never exercised. | Killed together with #6 and #7 by testing both `Money.of("0.01")` at `50 %` (`0.01`) and `Money.ZERO` at `50 %` (`0.00`) in `PricingServiceTest#discountedHandlesRoundingAndBoundaries`. |

## Takeaways

Line coverage was already **98%** on `domain` + `service` (and 96.3% project-wide), yet **12%** of mutants survived or had zero coverage in subtle guards (`<` vs `<=` on zero, exception message parameters, `null` IDs before persistence, and the `freeByRounding` minimum-cent floor). Writing boundary and message assertions pushed mutation score from **88% to 100%** with zero remaining non-equivalent survivors.
