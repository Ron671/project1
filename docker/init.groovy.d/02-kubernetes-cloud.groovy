// Adds a Kubernetes cloud: every build runs in its own temporary agent pod.
// Runs only inside Kubernetes, and never changes a cloud that already exists.
import hudson.model.Node
import jenkins.model.Jenkins
import org.csanchez.jenkins.plugins.kubernetes.KubernetesCloud
import org.csanchez.jenkins.plugins.kubernetes.PodTemplate
import org.csanchez.jenkins.plugins.kubernetes.pod.retention.Never

def jenkins = Jenkins.get()
if (!System.getenv('KUBERNETES_SERVICE_HOST')) {
    println '[init] not running in Kubernetes, skipping the agent cloud'
    return
}
if (jenkins.clouds.getByName('kubernetes')) {
    println '[init] kubernetes cloud already exists, leaving it unchanged'
    return
}

def template = new PodTemplate()
template.name = 'agent'
template.label = 'k8s-agent'
template.nodeUsageMode = Node.Mode.NORMAL   // also serves pipelines with "agent any"
template.idleMinutes = 0
template.podRetention = new Never()
template.yaml = '''
apiVersion: v1
kind: Pod
spec:
  automountServiceAccountToken: false
  containers:
    - name: jnlp
      image: jenkins/inbound-agent:3398.v6017b_7079644-2-jdk21
      resources:
        requests:
          cpu: 100m
          memory: 256Mi
        limits:
          memory: 1Gi
'''

def cloud = new KubernetesCloud('kubernetes')
cloud.namespace = System.getenv('POD_NAMESPACE') ?: 'devops'
cloud.jenkinsUrl = 'http://jenkins:8080/'   // the Service in the same namespace
cloud.webSocket = true                      // agents connect over HTTP, no port 50000
cloud.containerCapStr = '3'
cloud.templates = [template]
jenkins.clouds.add(cloud)

// Builds run only on agents, not on the controller
jenkins.numExecutors = 0
jenkins.save()
println '[init] kubernetes agent cloud configured'
