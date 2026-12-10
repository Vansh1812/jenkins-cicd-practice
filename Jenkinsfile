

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

        stage('SonarQube Analysis') {
            steps {
                echo 'Analyzing code with SonarQube'

                withSonarQubeEnv('SonarQube') {
                    sh '''
                        if [ -z "$SONAR_AUTH_TOKEN" ]; then
                            echo "ERROR: Jenkins did not inject SonarQube token"
                            exit 1
                        fi

                        export SONAR_TOKEN="$SONAR_AUTH_TOKEN"

                        echo "SonarQube authentication token detected"

                        ./mvnw -B \
                        org.sonarsource.scanner.maven:sonar-maven-plugin:5.8.0.7211:sonar \
                        -Dsonar.projectKey=jenkins-cicd-practice
                    '''
                }
            }
        }

        stage('Quality Gate') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    script {
                        def qg = waitForQualityGate()

                        if (qg.status != 'OK') {
                            error "Quality Gate failed: ${qg.status}"
                        }

                        echo 'SonarQube Quality Gate passed!'
                    }
                }
            }
        }

        stage('Docker Build') {
            steps {
                echo 'Building Docker image'

                sh '''
                    docker build \
                        -t jenkins-cicd-practice:${BUILD_NUMBER} \
                        .

                    docker tag \
                        jenkins-cicd-practice:${BUILD_NUMBER} \
                        jenkins-cicd-practice:latest

                    echo "Docker image built successfully"

                    docker images jenkins-cicd-practice
                '''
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

    
