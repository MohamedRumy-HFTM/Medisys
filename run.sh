#!/bin/bash

# MediSys Application Startup Script

echo "Starting MediSys Application..."

# Find JavaFX jars in Maven repository
JAVAFX_PATH=$(find ~/.m2/repository/org/openjfx -name "*.jar" | grep -E "(javafx-controls|javafx-fxml|javafx-graphics|javafx-base)" | grep -v "sources" | tr '\n' ':')

# Add MySQL and BCrypt dependencies
MYSQL_JAR=$(find ~/.m2/repository/com/mysql -name "mysql-connector-j-*.jar" | head -1)
BCRYPT_JAR=$(find ~/.m2/repository/at/favre/lib -name "bcrypt-*.jar" | head -1)
BYTES_JAR=$(find ~/.m2/repository/at/favre/lib -name "bytes-*.jar" | head -1)
PROTOBUF_JAR=$(find ~/.m2/repository/com/google/protobuf -name "protobuf-java-*.jar" | head -1)

CLASSPATH="target/classes:$JAVAFX_PATH:$MYSQL_JAR:$BCRYPT_JAR:$BYTES_JAR:$PROTOBUF_JAR"

# Run the application
java -cp "$CLASSPATH" \
  --module-path "$JAVAFX_PATH" \
  --add-modules javafx.controls,javafx.fxml \
  -Djava.library.path="$(find ~/.m2/repository/org/openjfx -name '*mac-aarch64*' -type d | head -1)" \
  ch.medisys.Main

echo "MediSys Application stopped."