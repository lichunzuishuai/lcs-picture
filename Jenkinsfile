
pipeline {
    agent any

    tools {
        maven 'Maven-3.9.9'
    }

    environment {
        MAVEN_OPTS = '-Xms128m -Xmx256m'
    }

    stages {
        stage('环境检查') {
            steps {
                sh '''
                    echo "当前构建分支：${BRANCH_NAME}"
                    java -version
                    mvn -version
                '''
            }
        }

        stage('拉取代码') {
            steps {
                checkout scm
            }
        }

        stage('Maven 打包') {
            steps {
                sh 'mvn -B clean package -DskipTests'
            }
        }

        stage('归档 JAR') {
            steps {
                archiveArtifacts(
                    artifacts: 'target/*.jar',
                    fingerprint: true
                )
            }
        }
    }

    post {
        success {
            echo '项目构建成功，JAR 已归档！'
        }

        failure {
            echo '项目构建失败，请检查控制台日志。'
        }
    }
}
