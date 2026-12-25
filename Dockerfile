FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /workspace

# Pom first, so dependencies are cached until pom.xml changes
COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:25-jre-alpine
WORKDIR /app

# Add AWS Lambda Web Adapter (acts as a Lambda extension + Runtime Interface Client)
COPY --from=public.ecr.aws/awsguru/aws-lambda-adapter:1.1.0 /lambda-adapter /opt/extensions/lambda-adapter

COPY --from=build /workspace/target/geomaps-api-*.jar geomaps-api.jar

EXPOSE 8080

CMD ["java", "-jar", "geomaps-api.jar"]
