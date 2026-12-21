pipeline {
    agent any

    environment {
        JAVA_HOME = '/usr/lib/jvm/java-17-amazon-corretto.x86_64'
        PATH = "/usr/lib/jvm/java-17-amazon-corretto.x86_64/bin:${env.PATH}"
        IMAGE_NAME = 'shopcalc-174'
        CONTAINER_NAME = 'shopcalc-174'
        APP_PORT = '8174'
    }

    stages {
        stage('Build and Test') {
            steps {
                sh 'mvn clean test'
            }
        }

        stage('Package JAR') {
            steps {
                sh 'mvn package -DskipTests'
            }
        }

        stage('Publish Test Results') {
            steps {
                junit 'target/surefire-reports/*.xml'
            }
        }

        stage('Archive JAR') {
            steps {
                archiveArtifacts artifacts: 'target/*.jar'
            }
        }

        stage('Build Docker Image') {
            steps {
                sh '''
                    docker build \
                      -t ${IMAGE_NAME}:${BUILD_NUMBER} \
                      .
                '''
            }
        }

        stage('Manual Approval') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    input message: 'Approve deployment of ShopCalc?',
                          ok: 'Deploy'
                }
            }
        }

        stage('Deploy') {
            steps {
                sh '''
                    docker stop ${CONTAINER_NAME} || true
                    docker rm ${CONTAINER_NAME} || true

                    docker run -d \
                      --name ${CONTAINER_NAME} \
                      -p ${APP_PORT}:8080 \
                      -e REG_NO=FA23-BSE-174 \
                      ${IMAGE_NAME}:${BUILD_NUMBER}
                '''
            }
        }

        stage('Smoke Test') {
            steps {
                sh '''
                    echo "Waiting for ShopCalc to start..."
                    for i in $(seq 1 20); do
                        if curl -fsS http://localhost:${APP_PORT}/score?x=1 >/dev/null; then
                            break
                        fi
                        sleep 2
                    done

                    RESULT1=$(curl -fsS "http://localhost:${APP_PORT}/score?x=1")
                    RESULT2=$(curl -fsS "http://localhost:${APP_PORT}/score?x=5")

                    echo "Score for x=1: $RESULT1"
                    echo "Score for x=5: $RESULT2"

                    test "$RESULT1" = "10"
                    test "$RESULT2" = "30"

                    echo "Smoke tests passed."
                '''
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true,
                  testResults: 'target/surefire-reports/*.xml'

            archiveArtifacts allowEmptyArchive: true,
                             artifacts: 'target/*.jar'
        }

        success {
            echo 'ShopCalc pipeline completed successfully.'
        }

        failure {
            echo 'ShopCalc pipeline failed. Check the console output.'
        }

        cleanup {
            sh 'docker image prune -f'
        }
    }
}
