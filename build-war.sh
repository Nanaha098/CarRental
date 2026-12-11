#!/bin/sh
set -eu

ROOT="$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
TOMCAT_HOME="${CATALINA_HOME:-/usr/local/tomcat}"
WEB="$ROOT/web"
OUT="$ROOT/dist"
CLASSES="$ROOT/.war-classes"

if [ ! -f "$TOMCAT_HOME/lib/servlet-api.jar" ] || [ ! -f "$TOMCAT_HOME/lib/jsp-api.jar" ]; then
  echo "Tomcat servlet-api.jar/jsp-api.jar not found under $TOMCAT_HOME/lib" >&2
  exit 1
fi
if [ ! -f "$WEB/WEB-INF/lib/mysql-connector-j-8.4.0.jar" ]; then
  echo "Missing JDBC/JSTL libraries in web/WEB-INF/lib" >&2
  exit 1
fi

rm -rf "$CLASSES" "$OUT"
mkdir -p "$CLASSES" "$OUT"
find "$ROOT/src/java" -name '*.java' -print > "$ROOT/.java-sources.txt"
CP="$TOMCAT_HOME/lib/servlet-api.jar:$TOMCAT_HOME/lib/jsp-api.jar:$WEB/WEB-INF/lib/*"
javac -encoding UTF-8 -source 21 -target 21 -cp "$CP" -d "$CLASSES" @"$ROOT/.java-sources.txt"
WAR_WEB="$ROOT/.war-web"
mkdir -p "$WAR_WEB/WEB-INF/classes"
cp -R "$WEB/." "$WAR_WEB/"
cp -R "$CLASSES/." "$WAR_WEB/WEB-INF/classes/"
(cd "$WAR_WEB" && jar --create --file "$OUT/CarRental.war" .)
rm -rf "$CLASSES" "$WAR_WEB" "$ROOT/.java-sources.txt"
echo "Created $OUT/CarRental.war"
