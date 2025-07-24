@echo off
REM Script para simular los microservicios en Windows

echo 🚀 Iniciando simulación de microservicios...

REM Verificar si json-server está instalado
where json-server >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo ⚠️  json-server no está instalado. Instalando...
    npm install -g json-server
)

REM Crear directorio para servicios mock
if not exist "mock-services" mkdir mock-services

REM User Service Mock Data
(
echo {
echo   "users": [
echo     {
echo       "id": "user123",
echo       "username": "johndoe",
echo       "email": "john@example.com",
echo       "firstName": "John",
echo       "lastName": "Doe",
echo       "avatar": "/avatars/john.png"
echo     },
echo     {
echo       "id": "user456",
echo       "username": "janedoe",
echo       "email": "jane@example.com",
echo       "firstName": "Jane",
echo       "lastName": "Doe",
echo       "avatar": "/avatars/jane.png"
echo     }
echo   ]
echo }
) > mock-services\users.json

REM Product Service Mock Data
(
echo {
echo   "products": [
echo     {
echo       "id": "prod1",
echo       "name": "Smartphone X",
echo       "description": "Latest smartphone with amazing features",
echo       "price": 999.99,
echo       "category": "Electronics",
echo       "imageUrl": "/products/smartphone.jpg",
echo       "stock": 50
echo     },
echo     {
echo       "id": "prod2",
echo       "name": "Laptop Pro",
echo       "description": "Professional laptop for developers",
echo       "price": 1599.99,
echo       "category": "Electronics",
echo       "imageUrl": "/products/laptop.jpg",
echo       "stock": 25
echo     },
echo     {
echo       "id": "prod3",
echo       "name": "Running Shoes",
echo       "description": "Comfortable running shoes",
echo       "price": 129.99,
echo       "category": "Sports",
echo       "imageUrl": "/products/shoes.jpg",
echo       "stock": 100
echo     }
echo   ]
echo }
) > mock-services\products.json

REM Order Service Mock Data
(
echo {
echo   "orders": [
echo     {
echo       "id": "order1",
echo       "userId": "user123",
echo       "productId": "prod1",
echo       "quantity": 1,
echo       "totalAmount": 999.99,
echo       "status": "DELIVERED",
echo       "orderDate": "2025-01-15T10:30:00",
echo       "deliveryAddress": "123 Main St, City"
echo     },
echo     {
echo       "id": "order2",
echo       "userId": "user123",
echo       "productId": "prod3",
echo       "quantity": 2,
echo       "totalAmount": 259.98,
echo       "status": "SHIPPED",
echo       "orderDate": "2025-01-20T14:45:00",
echo       "deliveryAddress": "123 Main St, City"
echo     }
echo   ]
echo }
) > mock-services\orders.json

REM Notification Service Mock Data
(
echo {
echo   "notifications": [
echo     {
echo       "id": "notif1",
echo       "title": "Order Shipped",
echo       "message": "Your order #order2 has been shipped",
echo       "type": "ORDER_UPDATE"
echo     },
echo     {
echo       "id": "notif2",
echo       "title": "New Promotion",
echo       "message": "50%% off on Electronics this week!",
echo       "type": "PROMOTION"
echo     }
echo   ]
echo }
) > mock-services\notifications.json

REM Crear archivo de rutas
(
echo {
echo   "/api/users/*": "/users/$1",
echo   "/api/products/*": "/products/$1",
echo   "/api/orders/*": "/orders/$1",
echo   "/api/notifications/*": "/notifications/$1"
echo }
) > mock-services\routes.json

echo 📂 Archivos mock creados en mock-services\

echo 🎯 Iniciando servicios mock...

REM Iniciar servicios en background
start "User Service" json-server --watch mock-services\users.json --port 8081 --routes mock-services\routes.json
start "Product Service" json-server --watch mock-services\products.json --port 8082 --routes mock-services\routes.json
start "Order Service" json-server --watch mock-services\orders.json --port 8083 --routes mock-services\routes.json
start "Notification Service" json-server --watch mock-services\notifications.json --port 8084 --routes mock-services\routes.json

echo.
echo ✅ Todos los microservicios mock están iniciándose:
echo 👤 User Service: http://localhost:8081/api/users
echo 🛍️  Product Service: http://localhost:8082/api/products
echo 📦 Order Service: http://localhost:8083/api/orders
echo 🔔 Notification Service: http://localhost:8084/api/notifications
echo.
echo ⏳ Esperando 10 segundos para que los servicios inicien completamente...
timeout /t 10 /nobreak > nul

echo.
echo 🧪 Prueba los endpoints:
echo curl http://localhost:8081/api/users
echo curl http://localhost:8082/api/products
echo curl http://localhost:8083/api/orders
echo curl http://localhost:8084/api/notifications
echo.
echo Para detener los servicios, cierra las ventanas de json-server o usa Ctrl+C

pause
