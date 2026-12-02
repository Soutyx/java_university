## Activity-диаграмма

```mermaid
flowchart TD
    start([Начало]) --> params["Получить список, порог и лимит"]
    params --> stream["Создать поток продаж"]
    stream --> filterSales["Оставить сделки с суммой от порога включительно"]
    filterSales --> sortSales["Сортировать по убыванию суммы, при равенстве по первым 30 символам имени менеджера"]
    sortSales --> limitSales["Оставить первые limit сделок"]
    limitSales --> collectSales["Собрать и вернуть новый список"]
    collectSales --> endNode([Конец])
```

## Диаграмма классов

```mermaid
classDiagram
    class SalesAnalyticsService {
        -int MANAGER_PREFIX_LENGTH
        -Comparator~Sale~ BY_AMOUNT
        -Comparator~Sale~ TOP_ORDER
        +topSales(List~Sale~, double, int) List~Sale~
        +maxSale(List~Sale~) Optional~Sale~
        +totalsByManager(List~Sale~) Map
        +averageByRegion(List~Sale~, String) double
        -managerKey(String) String
    }
    class Sale {
        +id() String
        +manager() String
        +region() String
        +amount() double
    }
    SalesAnalyticsService ..> Sale : аналитика продаж
```

