FROM eclipse-temurin:25-jdk AS build
WORKDIR /workspace

# Maven wrapper + pom first, so dependencies are cached until pom.xml changes
COPY mvnw ./
COPY .mvn .mvn
COPY pom.xml .
RUN ./mvnw -B dependency:go-offline

COPY src ./src
RUN ./mvnw -B -DskipTests package

FROM eclipse-temurin:25-jre-alpine
WORKDIR /app

COPY --from=build /workspace/target/expense-backend-javalin-*.jar expense-backend-javalin.jar

EXPOSE 8080

CMD ["java", "-jar", "expense-backend-javalin.jar"]