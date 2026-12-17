#!/bin/sh
set -eu

projects=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
workspace=$(CDPATH= cd -- "$projects/../.." && pwd)
local_tools="$workspace/work/tools"

if [ -z "${JAVA_HOME:-}" ] && [ -x "$local_tools/amazon-corretto-17.jdk/Contents/Home/bin/java" ]; then
    JAVA_HOME="$local_tools/amazon-corretto-17.jdk/Contents/Home"
    export JAVA_HOME
fi
if [ -n "${JAVA_HOME:-}" ]; then
    PATH="$JAVA_HOME/bin:$PATH"
fi
if [ -x "$local_tools/apache-maven-3.9.11/bin/mvn" ]; then
    PATH="$local_tools/apache-maven-3.9.11/bin:$PATH"
fi
export PATH
CATALINA_HOME="${CATALINA_HOME:-$local_tools/apache-tomcat-9.0.113}"
CATALINA_BASE="${LAB_CATALINA_BASE:-$projects/.runtime/tomcat}"
CATALINA_PID="$CATALINA_BASE/tomcat.pid"
export CATALINA_HOME CATALINA_BASE CATALINA_PID
repo="${LAB_M2:-$projects/.runtime/m2}"

maven() {
    id=$1
    shift
    mvn -B -ntp -Dstyle.color=never "-Dmaven.repo.local=$repo" -f "$projects/lab$id/pom.xml" "$@"
}

initialize() {
    if [ ! -d "$CATALINA_HOME/conf" ]; then
        printf 'Set CATALINA_HOME to an extracted Apache Tomcat 9 directory.\n' >&2
        exit 2
    fi
    mkdir -p "$CATALINA_BASE"/conf "$CATALINA_BASE"/logs "$CATALINA_BASE"/temp \
        "$CATALINA_BASE"/webapps "$CATALINA_BASE"/work
    if [ ! -f "$CATALINA_BASE/conf/catalina.properties" ]; then
        cp -R "$CATALINA_HOME/conf/." "$CATALINA_BASE/conf/"
        cp -R "$CATALINA_HOME/webapps/ROOT" "$CATALINA_BASE/webapps/"
    fi
}

start() {
    initialize
    if [ -r "$CATALINA_PID" ] && kill -0 "$(cat "$CATALINA_PID")" 2>/dev/null; then
        printf 'Tomcat is already running. Run ./run.sh stop first.\n' >&2
        exit 2
    fi
    case "$1" in
      8080) cp "$projects/lab01/conf/server-8080.xml" "$CATALINA_BASE/conf/server.xml" ;;
      8081) cp "$projects/lab01/conf/server.xml" "$CATALINA_BASE/conf/server.xml" ;;
      https)
        cp "$projects/lab06/conf/server.xml" "$projects/lab06/conf/tomcat-users.xml" "$CATALINA_BASE/conf/"
        if [ ! -f "$CATALINA_BASE/conf/lab06.p12" ]; then
            "$projects/lab06/create-keystore.sh" "$CATALINA_BASE"
        fi
        for lab in 02 03 04 05 06 07 08; do
            war="$projects/lab$lab/target/lab$lab.war"
            if [ -f "$war" ]; then cp "$war" "$CATALINA_BASE/webapps/"; fi
        done ;;
      *) printf 'Use port 8080, 8081, or https.\n' >&2; exit 2 ;;
    esac
    "$CATALINA_HOME/bin/catalina.sh" start 15
}

case "${1:-}" in
  version) set -x; mvn -v ;;
  start) start "${2:-8080}" ;;
  stop)
    pid_file="$CATALINA_PID"
    unset CATALINA_PID
    "$CATALINA_HOME/bin/catalina.sh" stop
    rm -f "$pid_file"
    printf 'Tomcat stop requested.\n' ;;

  build)
    case "${2:-}" in
      02|06|07) maven "$2" clean install ;;
      03|04|05|08) maven "$2" clean install javadoc:javadoc ;;
      09) maven 03 install; maven 09 clean test ;;
      all) for id in 02 03 04 05 06 07 08 09; do "$0" build "$id"; done ;;
      *) printf 'Select lab 02–09 or all.\n' >&2; exit 2 ;;
    esac ;;
  *) printf 'Usage: ./run.sh {version | build ID | start 8080|8081|https | stop}\n' >&2; exit 2 ;;
esac
