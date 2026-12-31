// Liste des services à construire : ceux dont un fichier a changé depuis le dernier build réussi
def detectServices(List all) {
    if (params.FORCE_ALL || !env.GIT_PREVIOUS_SUCCESSFUL_COMMIT) {
        return all                      // premier build ou demande explicite : tout construire
    }
    def diff = ''
    try {
        diff = sh(script: "git diff --name-only ${env.GIT_PREVIOUS_SUCCESSFUL_COMMIT} ${env.GIT_COMMIT}",
                  returnStdout: true).trim()
    } catch (e) {
        echo 'Comparaison impossible : construction de tous les services'
        return all
    }
    if (!diff) { return [] }
    def files = diff.split('\n') as List
    if (files.contains('Jenkinsfile')) { return all }
    return all.findAll { s -> files.any { f -> f.startsWith(s + '/') } }
}

// Injecte les identifiants AWS depuis le gestionnaire de credentials de Jenkins
def withAws(Closure body) {
    withCredentials([usernamePassword(credentialsId: 'aws-ecr',
                                      usernameVariable: 'AWS_ACCESS_KEY_ID',
                                      passwordVariable: 'AWS_SECRET_ACCESS_KEY')]) {
        if (params.USE_SESSION_TOKEN) {
            withCredentials([string(credentialsId: 'aws-session-token', variable: 'AWS_SESSION_TOKEN')]) {
                body()
            }
        } else {
            body()
        }
    }
}

pipeline {
    agent any

    parameters {
        booleanParam(name: 'FORCE_ALL', defaultValue: false,
                     description: 'Construire les 7 images même sans modification')
        choice(name: 'TRIVY_SEVERITY', choices: ['CRITICAL', 'HIGH,CRITICAL'],
               description: 'Sévérités qui font échouer le pipeline')
        booleanParam(name: 'USE_SESSION_TOKEN', defaultValue: true,
                     description: 'AWS Academy / Learner Lab : utiliser aussi le credential aws-session-token')
        booleanParam(name: 'GITOPS', defaultValue: true,
                     description: 'Après le push ECR, mettre à jour les tags dans Git pour le déploiement ArgoCD')
    }

    triggers { pollSCM('H/5 * * * *') }

    options {
        timestamps()
        disableConcurrentBuilds()
        timeout(time: 60, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    environment {
        AWS_REGION   = 'us-east-1'
        ALL_SERVICES = 'discovery-service gateway-service auth-service scolarite-service notes-service agent-service frontend'
        TRIVY_IMAGE  = 'aquasec/trivy:0.76.2'
        // Dépôt GitOps poussé par l'étape GitOps (source de vérité ArgoCD)
        GITOPS_REPO_URL = 'https://github.com/Ons-Chtioui/Smartcampus-Devops.git'
    }

    stages {

        stage('Préparation') {
            steps {
                script {
                    env.SHORT_SHA = env.GIT_COMMIT.take(7)
                    env.IMAGE_TAG = "${env.BUILD_NUMBER}-${env.SHORT_SHA}"
                    def todo = detectServices(env.ALL_SERVICES.split(' ') as List)
                    env.TO_BUILD = todo.join(' ')
                }
                echo "Tag des images : ${env.IMAGE_TAG}"
                echo "Services à construire : ${env.TO_BUILD ?: 'aucun'}"
            }
        }

        stage('Build des images') {
            when { expression { env.TO_BUILD?.trim() } }
            steps {
                script {
                    env.TO_BUILD.split(' ').each { s ->
                        sh "docker build -t smartcampus/${s}:${env.IMAGE_TAG} ./${s}"
                    }
                }
            }
        }

        stage('Scan Trivy') {
            when { expression { env.TO_BUILD?.trim() } }
            steps {
                script {
                    env.TO_BUILD.split(' ').each { s ->
                        def image = "smartcampus/${s}:${env.IMAGE_TAG}"
                        def trivy = "docker run --rm -v /var/run/docker.sock:/var/run/docker.sock -v trivy-cache:/root/.cache/ ${env.TRIVY_IMAGE} image --no-progress --scanners vuln --ignore-unfixed"
                        // 1) Rapport (HIGH et CRITICAL) : ne bloque pas
                        sh "${trivy} --severity HIGH,CRITICAL ${image} > trivy-${s}.txt"
                        // 2) Contrôle bloquant : échec si la sévérité choisie est trouvée
                        sh "${trivy} --severity ${params.TRIVY_SEVERITY} --exit-code 1 ${image}"
                    }
                }
            }
        }

        stage('Push sur ECR') {
            when { expression { env.TO_BUILD?.trim() } }
            steps {
                script {
                    withAws {
                        sh '''
                            set -e
                            ACCOUNT_ID=$(aws sts get-caller-identity --query Account --output text)
                            REGISTRY=${ACCOUNT_ID}.dkr.ecr.${AWS_REGION}.amazonaws.com

                            aws ecr get-login-password --region ${AWS_REGION} \
                              | docker login --username AWS --password-stdin ${REGISTRY}

                            for s in ${TO_BUILD}; do
                              docker tag  smartcampus/${s}:${IMAGE_TAG} ${REGISTRY}/smartcampus/${s}:${IMAGE_TAG}
                              docker push ${REGISTRY}/smartcampus/${s}:${IMAGE_TAG}
                              docker rmi  ${REGISTRY}/smartcampus/${s}:${IMAGE_TAG} || true
                            done

                            docker logout ${REGISTRY}
                        '''
                    }
                    sh '''
                        echo "${IMAGE_TAG}" > image-tag.txt
                        echo "${TO_BUILD}"  > services-built.txt
                    '''
                    archiveArtifacts artifacts: 'image-tag.txt,services-built.txt'
                }
            }
        }

        // ----------------------------------------------------------------
        // Étape GitOps (phase 3) : le pipeline pousse dans Git le tag des
        // images qu'il vient de publier sur ECR. ArgoCD, en auto-sync,
        // déploie alors la nouvelle version : Git reste l'unique source
        // de vérité, aucun kubectl dans la CI.
        // Prérequis : credential Jenkins 'github-token' (username = compte
        // GitHub, password = personal access token avec droit contents:write).
        // ----------------------------------------------------------------
        stage('GitOps : tag des images dans Git') {
            when {
                allOf {
                    expression { env.TO_BUILD?.trim() }
                    expression { params.GITOPS }
                }
            }
            steps {
                script {
                    withCredentials([usernamePassword(credentialsId: 'github-token',
                                                      usernameVariable: 'GIT_USER',
                                                      passwordVariable: 'GIT_TOKEN')]) {
                        withAws {
                            sh '''
                                set -e
                                export SERVICES="${TO_BUILD}"
                                export IMAGE_TAG="${IMAGE_TAG}"
                                export GIT_REMOTE="${GITOPS_REPO_URL}"
                                export REGISTRY="$(aws sts get-caller-identity \
                                    --query Account --output text).dkr.ecr.${AWS_REGION}.amazonaws.com"
                                bash scripts/gitops-update-tag.sh
                            '''
                        }
                    }
                }
            }
        }
    }

    post {
        always {
            sh 'grep -H "Total:" trivy-*.txt || true'
            archiveArtifacts artifacts: 'trivy-*.txt', allowEmptyArchive: true
            sh '''
                for s in ${TO_BUILD}; do docker rmi smartcampus/${s}:${IMAGE_TAG} || true; done
                docker image prune -f || true
            '''
        }
        success { echo "Pipeline terminé. Tag : ${env.IMAGE_TAG}" }
        failure { echo 'Échec : consulter l\'étape en rouge et les rapports trivy-*.txt' }
    }
}
