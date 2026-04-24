# Tienda de Electrónicos y Cotización de Reparaciones
Este proyecto es una aplicación de escritorio en Java para gestionar una tienda de electrónicos, incluyendo inventario, cotizaciones y ventas. Utiliza SQLite como base de datos para almacenar la información.

## Instalación
1. Instala Java 8 JRE/JDK.
2. Crea una carpeta llamada "target" en la raíz del proyecto.
3. Para compilar, hay que usar 'build.sh' para generar el JAR, funciona en Linux únicamente, aunque puedes usar cualquier WSL para correr este comando y luego correrlo desde Windows.
```
./build.sh 
```
Una vez compilado, se generarán archivos JAR en la carpeta target y podrás usar el programa sin problemas.

## Ejecutar el programa

Desde la carpeta raíz del proyecto:

```bash
java -jar target/electronics-shop.jar
```

En Windows puedes usar la barra invertida o el script incluido:

```bat
java -jar target\electronics-shop.jar
```

## Migrar a otra computadora o correr desde Windows 7 en adelante
1. Descargar e instalar Java 8 JRE.
2. Ir a la carpeta principal y correr uno de los siguientes comandos en la terminal:

```
java -jar target\electronics-shop.jar
```

```
./run.sh
```

## Datos de prueba (Seeder)

El programa incluye un seeder que llena la base de datos con 25 componentes, 8 cotizaciones y 12 ventas de ejemplo, útil para probar todas las funcionalidades.

Para ejecutarlo, agrega el argumento `--seed` al correr el programa:

```bash
java -jar target/electronics-shop.jar --seed
```

El seeder corre primero y luego la aplicación abre normalmente. Cada vez que se usa `--seed` se borran los datos existentes y se vuelven a insertar desde cero, por lo que puedes repetirlo cuantas veces necesites para volver a un estado limpio.

Alternativamente, si tienes `sqlite3` instalado puedes aplicar el script SQL directamente:

```bash
sqlite3 target/electronics_shop.db < seed.sql
```