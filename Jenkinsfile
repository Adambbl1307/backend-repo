pipeline {
  agent { label 'docker' }
  options { disableConcurrentBuilds() }
  environment { SERVICE = 'backend' }
  stages {
    stage('Construction') {
      steps {
        withCredentials([usernamePassword(credentialsId: 'dockerhub-creds', usernameVariable: 'HUB_USER', passwordVariable: 'HUB_TOKEN')]) {
          script { env.IMAGE = env.HUB_USER + '/' + env.SERVICE }
        }
        sh 'docker build -t "$IMAGE:b$BUILD_NUMBER" .'
      }
    }
    stage('Publication') {
      steps {
        withCredentials([usernamePassword(credentialsId: 'dockerhub-creds', usernameVariable: 'HUB_USER', passwordVariable: 'HUB_TOKEN')]) {
          sh '''
            set +x
            set -eu
            export DOCKER_CONFIG=$(mktemp -d)
            trap 'rm -rf "$DOCKER_CONFIG"' EXIT
            printf '%s' "$HUB_TOKEN" | docker login -u "$HUB_USER" --password-stdin
            docker push "$IMAGE:b$BUILD_NUMBER"
            docker tag "$IMAGE:b$BUILD_NUMBER" "$IMAGE:latest"
            docker push "$IMAGE:latest"
          '''
        }
      }
    }
  }
}
