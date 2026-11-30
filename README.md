# 剧本杀预约与场次管理系统

JavaEE 课程期末大作业，编号 BT.24C，实现剧本、场次、预约、评价四大模块。

## 技术栈

- 后端：Java 8 + JavaEE 8（javax.servlet 4.0.1）+ JDBC
- 前端：JSP + 原生 CSS
- 数据库：MySQL 8.0（课程要求，本机实例监听 3307）
- 构建工具：Maven 3.9
- 服务器：Tomcat 9.0.124（javax 容器，不使用 Tomcat 10+ 与 jakarta.*）

## 项目结构

```
script-kill-reservation/
├── pom.xml                          # Maven 配置
├── README.md                        # 部署说明
├── sql/
│   └── schema.sql                   # 数据库建表脚本
└── src/main/
    ├── java/com/example/
    │   ├── model/                   # 实体类
    │   │   ├── User.java            # 用户
    │   │   ├── Script.java          # 剧本
    │   │   ├── Session.java         # 场次
    │   │   ├── Reservation.java     # 预约
    │   │   └── Review.java          # 评价
    │   ├── dao/                     # 数据访问层
    │   │   ├── UserDAO.java
    │   │   ├── ScriptDAO.java
    │   │   ├── SessionDAO.java
    │   │   ├── ReservationDAO.java
    │   │   └── ReviewDAO.java
    │   ├── servlet/                 # 控制层
    │   │   ├── LoginServlet.java    # 登录注册
    │   │   ├── ScriptServlet.java   # 剧本管理
    │   │   ├── SessionServlet.java   # 场次管理
    │   │   ├── ReservationServlet.java # 预约管理
    │   │   └── ReviewServlet.java    # 评价管理
    │   └── util/
    │       └── DBUtil.java          # 数据库连接工具
    └── webapp/
        ├── WEB-INF/web.xml
        ├── css/style.css
        ├── login.jsp                # 登录页
        ├── register.jsp             # 注册页
        ├── index.jsp                # 首页
        ├── script_list.jsp          # 剧本列表
        ├── script_detail.jsp        # 剧本详情
        ├── script_add.jsp           # 添加剧本
        ├── session_list.jsp         # 可约场次
        ├── session_add.jsp           # 添加场次
        ├── session_admin.jsp        # 场次管理
        ├── my_reservation.jsp       # 我的预约
        ├── reservation_admin.jsp    # 预约管理
        └── review_admin.jsp          # 评价管理
```

## 部署步骤

### 1. 环境准备

- JDK 1.8 或以上
- Maven 3.6 或以上
- MySQL 8.0
- Tomcat 11

### 2. 创建数据库

打开 MySQL 命令行或 Navicat，执行 `sql/schema.sql` 文件：

```bash
mysql -u root -p < sql/schema.sql
```

脚本会自动创建 `script_kill` 数据库、5 张表，并插入测试数据。

### 3. 修改数据库配置

打开 `src/main/java/com/example/util/DBUtil.java`，修改数据库连接信息：

```java
private static final String URL = "jdbc:mysql://localhost:3306/script_kill?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8&allowPublicKeyRetrieval=true";
private static final String USER = "root";       // 改成你的数据库用户名
private static final String PASSWORD = "你的密码"; // 改成你的数据库密码
```

### 4. IDEA 部署方式（推荐）

1. 用 IDEA 打开项目，等待 Maven 依赖下载完成
2. 点击 Run → Edit Configurations
3. 点击 + → Tomcat Server → Local
4. 配置你的 Tomcat 11 路径
5. 点击 Deployment → + → Artifact → 选择 script-kill-reservation:war exploded
6. Application context 设为 `/`
7. 点击 Apply → OK
8. 点击绿色三角启动 Tomcat

### 5. 命令行部署方式

```bash
# 打包
mvn clean package

# 把 target/script-kill.war 复制到 Tomcat 的 webapps 目录
cp target/script-kill.war $TOMCAT_HOME/webapps/

# 启动 Tomcat
$TOMCAT_HOME/bin/startup.sh
```

### 6. 访问系统

浏览器打开：`http://localhost:8080/`

## 测试账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | 123456 |
| 玩家 | player1 | 123456 |
| 玩家 | player2 | 123456 |

## 功能说明

### 玩家端
- 用户注册、登录、退出
- 浏览剧本库（查看类型、人数、难度、价格）
- 查看剧本详情和玩家评价
- 查看可预约场次（剩余位置）
- 预约场次（选择预约人数）
- 我的预约列表（取消预约）
- 对剧本发表评价（1-5星 + 文字）

### 管理员端
- 添加、删除剧本
- 创建场次（选择剧本、开场时间、最大人数）
- 查看所有场次及状态
- 查看所有预约记录
- 查看所有玩家评价

## 数据库表设计

| 表名 | 说明 | 主要字段 |
|------|------|----------|
| user | 用户表 | id, username, password, nickname, phone, role |
| script | 剧本表 | id, name, type, player_count, difficulty, price, description |
| session | 场次表 | id, script_id, session_time, max_players, booked_count, status |
| reservation | 预约表 | id, user_id, session_id, player_count, status, create_time |
| review | 评价表 | id, user_id, script_id, score, content, create_time |

## 运行步骤

1. 初始化数据库：先确认 MySQL（3307 实例）已启动，再执行 mysql -h127.0.0.1 -P3307 -uroot -p123456 < sql/schema.sql（脚本内已含 CREATE DATABASE）
2. 打包：设置 JAVA_HOME 为 JDK 1.8，执行 mvn clean package，产物为 target/script-kill.war
3. 部署：把 war 复制到 Tomcat 9 的 webapps 目录，容器自动解压部署
4. 访问：http://localhost:8080/script-kill/ ，默认管理员账号见 schema.sql 中的测试数据
5. 连接参数可用环境变量 DB_URL / DB_USER / DB_PASSWORD 覆盖，未设置时使用 127.0.0.1:3307 的默认值

## 接口清单

| 路径 | 说明 |
| --- | --- |
| /login | 登录、注册、注销 |
| /script | 剧本列表、详情、新增 |
| /session | 可约场次查询、场次维护 |
| /reservation | 预约提交、我的预约、取消、全部预约 |
| /review | 评价提交与展示 |
