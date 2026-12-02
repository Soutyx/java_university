# Связь правил с тестами

| Правило | Метод JUnit |
|---|---|
| 79,99 ещё относится к пониженной ветке | `belowKpiBoundary` |
| 80,00 входит в повышенную ветку | `kpiBoundaryIsInclusive` |
| 80,01 сохраняет повышенный коэффициент | `aboveKpiBoundary` |
| Стаж 5 лет даёт коэффициент 1,30 | `seniorCoefficientStartsAtFiveYears` |
| Стаж 4 года ещё не даёт надбавку | `seniorCoefficientDoesNotApplyAtFourYears` |
| Премия при нулевом окладе равна нулю | `zeroSalary` |
| Отрицательные оклад, KPI и стаж отклоняются | `rejectsNegativeSalary`, `rejectsNegativeKpi`, `rejectsNegativeTenure` |
| Рейтинг должен быть от 1 до 5 | `rejectsRatingOutsideRange` |
| KPI не может быть NaN | `rejectsSpecialKpi` |
| Рейтинг меняет базовую премию | `ratingAffectsBaseBonus` |

