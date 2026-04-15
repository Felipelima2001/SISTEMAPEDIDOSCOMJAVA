#!/usr/bin/env bash

# ----------------------------------------------------------------------------
# Maven wrapper script
# ----------------------------------------------------------------------------
# This script installs Maven for the project and delegates command execution.
# It is generated to allow users to run Maven without installing it globally.
# ----------------------------------------------------------------------------

BASEDIR=$(cd "$(dirname "$0")" && pwd)
MAVEN_PROJECTBASEDIR="$BASEDIR"

if [ -n "$MAVEN_PROJECTBASEDIR" ]; then
  MVNW_HOME="$MAVEN_PROJECTBASEDIR/.mvn/wrapper"
else
  MVNW_HOME=".mvn/wrapper"
fi

export MAVEN_PROJECTBASEDIR
export MAVEN_WRAPPER_HOME="$MVNW_HOME"

MAVEN_WRAPPER_JAR="$MVNW_HOME/maven-wrapper.jar"
MAVEN_WRAPPER_PROPERTIES="$MVNW_HOME/maven-wrapper.properties"

if [ ! -f "$MAVEN_WRAPPER_JAR" ]; then
  echo "Maven wrapper JAR não encontrado. Por favor execute 'mvn -v' ou baixe o wrapper jar manualmente."
  exit 1
fi

if [ ! -f "$MAVEN_WRAPPER_PROPERTIES" ]; then
  echo "Maven wrapper properties não encontrado."
  exit 1
fi

exec java -jar "$MAVEN_WRAPPER_JAR" "$MAVEN_WRAPPER_PROPERTIES" "$@"
