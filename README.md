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

## Migrar a otra computadora o correr desde Windows 7 en adelante.
1. Descargar e Instalar Java 8 JRE.
3. Ir a la carpeta principal y correr uno de los siguientes comandos en la terminal, cualquiera de los dos funciona:
```
java -jar target\electronics-shop.jar
```

```
./run.sh
```