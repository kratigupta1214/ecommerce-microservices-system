FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY discovery-server discovery-server
COPY api-gateway api-gateway
COPY user-service user-service
COPY product-service product-service
COPY order-service order-service
COPY inventory-service inventory-service
RUN mvn -B -pl inventory-service -am package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/inventory-service/target/*.jar app.jar
EXPOSE 8084
ENTRYPOINT ["java", "-jar", "app.jar"]
