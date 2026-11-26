# ---------- Stage 1: build the app ----------
FROM public.ecr.aws/docker/library/maven:3.9-amazoncorretto-21 AS build
WORKDIR /workspace

# Download libraries first, so they're cached when only the code changes
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

# Then compile, test and package the app into target/app.jar
COPY src ./src
RUN mvn -B -q package

# ---------- Stage 2: the image that actually runs ----------
FROM public.ecr.aws/amazoncorretto/amazoncorretto:21-al2023-headless
WORKDIR /app
COPY --from=build /workspace/target/app.jar app.jar

# Never run as the all-powerful root user
USER 10001

EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "/app/app.jar"]