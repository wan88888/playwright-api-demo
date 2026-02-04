# Playwright API Test Framework

基于 Playwright 和 JUnit 5 的通用 API 测试框架。

## 项目结构

```
src/test/
├── java/
│   ├── com/api/framework/          # 🔧 框架核心（可复用）
│   │   ├── base/
│   │   │   └── BaseApiTest.java    # 基础测试类
│   │   ├── config/
│   │   │   └── ApiConfig.java      # 配置管理
│   │   └── utils/
│   │       ├── JsonUtils.java      # JSON工具
│   │       └── AssertionUtils.java # 断言工具
│   │
│   └── com/api/demo/               # 📝 示例代码（业务相关）
│       ├── models/
│       │   ├── Booking.java
│       │   └── BookingDates.java
│       └── tests/
│           └── BookingApiTest.java
│
└── resources/
    ├── api-config.properties       # API配置
    └── logback-test.xml            # 日志配置
```

## 技术栈

- **Java 17**
- **Playwright** - HTTP 请求客户端
- **JUnit 5** - 测试框架
- **Gson** - JSON 处理
- **Lombok** - 减少样板代码
- **SLF4J + Logback** - 日志框架

## 快速开始

### 运行示例测试

```bash
./mvnw test
```

## 在新项目中复用框架

### 步骤 1：添加 Maven 依赖

在你的 `pom.xml` 中添加以下依赖：

```xml
<properties>
    <maven.compiler.source>17</maven.compiler.source>
    <maven.compiler.target>17</maven.compiler.target>
    <junit.version>5.11.3</junit.version>
    <lombok.version>1.18.30</lombok.version>
</properties>

<dependencies>
    <!-- Playwright -->
    <dependency>
        <groupId>com.microsoft.playwright</groupId>
        <artifactId>playwright</artifactId>
        <version>1.57.0</version>
        <scope>test</scope>
    </dependency>
    <!-- Gson -->
    <dependency>
        <groupId>com.google.code.gson</groupId>
        <artifactId>gson</artifactId>
        <version>2.13.2</version>
    </dependency>
    <!-- Lombok -->
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <version>${lombok.version}</version>
        <scope>provided</scope>
    </dependency>
    <!-- Logging -->
    <dependency>
        <groupId>org.slf4j</groupId>
        <artifactId>slf4j-api</artifactId>
        <version>2.0.9</version>
    </dependency>
    <dependency>
        <groupId>ch.qos.logback</groupId>
        <artifactId>logback-classic</artifactId>
        <version>1.4.14</version>
        <scope>test</scope>
    </dependency>
    <!-- JUnit 5 -->
    <dependency>
        <groupId>org.junit.jupiter</groupId>
        <artifactId>junit-jupiter</artifactId>
        <version>${junit.version}</version>
        <scope>test</scope>
    </dependency>
</dependencies>
```

### 步骤 2：复制框架核心代码

将以下目录复制到你的项目：

```
src/test/java/com/api/framework/    → 你的项目 src/test/java/com/api/framework/
```

包含文件：
- `base/BaseApiTest.java`
- `config/ApiConfig.java`
- `utils/AssertionUtils.java`
- `utils/JsonUtils.java`

### 步骤 3：复制配置文件

```
src/test/resources/api-config.properties  → 你的项目
src/test/resources/logback-test.xml       → 你的项目
```

### 步骤 4：修改配置

编辑 `api-config.properties` 配置你的 API：

```properties
api.base.url=https://your-api.com
api.username=your-user
api.password=your-password
api.endpoint.auth=/auth
api.endpoint.booking=/your-endpoint
```

### 步骤 5：编写测试

参考下方"框架使用指南"编写你的测试类。

---

## 框架使用指南

### 1. 创建数据模型

```java
package com.yourproject.models;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {
    private String name;
    private String email;
}
```

### 2. 编写测试类

```java
package com.yourproject.tests;

public class UserApiTest extends BaseApiTest {

    @Test
    @DisplayName("Should create user")
    void testCreateUser() {
        User user = User.builder()
            .name("Test")
            .email("test@example.com")
            .build();

        APIResponse response = post("/users", user);
        
        AssertionUtils.assertOk(response);
        log.info("User created");
    }
}
```

### 3. 配置 API

编辑 `api-config.properties`：

```properties
api.base.url=https://your-api.com
api.username=your-user
api.password=your-password
```

或通过命令行覆盖：

```bash
./mvnw test -Dapi.base.url=https://staging-api.com
```

## 框架核心功能

### BaseApiTest

| 方法 | 说明 |
|------|------|
| `get(endpoint)` | GET 请求 |
| `post(endpoint, data)` | POST 请求 |
| `put(endpoint, data)` | PUT 请求（带认证） |
| `patch(endpoint, data)` | PATCH 请求（带认证） |
| `delete(endpoint)` | DELETE 请求（带认证） |
| `authenticate()` | 获取认证 Token |
| `ensureAuthenticated()` | 确保已认证 |
| `logResponse(name, response)` | 记录响应日志 |

### AssertionUtils

| 方法 | 说明 |
|------|------|
| `assertOk(response)` | 断言状态码 200 |
| `assertNotFound(response)` | 断言状态码 404 |
| `assertStatus(response, code)` | 断言指定状态码 |
| `assertHasKey(json, key)` | 断言 JSON 包含字段 |
| `assertJsonEquals(json, key, value)` | 断言字段值相等 |
| `assertBodyNotEmpty(response)` | 断言响应体非空 |

### JsonUtils

| 方法 | 说明 |
|------|------|
| `getString(json, key)` | 获取字符串字段 |
| `getInt(json, key)` | 获取整数字段 |
| `getBoolean(json, key)` | 获取布尔字段 |
| `getObject(json, key)` | 获取嵌套对象 |
| `prettyPrint(json)` | 格式化 JSON |

## 日志配置

调整 `logback-test.xml` 中的日志级别：

```xml
<!-- DEBUG: 显示请求详情和完整响应体 -->
<logger name="com.api.framework" level="DEBUG"/>

<!-- INFO: 只显示关键信息 -->
<logger name="com.api.framework" level="INFO"/>
```

日志文件输出到：`target/logs/api-tests.log`

## 测试报告

运行 `./mvnw test` 后会自动生成 HTML 测试报告。

### 报告位置

```
target/site/surefire-report.html
```

### 查看报告

```bash
# macOS
open target/site/surefire-report.html

# Windows
start target/site/surefire-report.html

# Linux
xdg-open target/site/surefire-report.html
```

或在 IDE 中右键点击文件 → **Open in Browser**

### 报告内容

- 测试汇总统计（总数、成功、失败、跳过）
- 各测试类执行详情
- 每个测试方法的执行时间
- 失败测试的错误信息
