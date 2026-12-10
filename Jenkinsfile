
pipeline {

    agent any

    options {
        skipDefaultCheckout(true)
    }

    triggers {
        pollSCM('H/2 * * * *')
    }

    stages {

        stage('Checkout') {
            steps {
                echo 'Fetching source code from GitHub'
                checkout scm
            }
        }

        stage('Build') {
            steps {
                echo 'Compiling Java application'

                sh 'chmod +x mvnw'
                sh './mvnw -B clean compile'
            }
        }

        stage('Unit Tests') {
            steps {
                echo 'Running JUnit 5 tests'

                sh './mvnw -B test'
            }
        }

        stage('Package') {
            steps {
                echo 'Packaging Spring Boot application'

                sh './mvnw -B package -DskipTests'
            }
        }
    }

    post {

        always {
            echo 'Publishing test reports'

            junit(
                testResults: 'target/surefire-reports/*.xml',
                allowEmptyResults: true
            )

            archiveArtifacts(
                artifacts: 'target/*.jar',
                fingerprint: true,
                allowEmptyArchive: true
            )
        }

        success {
            echo 'CI PIPELINE COMPLETED SUCCESSFULLY!'
        }

        failure {
            echo 'CI PIPELINE FAILED! Check the console logs.'
        }
    }
}
