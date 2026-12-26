# Onboard a service

1. **Build a WAR** for Jakarta EE 10. Keep settings in environment variables.
2. **Add `app.xml`** that names the WAR. See `app/src/main/liberty/app.xml`.
3. **Write a Dockerfile** with the golden image as its base. See `app/Dockerfile`.
4. **Add a readiness check** that tests what the service truly needs to answer requests.
5. **Write a values file** for the platform. Copy one from `deploy/cutoff-service`.
6. **Run `make smoke`**. If it passes here, it will accept the user ID OpenShift assigns.

## Before you start

| If the application... | Then first... |
|---|---|
| keeps sessions in memory | move them to a shared cache, or users lose them on each restart |
| writes files to local disk | send logs to standard output and move data to a volume or database |
| uses a feature missing from the golden image | ask the platform team to add it, or add it in your own image and run `features.sh` |
| needs a password | store it in a vault, sync it to a Secret and set `existingSecret` |
