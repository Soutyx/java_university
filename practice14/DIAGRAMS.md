## Activity-диаграмма

```mermaid
flowchart TD
    a([Начало]) --> b["Выбрать 79,99 и 80,00, проверить стаж 4 и 5 лет"]
    b --> c["Записать ожидаемую премию в отдельных тестах"]
    c --> d{"Строгое сравнение ломает тест для 80,00?"}
    d -->|да| e["Включить 80,00 в повышенную ветку"]
    d -->|нет| c
    e --> f["Запустить все тесты"]
    f --> z([Конец])
```

## Диаграмма классов

```mermaid
classDiagram
    class BonusCalculatorTest {
        +kpiBoundaryIsInclusive()
        +seniorCoefficientStartsAtFiveYears()
        +ratingAffectsBaseBonus(rating, expected)
    }
    class BonusCalculator {
        +calculate(EmployeePerformance) double
    }
    class EmployeePerformance {
        +salary() double
        +kpiPercent() double
        +rating() int
        +years() int
    }
    BonusCalculatorTest ..> BonusCalculator : проверяет
    BonusCalculator ..> EmployeePerformance : читает
```

