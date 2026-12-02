## Activity-диаграмма

```mermaid
flowchart TD
    a([Начало]) --> b["Проверить тип, адресата и текст"]
    b --> c{"Общие поля заполнены?"}
    c -->|нет| x["Вернуть исключение"]
    c -->|да| d["Получить канал из фабрики"]
    d --> e{"Канал поддерживает адресата?"}
    e -->|нет| f["Вернуть результат с ошибкой адреса"]
    e -->|да| g["Вызвать send и вернуть результат"]
    f --> z([Конец])
    g --> z
    x --> z
```

## Диаграмма классов

```mermaid
classDiagram
    class NotificationService {
        +notify(NotificationRequest) NotificationResult
    }
    class ChannelFactory {
        +get(ChannelType) NotificationChannel
    }
    class NotificationChannel {
        <<interface>>
        +supports(NotificationRequest) boolean
        +send(NotificationRequest) NotificationResult
    }
    class EmailChannel
    class SmsChannel
    class InternalChannel
    class PushChannel
    class NotificationRequest
    class NotificationResult
    class ChannelType {
        <<enumeration>>
        EMAIL
        SMS
        INTERNAL
        PUSH
    }
    NotificationService --> ChannelFactory
    NotificationService ..> NotificationRequest
    NotificationService ..> NotificationResult
    ChannelFactory --> NotificationChannel
    ChannelFactory ..> ChannelType
    EmailChannel ..|> NotificationChannel
    SmsChannel ..|> NotificationChannel
    InternalChannel ..|> NotificationChannel
    PushChannel ..|> NotificationChannel
```

