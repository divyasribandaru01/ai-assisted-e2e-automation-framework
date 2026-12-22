# Jenkins with everything the pipeline needs: JDK 17, Maven, Chrome and plugins
FROM jenkins/jenkins:lts-jdk21

USER root
COPY --from=eclipse-temurin:17-jdk /opt/java/openjdk /opt/jdk17
COPY --from=maven:3.9-eclipse-temurin-17 /usr/share/maven /opt/maven
RUN curl -fsSLo /tmp/chrome.deb https://dl.google.com/linux/direct/google-chrome-stable_current_amd64.deb \
    && apt-get update \
    && apt-get install -y --no-install-recommends /tmp/chrome.deb \
    && rm -rf /tmp/chrome.deb /var/lib/apt/lists/*

USER jenkins
RUN jenkins-plugin-cli --plugins configuration-as-code job-dsl workflow-aggregator git junit pipeline-graph-view

COPY casc.yaml /usr/share/jenkins/casc.yaml
ENV CASC_JENKINS_CONFIG=/usr/share/jenkins/casc.yaml
ENV JAVA_OPTS="-Djenkins.install.runSetupWizard=false -Xmx1g"
