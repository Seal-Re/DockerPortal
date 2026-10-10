# DockerPortal

A Docker management web app: a Spring Boot service that drives the Docker daemon through the docker-java SDK, with a Vue 3 + Vite admin UI in `frontend/`. Supported operations are listing containers and images, starting a container from an image, querying container status, and storing/retrieving per-image configuration (URL, OpenAPI document). Application and UI text is Chinese; this document is English.

Solo project on the [Seal-Re](https://github.com/Seal-Re) account. MIT licensed. The Spring Boot module is still named `portal` (`com.seal.portal`) from its previous name, DockerPortalServer.

Compared with [Portal](https://github.com/Seal-Re/Portal), the Vue 2 / `vue-cli` generation of the same idea: DockerPortal runs on Vue 3 + Vite + Element Plus and works one image/container at a time — list images, pick one, start it — while using the daemon connection fixed in code. Portal keeps the deployment concept (image tar + `config.yaml` + name, with prefix renaming, container removal and status reporting) and the `/upload/*` endpoints, which this repository has none of.

## Architecture

The backend is the repository root (the Maven module `portal`, package `com.seal.portal`); the SPA is the `frontend/` directory.

```mermaid
flowchart LR
    UI["frontend/ (Vue 3 + Vite)"] -->|"GET /docker/images"| DockerController
    UI -->|"POST /docker/start"| DockerController
    UI -->|"GET /docker/getConfig"| DockerController
    UI -->|"POST /image/add"| ImageConfigController

    subgraph portal["portal (Spring Boot module, com.seal.portal)"]
        DockerController --> PortalServiceImpl
        PortalServiceImpl --> DockerService
        DockerService --> DockerClient["DockerClient bean"]
        DockerController --> ImageConfigServiceImpl
        ImageConfigController --> ImageConfigServiceImpl
        ImageConfigServiceImpl --> ImageConfigMapper
        ImageConfigMapper --> MySQL[("MySQL, ImageConfig table")]
    end

    DockerClient --> DockerDaemon["Docker daemon\ntcp://192.168.1.97:2375"]
    UI -.->|"/monitor/:id (Grafana, iframe)"| Grafana["Grafana, external"]
```

## Backend

`src/main/java/com/seal/portal/`:

```
PortalApplication.java              Spring Boot entry point
controller/DockerController.java    POST /docker/start, GET /docker/status, /docker/images, /docker/getConfig
controller/ImageConfigController.java  POST /image/add
docker/config/DockerConfig.java     DockerClient bean (host and API version hard-coded)
docker/service/DockerService.java   container start / status / list, image inspect
service/PortalService(+Impl)        orchestration used by DockerController
service/ImageConfigService(+Impl)   ImageConfig persistence
entity/, dto/                       ImageConfig, DockerImage(Dto), DockerContainers, DockerStatus
mapper/ImageConfigMapper(.xml)      MyBatis-Plus BaseMapper + findByImageName
```

| Method | Path | Description |
|---|---|---|
| `POST` | `/docker/start` | Body `{"dockerImages":[{"imageName","containerName",...}]}`. Inspects each image for exposed ports, maps host ports 1:1 with container ports, starts the container. An existing container with the same name is stopped and force-removed first. |
| `GET` | `/docker/status` | Body `{"containerName":["a","b"]}`. Returns a stringified `DockerStatus` per name. |
| `GET` | `/docker/images` | All containers (running and stopped), newest first. |
| `GET` | `/docker/getConfig?imageId=` | Resolves the container's image name and returns its stored `ImageConfig`. |
| `POST` | `/image/add` | Persists an `ImageConfig` row. |

`ImageConfig` maps `image_name`, `inter_config`, `version`, `url` to the `ImageConfig` MySQL table and is read back through `findByImageName`.

Behaviour worth knowing: `/docker/start` binds each exposed container port to the same port number on the host, and if the image exposes no ports the container is started without any binding (reported as a warning in the response).

## Frontend (`frontend/`)

Vue 3.5 + Vite 7 + Element Plus 2.11 + Vue Router 4 + axios, TypeScript tooling (`vue-tsc`). Five routes:

| Route | View | Description |
|---|---|---|
| `/` | `Home/AppIndex.vue` | Grafana dashboard (`node-exporter-full-with-node-name`) in an iframe, URL from `src/monitor/base.js` |
| `/Docker` | `Docker/AppIndex.vue` | Container list with search/filter and paging |
| `/Images` | `Images/AppIndex.vue` | Container list; opens a dialog to start a container (`POST /docker/start`) |
| `/Running` | `Running/AppIndex.vue` | Container list; each row can open a monitor tab |
| `/monitor/:id` | `DynamicTab/AppIndex.vue` | Fetches `GET /docker/getConfig?imageId=` and shows the stored `url` in an iframe, with an OpenAPI viewer (`ApiDocViewer.vue`, `@apidevtools/swagger-parser`) when `interConfig` parses as a spec |

The Grafana and OpenAPI targets are operator-supplied configuration values, not features of this codebase. The three list views read the same `/docker/images` endpoint and differ mainly in what they do with a row.

`vite.config.js` proxies `/docker` to `http://portal_back:43999` — that hostname is the container name expected in a deployment (a `hosts` entry or Docker network alias is needed for local runs).

## Tech stack

Backend: Spring Boot 2.6.13 (`spring-boot-starter-web`, devtools), docker-java 3.2.13 with `docker-java-transport-httpclient5` and Apache HttpClient5, MyBatis-Plus 3.3.2, MySQL Connector/J 8.0.28, Lombok. `pom.xml` declares Java 1.8 while the compiler plugin targets `<source>9</source>`.

Frontend: Vue 3.5, Vite 7, Element Plus 2.11, Vue Router 4, axios 1.11, TypeScript 5.8, `@apidevtools/swagger-parser`, less, and a Tailwind toolchain whose config `content` globs (`app/**`, `components/**`) match no files in this project.

## Getting started

```bash
# backend
# create the MySQL schema, then set the three datasource properties in
# src/main/resources/application.properties
mvn spring-boot:run                    # port 43999

# frontend
cd frontend && npm install && npm run dev
```

```properties
server.port=43999
spring.datasource.url=jdbc:mysql://<host>:3306/<database>
spring.datasource.username=<user>
spring.datasource.password=<password>
```

The Docker host and API version are constants in `docker/config/DockerConfig.java`, not configuration properties. There is no Dockerfile or compose file in the repository; the daemon must be reachable at the address compiled into that class. Endpoints are unauthenticated, so the service should stay on a trusted network.

## Limitations

- The Docker host is hard-coded, so moving the daemon means editing and rebuilding the backend; there is no multi-host support.
- No container stop, remove or restart endpoint, and no log streaming. `/docker/start` restarts a same-named container only as part of starting it.
- No authentication on any endpoint, and the daemon connection is plain TCP.
- Tailwind is configured but unused, and several dependencies (`echarts`, `vanta`, `three`, `sortablejs`, `lucide-react`, `date-fns`, `vue3-markdown-it`) are declared but never imported.
- The tree includes IDE files (`.idea/`, `frontend/.vscode/`) and a leftover `frontend/README.md` that is still the create-vue template text.
- No tests beyond the generated `PortalApplicationTests` context-load stub; there is no CI configuration.

## License

MIT © [Seal-Re](https://github.com/Seal-Re)
