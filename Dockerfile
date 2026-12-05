FROM eclipse-temurin:21-jdk
WORKDIR /app
COPY . .
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw
RUN ./mvnw -DskipTests package
EXPOSE 8081
CMD ["sh", "-c", "java -Dserver.port=${PORT:-8081} -jar target/*.jar"]
