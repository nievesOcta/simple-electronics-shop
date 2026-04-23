#!/bin/bash
JAVA_VER=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d. -f1)
if [ "$JAVA_VER" -ge 21 ] 2>/dev/null; then
    java --enable-native-access=ALL-UNNAMED -jar target/electronics-shop.jar
else
    java -jar target/electronics-shop.jar
fi
