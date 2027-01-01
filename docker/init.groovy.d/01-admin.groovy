// Creates the first admin on an empty JENKINS_HOME. Never touches an existing setup.
import hudson.security.FullControlOnceLoggedInAuthorizationStrategy
import hudson.security.HudsonPrivateSecurityRealm
import jenkins.model.Jenkins
import jenkins.model.JenkinsLocationConfiguration

def jenkins = Jenkins.get()
if (jenkins.useSecurity && jenkins.securityRealm instanceof HudsonPrivateSecurityRealm
        && !jenkins.securityRealm.allUsers.isEmpty()) {
    println '[init] users already exist, leaving security settings unchanged'
    return
}

def user = System.getenv('JENKINS_ADMIN_ID') ?: 'admin'
def password = System.getenv('JENKINS_ADMIN_PASSWORD')
if (!password) {
    // Fail closed: do not start an open Jenkins
    throw new IllegalStateException('JENKINS_ADMIN_PASSWORD must be set on first start')
}

def realm = new HudsonPrivateSecurityRealm(false)
realm.createAccount(user, password)
jenkins.securityRealm = realm
def auth = new FullControlOnceLoggedInAuthorizationStrategy()
auth.allowAnonymousRead = false
jenkins.authorizationStrategy = auth
jenkins.save()

def location = JenkinsLocationConfiguration.get()
location.url = 'http://localhost:8080/'
location.save()
println "[init] created admin user '${user}'"
