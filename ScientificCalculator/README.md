# Scientific Calculator (java.lang.Math)

A menu-driven scientific calculator in package `com.chandra.calculator`. It needs Java 8 or newer.

## Features

| Menu | Math class methods |
|---|---|
| Arithmetic | `+ - * / %` with divide-by-zero checks |
| Powers and roots | `Math.pow`, `Math.sqrt`, `Math.cbrt`, n-th root |
| Trigonometry (degrees or radians) | `Math.sin/cos/tan`, `asin/acos/atan`, `sinh/cosh/tanh`, `Math.toRadians/toDegrees` |
| Logarithms | `Math.log`, `Math.log10`, log to any base, `Math.exp`, 10^x |
| Rounding | `Math.ceil`, `Math.floor`, `Math.round`, `Math.rint`, round to N decimal places |
| Factorial / nPr / nCr | loops, `Math.multiplyExact` (overflow check) |
| Other | `Math.abs`, `Math.max/min`, `Math.hypot`, `Math.signum`, `Math.random`, percentage |
| Expression mode | Type a full expression, e.g. `2*sin(30)+sqrt(16)^2`, `5!/(2!*3!)`, `log(1000)+ln(e)`, `pi*2^2` |
| Memory | M+, M-, MR, MC and `ans` (last answer) |
| History | every calculation is kept in an `ArrayList` |
| Constants | `Math.PI`, `Math.E`, `MAX_VALUE` |

Wrong input is handled with a custom `CalculatorException`. Examples: square root of a negative number, log of zero,
tan(90°), asin(2), factorial above 20, unknown functions, missing brackets.

## Concepts used

`java.lang.Math`, classes and objects, enum (`AngleMode`), custom checked exception, `switch`, loops,
recursion (the expression parser uses recursive descent: expression → term → factor), `ArrayList`, `Scanner`.

## Run

- **Windows:** double-click `Run.bat`
- **Eclipse:** File → Import → General → Existing Projects into Workspace → select this folder.
  Then right-click `ScientificCalculator.java` → Run As → Java Application.
