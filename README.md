# 剧本杀预约与场次管理系统（script-kill-reservation）

JavaEE 课程期末大作业（编号 BT.24C）。实现剧本、场次、预约、评价四个模块，前后端一体，打包成单个 WAR 部署。

## 1. 技术栈与基线

| 项目 | 版本 / 说明 |
| --- | --- |
| JDK | 1.8 或 11（编译目标 1.8） |
| Web 容器 | Tomcat 9.0.x（Servlet 4.0 / javax 命名空间） |
| Servlet API | javax.servlet-api 4.0.1（provided） |
| JSP 标签库 | JSTL 1.2 |
| 数据库 | MySQL 8.0（默认实例 127.0.0.1:3307） |
| 构建 | Maven 3.8+，产物 `target/script-kill.war` |

不使用 Tomcat 10+、不使用 `jakarta.*` 命名空间，全仓库保持 JavaEE 8 基线（javax）。

## 2. 目录结构

```
script-kill-reservation/
├── pom.xml                     # 打包配置，war 插件
├── README.md                   # 本文件：技术栈 / 部署 / 验证 / 故障排查
├── DEPLOY.md                   # 部署过程记录、参数表与已知技术债
├── schema.sql                  # 兼容入口，指向 sql/schema.sql
├── sql/
│   └── schema.sql              # 建库建表 + 测试数据（含 CREATE DATABASE）
├── deploy/
│   ├── deploy.sh               # 一键部署（Linux）：停旧实例、注入参数、拷 WAR、起服务、自检
│   ├── check.sh                # 验收脚本：6 项断言，输出 PASS/FAIL
│   └── MANIFEST.md             # 工件清单：体积、SHA-256、运行依赖与注入参数
├── src/main/java/com/example/
│   ├── model/                  # User / Script / Session / Reservation / Review
│   ├── dao/                    # 五个 DAO，JDBC 手写 SQL
│   ├── servlet/                # Login / Script / Session / Reservation / Review
│   ├── filter/AuthFilter.java  # 登录白名单过滤
│   └── util/DBUtil.java        # 数据源：-D 参数 > 环境变量 > dev 默认值
└── src/main/webapp/
    ├── WEB-INF/web.xml
    ├── css/style.css
    ├── login.jsp / register.jsp / index.jsp
    ├── script_list.jsp / script_detail.jsp / script_add.jsp
    ├── session_list.jsp / session_add.jsp / session_admin.jsp
    ├── my_reservation.jsp / reservation_admin.jsp / review_admin.jsp
```

## 3. 快速开始

### 3.1 准备环境

- 安装 JDK 1.8 或 11，`JAVA_HOME` 指向它
- 安装 Tomcat 9.0.x（**不能**用 Tomcat 10/11）
- 安装 MySQL 8.0，准备一个有建库权限的账号

### 3.2 建库与初始化

```bash
mysql -h127.0.0.1 -P3307 -uroot -p < sql/schema.sql
```

脚本会创建 `script_kill` 库、5 张表并写入测试账号与种子剧本/场次。

### 3.3 打包

```bash
mvn clean package -DskipTests
ls -l target/script-kill.war
```

### 3.4 部署（两种方式）

方式一，手工部署（Windows / Linux 通用）：

```bash
cp target/script-kill.war $CATALINA_BASE/webapps/script-kill.war
$CATALINA_HOME/bin/catalina.sh start
```

方式二，脚本部署（Linux，推荐，省掉参数注入与端口改写）：

```bash
bash deploy/deploy.sh 你的数据库口令        # 默认端口 8090，可传第二参数 <war 路径>
bash deploy/check.sh 127.0.0.1 8090         # 验收，期望 PASS=6 FAIL=0
```

`deploy.sh` 做的事：停止残留 Tomcat 进程并确认端口释放 → 创建 `CATALINA_BASE/bin` 并写入 `setenv.sh`（`APP_ENV=prod`、`DB_PASSWORD`、`DB_URL`）→ 拷贝 WAR → 改写 connector 端口 → 启动 → 自检登录页。

### 3.5 访问

- 应用地址：`http://127.0.0.1:8090/script-kill/`
- 测试账号：管理员 `admin/123456`，玩家 `player1/123456`、`player2/123456`

## 4. 配置项（运行参数）

优先级：JVM 参数 `-D` > 环境变量 > dev 默认值。配置统一写在 `CATALINA_BASE/bin/setenv.sh`，不写进代码。

| 名称 | 环境变量 | JVM 参数 | 说明 |
| --- | --- | --- | --- |
| 数据库地址 | `DB_URL` | `-Ddb.url` | 例 `jdbc:mysql://127.0.0.1:3307/script_kill?...` |
| 数据库账号 | `DB_USER` | `-Ddb.user` | 默认 root |
| 数据库口令 | `DB_PASSWORD` | `-Ddb.password` | **生产必须注入** |
| 运行模式 | `APP_ENV` | `-Dapp.env` | `dev` 允许默认口令；其它值（建议 `prod`）缺口令即启动失败 |

生产模式下若未注入 `DB_PASSWORD`，`DBUtil` 静态初始化抛 `IllegalStateException`，应用直接不可用——这是有意为之，避免带着默认口令上线。

## 5. 功能与接口

| 路径 | 说明 |
| --- | --- |
| `/login` | 登录、注册、注销（`action=login/register/logout`） |
| `/script` | 剧本列表、详情、新增、删除 |
| `/session` | 可约场次、场次维护 |
| `/reservation` | 提交预约、我的预约、取消、全部预约（`action=all` 仅 role=1 可进） |
| `/review` | 评价提交与展示 |

玩家端：注册登录、浏览剧本库与详情、查看可约场次、预约（1~4 人，重复预约被拦截）、我的预约与取消、发表 1~5 星评价。
管理员端：剧本增删、创建场次、场次与预约总览、评价总览。

## 6. 验证方法

### 6.1 自动化验收

```bash
bash deploy/check.sh 127.0.0.1 8090
```

6 项断言：登录页 200、学生登录 302、剧本库 200、我的预约有记录、普通用户访问 `action=all` 被挡回、管理员可进管理端。任一失败输出 FAIL 并以非 0 退出。

### 6.2 手工验证清单

| 步骤 | 期望 |
| --- | --- |
| 打开登录页 | 200，页面正常渲染 |
| player1 登录后打开剧本库 | 列表有剧本，可点进详情 |
| 打开可约场次，提交 3 人预约 | 302 回我的预约，列表出现记录 |
| 对同一场次再约一次 | 被拦截，提示已预约 |
| player1 手工访问 `/reservation?action=all` | 302 回我的预约（越权被挡） |
| admin 登录后访问 `/reservation?action=all` | 200，能看到全部预约 |
| 去掉 `DB_PASSWORD` 重启后登录 | 登录接口 500，日志出现 `Could not initialize class DBUtil` |

### 6.3 基线自检（确认没有混入 jakarta）

```bash
grep -rn "jakarta" src pom.xml || echo "无 jakarta 引用"
```

## 7. 故障排查

| 现象 | 排查与处理 |
| --- | --- |
| 部署后仍是旧页面 | `pgrep -af Bootstrap` 看是否多实例；`catalina.sh stop` 只停一个，用 `pkill -f Bootstrap` 清干净再起 |
| 改了 `setenv.sh` 没生效 | Debian 包 `CATALINA_BASE` 下无 `bin` 目录，`catalina.sh` 会静默跳过；先 `mkdir -p $CATALINA_BASE/bin` |
| 登录 500，日志 `NoClassDefFoundError: ... DBUtil` | 生产模式未注入口令，检查 `setenv.sh` 的 `APP_ENV` 与 `DB_PASSWORD` |
| 启动报端口占用 | 改 `server.xml` connector 端口，或 `ss -lntp` 找出占用进程 |
| 页面 404 | context path 必须是 `/script-kill`，war 包名要与之一致 |
| 中文乱码 | 确认库、连接串、响应都用了 UTF-8；`web.xml` 已配 CharacterEncodingFilter |
| 场次列表为空 | 种子数据时间需晚于当前时间，必要时重建种子数据 |

## 8. 文档索引

- 部署过程与参数表、已知技术债：`DEPLOY.md`
- 工件体积与 SHA-256、运行依赖：`deploy/MANIFEST.md`
- 一键部署与验收：`deploy/deploy.sh`、`deploy/check.sh`
