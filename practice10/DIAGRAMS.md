## Activity-диаграмма

```mermaid
flowchart TD
    start([Начало]) --> req["Получить запрос доставки"]
    req --> factory["Подобрать политику по типу доставки"]
    factory --> supports{"Политика поддерживает запрос?"}
    supports -->|нет| err["Сообщить об отказе"]
    supports -->|да| cost["Вызвать calculateCost у политики"]
    cost --> out["Вернуть стоимость"]
    out --> endNode([Конец])
    err --> endNode
```

## Диаграмма классов

```mermaid
classDiagram
    class DeliveryService {
        -DeliveryPolicyFactory factory
        +calculate(DeliveryRequest) double
    }
    class DeliveryPolicyFactory {
        +get(DeliveryType) DeliveryPolicy
    }
    class DeliveryPolicy {
        <<interface>>
        +supports(DeliveryRequest) boolean
        +calculateCost(DeliveryRequest) double
    }
    class StandardCourierPolicy
    class ExpressPolicy
    class PickupPolicy
    class LockerPolicy {
        -double MIN_COST
        -double COST_PER_KM
        +supports(DeliveryRequest) boolean
        +calculateCost(DeliveryRequest) double
    }
    class DeliveryRequest {
        +type() DeliveryType
        +distanceKm() double
        +weightKg() double
        +orderAmount() double
    }
    class DeliveryType {
        <<enumeration>>
        STANDARD
        EXPRESS
        PICKUP
        LOCKER
    }
    DeliveryService --> DeliveryPolicyFactory
    DeliveryService ..> DeliveryPolicy
    DeliveryService ..> DeliveryRequest
    DeliveryPolicyFactory ..> DeliveryPolicy
    StandardCourierPolicy ..|> DeliveryPolicy
    ExpressPolicy ..|> DeliveryPolicy
    PickupPolicy ..|> DeliveryPolicy
    LockerPolicy ..|> DeliveryPolicy
    DeliveryRequest --> DeliveryType
```

