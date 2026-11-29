# =============================================================================
# SpendWise (PS033) - Dockerfile for Spring Boot Microservices
# Multi-Stage, Production-Ready Alpine Container
# =============================================================================
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
ARG JAR_FILE=target/*.jar
COPY ${JAR_FILE} app.jar
ENV JAVA_OPTS="-Xms256m -Xmx512m"
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
