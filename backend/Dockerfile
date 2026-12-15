# syntax=docker/dockerfile:1
#
# Backend image, built in three stages:
#   build   -> compiles the application with the Maven wrapper (tests run in CI, not here)
#   extract -> splits the jar into layers: dependencies change rarely, application code often
#   runtime -> a JRE with the layers copied in order, so a code change only rebuilds the last one
#
#   docker build -t gep-backend backend

FROM eclipse-temurin:25-jdk AS build
WORKDIR /workspace
# Dependencies first: this layer is cached until pom.xml changes
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN --mount=type=cache,target=/root/.m2 ./mvnw -B -ntp dependency:go-offline
COPY src/ src/
RUN --mount=type=cache,target=/root/.m2 ./mvnw -B -ntp package -DskipTests

FROM eclipse-temurin:25-jre AS extract
WORKDIR /extract
COPY --from=build /workspace/target/*.jar application.jar
RUN java -Djarmode=tools -jar application.jar extract --layers --destination extracted

FROM eclipse-temurin:25-jre
WORKDIR /application
# Never run as root inside the container
RUN groupadd --system gep && useradd --system --gid gep --no-create-home gep
USER gep
COPY --from=extract /extract/extracted/dependencies/ ./
COPY --from=extract /extract/extracted/spring-boot-loader/ ./
COPY --from=extract /extract/extracted/snapshot-dependencies/ ./
COPY --from=extract /extract/extracted/application/ ./
EXPOSE 8080
# The JVM sizes its heap from the container memory limit, not from the host
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75"
ENTRYPOINT ["java", "-jar", "application.jar"]
