# Inventario Dona Rosa Bot

**Sistema de inventario desarrollado con Spring Boot, H2 Database y Telegram Bot**, diseñado para administrar productos de una tienda de barrio de forma sencilla, rápida y sin instalar aplicaciones adicionales.

## Descripción

Este proyecto fue desarrollado para resolver un caso de estudio en el que una tienda de barrio necesita gestionar su inventario usando únicamente conexión a internet, sin instalar aplicaciones en el dispositivo.

La solución implementa un **bot de Telegram** conectado a un backend construido con **Spring Boot**, encargado de procesar la lógica de negocio, calcular el valor total del inventario, identificar productos con stock crítico y permitir operaciones de administración como **agregar, actualizar y eliminar productos**.

## Objetivo

Construir una aplicación funcional que permita administrar el inventario de una tienda a través de Telegram, cumpliendo con las siguientes funciones principales:

- Insertar productos nuevos
- Actualizar productos existentes
- Eliminar productos del inventario
- Consultar el inventario actual
- Consultar el valor total del inventario
- Detectar productos con stock crítico por debajo del 10 por ciento de la cantidad inicial

## Tecnologías utilizadas

- **Java 17**
- **Spring Boot 3.5.11**
- **Spring Web**
- **Spring Data JPA**
- **H2 Database**
- **Maven**
- **Telegram Bots API**

## Arquitectura del proyecto

El sistema fue organizado usando **arquitectura por capas** para mantener separación de responsabilidades y facilitar el mantenimiento del código.

- **model**: representa las entidades del sistema
- **repository**: acceso a datos con JPA
- **service**: lógica del negocio
- **controller**: endpoints REST
- **config**: configuración del bot y carga inicial de datos

### Flujo general

~~~text
Usuario en Telegram
        │
        ▼
   Telegram Bot
        │
        ▼
Spring Boot Backend
        │
        ▼
   Base de Datos H2
~~~

## Estructura del proyecto

~~~text
src
├── main
│   ├── java
│   │   └── com.ricardo.donarosa
│   │       ├── config
│   │       │   ├── DataLoader.java
│   │       │   ├── TelegramBotConfig.java
│   │       │   └── TelegramBotInitializer.java
│   │       ├── controller
│   │       │   └── ProductoController.java
│   │       ├── model
│   │       │   └── Producto.java
│   │       ├── repository
│   │       │   └── ProductoRepository.java
│   │       ├── service
│   │       │   └── ProductoService.java
│   │       └── DonaRosaInventarioApplication.java
│   └── resources
│       └── application.properties
└── test
    └── java
        └── com.ricardo.donarosa
            └── DonaRosaInventarioApplicationTests.java
~~~

## Funcionalidades del bot

### Comandos disponibles

- **/start**  
  Muestra los comandos disponibles.

- **/productos**  
  Lista el inventario actual.

- **/valor**  
  Muestra el valor total del inventario.

- **/stockbajo**  
  Lista productos con stock crítico.

- **/agregar codigo nombre precio cantidad**  
  Inserta un producto nuevo.

- **/actualizar nombre cantidad**  
  Actualiza la cantidad de un producto.

- **/eliminar nombre**  
  Elimina un producto del inventario.

## API REST implementada

Además del bot de Telegram, la solución incluye una API REST para pruebas y extensión futura.

- **GET /productos**
- **GET /productos/{id}**
- **POST /productos**
- **PUT /productos/{id}**
- **DELETE /productos/{id}**
- **GET /productos/stock-bajo**
- **GET /productos/valor-total**

## Reglas de negocio

- No se permiten productos con precio menor o igual a cero
- No se permiten cantidades negativas
- No se permiten productos duplicados por código
- No se permiten productos duplicados por nombre
- El stock crítico se detecta cuando la cantidad actual es menor o igual al 10 por ciento de la cantidad inicial
- El valor total del inventario se calcula multiplicando precio por cantidad y sumando todos los productos

## Datos iniciales cargados

Al iniciar la aplicación se cargan automáticamente los productos base del caso de estudio:

- Peras
- Limones
- Moras
- Piñas
- Tomates
- Fresas
- Frunas
- Galletas
- Chocolates
- Arroz

## Ejemplos de uso en Telegram

### Consultar inventario

~~~text
/productos
~~~

### Consultar valor total

~~~text
/valor
~~~

### Consultar productos con stock bajo

~~~text
/stockbajo
~~~

### Agregar un producto

~~~text
/agregar 12 Papaya 2800 18
~~~

### Actualizar un producto

~~~text
/actualizar Papaya 10
~~~

### Eliminar un producto

~~~text
/eliminar Papaya
~~~

## Configuración del proyecto

En `application.properties` se debe configurar el bot:

~~~properties
spring.application.name=dona-rosa-inventario

spring.datasource.url=jdbc:h2:mem:donarosa
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

telegram.bot.username=inventario_donarosa_bot
telegram.bot.token=TU_TOKEN_REAL
~~~

## Ejecución del proyecto

### Requisitos previos

- Java 17
- Maven
- IntelliJ IDEA o cualquier IDE compatible
- Cuenta de Telegram
- Bot creado en BotFather

### Pasos para ejecutar

1. Clonar o descargar el proyecto
2. Abrirlo en IntelliJ IDEA
3. Sincronizar dependencias Maven
4. Configurar el archivo `application.properties`
5. Ejecutar la clase `DonaRosaInventarioApplication`
6. Abrir Telegram y buscar el bot
7. Probar los comandos disponibles

## Seguridad de la información

Frente a la pregunta del caso sobre la protección de los datos del negocio, esta solución contempla:

- almacenamiento de la información en base de datos y no únicamente en mensajes del chat
- validación de datos para evitar inconsistencias
- prevención de productos duplicados
- manejo del token del bot como credencial privada
- posibilidad de restringir acceso a usuarios o chats autorizados en futuras versiones

## Resultados alcanzados

El sistema desarrollado permite administrar el inventario de una tienda desde Telegram, integrando backend, base de datos y lógica de negocio en una sola solución.

Actualmente el proyecto permite:

- consultar inventario
- calcular valor total
- detectar stock crítico
- agregar productos
- actualizar productos
- eliminar productos

## Próximas mejoras

- autenticación por usuarios autorizados
- alertas automáticas cuando un producto quede por debajo del stock mínimo
- persistencia en una base de datos externa
- interfaz web administrativa
- pruebas unitarias más robustas
- despliegue en servidor para ejecución continua

## Autor

**Ricardo Monroy**

## Firma de desarrollo

~~~java
// ---------------------------------------------------------------
// Código diseñado por: Ricardo Monroy
// Si no entiendes cómo funciona, no es un bug.
// Probablemente es tecnología demasiado avanzada.
// ---------------------------------------------------------------
~~~
