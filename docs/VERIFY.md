# 验收记录（VERIFY）

记录时间：2026-11-30　记录人：白俊杰（24110741040）
被测版本：`main` 分支，`39d88c6` 之上的验收基线（本次记录随 README/本文件一并提交）

## 1. 被测环境

| 项 | 值 |
| --- | --- |
| 操作系统 | Ubuntu 22.04（云主机实例，非 root 用户 + sudo） |
| Web 容器 | Tomcat 9.0.58，`CATALINA_BASE=/var/lib/tomcat9`，connector 端口 8090 |
| JDK | OpenJDK 11（1.8 亦可） |
| 数据库 | MySQL 8.0.46，127.0.0.1:3307，库名 `script_kill` |
| 应用地址 | `http://127.0.0.1:8090/script-kill/` |
| WAR | 4,323,763 B，SHA-256 `6a2fe285…c6b2f5f` |

## 2. 本轮加固项

| 编号 | 内容 | 提交 |
| --- | --- | --- |
| H1 | `ReservationServlet` 的 `action=all` 分支增加 `role==1` 校验，普通用户被 302 挡回我的预约 | `d0ae93e` |
| H2 | `DBUtil` 口令改为强制外部注入（`-Ddb.password` > `DB_PASSWORD`），`APP_ENV != dev` 且缺口令时抛 `IllegalStateException` | `11a4465` |
| D1 | 一键部署脚本、验收脚本、工件清单三件套入库 | `39d88c6` |

## 3. 自动化验收结果

命令与输出（原样摘录）：

```
$ bash deploy/check.sh 127.0.0.1 8090
PASS  登录页 200
PASS  学生登录 302
PASS  剧本库 200
PASS  我的预约有记录
PASS  H1 普通用户被挡回我的预约
PASS  H1 管理员可进管理端
INFO  H2 由 deploy.sh 写 setenv.sh 注入 APP_ENV=prod + DB_PASSWORD
---- 结果：PASS=6 FAIL=0
```

## 4. 加固专项验证

### 4.1 H1 权限

| 请求 | 账号 | 结果 |
| --- | --- | --- |
| `GET /reservation?action=all` | player1（role=0） | 302 → `/reservation?action=my` |
| `GET /reservation?action=all` | admin（role=1） | 200，页面 1784 B |

### 4.2 H2 口令注入

| 场景 | 结果 |
| --- | --- |
| `setenv.sh` 写入 `APP_ENV=prod` + `DB_PASSWORD=123456` | 登录页 200，登录 302，功能正常 |
| 删掉 `DB_PASSWORD` 只留 `APP_ENV=prod` 后重启 | 登录接口 500 |
| 同上场景日志 `localhost.2026-11-30.log` | `java.lang.NoClassDefFoundError: Could not initialize class com.example.util.DBUtil` |

结论：缺口令时应用不具备数据库能力，不会退化为使用默认口令连库。

## 5. 基线自检

```
$ grep -rn "jakarta" src pom.xml
（无输出）

$ grep -rn "Tomcat 11\|tomcat10\|jakarta.servlet" README.md DEPLOY.md
（无输出，README 已统一为 Tomcat 9.0.x + javax）
```

## 6. 工件哈希

| 工件 | 体积(B) | SHA-256 |
| --- | --- | --- |
| `target/script-kill.war` | 4323763 | `6a2fe2858b79dbc1eec4ca03704be5bd04b77fd78ffe7c2e85ab032f1c6b2f5f` |
| `DEPLOY.md` | 4392 | `862d9c81f5d66540438c2285ecd7cd89611799753fbf02dc473d7b4ce39b6470` |
| `sql/schema.sql` | 3008 | `59ca6bb441a9c5b33b1800e260b21cedeaf45fc601d668b2ccef19e7515c7d9c` |
| `deploy/deploy.sh` | 2047 | `d47d2b0c199239d29d1d6bcfeb77ac1ca36b0f7db4b86d3b7a1d2dc878ce15dc` |
| `deploy/check.sh` | 1928 | `a2a47662b83aadaeffce9703e187b74bade9d7f0ba4aa2019898d0c4c61c3d98` |

## 7. 遗留问题

1. 单机部署无高可用，Tomcat 崩溃即服务中断；容器内无 systemd，重启后不自启。
2. 口令以环境变量形式明文存在，有进程权限即可读取，生产应接密钥管理。
3. 管理端只做角色校验，未记录操作审计日志。
4. 搭档（冯文军 24110741052）对本仓库的部署回执尚未归档。
