# Jenkins on minikube, building and deploying a .NET website

Every push to `main` is built by Jenkins and deployed as a website. Jenkins checks for new commits every 2 minutes.

| Namespace | What runs there |
|---|---|
| `devops` | Jenkins |
| `build` | A temporary pod that builds the .NET app, deleted when the build ends |
| `web` | The website, 2 replicas |

## Requirements

macOS or Linux with Docker (running), minikube (Docker driver), kubectl, openssl and lsof.

## Start

```bash
git clone https://github.com/Ron671/project1.git
cd project1
./start.sh
```

- Jenkins: http://localhost:8080 (user `admin`)
- Website: http://localhost:8081 (on a new cluster, ready a few minutes after Jenkins starts)

Both addresses stay open after the script ends. After a computer restart, run `./start.sh` again.
For other ports: `PORT=9090 WEB_PORT=9091 ./start.sh`.

The admin password is generated on the first start. To print it:

```bash
kubectl get secret jenkins-admin -n devops -o jsonpath='{.data.password}' | base64 -d; echo
```

## Files

| Path | Purpose |
|---|---|
| `start.sh` | Starts everything |
| `docker/` | Jenkins image: pinned plugins, first admin, agent cloud and jobs |
| `jenkins.yaml` | Jenkins in `devops`: storage, service and permissions |
| `app-namespaces.yaml` | The `build` and `web` namespaces and their permissions |
| `webapp/` | The website code, its `Jenkinsfile` and its Kubernetes manifest |
| `Jenkinsfile` | Small Git connection test, used by the `git-test` job |

## Using a fork

The jobs read from `Ron671/project1`. In a fork, change the repository URL in `docker/jobs/*/config.xml` before the first start.

## Good to know

- Any commit to `main` triggers a deployment. To stop this, disable the `webapp-deploy` job in Jenkins.
- `minikube delete` erases Jenkins data. `./start.sh` rebuilds everything, with a new password.
