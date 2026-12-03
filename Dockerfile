FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/deltablade-*.jar app.jar
CMD ["java", "-jar", "app.jar"]
