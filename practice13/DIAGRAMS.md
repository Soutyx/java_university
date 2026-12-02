## Activity-диаграмма

```mermaid
flowchart TD
    a([Начало]) --> b["Проверить дату, порядок границ и длительность 30 минут — 8 часов"]
    b --> c{"Время допустимо?"}
    c -->|нет| x["Вернуть ошибку"]
    c -->|да| d["Найти брони выбранной комнаты"]
    d --> e{"Есть пересечение или буфер меньше заданного?"}
    e -->|да| f["Вернуть конфликт с ID брони"]
    e -->|нет| g["Сохранить новую бронь"]
    f --> z([Конец])
    g --> z
    x --> z
```

## Диаграмма классов

```mermaid
classDiagram
    class BookingService {
        +book(room, start, end, clockNow) Booking
        +isAvailable(room, start, end, clockNow) boolean
        +overlaps(aStart, aEnd, bStart, bEnd) boolean
    }
    class BookingRepository {
        +save(Booking)
        +findByRoom(String) List~Booking~
    }
    class Booking {
        +id() String
        +roomId() String
        +duration() Duration
    }
    BookingService --> BookingRepository
    BookingRepository "1" --> "0..*" Booking
```

