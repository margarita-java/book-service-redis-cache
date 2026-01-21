# Book Management Application with Redis Cache

Учебное CRUD-приложение для управления книгами с использованием  
Spring Boot, Spring MVC, Spring Data JPA и Redis.

Проект реализован в рамках практической работы по теме:  
Разработка с Redis. Кеширование данных в Redis.

---

## 🚀 Функциональность

Приложение позволяет:

- создавать книги с категорией
- переиспользовать существующие категории
- находить книгу по названию и автору (с кешированием в Redis)
- находить список книг по имени категории (с кешированием в Redis)
- обновлять информацию о книге
- удалять книгу по ID
- инвалидировать кеш при создании, обновлении и удалении книг

---

## 🧱 Технологии

- Java 17
- Spring Boot
- Spring MVC
- Spring Data JPA
- Spring Cache
- Redis
- H2 Database
- Maven

---

## 📦 Сущности

### Book
- id
- title
- author
- category

### Category
- id
- name

Связь:  
многие книги → одна категория (`@ManyToOne`)

---

## 🔌 Эндпоинты

### Создать книгу
POST /books

Пример тела запроса:

```json
{
  "title": "Java Basics",
  "author": "John Doe",
  "category": {
    "name": "Programming"
  }
}
```

### Найти книгу по названию и автору (кешируется)
```
GET /books/search?title=Java Basics&author=John Doe
```
### Найти книги по категории (кешируется)
```
GET /books/category/Programming
```
### Обновить книгу
PUT /books/{id}
Пример тела запроса:
```
{
  "title": "Java Advanced",
  "author": "John Doe",
  "category": {
    "name": "Programming"
  }
}
```
### Удалить книгу
```
DELETE /books/{id}
```

## Кеширование в Redis
В проекте используются два кеша:
- bookCache — кеширует результат поиска книги
по ключу: title + ":" + author
- booksByCategoryCache — кеширует список книг
по ключу: categoryName
## Аннотации кеширования
- @Cacheable(value = "bookCache", key = "#title + ':' + #author")
public Book findByTitleAndAuthor(String title, String author)

- @Cacheable(value = "booksByCategoryCache", key = "#categoryName")
public List<Book> findByCategory(String categoryName)
## Инвалидация кеша
Кеш очищается при:
- создании книги
- обновлении книги
- удалении книги
@CacheEvict(value = {"bookCache", "booksByCategoryCache"}, allEntries = true)
## Конфигурация
Файл application.yml:
```
spring:
  datasource:
    url: jdbc:h2:mem:testdb
    driver-class-name: org.h2.Driver
    username: sa
    password: ""

  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true

  redis:
    host: localhost
    port: 6379

  cache:
    type: redis
   
```
## Запуск проекта
1. Убедитесь, что Redis запущен на порту 6379
2. Запустите приложение
3. Используйте Postman для отправки HTTP-запросов
##  Проверка работы Redis
В Redis CLI:
```
keys *
```
Ожидаемые ключи:
bookCache::Java Basics:John Doe
booksByCategoryCache::Programming
## Итог
В проекте реализовано:
- CRUD-приложение для управления книгами
- кеширование поисковых запросов в Redis
- инвалидирование кеша при изменении данных
- переиспользование категорий

## Автор: 
Маргарита Арюткина