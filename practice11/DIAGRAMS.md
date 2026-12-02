## Activity-диаграмма

```mermaid
flowchart TD
    start([Начало]) --> open["Открыть файл и пропустить заголовок"]
    open --> read["Читать следующую строку"]
    read --> eof{"Конец файла?"}
    eof -->|да| result["Вернуть ImportResult"]
    result --> endNode([Конец])
    eof -->|нет| skip{"Пустая строка или комментарий?"}
    skip -->|да| read
    skip -->|нет| parse["Разобрать карточку и проверить поля"]
    parse --> valid{"Поля корректны?"}
    valid -->|нет| log["Записать номер строки и причину"]
    valid -->|да| duplicate{"ИНН уже встречался?"}
    duplicate -->|да| log
    duplicate -->|нет| save["Добавить карточку"]
    save --> read
    log --> read
```

## Диаграмма классов

```mermaid
classDiagram
    class ClientImporter {
        -ClientParser parser
        -ClientValidator validator
        +importFromFile(Path) ImportResult
    }
    class ClientParser {
        +parse(String, int) ClientRecord
    }
    class ClientValidator {
        -int MAX_EMAIL_LENGTH
        +validate(ClientRecord, int)
    }
    class ClientRecord {
        +inn() String
        +name() String
        +email() String
    }
    class ImportResult {
        +getAccepted() int
        +getRejected() int
        +getErrors() List~String~
        +getRecords() List~ClientRecord~
    }
    ClientImporter --> ClientParser
    ClientImporter --> ClientValidator
    ClientImporter ..> ImportResult
    ClientParser ..> ClientRecord
    ClientValidator ..> ClientRecord
    ImportResult "1" --> "0..*" ClientRecord
```

