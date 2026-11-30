#!/usr/bin/env bash
# 一键部署脚本：在 Ubuntu/Debian + Tomcat 9 上部署 script-kill.war
# 用法：sudo bash deploy.sh <DB_PASSWORD> [WAR_PATH]
set -euo pipefail

DB_PASS="${1:-}"
WAR="${2:-./script-kill.war}"
CATALINA_HOME="${CATALINA_HOME:-/usr/share/tomcat9}"
CATALINA_BASE="${CATALINA_BASE:-/var/lib/tomcat9}"
JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-11-openjdk-amd64}"
PORT="${PORT:-8090}"
DB_PORT="${DB_PORT:-3307}"
DB_NAME="${DB_NAME:-script_kill}"

if [ -z "$DB_PASS" ]; then
  echo "缺少数据库口令：用法 sudo bash deploy.sh <DB_PASSWORD> [WAR_PATH]"; exit 1
fi
if [ ! -f "$WAR" ]; then
  echo "找不到 WAR：$WAR"; exit 1
fi

echo "[1/5] 停止旧实例"
"$CATALINA_HOME/bin/catalina.sh" stop >/dev/null 2>&1 || true
pkill -f 'org.apache.catalina.startup.Bootstrap' >/dev/null 2>&1 || true

echo "[2/5] 注入运行参数到 $CATALINA_BASE/bin/setenv.sh"
mkdir -p "$CATALINA_BASE/bin"
cat > "$CATALINA_BASE/bin/setenv.sh" <<ENV
export APP_ENV=prod
export DB_PASSWORD=${DB_PASS}
export DB_URL="jdbc:mysql://127.0.0.1:${DB_PORT}/${DB_NAME}?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8&allowPublicKeyRetrieval=true"
ENV
chmod +x "$CATALINA_BASE/bin/setenv.sh"

echo "[3/5] 部署 WAR"
rm -rf "$CATALINA_BASE/webapps/script-kill" "$CATALINA_BASE/webapps/script-kill.war"
cp "$WAR" "$CATALINA_BASE/webapps/script-kill.war"

echo "[4/5] 启动容器（connector 端口 $PORT）"
sed -i "s/port=\"8080\"/port=\"${PORT}\"/" "$CATALINA_BASE/conf/server.xml" || true
CATALINA_HOME="$CATALINA_HOME" CATALINA_BASE="$CATALINA_BASE" JAVA_HOME="$JAVA_HOME" \
  "$CATALINA_HOME/bin/catalina.sh" start >/dev/null

echo "[5/5] 等待就绪并自检"
for i in $(seq 1 30); do
  code=$(curl -s -o /dev/null -w "%{http_code}" "http://127.0.0.1:${PORT}/script-kill/login.jsp" || true)
  [ "$code" = "200" ] && break
  sleep 1
done
echo "login.jsp=$code"
curl -s -o /dev/null -w "login=%{http_code} %{redirect_url}\n" \
  -d "action=login&username=player1&password=123456" "http://127.0.0.1:${PORT}/script-kill/login"
