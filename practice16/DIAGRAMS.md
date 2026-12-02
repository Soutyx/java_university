## Activity-диаграмма

```mermaid
flowchart TD
    a([Начало]) --> b["Проверить размер пула от 1 до 8"]
    b --> c["Создать фиксированный пул"]
    c --> d["Отправить одну Callable на документ"]
    d --> e{"Есть непрочитанный Future?"}
    e -->|да| f{"Future.get завершился успешно?"}
    f -->|да| e
    f -->|нет| g["Записать ошибку документа"]
    g --> e
    e -->|нет| h["Закрыть пул в finally и вернуть итоги"]
    h --> z([Конец])
```

## Диаграмма классов

```mermaid
classDiagram
    class BatchProcessor {
        -int poolSize
        +processAll(List~Document~) BatchResult
    }
    class DocumentProcessor {
        +process(Document) ProcessingResult
    }
    class BatchResult {
        -AtomicInteger successCount
        -Map errors
        +successCount() int
        +errorCount() int
        +errors() Map
    }
    class Document
    class ProcessingResult
    BatchProcessor --> DocumentProcessor
    BatchProcessor ..> BatchResult
    BatchProcessor ..> Document
    DocumentProcessor ..> ProcessingResult
```

