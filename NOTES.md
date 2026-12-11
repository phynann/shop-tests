# Lab-06 notes

Fill this file in while you work. The grader reads it.

## Bugs found in `src/main` (Tasks 1 to 5)

Do not fix them yet: write down the class, what you expected and what happened. The challenge is where you fix bugs.

-

## Task 3: the strict-stubs failure

Paste the `UnnecessaryStubbingException` message here, then say how you fixed the test.

```text

```

## Task 4: how long do the tests take?

| Test class | Kind | Time |
|------------|------|------|
| MoneyTest | unit | Not available: Task 1 test/report is absent from this checkout |
| ProductControllerTest | web slice | 0.222 s |
| ProductRepositoryTest | JPA slice | 0.209 s |
| ProductQueryTest | JPA slice with SQL fixture | 1.366 s |
| JwtFilterTest | web slice with security | 1.802 s |

The slice-test timings are Surefire's per-class elapsed times. A direct timing comparison
with Task 1 is not possible because its `MoneyTest` and test report are not present here.

## Task 5: coverage

Line coverage of the whole project: ... %

The three classes with the lowest coverage:

1.
2.
3.

## Other observations

-
