pipeline {
  agent any
  stages {
    stage('Test') {
      steps {
        sh 'git log -1 --oneline'
        sh 'ls'
      }
    }
  }
}
