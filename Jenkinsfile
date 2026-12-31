pipeline {
    agent any

    options {
        timestamps()
        timeout(time: 45, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '20'))
        disableConcurrentBuilds()
    }

    parameters {
        choice(name: 'BROWSER', choices: ['chrome', 'firefox'],
               description: 'Browser of the selenium/standalone-* container started by docker compose')
    }

    environment {
        COMPOSE = "docker compose -p ohrm-${BUILD_NUMBER} -f docker-compose.yml"
        BROWSER = "${params.BROWSER}"
        // Random host ports so CI builds never clash with a local grid on 4444/7900
        SELENIUM_PORT = '4444'
        VNC_PORT = '7900'
    }

    stages {
        stage('Checkout') {
            steps { checkout scm }
        }

        stage('Build test image') {
            steps { sh 'docker build -t orangehrm-bdd:${BUILD_NUMBER} .' }
        }

        stage('Start Selenium') {
            steps { sh '${COMPOSE} up -d --wait selenium' }
        }

        stage('Run tests') {
            steps { runTests() }
        }
    }

    post {
        always {
            // testFailureIgnore=true in the pom, so failures mark the build UNSTABLE via the junit step
            junit testResults: 'target/surefire-reports/*.xml', allowEmptyResults: true
            publishHTML(target: [
                reportDir: 'target/cucumber-html-reports',
                reportFiles: 'overview-features.html',
                reportName: 'Cucumber HTML Report',
                keepAll: true, alwaysLinkToLastBuild: true, allowMissing: true
            ])
            archiveArtifacts artifacts: 'target/cucumber-html-reports/**, target/json-reports/**, target/*.html, target/failed-html-report/**',
                             allowEmptyArchive: true
            sh '${COMPOSE} down -v --remove-orphans || true'
            sh 'docker rmi orangehrm-bdd:${BUILD_NUMBER} || true'
        }
    }
}

// No bind mounts: Jenkins itself runs in a container, so host paths would not match. Results are copied with docker cp.
// The failed scenarios are rerun inside the same mvn run (FailedTestRunner is part of the surefire includes).
def runTests() {
    withCredentials([usernamePassword(credentialsId: 'orangehrm-login',
                                      usernameVariable: 'OHRM_USER', passwordVariable: 'OHRM_PASS')]) {
        // Credentials stay in env vars (masked in the log); never passed as -D args
        sh """
            C=ohrm-tests-\${BUILD_NUMBER}
            D=/app
            docker rm -f \$C >/dev/null 2>&1 || true
            docker create --name \$C --network ohrm-\${BUILD_NUMBER}_default \
              -e SELENIUM_URL=http://selenium:4444 -e BROWSER -e OHRM_USER -e OHRM_PASS \
              orangehrm-bdd:\${BUILD_NUMBER}
            # mvn exits non-zero when scenarios fail (cucumber-reporting); still copy the report out
            docker start -a \$C || echo "mvn exited with failures"
            rm -rf target && mkdir -p target
            docker cp \$C:\$D/target/. target/
            docker rm -f \$C
        """
    }
}
