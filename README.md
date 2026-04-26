# DockerPortalServer · Spring Boot Docker Management Backend

> **A Spring Boot REST backend that manages Docker containers and persists image configurations via the docker-java SDK — no Docker CLI subprocess.**
>
> 基于 Spring Boot + docker-java SDK 的 Docker 容器管理后端，提供容器生命周期管理、镜像配置持久化 REST API，无需执行 Docker CLI 子进程。

[English](#english) · [中文](#中文)

![Spring Boot](https://img.shields.io/badge/Spring_Boot-2.x-6DB33F?logo=springboot)
![docker-java](https://img.shields.io/badge/docker--java_SDK-3.x-2496ED?logo=docker)
![MyBatis Plus](https://img.shields.io/badge/MyBatis_Plus-3.x-FF0000)
![MySQL](https://img.shields.io/badge/MySQL-8-4479A1?logo=mysql)
![License](https://img.shields.io/badge/License-MIT-blue)

---

<a id="english"></a>

## Architecture

```mermaid
flowchart LR
    Frontend["DockerPortal-frontend\n(Vue 3)"] -->|REST| DockerController
    Frontend -->|REST| ImageConfigController

    subgraph DockerPortalServer["DockerPortalServer (Spring Boot)"]
        DockerController --> DockerService
        ImageConfigController --> ImageConfigMapper
        DockerService --> DockerClient["DockerClient\n(docker-java SDK)"]
        ImageConfigMapper --> MySQL["MySQL\n(image configs)"]
    end

    DockerClient --> DaemonSocket["Docker Daemon\nunix:///var/run/docker.sock"]
```

## Quickstart

```bash
# 1. Start MySQL, create DB
# 2. Fill application.properties (DB url/user/pass, docker.host)
mvn spring-boot:run
```

### Key config (`src/main/resources/application.properties`)

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/portal
docker.host=unix:///var/run/docker.sock   # or tcp://host:2375
```

## API Overview

| Method | Path | Description |
|---|---|---|
| `GET` | `/docker/containers` | List all containers |
| `POST` | `/docker/start` | Start container by image config |
| `GET` | `/docker/status/{name}` | Get container status |
| `GET`/`POST`/`DELETE` | `/image-config/**` | CRUD persisted image configs |

## Technical Highlights

<details>
<summary><b>docker-java SDK — no CLI subprocess</b></summary>

- **S**: Shell-based `Runtime.exec("docker ...")` is fragile: escaping issues, no structured error codes, stdout parsing breaks on Docker version changes.
- **A**: `DockerService` uses the `docker-java` SDK (`DockerClientBuilder`) to call the Docker daemon directly over Unix socket or TCP. Container operations return typed Java objects (`DockerContainers`, `DockerImages`).
- **R**: Structured error handling, no shell injection risk, Docker API version negotiated at connection time.
</details>

<details>
<summary><b>Persisted image configs with MyBatis-Plus</b></summary>

- **S**: Users needed to save reusable container launch configs (image name, port mapping, env vars) without re-entering them each session.
- **A**: `ImageConfig` entity + `ImageConfigMapper` (MyBatis-Plus) stores named container templates in MySQL. `ImageConfigController` exposes CRUD endpoints.
- **R**: One-click container launch from saved config; configs survive server restarts.
</details>

## Repo Layout

```
src/main/java/com/seal/portal/
├── controller/
│   ├── DockerController.java      container lifecycle REST
│   └── ImageConfigController.java image config CRUD
├── docker/
│   ├── config/DockerConfig.java   DockerClient bean
│   └── service/DockerService.java container operations
├── entity/
│   ├── ImageConfig.java           persisted config entity
│   └── DockerStatus.java          status DTO
└── mapper/ImageConfigMapper.java  MyBatis-Plus mapper
```

## Roadmap

- [x] Container list, start, status query
- [x] Image config CRUD (MySQL persistence)
- [x] docker-java SDK integration
- [ ] Container stop/remove/restart endpoints
- [ ] Real-time log streaming (SSE or WebSocket)
- [ ] Multi-host Docker endpoint management

---

<a id="中文"></a>

## 中文速读

- **是什么**：Docker 容器管理后端，Spring Boot + docker-java SDK，不调用 CLI 子进程，直接通过 Unix Socket 操作 Docker Daemon。
- **亮点**：docker-java SDK 类型化 API 替代 shell exec，避免注入风险；MyBatis-Plus 持久化镜像启动配置，一键复用。
- **运行**：配置 `application.properties`（数据库 + docker.host）→ `mvn spring-boot:run`。

## License

MIT © [Seal-Re](https://github.com/Seal-Re)
