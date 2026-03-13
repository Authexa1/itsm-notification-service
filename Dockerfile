FROM maven:3.9.6-eclipse-temurin-17 AS builder
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -q
COPY src/ src/
RUN mvn clean package -DskipTests -q

FROM eclipse-temurin:17-jre-jammy
RUN groupadd -r itsm && useradd -r -g itsm itsm
WORKDIR /app
COPY --from=builder /app/target/*.jar app.jar
RUN chown -R itsm:itsm /app
USER itsm
EXPOSE 8083
ENV JAVA_OPTS="-Xms256m -Xmx512m -XX:+UseG1GC"
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
