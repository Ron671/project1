FROM jenkins/jenkins:2.580.3-lts-jdk21

# No setup wizard: plugins, admin and job are already provided by this image
ENV JAVA_OPTS="-Djenkins.install.runSetupWizard=false"

COPY plugins.txt /usr/share/jenkins/ref/plugins.txt
RUN jenkins-plugin-cli --plugin-file /usr/share/jenkins/ref/plugins.txt

# Files under ref/ are copied to JENKINS_HOME on startup, only if missing there
COPY --chown=jenkins:jenkins init.groovy.d/ /usr/share/jenkins/ref/init.groovy.d/
COPY --chown=jenkins:jenkins jobs/ /usr/share/jenkins/ref/jobs/
