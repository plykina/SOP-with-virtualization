import jenkins.model.*
import hudson.security.*
import org.jenkinsci.plugins.workflow.job.WorkflowJob
import org.jenkinsci.plugins.workflow.cps.CpsFlowDefinition

def instance = Jenkins.get()
def env = System.getenv()
def username = env.getOrDefault('JENKINS_ADMIN_ID', 'admin')
def password = env.getOrDefault('JENKINS_ADMIN_PASSWORD', 'admin123')

def realm = new HudsonPrivateSecurityRealm(false)
if (realm.getUser(username) == null) {
    realm.createAccount(username, password)
}
instance.setSecurityRealm(realm)
def strategy = new FullControlOnceLoggedInAuthorizationStrategy()
strategy.setAllowAnonymousRead(false)
instance.setAuthorizationStrategy(strategy)

// A job is created automatically and uses the Jenkinsfile from the mounted project folder.
def job = instance.getItem('SOP-CI-CD')
if (job == null) {
    job = instance.createProject(WorkflowJob, 'SOP-CI-CD')
}
def pipelineFile = new File('/workspace/Jenkinsfile')
if (pipelineFile.exists()) {
    job.setDefinition(new CpsFlowDefinition(pipelineFile.getText('UTF-8'), true))
    job.save()
}
instance.save()
