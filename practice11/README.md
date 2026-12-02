# Практическая работа 11

Файлы, исключения и устойчивый пакетный импорт

Вариант 5 (76 mod 8 + 1). Дополнительная проверка строки — email до 30 символов включительно. Повторный ИНН отклоняется, первая корректная карточка сохраняется.

## Сборка без Maven

Нужен JDK 21 или новее. Команды запускаются из папки работы.

```bash
mkdir -p out
find src -name "*.java" > out/sources.txt
javac --release 21 -encoding UTF-8 -d out @out/sources.txt
java -cp out ru.edu.pr08.SelfCheck
```

В Windows из CMD можно запустить `run_selfcheck.bat`. В Linux и macOS работает `bash run_selfcheck.sh`. У обоих скриптов есть режимы `--data` и `--interactive`.

SelfCheck: 37 успешных проверок, включая сценарии из `data/sample.csv`.

[Диаграммы](DIAGRAMS.md) · [Решения](DECISIONS.md) · [Краткий отчёт](REPORT.md)

