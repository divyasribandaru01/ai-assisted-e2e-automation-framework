#!/usr/bin/env bash
# Builds and starts Jenkins. Works in GitHub Codespaces and on any machine with Docker.
set -euo pipefail
cd "$(dirname "$0")"

PASSWORD=""
while [ -z "$PASSWORD" ]; do
  read -rsp "Choose a password for the Jenkins admin user: " PASSWORD
  echo
done

URL="http://localhost:8080/"
if [ -n "${CODESPACE_NAME:-}" ]; then
  URL="https://${CODESPACE_NAME}-8080.${GITHUB_CODESPACES_PORT_FORWARDING_DOMAIN}/"
fi

docker build -t e2e-jenkins .
docker rm -f e2e-jenkins >/dev/null 2>&1 || true
docker run -d --name e2e-jenkins -p 127.0.0.1:8080:8080 --shm-size=2g \
  -e JENKINS_ADMIN_PASSWORD="$PASSWORD" -e PUBLIC_URL="$URL" e2e-jenkins

echo "Jenkins is starting. In about a minute, open: $URL"
echo "User name: admin"
