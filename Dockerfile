# Stage 1: Build the native binary
FROM quay.io/quarkus/ubi9-quarkus-mandrel-builder-image:jdk-21 AS build

USER quarkus
WORKDIR /code

# Copy Maven Wrapper files and pom.xml first to leverage Docker cache for dependencies
COPY --chown=quarkus:quarkus mvnw /code/mvnw
COPY --chown=quarkus:quarkus .mvn /code/.mvn
COPY --chown=quarkus:quarkus pom.xml /code/

# Go offline to cache dependencies
RUN ./mvnw dependency:go-offline -B

# Copy src and compile to native executable
COPY --chown=quarkus:quarkus src /code/src
RUN ./mvnw package -Dnative -DskipTests -B

# Stage 2: Create the final minimal image
FROM quay.io/quarkus/ubi9-quarkus-micro-image:2.0

WORKDIR /work/

# Copy the native runner from build stage
COPY --from=build /code/target/*-runner /work/application
COPY --chown=1001:root config.yaml /work/config.yaml

# Ensure execution permissions for the runner binary
RUN chmod 775 /work /work/application \
    && chown -R 1001 /work \
    && chmod -R "g+rwX" /work \
    && chown -R 1001:root /work

USER 1001

ENTRYPOINT ["./application"]
