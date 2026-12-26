# Golden Liberty image. Application teams build FROM this and add only their WAR and app.xml.
# Quarterly Liberty releases (.3, .6, .9, .12) are used because they are supported for longer.
ARG LIBERTY_TAG=26.0.0.9-kernel-slim-java21-openj9-ubi-minimal
FROM icr.io/appcafe/open-liberty:${LIBERTY_TAG}

LABEL org.opencontainers.image.title="liberty-golden" \
      org.opencontainers.image.description="Hardened Open Liberty base for application teams"

# TLS ends at the route or load balancer. Without this, configure.sh bakes a generated keystore password into the image.
ENV TLS=false

COPY --chown=1001:0 server.xml /config/server.xml

# Downloads only the features listed in server.xml.
RUN features.sh

# Files stay owned by group 0 with group write, so OpenShift can run the image as any user ID.
USER 1001
