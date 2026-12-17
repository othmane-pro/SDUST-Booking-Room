#!/bin/sh
# Builds the web application:
#   1. compiles src/ into webapp/WEB-INF/classes
#   2. packs webapp/ into dist/study-room-booking.war
# Usage:  ./build.sh            build only
#         ./build.sh deploy     build, then copy the WAR into Tomcat's webapps folder
# CATALINA_HOME defaults to ../tools/tomcat (Tomcat 10.1 downloaded for this project).
set -e
cd "$(dirname "$0")"
CATALINA_HOME="${CATALINA_HOME:-$(cd ../tools/tomcat 2>/dev/null && pwd)}"
APP=study-room-booking

if [ ! -f "$CATALINA_HOME/lib/servlet-api.jar" ]; then
  echo "Set CATALINA_HOME to your Tomcat 10.1 folder." >&2
  exit 1
fi

echo "Compiling Java sources..."
rm -rf webapp/WEB-INF/classes
mkdir -p webapp/WEB-INF/classes dist
javac --release 17 -encoding UTF-8 \
      -cp "$CATALINA_HOME/lib/servlet-api.jar" \
      -d webapp/WEB-INF/classes $(find src -name '*.java')

echo "Packing dist/$APP.war..."
rm -f dist/$APP.war
(cd webapp && jar -cf ../dist/$APP.war .)

if [ "$1" = "deploy" ]; then
  echo "Deploying to $CATALINA_HOME/webapps ..."
  rm -rf "$CATALINA_HOME/webapps/$APP" "$CATALINA_HOME/webapps/$APP.war"
  cp dist/$APP.war "$CATALINA_HOME/webapps/"
  echo "Open http://localhost:8080/$APP/"
fi
echo "Done."
