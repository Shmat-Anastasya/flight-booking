pipeline {
    agent any
    parameters {
        choice(name: 'APP_ENV', choices: ['dev', 'test'], description: 'Окружение конфигурации')
    }
    stages {
        stage('Java Version') {
            steps {
                bat 'mvn -version'
            }
        }
        stage('Build') {
            steps {
                bat 'mvn compile'
            }
        }
        stage('Static Analysis') {
            steps {
                bat 'mvn checkstyle:check'
            }
        }
        stage('Test') {
            steps {
                bat 'mvn test'
            }
        }
        stage('Package') {
            steps {
                bat 'mvn package -DskipTests'
            }
        }
        stage('Configuration Check') {
            steps {
                script {
                    def appEnv = params.APP_ENV
                    if (appEnv == null || appEnv.trim().isEmpty()) {
                        appEnv = 'dev'
                    }
                    if (appEnv != 'dev' && appEnv != 'test') {
                        error "Неподдерживаемое окружение: ${appEnv}"
                    }
                    env.SELECTED_APP_ENV = appEnv
                }
                withCredentials([string(
                        credentialsId: 'booking-admin-token',
                        variable: 'BOOKING_ADMIN_TOKEN')]) {
                    bat 'mvn -q -DskipTests dependency:copy-dependencies -DoutputDirectory=target/lib'
                    bat 'java -Dfile.encoding=UTF-8 -Dapp.config=config/%SELECTED_APP_ENV%.properties -cp "target/classes;target/lib/*" booking.ConfigCheck'
                }
            }
        }
    }
}
