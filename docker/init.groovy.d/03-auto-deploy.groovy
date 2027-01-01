// Makes the webapp-deploy job run by itself: a first build when there is none yet,
// then a check for new commits every 2 minutes. To turn this off, disable the job:
// a trigger removed in the UI comes back when Jenkins restarts.
import hudson.triggers.SCMTrigger
import jenkins.model.Jenkins
import org.jenkinsci.plugins.workflow.job.WorkflowJob

def job = Jenkins.get().getItemByFullName('webapp-deploy', WorkflowJob)
if (!job || job.disabled || !System.getenv('KUBERNETES_SERVICE_HOST')) {
    println '[init] webapp-deploy is missing or disabled, skipping automatic deploy'
    return
}
if (!job.triggers.values().any { it instanceof SCMTrigger }) {
    job.addTrigger(new SCMTrigger('H/2 * * * *'))
    println '[init] webapp-deploy now checks Git every 2 minutes'
}
if (!job.lastBuild) {
    job.scheduleBuild2(30)
    println '[init] first webapp-deploy build scheduled'
}
