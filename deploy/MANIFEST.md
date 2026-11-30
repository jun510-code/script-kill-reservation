# 工件清单（实验七）

发布版本：script-kill-reservation，main 分支，commit `11a4465`
校验方式：`sha256sum -c MANIFEST.sha256`（Windows 用 `Get-FileHash -Algorithm SHA256` 对照）

| 工件 | 体积(B) | SHA-256 |
| --- | --- | --- |
| target/script-kill.war | 4323763 | 6a2fe2858b79dbc1eec4ca03704be5bd04b77fd78ffe7c2e85ab032f1c6b2f5f |
| DEPLOY.md | 4392 | 862d9c81f5d66540438c2285ecd7cd89611799753fbf02dc473d7b4ce39b6470 |
| sql/schema.sql | 3008 | 59ca6bb441a9c5b33b1800e260b21cedeaf45fc601d668b2ccef19e7515c7d9c |
| deploy/deploy.sh | 2047 | d47d2b0c199239d29d1d6bcfeb77ac1ca36b0f7db4b86d3b7a1d2dc878ce15dc |
| deploy/check.sh | 1928 | a2a47662b83aadaeffce9703e187b74bade9d7f0ba4aa2019898d0c4c61c3d98 |

部署所需（不入库，运行时提供）：

- 运行时：JDK 1.8/11、Tomcat 9.0.x（javax）、MySQL 8.0
- 环境变量：`APP_ENV=prod`、`DB_PASSWORD=<口令>`、`DB_URL`（可选，默认 127.0.0.1:3307/script_kill）
- 数据库：执行 `sql/schema.sql` 初始化 4 张业务表与种子数据
