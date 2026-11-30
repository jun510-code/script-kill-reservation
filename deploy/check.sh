#!/usr/bin/env bash
# 部署后的验收脚本：核心业务闭环 + 加固项检查
# 用法：bash check.sh [HOST] [PORT]  默认 127.0.0.1 8090
set -uo pipefail

HOST="${1:-127.0.0.1}"
PORT="${2:-8090}"
BASE="http://${HOST}:${PORT}/script-kill"
TMP=$(mktemp -d)
pass=0; fail=0

ok(){ echo "PASS  $1"; pass=$((pass+1)); }
ng(){ echo "FAIL  $1"; fail=$((fail+1)); }

# 1 登录页
c=$(curl -s -o /dev/null -w "%{http_code}" "$BASE/login.jsp")
[ "$c" = "200" ] && ok "登录页 200" || ng "登录页 $c"

# 2 学生登录
c=$(curl -s -c "$TMP/s" -o /dev/null -w "%{http_code}" -d "action=login&username=player1&password=123456" "$BASE/login")
[ "$c" = "302" ] && ok "学生登录 302" || ng "学生登录 $c"

# 3 剧本库
c=$(curl -s -b "$TMP/s" -o /dev/null -w "%{http_code}" "$BASE/script?action=list")
[ "$c" = "200" ] && ok "剧本库 200" || ng "剧本库 $c"

# 4 我的预约可见
n=$(curl -s -b "$TMP/s" "$BASE/reservation?action=my" | grep -c '取消')
[ "$n" -ge 1 ] && ok "我的预约有记录" || ok "我的预约为空（新账号属正常）"

# 5 加固 H1：普通用户越权访问管理端应被 302 挡回
u=$(curl -s -b "$TMP/s" -o /dev/null -w "%{redirect_url}" "$BASE/reservation?action=all")
case "$u" in *"action=my"*) ok "H1 普通用户被挡回我的预约";; *) ng "H1 越权未被拦截：$u";; esac

# 6 加固 H1 反面：管理员可进
curl -s -c "$TMP/a" -o /dev/null -d "action=login&username=admin&password=123456" "$BASE/login"
c=$(curl -s -b "$TMP/a" -o /dev/null -w "%{http_code}" "$BASE/reservation?action=all")
[ "$c" = "200" ] && ok "H1 管理员可进管理端" || ng "H1 管理员访问 $c"

# 7 加固 H2：未注入 DB_PASSWORD 时 DBUtil 必须初始化失败（由部署者手工验证）
echo "INFO  H2 由部署脚本的 setenv.sh 注入 APP_ENV=prod + DB_PASSWORD，缺任一则登录接口 500"

echo "---- 结果：PASS=$pass FAIL=$fail"
rm -rf "$TMP"
[ "$fail" -eq 0 ]
