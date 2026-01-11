# Bonitos y Gorditos Shop - Sistema de Inventario y Ventas

Este proyecto es una aplicación completa para la gestión de inventario y ventas de una tienda de mascotas. Permite administrar productos, realizar ventas y visualizar resúmenes de transacciones mediante una interfaz moderna y un backend robusto.

## 1. Requisitos Mínimos

Para instalar y ejecutar esta aplicación localmente, asegúrate de tener instalados los siguientes componentes:

*   **Java Development Kit (JDK):** Versión 17 o superior.
*   **Maven:** Versión 3.6 o superior (para la gestión de dependencias del backend).
*   **Node.js:** Versión 18.x o superior (para el frontend).
*   **Angular CLI:** Versión 17 o superior.
*   **Navegador Web:** Chrome, Firefox o Edge actualizado.

## 2. Cómo ejecutar la aplicación en local

### Backend (Spring Boot)
1. Navega a la carpeta del backend: `EBS_Isabella_Camargo`.
2. Ejecuta el comando para instalar dependencias y compilar:
   ```bash
   mvn clean install
   ```
3. Inicia la aplicación:
   ```bash
   mvn spring-boot:run
   ```
   *El servidor backend estará disponible en `http://localhost:8080`.*

### Frontend (Angular)
1. Navega a la carpeta del frontend: `EBS_Isabella_CamargoFront/BonitosYgorditosShop`.
2. Instala las dependencias de Node:
   ```bash
   npm install
   ```
3. Inicia el servidor de desarrollo:
   ```bash
   ng serve
   ```
4. Abre tu navegador en `http://localhost:4200`.

## 3. ¿Qué hace la aplicación?

La aplicación permite a los usuarios:
*   Visualizar un catálogo de productos para mascotas con imágenes y detalles.
*   Gestionar el inventario (Crear, leer, actualizar y eliminar productos).
*   Registrar ventas de productos descontando automáticamente el stock.
*   Ver un resumen de ventas filtrado por fechas.
*   Manejar la persistencia de datos mediante una base de datos embebida H2.

## 4. Explicación Técnica de Componentes

### Backend (Java/Spring Boot)

*   **ProductController & SaleController:** Definen los endpoints REST que consume el frontend. Manejan las peticiones HTTP y delegan la lógica de negocio a los servicios.
*   **ProductService & SaleService:** Contienen la lógica principal. `SaleService` procesa las ventas (validación de stock, cálculo de totales), mientras que `ProductService` expone métodos para interactuar con procedimientos almacenados y vistas.
*   **Product & Sale (Modelos):** Entidades JPA que representan las tablas en la base de datos (Productos, Ventas y Detalles de Ventas).
*   **DatabaseProceduresConfig:** Clase de configuración que inicializa componentes SQL (Vistas y Alias de Procedimientos) al iniciar la aplicación.

## 5. Detalles de Base de Datos (H2)

### Data Seeder
*   **Ubicación:** `ebs.isabella.config.DataSeeder`
*   **Funcionamiento:** Al iniciar la aplicación, si la base de datos está vacía, este componente inserta automáticamente 20 productos de prueba (comida para perros, juguetes, etc.) para facilitar las pruebas inmediatas.

### Stored Procedures (Procedimientos Almacenados)
*   **Ubicación:** `ebs.isabella.util.H2Procedures` y configurado en `DatabaseProceduresConfig`.
*   **Funcionamiento:** H2 utiliza métodos Java como procedimientos. El alias `RECORD_SALE` apunta a un método Java que valida stock, inserta la cabecera de la venta, el detalle y actualiza el stock en una sola transacción atómica.

### Views (Vistas)
*   **Ubicación:** Creada dinámicamente en `DatabaseProceduresConfig`.
*   **Funcionamiento:** La vista `sales_summary` une las tablas `product`, `sale` y `sale_detail`. Permite obtener de forma eficiente el nombre del producto, la cantidad total vendida y el monto generado, facilitando la generación de reportes por fecha.
