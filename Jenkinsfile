
pipeline {
    agent any

    options {
        disableConcurrentBuilds()
    }

    stages {
        stage('Проверка исходников') {
            steps {
                sh 'test -f /workspace/pom.xml && test -f /workspace/docker-compose.yml'
                echo 'Исходный проект доступен Jenkins.'
            }
        }

        stage('Build и Test / Maven') {
            steps {
                sh 'cd /workspace && mvn -B -ntp clean verify'
            }
        }

        stage('Docker Build') {
            steps {
                sh 'cd /workspace && docker compose build case-api case-audit-service case-grpc-access-client case-grpc-analytics-server case-grpc-enrichment-client case-notification-service prometheus grafana loki alloy tempo otel-collector'
            }
        }

        stage('Deploy') {
            steps {
                sh 'cd /workspace && docker compose up -d --no-build case-api case-audit-service case-grpc-access-client case-grpc-analytics-server case-grpc-enrichment-client case-notification-service prometheus grafana loki alloy tempo otel-collector'
            }
        }

        stage('Проверка контейнеров') {
            steps {
                sh 'cd /workspace && docker compose ps'
            }
        }
    }

    post {
        success {
            echo 'Сборка, тесты, создание Docker-образов и развёртывание завершены.'
        }
        failure {
            echo 'Pipeline завершился с ошибкой. Откройте Console Output для диагностики.'
        }
    }
}
