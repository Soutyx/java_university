# Практическая работа 10

Интерфейсы, полиморфизм и замена условной логики

Вариант 5 (76 mod 8 + 1). Четвёртый способ доставки — LOCKER. Его минимальная стоимость составляет 30, ставка принята равной 10 за километр. Стоимость — большее из 30 и произведения расстояния на ставку.

## Сборка без Maven

Нужен JDK 21 или новее. Команды запускаются из папки работы.

```bash
mkdir -p out
find src -name "*.java" > out/sources.txt
javac --release 21 -encoding UTF-8 -d out @out/sources.txt
java -cp out ru.edu.pr07.SelfCheck
```

В Windows из CMD можно запустить `run_selfcheck.bat`. В Linux и macOS работает `bash run_selfcheck.sh`. У обоих скриптов есть режимы `--data` и `--interactive`.

SelfCheck: 36 успешных проверок, включая сценарии из `data/sample.csv`.

[Диаграммы](DIAGRAMS.md) · [Решения](DECISIONS.md) · [Краткий отчёт](REPORT.md)

