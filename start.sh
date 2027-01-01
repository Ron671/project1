#!/usr/bin/env bash
# Start everything: minikube, Jenkins and the website. Run once; no terminal has to stay open.
# Usage: ./start.sh            (PORT=9090 WEB_PORT=9091 ./start.sh for other ports)
set -euo pipefail
cd "$(dirname "$0")"

IMAGE=my-jenkins:1.3
NS=devops
PORT=${PORT:-8080}
WEB_PORT=${WEB_PORT:-8081}
k() { kubectl --context minikube -n "$NS" "$@"; }

# expose NAME LOCAL_PORT NODE_PORT: a small container that keeps localhost:LOCAL_PORT
# connected to the cluster, also after pods are replaced
expose() {
  docker rm -f "$1" >/dev/null 2>&1 || true
  if lsof -nP -iTCP:"$2" -sTCP:LISTEN >/dev/null 2>&1; then
    echo "Port $2 is in use. Close the program using it (an old port-forward: Ctrl+C) and run ./start.sh again:"
    lsof -nP -iTCP:"$2" -sTCP:LISTEN
    return 1
  fi
  docker run -d --name "$1" --restart unless-stopped --network minikube \
    -p "127.0.0.1:$2:8080" alpine/socat:1.8.1.3 \
    tcp-listen:8080,fork,reuseaddr "tcp-connect:minikube:$3" >/dev/null
}

minikube status >/dev/null 2>&1 || minikube start
minikube addons enable registry   # stores the web app images

docker build -t "$IMAGE" docker
minikube image load "$IMAGE"

kubectl --context minikube create namespace "$NS" --dry-run=client -o yaml \
  | kubectl --context minikube apply -f - >/dev/null
if ! k get secret jenkins-admin >/dev/null 2>&1; then
  openssl rand -hex 16 | tr -d '\n' \
    | k create secret generic jenkins-admin --from-file=password=/dev/stdin
fi

kubectl --context minikube apply -f jenkins.yaml
kubectl --context minikube apply -f app-namespaces.yaml
k rollout status deployment/jenkins --timeout=5m

failed=0
expose jenkins-proxy "$PORT" 30080 || failed=1
expose webapp-proxy "$WEB_PORT" 30081 || failed=1
[ "$failed" = 0 ] || exit 1

echo
echo "Jenkins: http://localhost:$PORT  (user: admin)"
echo "Website: http://localhost:$WEB_PORT  (on a new cluster, ready a few minutes after Jenkins starts)"
echo "Copy the generated admin password to the clipboard, then paste it in the login page:"
echo "  kubectl get secret jenkins-admin -n $NS -o jsonpath='{.data.password}' | base64 -d | pbcopy"
