# Build the golden image first: make image
ARG BASE_IMAGE=liberty-golden:dev
FROM ${BASE_IMAGE}

COPY --chown=1001:0 src/main/liberty/app.xml /config/configDropins/overrides/app.xml
COPY --chown=1001:0 target/cutoff-service.war /config/apps/

# Provided by the Open Liberty image. Starts the server once to fill the shared class cache for faster startup.
RUN configure.sh
