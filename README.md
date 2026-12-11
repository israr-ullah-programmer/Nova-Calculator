# NOVA · Ultra Smart Calculator

A Java Swing calculator workspace with a dark, responsive desktop interface. It uses only the Java standard library: no Python runtime, package downloads, or third-party plotting dependency is needed.

## Run

Install a JDK (Java 17 or newer), then from the project folder:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac -d out src\main\java\com\ultrasmartcalculator\*.java
java -cp out com.ultrasmartcalculator.UltraSmartCalculator
```

On Windows, double-click **Run Calculator.bat** in the project folder. It compiles the Java sources and launches the app; Java 17 or newer must be installed and available on `PATH`.

Run the focused expression-engine checks:

```powershell
javac -d out src\main\java\com\ultrasmartcalculator\*.java src\test\java\com\ultrasmartcalculator\ExpressionEngineTest.java
java -cp out com.ultrasmartcalculator.ExpressionEngineTest
```

## Included

- Scientific expressions: arithmetic, parentheses, implicit multiplication, powers, factorial, common trig/hyperbolic/log functions, roots, constants, variables, and degree/radian selection.
- Live expression preview, simple percentage/tip phrasing, calculation summaries, clipboard copy, and locally persisted history.
- 2D Cartesian function plots with multiple curves, adjustable x-range, and approximate sign-change root/intersection markers.
- A Math & Science Lab with derivative estimates, adjustable-interval left/right/midpoint/trapezoid/Simpson integration, bisection and Newton root-finding, and linear/quadratic equation solvers including complex roots.
- Vector dot/cross products, projection, magnitude and a 2D arrow/parallelogram visualization. The 2×2 matrix determinant is also visualized as signed area; inverse, transpose, trace and eigenvalues are available.
- A 3D wireframe surface plot for z=f(x,y), plus an interactive unit-circle view, triangle and circle geometry, and physics calculators (forces, energy, weight, Ohm's law, power, work, density, pressure and free fall).
- Arbitrary-precision factorial, permutations, combinations and Fibonacci sequence generation.
- Offline length, mass, temperature, volume, and time conversions.
- Fixed-rate loan payment estimates, descriptive statistics (including quartiles and 1.5×IQR outliers), base conversion, and bitwise operations.
- About page for Israr Ullah and contact information.

History is stored in `.ultra-smart-calculator\history.tsv` under the current user's home directory.

## Scope notes

This is a useful offline foundation, not a claim that every feature in the original wish list is implemented. Calculus and graphing are numerical; 3D plots are wireframe and are not rotatable yet. Symbolic algebra/calculus, cubic and higher polynomial solving, full matrix decompositions, statistical distributions/regression charts, parametric/polar plots, camera/voice/handwriting OCR, live market rates, cloud sync, collaboration, and AI tutoring need further implementation or dedicated libraries/services. Python's NumPy, pandas, and Matplotlib are not required for this Java-only build; plots are rendered with Java2D.
