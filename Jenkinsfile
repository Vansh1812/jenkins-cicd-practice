
pipeline {
    agent any

    options {
        skipDefaultCheckout(true)
        timestamps()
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
                sh '''
                    chmod +x mvnw
                    ./mvnw -B clean compile
                '''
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
                            echo "ERROR: SonarQube token missing"
                            exit 1
                        fi

                        export SONAR_TOKEN="$SONAR_AUTH_TOKEN"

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

                    docker images jenkins-cicd-practice
                '''
            }
        }

        stage('Trivy Security Scan') {
            steps {
                echo 'Scanning Docker image for vulnerabilities'

                sh '''
                    docker run --rm \
                      -v /var/run/docker.sock:/var/run/docker.sock \
                      -v trivy-cache:/root/.cache/trivy \
                      aquasec/trivy:latest image \
                      --timeout 20m \
                      --scanners vuln \
                      --severity HIGH,CRITICAL \
                      --ignore-unfixed \
                      --exit-code 1 \
                      jenkins-cicd-practice:${BUILD_NUMBER}
                '''

                echo 'Trivy security scan completed successfully'
            }
        }

        stage('Docker Hub Push') {
            steps {
                echo 'Publishing Docker image to Docker Hub'

                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-credentials',
                        usernameVariable: 'DOCKERHUB_USERNAME',
                        passwordVariable: 'DOCKERHUB_PASSWORD'
                    )
                ]) {
                    sh '''
                        set -eu

                        export DOCKER_CONFIG=$(mktemp -d)
                        trap 'docker logout >/dev/null 2>&1 || true; rm -rf "$DOCKER_CONFIG"' EXIT

                        echo "$DOCKERHUB_PASSWORD" | docker login \
                          --username "$DOCKERHUB_USERNAME" \
                          --password-stdin

                        docker tag \
                          jenkins-cicd-practice:${BUILD_NUMBER} \
                          "$DOCKERHUB_USERNAME/jenkins-cicd-practice:${BUILD_NUMBER}"

                        docker tag \
                          jenkins-cicd-practice:${BUILD_NUMBER} \
                          "$DOCKERHUB_USERNAME/jenkins-cicd-practice:latest"

                        docker push \
                          "$DOCKERHUB_USERNAME/jenkins-cicd-practice:${BUILD_NUMBER}"

                        docker push \
                          "$DOCKERHUB_USERNAME/jenkins-cicd-practice:latest"

                        echo "Docker Hub push completed!"
                    '''
                }
            }
        }

        stage('Deploy to Kubernetes') {
            steps {
                echo 'Deploying application to Minikube'

                withEnv([
                    'KUBECONFIG=/var/jenkins_home/.kube/config',
                    "IMAGE=vansh1812/jenkins-cicd-practice:${BUILD_NUMBER}"
                ]) {
                    sh '''
                        set -eu

                        echo "Target image: $IMAGE"

                        echo "Checking Kubernetes connection..."
                        kubectl get nodes

                        echo "Rendering Kubernetes deployment manifest..."
                        sed "s|image: vansh1812/jenkins-cicd-practice:latest|image: $IMAGE|" \
                          k8s/deployment.yaml > deployment-rendered.yaml

                        echo "Applying Kubernetes Deployment..."
                        kubectl apply -f deployment-rendered.yaml

                        echo "Applying Kubernetes Service..."
                        kubectl apply -f k8s/service.yaml

                        echo "Waiting for deployment rollout..."

                        if ! kubectl rollout status \
                          deployment/jenkins-cicd-app \
                          --timeout=180s; then

                            echo "Deployment failed. Attempting rollback..."

                            kubectl rollout undo deployment/jenkins-cicd-app || true

                            kubectl rollout status \
                              deployment/jenkins-cicd-app \
                              --timeout=180s || true

                            exit 1
                        fi

                        echo "Checking application pods..."
                        kubectl get pods -l app=jenkins-cicd-app -o wide

                        echo "Checking deployment..."
                        kubectl get deployment jenkins-cicd-app

                        echo "Checking service..."
                        kubectl get service jenkins-cicd-service

                        echo "Kubernetes deployment successful!"
                    '''
                }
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
            echo 'CI/CD PIPELINE COMPLETED SUCCESSFULLY!'
        }

        failure {
            echo 'CI/CD PIPELINE FAILED! Check the console logs.'
        }
    }
}

