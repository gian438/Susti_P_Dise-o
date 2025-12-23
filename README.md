 TechSolution API

## Qué hace este proyecto
Es una app web que hice para ayudar a pequeñas empresas a manejar sus ventas, inventario y reportes. Está pensada especialmente para negocios de Perú y Latinoamérica.

### Las cosas que puedes hacer:
- Cobrar con varias formas de pago (PayPal, Yape, Plin)
- Ver reportes financieros según tu rol de usuario
- Recibir alertas cuando se acaba el stock
- Deshacer pedidos si algo sale mal
- Cambiar precios según diferentes estrategias
- Navegar fácil por el catálogo de productos
## Patrones que usé (para la clase)
| Para qué sirve | Patrón usado | Por qué lo puse |
|---------------|--------|------------|
| Pagos online | Adapter | Para que funcione con PayPal, Yape y Plin sin problema |
| Ver reportes | Proxy | Solo los jefes pueden ver cierta info |
| Control de stock | Observer | Te avisa automático cuando queda poco producto |
| Manejo de pedidos | Command + Memento | Puedes deshacer cosas si te equivocas |
| Precios | Strategy | Cambias la forma de calcular precios fácil |
| Ver productos | Iterator | Navegas por el catálogo sin trabarse |
## Cómo va el desarrollo
| Parte del sistema | Estado | Notas |
|-------------|--------|---------|
| ProductController | ✅ Listo | Todo funciona: crear, editar, borrar productos + alertas de stock |
| CustomerController | ✅ Listo | Lo básico para manejar clientes |
| OrderController | ✅ Listo | Crear pedidos, procesarlos, cancelar, descuentos. Falta el historial completo |
| PaymentController | ✅ Listo | Procesa pagos y actualiza estados |
| UserController | 🟡 A medias | Lo básico funciona, falta mejorar el control de acceso |
| ReportController | 🟡 A medias | Funciona el control de roles, algunas pruebas pasan |
## Algunos endpoints que puedes probar
### Agregar producto
**POST /api/products**
```json
{
  "producto": "Mouse Inalámbrico",
  "descripción": "Mouse ergonómico",
  "precio": 50.0,
  "stock": 50,
  "categoria": "Electrónica",
  "stockMinimo": 5
}
```

### Crear cliente
**POST /customers**
```json
{
  "nombre": "Juan Perez",
  "correo": "juan@mail.com"
}
```
### Hacer un pedido
**POST /orders**
```json
{
  "orderDate": "2025-11-27T22:12:10.777",
  "status": "PENDIENTE",
  "customer": { "id": 1 },
  "payment": { "amount": 250.0 },
  "orderItems": [
    { "quantity": 2, "product": { "id": 1 } },
    { "quantity": 1, "product": { "id": 2 } }
  ]
}
```

### Pagos
**PUT /payments/{paymentId}/estado?estado=PAGADO**
**POST /payments/order/{orderId}**
```json
{
  "monto": 1500,
  "metodo": "yape"
}
```


## Documentación de la API
Para ver todos los endpoints y probarlos:

- **Interfaz visual**: http://localhost:8080/swagger-ui.html
- **JSON técnico**: http://localhost:8080/v3/api-docs

## Qué necesitas para que funcione
- Java 21+ (ya actualizado 😄)
- Maven 3.8+
- Base de datos PostgreSQL (o H2 para hacer pruebas rápido)
- Cualquier IDE que te guste (yo uso VSCode)

## Cómo hacer que funcione
1. **Descarga el proyecto**:
```bash
git clone https://github.com/Fabricio2106/Proyecto-final.git
cd gestion_app
```

2. **Configura tu base de datos** en application.properties

3. **Ejecuta el proyecto**:
```bash
mvn clean install
mvn spring-boot:run
```

4. **Prueba todo** en: http://localhost:8080/swagger-ui.html

## Algunas aclaraciones
- Los controladores de User y Report aún les falta pulir algunas cosas
- Los pagos son simulados por ahora, pero es fácil agregar pasarelas reales
- Las notificaciones de stock bajo funcionan con el patrón Observer

---
*Hecho con ☕ para el curso de Patrones de Diseño*