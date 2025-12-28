# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a Java-based MES (Manufacturing Execution System) enterprise application built on the MoreWis Framework (mc-*). It provides manufacturing, warehouse management (WMS), AGV automation, and production control functionality.

**Technology Stack:**
- Java 8
- Spring Boot with MoreWis Framework 5.5.4
- PostgreSQL (primary database; also supports Oracle, SQL Server, DM, KingBase)
- Maven for builds
- Spring Cloud with Consul service discovery

## Build and Run Commands

**Build:**
```bash
mvn clean compile
mvn clean package
```

**Run Application:**
```bash
mvn spring-boot:run
# Or directly run the main class:
# com.more.SampleprojectApplication (invokes McEngineApplication via reflection)
```

**Main Entry Point:** `com.more.SampleprojectApplication` with `--run.mode=ide`

**Run Modes:** Configured via `run.mode`:
- `0` - Standard production deployment
- `1` - Cloud production deployment
- `2` - Standard local IDE development (current)
- `3` - Cloud local IDE development

## Architecture

### Package Structure

```
src/main/java/
├── com.more/                    # Core framework and base classes
│   ├── mes/                     # MES core functionality (base modules, utilities)
│   ├── buss/db/                 # Database entity classes
│   └── n2base/                  # N2Base application module
└── moredev/                     # Custom/business implementations
    ├── agv/                     # AGV system (containers, delivery, scheduling)
    ├── productionctrl/          # Production control, packaging, repair
    ├── baseinfo/                # Base information management
    ├── wms/                     # Warehouse management (stock, picking, inbound/outbound)
    ├── quality/                 # Quality management, FAI, sampling
    └── datacenter/              # Data center, traceability
```

### Three-Tier Architecture

1. **Controller Layer:** REST controllers with `@RestController` and `@RequestMapping`
2. **Service Layer:** Business logic with `@Service` or `@Component`
3. **DAO/Data Layer:** Data access through proprietary `DaoSupport` ORM

### Key Patterns

**Entity Model:** Uses `@Table` annotation for mapping, `@Column` for fields, `@DataVersion` for optimistic locking, implements `BaseDomain`

**Handler Pattern:** Business operations use *Handler classes (e.g., `AGVContainerPriorityUpdateHandler`, `AreaUpdateHandler`)

**DTO/VO Pattern:** Separate Data Transfer Objects and Value Objects

**Service Facade:** Access DAO via `ServiceFacade.getDaoSupport()`

### Database Access Pattern

```java
DaoSupport daoSupport = ServiceFacade.getDaoSupport();
Map<String, String> paramsMap = new HashMap<>();
paramsMap.put("key", value);
List<Map<String, Object>> results = daoSupport.queryForMapList(sql, paramsMap);
```

### Controller Pattern

```java
@RestController
@RequestMapping("/webmvc/api/module")
public class ExampleController {
    @Resource
    private ExampleService service;

    @PostMapping("/method")
    @ResponseBody
    public Object method(@RequestBody Map map) {
        return service.method(map);
    }
}
```

### Configuration

- **application.properties** - Main configuration
- **application-pro.properties** - Production environment
- **bootstrap.properties** - Bootstrap configuration
- **logback-boot.xml** - Logging configuration

Multi-environment profiles: pro, redis, cache

### Deployment Considerations

- Uses system-scoped dependencies in `lib/` directory
- Supports multiple database dialects
- Token-based authentication with data authority (DATA_AUTH) for multi-tenancy
- Druid connection pooling with monitoring console
- Optional: ActiveMQ or Redis Stream for messaging, MinIO for file storage
