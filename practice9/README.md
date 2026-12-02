# Практическая работа 9

Коллекции Java и операции над объектами предметной области

Вариант 5 (76 mod 8 + 1). Категория EXTRA допускает до 30 единиц на позицию. Ограничение действует при добавлении карточки и при приходе. Для остальных категорий остаток должен быть неотрицательным.

## Сборка без Maven

Нужен JDK 21 или новее. Команды запускаются из папки работы.

```bash
mkdir -p out
find src -name "*.java" > out/sources.txt
javac --release 21 -encoding UTF-8 -d out @out/sources.txt
java -cp out ru.edu.pr06.SelfCheck
```

В Windows из CMD можно запустить `run_selfcheck.bat`. В Linux и macOS работает `bash run_selfcheck.sh`. У обоих скриптов есть режимы `--data` и `--interactive`.

SelfCheck: 35 успешных проверок, включая сценарии из `data/sample.csv`.

[Диаграммы](DIAGRAMS.md) · [Решения](DECISIONS.md) · [Краткий отчёт](REPORT.md)

