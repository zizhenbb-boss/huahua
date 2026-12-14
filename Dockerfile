FROM docker.1ms.run/library/eclipse-temurin:17-jre-alpine
ARG MODULE_NAME
WORKDIR /app
COPY ${MODULE_NAME}/target/*.jar app.jar
ENV JAVA_OPTS="-Xms512m -Xmx1g -XX:+UseG1GC -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=/app/dumps"
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
