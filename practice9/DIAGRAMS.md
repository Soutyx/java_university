## Activity-диаграмма

```mermaid
flowchart TD
    start([Начало]) --> op["Получить тип операции, код и количество"]
    op --> find["Найти позицию по коду"]
    find --> exists{"Позиция существует?"}
    exists -->|нет| err["Сообщить об ошибке"]
    exists -->|да| qty{"Количество положительное?"}
    qty -->|нет| err
    qty -->|да| kind{"Приход?"}
    kind -->|да| extra{"Категория EXTRA и новый остаток больше 30?"}
    extra -->|да| err
    extra -->|нет| fits{"Новый остаток помещается в int?"}
    kind -->|нет| reserve{"Остатка хватает для выдачи?"}
    fits -->|да| add["Увеличить остаток"]
    fits -->|нет| err
    reserve -->|да| subtract["Уменьшить остаток"]
    reserve -->|нет| err
    add --> log["Добавить StockMovement"]
    subtract --> log
    log --> endNode([Конец])
    err --> endNode
```

## Диаграмма классов

```mermaid
classDiagram
    class Warehouse {
        -int EXTRA_LIMIT
        -Map items
        -List~StockMovement~ movements
        +addItem(StockItem)
        +receive(String, int)
        +issue(String, int)
        +findByCategory(Category) List~StockItem~
        +totalsByCategory() Map
        +codes() Set~String~
        -checkExtra(Category, long)
        +itemsCount() int
        +movementsCount() int
    }
    class StockItem {
        -String code
        -String name
        -Category category
        -int quantity
        +increase(int)
        +decrease(int)
        +equals(Object) boolean
        +hashCode() int
    }
    class StockMovement {
        +itemCode() String
        +type() MovementType
        +quantity() int
    }
    class Category {
        <<enumeration>>
        COMPUTER
        DISPLAY
        PERIPHERAL
        NETWORK
        EXTRA
    }
    class MovementType {
        <<enumeration>>
        RECEIVE
        ISSUE
    }
    Warehouse "1" --> "0..*" StockItem : каталог
    Warehouse "1" --> "0..*" StockMovement : журнал
    StockItem --> Category
    StockMovement --> MovementType
    Warehouse ..> Category
```

