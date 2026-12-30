FROM jenkins/jenkins:lts-jdk17
USER root

# Client Docker (le démon est celui de la machine, via le socket monté)
RUN apt-get update \
 && apt-get install -y --no-install-recommends ca-certificates curl unzip docker.io \
 && rm -rf /var/lib/apt/lists/*

# AWS CLI v2
RUN curl -fsSL "https://awscli.amazonaws.com/awscli-exe-linux-x86_64.zip" -o /tmp/awscliv2.zip \
 && unzip -q /tmp/awscliv2.zip -d /tmp \
 && /tmp/aws/install \
 && rm -rf /tmp/aws /tmp/awscliv2.zip
# Trivy n'est pas installé ici : le pipeline le lance en conteneur (aquasec/trivy, version fixée)
