# 本机用 Docker 构建与测试

本机没有 Maven 时，在容器里跑 `mvn` 命令，依赖缓存在命名卷里。容器用的是同一台机器，同样一次只跑一个测试类、绝对禁止全量单测（见 `AGENTS.md`「分开跑，禁止全量」）。先在仓库根初始化规范：`git submodule update --init`。

## 镜像与卷

| 名字 | 内容 |
| --- | --- |
| 镜像 `xihan-sdk-java` | 本机构建的镜像：以官方镜像 `maven:3-eclipse-temurin-21` 为底，另带 .NET SDK；能跑到 `EchoConformanceTest` |
| 官方镜像 `maven:3-eclipse-temurin-21` | 只有 Maven 与 JDK 21，没有 .NET；用它时 `EchoConformanceTest` 失败，要跳过就加 `-e XIHAN_CONFORMANCE_REQUIRED=0` |
| 卷 `xihan-sdk-java-m2` | 挂到 `/root/.m2`，缓存 Maven 依赖 |
| 卷 `xihan-nuget` | 挂到 `/root/.nuget`，缓存 `xihan` 命令的包 |

用之前先 `docker image ls` 确认镜像还在。镜像没有 Dockerfile 进仓库；要重建，就在一个空目录里放下面的 Dockerfile，执行 `docker build -t xihan-sdk-java <目录>`：

```dockerfile
FROM maven:3-eclipse-temurin-21
RUN apt-get update && apt-get install -y --no-install-recommends libicu-dev && rm -rf /var/lib/apt/lists/*
COPY --from=mcr.microsoft.com/dotnet/sdk:10.0 /usr/share/dotnet /usr/share/dotnet
RUN ln -s /usr/share/dotnet/dotnet /usr/local/bin/dotnet
ENV DOTNET_NOLOGO=1
```

## 命令

PowerShell（在仓库根）：

```powershell
docker run --rm -v "${PWD}:/src" -w /src -v xihan-sdk-java-m2:/root/.m2 -v xihan-nuget:/root/.nuget xihan-sdk-java sh -c "dotnet tool restore && mvn -B -ntp test -Dtest=<测试类>"
```

Git Bash（关掉路径转换，否则 `-w /src` 会被改写成 `C:/Program Files/Git/src`）：

```bash
MSYS_NO_PATHCONV=1 docker run --rm -v "$(pwd -W):/src" -w /src -v xihan-sdk-java-m2:/root/.m2 -v xihan-nuget:/root/.nuget xihan-sdk-java sh -c 'dotnet tool restore && mvn -B -ntp test -Dtest=<测试类>'
```

- 不跑 `EchoConformanceTest` 时可以去掉 `dotnet tool restore`，直接写 `mvn …`。
- 编译门禁（受影响的测试通过后再跑）：把 `mvn` 后面的 `test …` 换成 `verify -DskipTests`。
- 重新生成协议代码：同样换成 `-Pprotocol process-sources`。
- 只用官方镜像时：镜像名换成 `maven:3-eclipse-temurin-21`，去掉 `/root/.nuget` 的卷与 `dotnet tool restore`，加 `-e XIHAN_CONFORMANCE_REQUIRED=0`。

## 注意

- 容器以 root 写出 `target/` 与重新生成的 `plugin/v1`：`target/` 已在 `.gitignore`，不提交；生成的协议代码要提交时先 `git diff` 核对内容。
- 容器是 Linux：插件运行时走 Unix 域套接字。Windows 上的回环 TCP 与 `.cmd` 启动脚本只有本机装了 JDK 21+ 与 .NET SDK（直接跑 `EchoConformanceTest`）或 CI 的 `windows-latest` 能覆盖。
- 有 Maven 3.9+ 与 JDK 21+ 时直接在本机跑同样的 `mvn` 命令；`EchoConformanceTest` 另需 PATH 上有 `dotnet`，并先 `dotnet tool restore`。
