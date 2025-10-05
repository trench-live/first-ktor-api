# Документация к FIRST_KOTLIN_API

## Базовый URL
`http://localhost:8080/api`
## Аутентификация
Большинство эндпоинтов требуют JWT аутентификации. Для получения токена используйте эндпоинт `/auth/login`.

---
# Postman
[Коллекция](https://www.postman.com/orbital-module-geoscientist-71358685/workspace/college/collection/28285898-092a4727-0654-4a4d-8750-3cb1b981aa88?action=share&creator=28285898&active-environment=28285898-63abef08-c282-45fc-b78d-5a1b4a86507a)
## Структура коллекции Postman
First-Kotlin-API/  
├── 📁 Users/  
│   ├── 📁 Login/  
│   ├── 📁 Refresh/  
│   ├── 📁 Logout/  
│   ├── 📁 Create/  
│   ├── 📁 Read/  
│   ├── 📁 Update/  
│   └── 📁 Delete/  
├── 📁 Products/  
│   ├── 📁 Create/  
│   ├── 📁 Read/  
│   ├── 📁 Update/  
│   └── 📁 Delete/  
├── 📁 Orders/  
│   ├── 📁 Create/  
│   ├── 📁 Read/  
│   ├── 📁 Update/  
│   └── 📁 Delete/  
└── 📁 Data-Driven/  
     └── 📁 Create User/
## Скриншот выполненных тестов
![img_1.png](meta/passed_tests.png)
## Описание
***Для удобства, каждый тест изолирован методом разделения на этапы Preparation, Process, Clean up.***

***Реализованы как положительные, так и негативные тесты***

***По умолчанию создаётся admin пользователь с данными***  
```[name] = Admin User```  
```[email] = admin@example.com```  
```[password] = admin123```
## Рекомендации по использовании
* Запускать Data-Driven тесты отдельно от остальных.

---
## Эндпоинты аутентификации
### 1. Логин
```
curl -X POST "[http://localhost:8080/api/auth/login](http://localhost:8080/api/auth/login)"  
-H "Content-Type: application/json"  
-d '{  
"email": "[user@example.com](https://mailto:user@example.com/)",  
"password": "password123"  
}'
```
**Ответ (200 OK):**
```
{
  "access_token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refresh_token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "token_type": "Bearer"
}
```
**Ошибки:**
- `400 Bad Request` - если email или password отсутствуют
- `401 Unauthorized` - если неверные учетные данные
### 2. Обновление токена
```
curl -X POST "http://localhost:8080/api/auth/refresh" \
  -H "Content-Type: application/json" \
  -d '{
    "refresh_token": "your_refresh_token"
  }'
```
**Ответ (200 OK):**
```
{
  "access_token": "new_access_token",
  "refresh_token": "new_refresh_token",
  "token_type": "Bearer"
}
```
**Ошибки:**
- `400 Bad Request` - если refresh_token отсутствует
- `401 Unauthorized` - если неверный refresh_token
### 3. Выход из системы
```
curl -X POST "http://localhost:8080/api/auth/logout" \
  -H "Authorization: Bearer your_access_token"
```
**Ответ (200 OK):**
```
{
  "message": "Logged out successfully"
}
```
**Ошибки:**
- `400 Bad Request` - если токен отсутствует в заголовке
---
## Эндпоинты пользователей
### 1. Создание пользователя
```
curl -X POST "http://localhost:8080/api/users" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john@example.com",
    "password": "password123"
  }'
```
**Ответ (201 Created):**
```
{
  "id": 1,
  "name": "John Doe",
  "email": "john@example.com"
}
```
**Ошибки:**
- `400 Bad Request` - если не все поля заполнены
- `409 Conflict` - если пользователь с таким email уже существует
### 2. Получение списка пользователей
```
curl -X GET "http://localhost:8080/api/users?page=1&limit=10"
```
**Ответ (200 OK):**
```
[
  {
    "id": 1,
    "name": "John Doe",
    "email": "john@example.com"
  }
]
```
### 3. Получение конкретного пользователя
```
curl -X GET "http://localhost:8080/api/users/1"
```
**Ответ (200 OK):**
```
{
  "id": 1,
  "name": "John Doe",
  "email": "john@example.com"
}
```
**Ошибки:**
- `404 Not Found` - если пользователь не найден
### 4. Обновление пользователя (требует аутентификации)
```
curl -X PUT "http://localhost:8080/api/users/1" \
  -H "Authorization: Bearer your_access_token" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Smith",
    "email": "johnsmith@example.com"
  }'
```
**Ответ (200 OK):**
```
{
  "message": "User updated"
}
```
**Ошибки:**
- `404 Not Found` - если пользователь не найден
- `409 Conflict` - если email уже занят другим пользователем
### 5. Удаление пользователя (требует аутентификации)
```
curl -X DELETE "http://localhost:8080/api/users/1" \
  -H "Authorization: Bearer your_access_token"
```
**Ответ (200 OK):**
```
{
  "message": "User deleted"
}
```
**Ошибки:**
- `404 Not Found` - если пользователь не найден
---
## Эндпоинты продуктов
### 1. Создание продукта (требует аутентификации)
```
curl -X POST "http://localhost:8080/api/products" \
  -H "Authorization: Bearer your_access_token" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Laptop",
    "description": "Gaming laptop",
    "price": 999.99
  }'
```
**Ответ (201 Created):**
```
{
  "id": 1,
  "name": "Laptop",
  "description": "Gaming laptop",
  "price": 999.99
}
```
**Ошибки:**
- `400 Bad Request` - если название отсутствует или цена не положительная
### 2. Получение списка продуктов
```
curl -X GET "http://localhost:8080/api/products?name=laptop"
```
**Ответ (200 OK):**
```
[
  {
    "id": 1,
    "name": "Laptop",
    "description": "Gaming laptop",
    "price": 999.99
  }
]
```

### 3. Получение конкретного продукта
```
curl -X GET "http://localhost:8080/api/products/1"
```
**Ответ (200 OK):**
```
{
  "id": 1,
  "name": "Laptop",
  "description": "Gaming laptop",
  "price": 999.99
}
```
**Ошибки:**
- `404 Not Found` - если продукт не найден
### 4. Обновление продукта (требует аутентификации)
```
curl -X PUT "http://localhost:8080/api/products/1" \
  -H "Authorization: Bearer your_access_token" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Gaming Laptop",
    "price": 1099.99
  }'
```
**Ответ (200 OK):**
```
{
  "message": "Product updated"
}
```
**Ошибки:**
- `404 Not Found` - если продукт не найден
### 5. Удаление продукта (требует аутентификации)
```
curl -X DELETE "http://localhost:8080/api/products/1" \
  -H "Authorization: Bearer your_access_token"
**Ответ (200 OK):**
{
  "message": "Product deleted"
}
```
**Ошибки:**
- `404 Not Found` - если продукт не найден
---
## Эндпоинты заказов
### 1. Создание заказа (требует аутентификации)
```
curl -X POST "http://localhost:8080/api/orders" \
  -H "Authorization: Bearer your_access_token" \
  -H "Content-Type: application/json" \
  -d '{
    "items": [
      {
        "productId": 1,
        "quantity": 2
      },
      {
        "productId": 2,
        "quantity": 1
      }
    ]
  }'
```
**Ответ (201 Created):**
```
{
  "id": 1,
  "userId": 1,
  "items": [
    {
      "productId": 1,
      "productName": "Laptop",
      "quantity": 2,
      "price": 999.99,
      "total": 1999.98
    }
  ],
  "totalAmount": 1999.98,
  "createdAt": "2023-10-01T12:00:00Z"
}
```
**Ошибки:**
- `400 Bad Request` - если заказ не содержит товаров
### 2. Получение заказов пользователя (требует аутентификации)
```
curl -X GET "http://localhost:8080/api/orders" \
  -H "Authorization: Bearer your_access_token"
**Ответ (200 OK):**
[
  {
    "id": 1,
    "userId": 1,
    "items": [...],
    "totalAmount": 1999.98,
    "createdAt": "2023-10-01T12:00:00Z"
  }
]
```
### 3. Получение конкретного заказа (требует аутентификации)
```
curl -X GET "http://localhost:8080/api/orders/1" \
  -H "Authorization: Bearer your_access_token"
**Ответ (200 OK):**
{
  "id": 1,
  "userId": 1,
  "items": [...],
  "totalAmount": 1999.98,
  "createdAt": "2023-10-01T12:00:00Z"
}
```
**Ошибки:**
- `404 Not Found` - если заказ не найден
### 4. Обновление заказа (требует аутентификации)
```
curl -X PUT "http://localhost:8080/api/orders/1" \
  -H "Authorization: Bearer your_access_token" \
  -H "Content-Type: application/json" \
  -d '{
    "items": [
      {
        "productId": 1,
        "quantity": 3
      }
    ]
  }'
```
**Ответ (200 OK):**
```
{
  "id": 1,
  "userId": 1,
  "items": [...],
  "totalAmount": 2999.97,
  "createdAt": "2023-10-01T12:00:00Z",
  "updatedAt": "2023-10-01T14:30:00Z"
}
```
**Ошибки:**
- `404 Not Found` - если заказ не найден
### 5. Удаление заказа (требует аутентификации)
```
curl -X DELETE "http://localhost:8080/api/orders/1" \
  -H "Authorization: Bearer your_access_token"
```
**Ответ (200 OK):**
```
{
  "message": "Order deleted"
}
```
**Ошибки:**
- `404 Not Found` - если заказ не найден