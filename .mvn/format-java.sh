#!/bin/sh
# Zed passes the unsaved buffer on stdin and expects only formatted Java on stdout.
set -eu

root=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
version=$(sed -n 's/.*<google-java-format.version>\([^<]*\)<\/google-java-format.version>.*/\1/p' "$root/pom.xml")
if [ -z "$version" ]; then
  echo "Missing google-java-format.version in pom.xml" >&2
  exit 1
fi
jar="$root/target/formatters/google-java-format-$version-all-deps.jar"

if [ ! -f "$jar" ]; then
  # Do not let Maven consume the buffer or mix build logs into the formatted text.
  "$root/mvnw" --batch-mode --quiet -f "$root/pom.xml" \
    org.apache.maven.plugins:maven-dependency-plugin:3.8.1:copy \
    "-Dartifact=com.google.googlejavaformat:google-java-format:$version:jar:all-deps" \
    "-DoutputDirectory=$root/target/formatters" </dev/null >&2
fi

if [ -n "${JAVA_HOME:-}" ]; then
  exec "$JAVA_HOME/bin/java" -jar "$jar" -
else
  exec java -jar "$jar" -
fi
