pipeline {
    agent any

    options {
        timestamps()
        timeout(time: 45, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '20'))
        disableConcurrentBuilds()
    }

    parameters {
        choice(name: 'BROWSER', choices: ['remote_chrome', 'remote_firefox'],
               description: 'Browser node on the Selenium Grid started by docker compose')
    }

    environment {
        COMPOSE = "docker compose -f docker-compose.grid.yml -p ohrm-${BUILD_NUMBER}"
        BROWSER = "${params.BROWSER}"
    }

    stages {
        stage('Checkout') {
            steps { checkout scm }
        }

        stage('Build test image') {
            steps { sh 'docker build -t orangehrm-bdd:${BUILD_NUMBER} .' }
        }

        stage('Start Selenium Grid') {
            steps { sh '${COMPOSE} up -d --wait selenium-hub chrome firefox' }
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
            D=/home/selenium-cucumber-bootcamp
            NET=""
            case "\${BROWSER}" in remote_*) NET="--network ohrm-\${BUILD_NUMBER}_default -e GRID_URL=http://selenium-hub:4444";; esac
            docker rm -f \$C >/dev/null 2>&1 || true
            docker create --name \$C --shm-size=2g \$NET -e OHRM_USER -e OHRM_PASS --entrypoint mvn \
              orangehrm-bdd:\${BUILD_NUMBER} -B clean verify -Dbrowser=\${BROWSER}
            # mvn exits non-zero when scenarios fail (cucumber-reporting); still copy the report out
            docker start -a \$C || echo "mvn exited with failures"
            rm -rf target && mkdir -p target
            docker cp \$C:\$D/target/. target/
            docker rm -f \$C
        """
    }
}
