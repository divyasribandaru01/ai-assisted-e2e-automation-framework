// Runs the same Maven suite as GitHub Actions on a local Jenkins (Windows or Linux agent).
// Needs two tools in Manage Jenkins > Tools: JDK named "JDK17", Maven named "Maven3".
pipeline {
    agent any

    tools {
        jdk 'JDK17'
        maven 'Maven3'
    }

    parameters {
        choice(name: 'TEST_ENV', choices: ['qa', 'uat'], description: 'Test environment')
        choice(name: 'BROWSER', choices: ['chrome', 'firefox', 'edge'], description: 'Browser for UI tests')
        choice(name: 'TAGS', choices: ['all', '@smoke', '@negative', '@e2e'], description: 'Cucumber tags (UI scenarios only)')
    }

    triggers {
        // GitHub webhooks cannot reach localhost, so Jenkins checks for new commits instead
        pollSCM('H/15 * * * *')
    }

    options {
        timeout(time: 20, unit: 'MINUTES')
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    stages {
        stage('Test') {
            steps {
                script {
                    String command = "mvn -B clean test -Denv=${params.TEST_ENV} -Dbrowser=${params.BROWSER} -Dheadless=true"
                    if (params.TAGS != 'all') {
                        command += " \"-Dcucumber.filter.tags=${params.TAGS}\""
                    }
                    if (isUnix()) {
                        sh command
                    } else {
                        bat command
                    }
                }
            }
        }
    }

    post {
        always {
            junit testResults: 'target/surefire-reports/TEST-*.xml', allowEmptyResults: true
            archiveArtifacts artifacts: 'target/extent-reports/**, target/cucumber-reports/**, logs/**', allowEmptyArchive: true
        }
    }
}
