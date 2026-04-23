#!/bin/bash
set -e

APP_NAME="electronics-shop"
MAIN_CLASS="com.electronicsshop.Main"
SQLITE_VERSION="3.43.0.0"
SQLITE_JAR="lib/sqlite-jdbc-${SQLITE_VERSION}.jar"
SQLITE_URL="https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/${SQLITE_VERSION}/sqlite-jdbc-${SQLITE_VERSION}.jar"
SRC_DIR="src"
OUT_JAR="target/${APP_NAME}.jar"
CLASSES_DIR="target/classes"
FAT_DIR="target/fat"

echo "=== Electronics Shop Manager - Build ==="

mkdir -p lib "${CLASSES_DIR}" "${FAT_DIR}"

if [ ! -f "${SQLITE_JAR}" ]; then
    echo "Downloading SQLite JDBC ${SQLITE_VERSION}..."
    if command -v curl &>/dev/null; then
        curl -L -o "${SQLITE_JAR}" "${SQLITE_URL}"
    elif command -v wget &>/dev/null; then
        wget -O "${SQLITE_JAR}" "${SQLITE_URL}"
    else
        echo "ERROR: curl or wget is required to download the SQLite driver."
        exit 1
    fi
fi

echo "Compiling sources..."
find "${SRC_DIR}" -name "*.java" > /tmp/_sources.txt
javac --release 8 -encoding UTF-8 -cp "${SQLITE_JAR}" -d "${CLASSES_DIR}" @/tmp/_sources.txt

echo "Assembling fat JAR..."
rm -rf "${FAT_DIR}"
mkdir -p "${FAT_DIR}/META-INF"
cp -r "${CLASSES_DIR}/." "${FAT_DIR}/"

pushd "${FAT_DIR}" > /dev/null
jar xf "../../${SQLITE_JAR}"
rm -f META-INF/*.SF META-INF/*.DSA META-INF/*.RSA 2>/dev/null || true
popd > /dev/null

printf "Manifest-Version: 1.0\nMain-Class: %s\n\n" "${MAIN_CLASS}" > /tmp/_MANIFEST.MF
jar cfm "${OUT_JAR}" /tmp/_MANIFEST.MF -C "${FAT_DIR}" .

echo ""
echo "Build successful: ${OUT_JAR}"
echo "Run:  java -jar ${OUT_JAR}"
