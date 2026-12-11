@echo off
setlocal
cd /d "%~dp0"

where java >nul 2>nul
if errorlevel 1 (
    echo Java was not found. Install a JDK 17 or newer, then double-click this file again.
    pause
    exit /b 1
)

if not exist "build\classes" mkdir "build\classes"
if errorlevel 1 (
    echo Could not create the build\classes directory.
    pause
    exit /b 1
)

echo Building NOVA Ultra Smart Calculator...
javac -encoding UTF-8 -d "build\classes" "src\main\java\com\ultrasmartcalculator\ExpressionEngine.java" "src\main\java\com\ultrasmartcalculator\MathTools.java" "src\main\java\com\ultrasmartcalculator\GraphPanel.java" "src\main\java\com\ultrasmartcalculator\VectorPlotPanel.java" "src\main\java\com\ultrasmartcalculator\SurfacePlotPanel.java" "src\main\java\com\ultrasmartcalculator\UnitCirclePanel.java" "src\main\java\com\ultrasmartcalculator\UltraSmartCalculator.java"
if errorlevel 1 (
    echo.
    echo Build failed. Check that JDK 17 or newer is installed and available on PATH.
    pause
    exit /b 1
)

echo Starting calculator...
java -cp "build\classes" com.ultrasmartcalculator.UltraSmartCalculator
if errorlevel 1 (
    echo.
    echo The calculator could not start.
    pause
    exit /b 1
)
endlocal
