# DEPLOY.md — 剧本杀预约系统部署说明

本文件记录本系统在**外部 Linux 服务器**上的部署过程，供实验五（外部部署）与实验六（部署搭档）使用。

## 1. 目标环境

| 项目 | 取值 |
| --- | --- |
| 操作系统 | Ubuntu 22.04.5 LTS（x86_64） |
| 数据库 | MySQL 8.0.46-0ubuntu0.22.04.5，监听 127.0.0.1:3307 |
| Web 容器 | Tomcat 9.0.58（javax 命名空间，未使用 jakarta.*） |
| 运行时 | OpenJDK 11.0.33（也可替换为 JDK 1.8） |
| 应用包 | `target/script-kill.war`（约 4.2 MB，含 mysql-connector-j 与 jstl-1.2） |
| 应用访问 | `http://<服务器>:8090/script-kill/login.jsp` |

## 2. 部署步骤

```bash
# 1. 安装容器与数据库（Ubuntu/Debian）
sudo apt-get update
sudo DEBIAN_FRONTEND=noninteractive apt-get install -y mysql-server tomcat9

# 2. 数据库改为 3307，避免与服务器上已有 3306 实例冲突
sudo sed -i 's/^#\?port\s*=.*/port = 3307/' /etc/mysql/mysql.conf.d/mysqld.cnf
sudo mkdir -p /var/run/mysqld && sudo chown mysql:mysql /var/run/mysqld
sudo mysqld_safe --user=mysql --port=3307 --bind-address=127.0.0.1 &

# 3. 设置 root 口令并导入建库脚本（脚本内已含 CREATE DATABASE）
sudo mysql -S /var/run/mysqld/mysqld.sock \
  -e "ALTER USER 'root'@'localhost' IDENTIFIED WITH mysql_native_password BY '123456';"
mysql -h127.0.0.1 -P3307 -uroot -p123456 --default-character-set=utf8mb4 < sql/schema.sql

# 4. 上传 WAR 并部署
sudo cp script-kill.war /var/lib/tomcat9/webapps/
# 端口 8080/8081 已被服务器的 caddy/nginx 占用，Tomcat 改到 8090
sudo sed -i 's/port="8080"/port="8090"/' /var/lib/tomcat9/conf/server.xml
sudo CATALINA_HOME=/usr/share/tomcat9 CATALINA_BASE=/var/lib/tomcat9 \
     JAVA_HOME=/usr/lib/jvm/java-11-openjdk-amd64 \
     /usr/share/tomcat9/bin/catalina.sh start

# 5. 验证
curl -o /dev/null -w "%{http_code}\n" http://127.0.0.1:8090/script-kill/login.jsp
```

## 3. 连接参数

`src/main/java/com/example/util/DBUtil.java` 支持环境变量覆盖，未设置时使用下列默认值，正好对应本服务器的实际配置：

| 变量 | 默认值 |
| --- | --- |
| `DB_URL` | `jdbc:mysql://127.0.0.1:3307/script_kill?...characterEncoding=utf8...` |
| `DB_USER` | `root` |
| `DB_PASSWORD` | `123456` |

若服务器使用别的端口或账号，无需重新打包，只要在 Tomcat 启动环境里加变量即可，例如 Debian 布局写在 `/etc/default/tomcat9`。

## 4. 部署后的自检清单

1. `sudo ss -lntp | grep 8090` 能看到 java 进程监听；
2. `curl .../login.jsp` 返回 200，页面标题为“登录 - 剧本杀预约系统”；
3. 用 `player1 / 123456` 登录，HTTP 返回 302 且响应头带 `JSESSIONID`；
4. 剧本库列出 4 个剧本，可约场次列出 4 条（status=1 且开场时间晚于当前）；
5. 预约成功后查 `reservation` 表有 1 条 `status=1` 记录，`session.booked_count` 同步增加；
6. 同一场次重复提交被拦截，提示“你已经预约过该场次，请勿重复提交”；
7. 管理员账号能看到全部预约（`/reservation?action=all`）。

## 5. 已知问题与技术债

| 编号 | 问题 | 影响 | 处理建议 |
| --- | --- | --- | --- |
| D1 | 容器内无 systemd，`systemctl` 不可用 | 服务需手工 `catalina.sh start`，重启机器后不会自启 | 生产环境应写 systemd unit 或 Docker Compose |
| D2 | 8080/8081 被服务器既有代理占用 | Tomcat 默认端口启动失败，日志报 Address already in use | 部署前先 `ss -lntp` 占端口，再决定监听端口 |
| D3 | 口令明文存库、明文比对 | 教学环境可接受，生产不可 | 改用 BCrypt 哈希 + 环境变量注入数据库口令 |
| D4 | “我的预约”列表为空 | `findByUserId` 在部分数据下返回空，功能不完整 | 待定位，已登记为后续修复项 |
| D5 | DAO 层 `printStackTrace` 吞异常 | 出错时页面无提示、日志难排查 | 统一改为抛出业务异常 + 日志框架 |

## 6. 回滚方式

```bash
sudo CATALINA_HOME=/usr/share/tomcat9 CATALINA_BASE=/var/lib/tomcat9 \
     JAVA_HOME=/usr/lib/jvm/java-11-openjdk-amd64 \
     /usr/share/tomcat9/bin/catalina.sh stop
sudo rm -rf /var/lib/tomcat9/webapps/script-kill /var/lib/tomcat9/webapps/script-kill.war
# 数据库如需清理
mysql -h127.0.0.1 -P3307 -uroot -p123456 -e "DROP DATABASE IF EXISTS script_kill;"
```
