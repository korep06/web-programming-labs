#!/bin/sh
set -eu
if [ "$#" -ne 1 ]; then
    printf 'Usage: %s CATALINA_BASE\n' "$0" >&2
    exit 2
fi
cd "$1/conf"
set -x
"${JAVA_HOME:+$JAVA_HOME/bin/}keytool" -genkeypair -alias lab06 -keyalg RSA -keysize 2048 \
  -validity 365 -storetype PKCS12 -keystore lab06.p12 -storepass training-cert \
  -dname 'CN=localhost' -ext 'SAN=dns:localhost,ip:127.0.0.1'
"${JAVA_HOME:+$JAVA_HOME/bin/}keytool" -list -keystore lab06.p12 -storepass training-cert
"${JAVA_HOME:+$JAVA_HOME/bin/}keytool" -exportcert -rfc -alias lab06 \
  -keystore lab06.p12 -storepass training-cert -file lab06.pem
