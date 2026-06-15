# Spring Boot Microservices Architecture
## Complete Guide with Eureka, Config Server, API Gateway & Keycloak

This comprehensive guide will help you build a complete microservices architecture from scratch using Spring Boot, Spring Cloud, Eureka for service discovery, Config Server for centralized configuration, API Gateway for routing, and Keycloak for authentication and authorization.

---

## 🎯 **What We'll Build**
- **Eureka Server**: Service discovery registry
- **Config Server**: Centralized configuration management  
- **API Gateway**: Single entry point for all services with JWT token relay
- **Keycloak**: Identity and Access Management server
- **User Service**: Secure microservice for user management
- **Order Service**: Secure microservice for order management
- **MongoDB**: Data persistence for microservices

---

## 🏗️ **Architecture Overview**

```
┌─────────────┐    ┌─────────────┐    ┌─────────────┐
│   Client    │───▶│ API Gateway │───▶│ User Service│
│ (Browser)   │    │  (Port 8080)│    │ (Random Port)│
└─────────────┘    └─────────────┘    └─────────────┘
                          │                   │
                          ▼                   ▼
                   ┌─────────────┐    ┌─────────────┐
                   │   Keycloak  │    │ Order Service│
                   │ (Port 8180) │    │ (Random Port)│
                   └─────────────┘    └─────────────┘
                          │                   │
                          ▼                   ▼
                   ┌─────────────┐    ┌─────────────┐
                   │   Eureka    │    │   MongoDB   │
                   │ (Port 8761) │    │ (Ports 27017│
                   └─────────────┘    │      27016) │
                          │            └─────────────┘
                          ▼
                   ┌─────────────┐
                   │ Config Server│
                   │ (Port 8888) │
                   └─────────────┘
```

---

## 📋 **Prerequisites**
- **Java 21+**
- **Maven 3.6+**
- **Docker & Docker Compose** (for MongoDB and Keycloak)
- **IDE** (IntelliJ IDEA or Eclipse)
- **Git** (for version control)

---

## 🚀 **Setup Order & Quick Start**

### **⚡ Quick Start (If you have the code)**
```bash
# 1. Start Infrastructure
docker-compose up -d

# 2. Start Config Server
cd config-server && mvn spring-boot:run &

# 3. Start Eureka Server  
cd ../eureka-server && mvn spring-boot:run &

# 4. Start Keycloak (if not using Docker)
# Download and start Keycloak server on port 8180

# 5. Start Microservices
cd ../user-service && mvn spring-boot:run &
cd ../order-service && mvn spring-boot:run &
cd ../api-gateway && mvn spring-boot:run &
```

### **📝 Complete Setup Order**
1. **Infrastructure Setup** (MongoDB + Keycloak)
2. **Config Server** (Port 8888)
3. **Eureka Server** (Port 8761) 
4. **Keycloak Configuration** (Port 8180)
5. **User Service** (Random Port)
6. **Order Service** (Random Port)
7. **API Gateway** (Port 8080)

---

## 🐳 **Step 0: Infrastructure Setup**

### **0.1 Start MongoDB with Docker Compose**
```bash
docker-compose up -d
```

This starts:
- **User MongoDB**: localhost:27017 (database: user-mongodb)
- **Order MongoDB**: localhost:27016 (database: order-mongodb)

### **0.2 Setup Keycloak**
```bash
# Using Docker
docker run -p 8180:8080 \
  -e KEYCLOAK_ADMIN=admin \
  -e KEYCLOAK_ADMIN_PASSWORD=admin \
  --name keycloak \
  quay.io/keycloak/keycloak:latest \
  start-dev

# Or download from: https://www.keycloak.org/downloads
```

### **0.3 Configure Keycloak - Complete Configuration**

**🔥 IMPORTANT: Advanced Configuration with Multiple Clients**

1. **Access Keycloak Admin Console**: http://localhost:8180
2. **Login**: admin/admin
3. **Create Realm**: `keyclock-test`

---

## 📋 **CLIENTS CONFIGURATION**

### **2.1 Create api-gateway**
```
Clients → Create client
Client ID: api-gateway
Client type: OpenID Connect
Access Type: ✔ Public (if no frontend)
Direct Access Grants: ✔ ON
Service Account: ❌ OFF
👉 Save
```

### **2.2 Create user-service**
```
Clients → Create client
Client ID: user-service
Client type: OpenID Connect
Access Type: Confidential
Service Accounts Enabled: ✔ ON
Direct Access Grants: ❌ OFF
👉 Save
📌 This client will NEVER be used by human users
```

### **2.3 Create order-service**
```
Clients → Create client
Client ID: order-service
Client type: OpenID Connect
Access Type: Confidential
Service Accounts Enabled: ❌ OFF
Direct Access Grants: ❌ OFF
👉 Save
```

---

## 🎭 **ROLES CONFIGURATION**

### **3.1 USER Roles (Realm Roles)**
```
Realm Roles → Realm → Roles → Create role
Create:
- USER
- ADMIN

📌 These roles are:
- For people
- Used in frontend / gateway / controllers
- Will be converted to ROLE_USER, ROLE_ADMIN
```

### **3.2 TECHNICAL Roles (Client Roles)**
```
Inside order-service:
Clients → order-service → Roles → Create role
Create:
- ORDER_READ
- ORDER_WRITE

📌 These roles are:
- Only microservices use
- Never human users
- Stay as-is (no ROLE_ prefix added)
- Used for service-to-service authorization
```

---

## 👥 **USERS CONFIGURATION**

### **4.1 Create Human User**
```
Users → Create user
Username: joao
Enabled: ✔ ON
Then: Set Password
Temporary: ❌ OFF
```

### **4.2 Assign Roles to User**
```
User → Role Mapping
Add Realm Roles:
- USER or ADMIN
📌 DO NOT assign order-service roles to the user
```

---

## 🔧 **SERVICE ACCOUNT (CRITICAL PART)**

### **5.1 Service Account of user-service**
```
Clients → user-service → Service Account Roles
You will see: Service Account User
```

### **5.2 Assign order-service Roles**
```
In Client Roles:
Client: order-service
Roles: ORDER_READ
👉 Add
📌 Now user-service CAN call order-service
```

---

## 🎯 **FINAL RESULT (MENTAL MODEL)**

### **Tokens will look like this:**

**🔹 User Token:**
```
sub = joao
realm_access.roles = ["USER"]
// Converted to: ROLE_USER
```

**🔹 user-service Token (client credentials):**
```
sub = service-account-user-service
resource_access.order-service.roles = ["ORDER_READ"]
// Stays as: ORDER_READ (no ROLE_ prefix)
```

📌 **Different tokens for different purposes**

---

## ✅ **FINAL CHECKLIST**

You must have:
- ✅ **Realm**: keyclock-test
- ✅ **Clients**:
  - api-gateway (public)
  - user-service (confidential + service account)
  - order-service (confidential)
- ✅ **Realm Roles**: USER, ADMIN (converted to ROLE_USER, ROLE_ADMIN)
- ✅ **Client Roles**: order-service → ORDER_READ / ORDER_WRITE
- ✅ **Human User**: has only realm roles
- ✅ **Service Account user-service**: has order-service roles

---

## 🔑 **CLIENT SECRETS**

Note down the generated secrets:
- **user-service**: `FbHdlE5ztx4hVJmRLU5qgX0xtixnrAtN`
- **order-service**: (generated when created)
- **api-gateway**: (public client, no secret)

---

## 🚀 **Step 1: Create Config Server**

### 1.1 Create Maven Project
```bash
mvn archetype:generate -DgroupId=com.joao -DartifactId=config-server -DarchetypeArtifactId=maven-archetype-quickstart -DinteractiveMode=false
```

### 1.2 Add Dependencies to `pom.xml`
```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.2.5</version>
</parent>

<properties>
    <java.version>21</java.version>
    <spring-cloud.version>2023.0.1</spring-cloud.version>
</properties>

<dependencies>
    <!-- Config Server -->
    <dependency>
        <groupId>org.springframework.cloud</groupId>
        <artifactId>spring-cloud-config-server</artifactId>
    </dependency>
    
    <!-- Actuator -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-actuator</artifactId>
    </dependency>
</dependencies>

<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework.cloud</groupId>
            <artifactId>spring-cloud-dependencies</artifactId>
            <version>${spring-cloud.version}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

### 1.3 Enable Config Server
Create `src/main/java/com/joao/config_server/ConfigServerApplication.java`:
```java
package com.joao.config_server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

@SpringBootApplication
@EnableConfigServer
public class ConfigServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(ConfigServerApplication.class, args);
    }
}
```

### 1.4 Configure Config Server
Create `src/main/resources/application.yaml`:
```yaml
server:
  port: 8888

spring:
  application:
    name: config-server
  profiles:
    active: native
  cloud:
    config:
      server:
        native:
          search-locations: classpath:/config
```

### 1.5 Create Configuration Files
Create `src/main/resources/config/` directory and add:

**eureka-server.yml**:
```yaml
server:
  port: 8761

eureka:
  instance:
    hostname: localhost
  client:
    register-with-eureka: false
    fetch-registry: false
    service-url:
      defaultZone: http://localhost:8761/eureka/
```

**user-service.yml**:
```yaml
server:
  port: 0  # Random port

spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: http://localhost:8180/realms/keyclock-test
  data:
    mongodb:
      username: admin
      password: password
      host: localhost
      port: 27017
      database: user-mongodb
      authentication-database: admin

eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
```

**order-service.yml**:
```yaml
server:
  port: 0  # Random port

spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: http://localhost:8180/realms/keyclock-test
  data:
    mongodb:
      username: admin
      password: password
      host: localhost
      port: 27016
      database: order-mongodb
      authentication-database: admin

eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
```

**gateway-service.yml**:
```yaml
server:
  port: 8080

spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: http://localhost:8180/realms/keyclock-test
  cloud:
    gateway:
      discovery:
        locator:
          enabled: true
      routes:
        - id: user-service
          uri: lb://USER-SERVICE
          predicates:
            - Path=/users/**
          filters:
            - TokenRelay=

        - id: order-service
          uri: lb://ORDER-SERVICE
          predicates:
            - Path=/orders/**
          filters:
            - TokenRelay=

eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/

management:
  endpoints:
    web:
      exposure:
        include: "*"
```

### 1.6 Start Config Server
```bash
mvn spring-boot:run
```

**🎉 Config Server is now running on http://localhost:8888**

---

### 2.1 Create Maven Project
```bash
mvn archetype:generate -DgroupId=com.joao -DartifactId=eureka-server -DarchetypeArtifactId=maven-archetype-quickstart -DinteractiveMode=false
```

### 2.2 Add Dependencies to `pom.xml`
```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.2.5</version>
</parent>

<properties>
    <java.version>21</java.version>
    <spring-cloud.version>2023.0.1</spring-cloud.version>
</properties>

<dependencies>
    <!-- Eureka Server -->
    <dependency>
        <groupId>org.springframework.cloud</groupId>
        <artifactId>spring-cloud-starter-netflix-eureka-server</artifactId>
    </dependency>
    
    <!-- Config Client (to get configuration from config server) -->
    <dependency>
        <groupId>org.springframework.cloud</groupId>
        <artifactId>spring-cloud-starter-config</artifactId>
    </dependency>
    
    <!-- Actuator for health checks -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-actuator</artifactId>
    </dependency>
</dependencies>

<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework.cloud</groupId>
            <artifactId>spring-cloud-dependencies</artifactId>
            <version>${spring-cloud.version}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

### 2.3 Enable Eureka Server
Create `src/main/java/com/joao/eureka_server/EurekaServerApplication.java`:
```java
package com.joao.eureka_server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

@SpringBootApplication
@EnableEurekaServer
public class EurekaServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(EurekaServerApplication.class, args);
    }
}
```

### 2.4 Configure Eureka Server
Create `src/main/resources/application.yaml`:
```yaml
spring:
  application:
    name: eureka-server
  config:
    import: optional:configserver:http://localhost:8888
```

### 2.5 Start Eureka Server
```bash
mvn spring-boot:run
```

**🎉 Eureka Server is now running on http://localhost:8761**

---

## 🚀 **Step 3: Create User Service (with Keycloak Security)**

### 3.1 Create Maven Project
```bash
mvn archetype:generate -DgroupId=com.joao -DartifactId=user-service -DarchetypeArtifactId=maven-archetype-quickstart -DinteractiveMode=false
```

### 3.2 Add Dependencies to `pom.xml`
```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.2.5</version>
</parent>

<properties>
    <java.version>21</java.version>
    <spring-cloud.version>2023.0.1</spring-cloud.version>
</properties>

<dependencies>
    <!-- OAuth2 Resource Server for Keycloak Integration -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-oauth2-resource-server</artifactId>
    </dependency>

    <!-- Spring Security -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-security</artifactId>
    </dependency>

    <!-- Validation -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>

    <!-- Web -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    
    <!-- MongoDB -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-mongodb</artifactId>
    </dependency>
    
    <!-- Config Client -->
    <dependency>
        <groupId>org.springframework.cloud</groupId>
        <artifactId>spring-cloud-starter-config</artifactId>
    </dependency>
    
    <!-- Eureka Client -->
    <dependency>
        <groupId>org.springframework.cloud</groupId>
        <artifactId>spring-cloud-starter-netflix-eureka-client</artifactId>
    </dependency>
    
    <!-- Actuator -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-actuator</artifactId>
    </dependency>
    
    <!-- Lombok -->
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>
    </dependency>
</dependencies>

<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework.cloud</groupId>
            <artifactId>spring-cloud-dependencies</artifactId>
            <version>${spring-cloud.version}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>

<build>
    <plugins>
        <plugin>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-maven-plugin</artifactId>
            <configuration>
                <excludes>
                    <exclude>
                        <groupId>org.projectlombok</groupId>
                        <artifactId>lombok</artifactId>
                    </exclude>
                </excludes>
            </configuration>
        </plugin>
    </plugins>
</build>
```

### 3.3 Enable Eureka Client
Create `src/main/java/com/joao/user_service/UserServiceApplication.java`:
```java
package com.joao.user_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;

@SpringBootApplication
@EnableEurekaClient
public class UserServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
    }
}
```

### 3.4 Create Keycloak Role Converter
Create `src/main/java/com/joao/user_service/config/KeycloakRoleConverter.java`:
```java
package com.joao.user_service.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Custom JWT converter for extracting roles from Keycloak tokens.
 */
@Slf4j
public class KeycloakRoleConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

    private final String CLIENT_ID = "api-gateway";

    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {
        Map<String, Object> resourceAccess = jwt.getClaim("resource_access");

        if (resourceAccess == null) return List.of();

        Map<String, Object> client = (Map<String, Object>) resourceAccess.get(CLIENT_ID);

        if (client == null) return List.of();

        List<String> roles = (List<String>) client.get("roles");

        return roles.stream()
                .map(role -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + role))
                .toList();
    }
}
```

### 3.5 Create Security Configuration
Create `src/main/java/com/joao/user_service/config/SecurityConfig.java`:
```java
package com.joao.user_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Security configuration for JWT-based authentication with Keycloak.
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth -> oauth
                        .jwt(jwt -> jwt
                                .jwtAuthenticationConverter(jwtAuthConverter())
                        )
                );
        return http.build();
    }

    @Bean
    JwtAuthenticationConverter jwtAuthConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(new KeycloakRoleConverter());
        return converter;
    }
}
```

### 3.6 Create User Model
Create `src/main/java/com/joao/user_service/model/User.java`:
```java
package com.joao.user_service.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class User {
    @Id
    private String id;
    private String name;
    private String email;
}
```

### 3.7 Create User Repository
Create `src/main/java/com/joao/user_service/repository/UserRepository.java`:
```java
package com.joao.user_service.repository;

import com.joao.user_service.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends MongoRepository<User, String> {
}
```

### 3.8 Create User Controller
Create `src/main/java/com/joao/user_service/controller/UserController.java`:
```java
package com.joao.user_service.controller;

import com.joao.user_service.model.User;
import com.joao.user_service.repository.UserRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {
    
    private final UserRepository userRepository;
    
    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    
    @PostMapping
    @PreAuthorize("hasRole('admin')")
    public User createUser(@RequestBody User user) {
        return userRepository.save(user);
    }
    
    @GetMapping
    @PreAuthorize("hasAnyRole('admin', 'user')")
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('admin', 'user')")
    public User getUserById(@PathVariable String id) {
        return userRepository.findById(id).orElse(null);
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('admin')")
    public void deleteUser(@PathVariable String id) {
        userRepository.deleteById(id);
    }
}
```

### 3.9 Configure User Service
Create `src/main/resources/application.yaml`:
```yaml
spring:
  application:
    name: user-service
  config:
    import: optional:configserver:http://localhost:8888
```

### 3.10 Start User Service
```bash
mvn spring-boot:run
```

**🎉 User Service is now running with Keycloak security and registered with Eureka**

---

### 4.1 Create Maven Project
```bash
mvn archetype:generate -DgroupId=com.joao -DartifactId=order-service -DarchetypeArtifactId=maven-archetype-quickstart -DinteractiveMode=false
```

### 4.2 Add Dependencies (same as user-service with Keycloak)

### 4.3 Enable Eureka Client
Create `src/main/java/com/joao/order_service/OrderServiceApplication.java`:
```java
package com.joao.order_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;

@SpringBootApplication
@EnableEurekaClient
public class OrderServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }
}
```

### 4.4 Create Security Configuration (same as user-service)

### 4.5 Create Order Model
Create `src/main/java/com/joao/order_service/model/Order.java`:
```java
package com.joao.order_service.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Order {
    @Id
    private String id;
    private String product;
    private double amount;
    private String userId;
}
```

### 4.6 Create Order Repository and Controller (similar to User with security)

### 4.7 Configure Order Service
Create `src/main/resources/application.yaml`:
```yaml
spring:
  application:
    name: order-service
  config:
    import: optional:configserver:http://localhost:8888
```

### 4.8 Start Order Service
```bash
mvn spring-boot:run
```

---

## 🔗 **Step 5: Microservice Communication with OpenFeign & OAuth2**

### **5.1 How Microservice Communication Works**

**🎯 Secure Communication Architecture:**
```
User Request → Gateway → User Service → (OAuth2 Client Credentials) → Order Service
```

**📋 Authentication Flow:**
1. **User** logs in via Gateway with JWT token
2. **User Service** receives request with user token
3. **User Service** uses **Client Credentials** to generate its OWN token
4. **User Service** calls **Order Service** with service token
5. **Order Service** validates token and checks technical roles

### **5.2 OpenFeign Configuration with OAuth2**

**User Service Dependencies:**
```xml
<!-- OpenFeign -->
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-openfeign</artifactId>
</dependency>

<!-- OAuth2 Client for Client Credentials -->
<dependency>
    <groupId>org.springframework.security</groupId>
    <artifactId>spring-security-oauth2-client</artifactId>
</dependency>
```

**Feign Client Configuration:**
```java
@Configuration
@RequiredArgsConstructor
public class OrderClientConfiguration {
    
    private final OAuth2AuthorizedClientManager clientManager;
    
    @Bean
    public RequestInterceptor oauth2FeignInterceptor() {
        return request -> {
            OAuth2AuthorizeRequest authorizeRequest =
                    OAuth2AuthorizeRequest.withClientRegistrationId("order-service")
                            .principal("user-service")
                            .build();
            
            OAuth2AuthorizedClient client = clientManager.authorize(authorizeRequest);
            String token = client.getAccessToken().getTokenValue();
            request.header("Authorization", "Bearer " + token);
        };
    }
}
```

**Feign Client Interface:**
```java
@FeignClient(name = "ORDER-SERVICE", configuration = OrderClientConfiguration.class)
public interface OrderClient {
    
    @GetMapping("orders/user/{userId}")
    List<OrderResponse> findOrdersByUserId(@PathVariable String userId);
}
```

### **5.3 OAuth2 Client Credentials Configuration**

**user-service.yml:**
```yaml
spring:
  security:
    oauth2:
      client:
        registration:
          order-service:
            provider: keycloak
            client-id: user-service
            client-secret: FbHdlE5ztx4hVJmRLU5qgX0xtixnrAtN
            authorization-grant-type: client_credentials
            scope: openid
            
        provider:
          keycloak:
            issuer-uri: http://localhost:8180/realms/keyclock-test
```

### **5.4 Security Configuration with Technical Roles**

**🎯 Role Processing Logic:**

The system uses **smart role processing** to distinguish between user roles and technical roles:

**📋 Role Types:**
- **User Roles** (from api-gateway client): `admin`, `user` → `ROLE_ADMIN`, `ROLE_USER`
- **Technical Roles** (from order-service client): `ORDER_READ`, `ORDER_WRITE` → `ORDER_READ`, `ORDER_WRITE` (no prefix)

**🔧 How It Works:**
```java
// For technical roles (contains underscore):
if (role.contains("_")) {
    authorities.add(new SimpleGrantedAuthority(role)); // ORDER_READ (no ROLE_ prefix)
}

// For user roles (no underscore):
else {
    String authority = "ROLE_" + role.toUpperCase(); // ROLE_ADMIN (with ROLE_ prefix)
}
```

**🎭 Security Annotations:**
```java
// User roles (with ROLE_ prefix)
@PreAuthorize("hasRole('ADMIN')")     // Checks for ROLE_ADMIN
@PreAuthorize("hasRole('USER')")      // Checks for ROLE_USER

// Technical roles (without ROLE_ prefix)
@PreAuthorize("hasAuthority('ORDER_READ')")  // Checks for ORDER_READ
@PreAuthorize("hasAuthority('ORDER_WRITE')") // Checks for ORDER_WRITE

// Mixed access
@PreAuthorize("hasRole('ADMIN') or hasAuthority('ORDER_READ')")
```

**Order Controller:**
```java
@GetMapping("/user/{userId}")
@PreAuthorize("""
    hasRole('ADMIN') 
    or hasAuthority('ORDER_READ')
    """)
public ResponseEntity<List<Order>> findOrdersByUserId(@PathVariable String userId) {
    return ResponseEntity.ok(orderRepository.findByUserId(userId));
}

@PostMapping
@PreAuthorize("hasRole('USER')")
public ResponseEntity<Order> save(@RequestBody Order order) {
    return ResponseEntity.ok(orderRepository.save(order));
}
```

**User Controller:**
```java
@PostMapping
@PreAuthorize("hasRole('ADMIN')")
public User save(@RequestBody User user) {
    return userRepository.save(user);
}

@GetMapping("/{userId}")
@PreAuthorize("hasRole('ADMIN')")
public ClientWithOrderResponse findUserById(@PathVariable String userId) {
    User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    
    List<OrderResponse> orders = orderClient.findOrdersByUserId(userId);
    
    return ClientWithOrderResponse.builder()
            .id(userId)
            .name(user.getName())
            .orders(orders)
            .build();
}
```

**Keycloak Role Converter (Order Service):**
```java
@Slf4j
public class KeycloakRoleConverter implements Converter<Jwt, Collection<GrantedAuthority>> {
    
    private static final String ORDER_SERVICE_CLIENT = "order-service";
    
    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {
        List<GrantedAuthority> authorities = new ArrayList<>();
        
        Map<String, Object> resourceAccess = jwt.getClaim("resource_access");
        if (resourceAccess != null) {
            Map<String, Object> client = (Map<String, Object>) resourceAccess.get(ORDER_SERVICE_CLIENT);
            
            if (client != null) {
                List<String> roles = (List<String>) client.get("roles");
                
                if (roles != null) {
                    roles.forEach(role -> {
                        // Rule: Permission roles stay WITHOUT ROLE_ prefix
                        if (role.contains("_")) {
                            authorities.add(new SimpleGrantedAuthority(role)); // ORDER_READ
                            log.debug("Authority added: {}", role);
                        } else {
                            String authority = "ROLE_" + role.toUpperCase(); // ROLE_ADMIN
                            authorities.add(new SimpleGrantedAuthority(authority));
                            log.debug("Client role added: {}", authority);
                        }
                    });
                }
            }
        }
        
        log.debug("Final authorities: {}", authorities);
        return authorities;
    }
}
```

**Keycloak Role Converter (User Service):**
```java
@Slf4j
public class KeycloakRoleConverter implements Converter<Jwt, Collection<GrantedAuthority>> {
    
    private final String CLIENT_ID = "api-gateway";  // Gateway Client ID
    
    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {
        Map<String, Object> resourceAccess = jwt.getClaim("resource_access");
        
        if (resourceAccess == null) return List.of();
        
        Map<String, Object> client = (Map<String, Object>) resourceAccess.get(CLIENT_ID);
        
        if (client == null) return List.of();
        
        List<String> roles = (List<String>) client.get("roles");
        
        // Convert each role to Spring Security GrantedAuthority with ROLE_ PREFIX
        // Example: "admin" -> "ROLE_ADMIN"
        return roles.stream()
                .map(role -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + role.toUpperCase(Locale.getDefault())))
                .toList();
    }
}
```

### **5.5 DTOs for Communication**

**OrderResponse.java:**
```java
@Builder
public record OrderResponse(String id, String name) {
}
```

**ClientWithOrderResponse.java:**
```java
@Builder
public record ClientWithOrderResponse(String id, String name, List<OrderResponse> orders) {
}
```

### **5.6 Controller Integration**

**User Controller:**
```java
@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserController {
    
    private final UserRepository userRepository;
    private final OrderClient orderClient;
    
    @GetMapping("/{userId}")
    @PreAuthorize("hasRole('admin')")
    public ClientWithOrderResponse findUserById(@PathVariable String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        
        List<OrderResponse> orders = orderClient.findOrdersByUserId(userId);
        
        return ClientWithOrderResponse.builder()
                .id(userId)
                .name(user.getName())
                .orders(orders)
                .build();
    }
}
```

---

## 🚀 **Step 6: Create API Gateway (with Token Relay)**

### 5.1 Create Maven Project
```bash
mvn archetype:generate -DgroupId=com.joao -DartifactId=api-gateway -DarchetypeArtifactId=maven-archetype-quickstart -DinteractiveMode=false
```

### 5.2 Add Dependencies to `pom.xml`
```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.2.5</version>
</parent>

<properties>
    <java.version>21</java.version>
    <spring-cloud.version>2023.0.1</spring-cloud.version>
</properties>

<dependencies>
    <!-- Gateway -->
    <dependency>
        <groupId>org.springframework.cloud</groupId>
        <artifactId>spring-cloud-starter-gateway</artifactId>
    </dependency>
    
    <!-- Config Client -->
    <dependency>
        <groupId>org.springframework.cloud</groupId>
        <artifactId>spring-cloud-starter-config</artifactId>
    </dependency>
    
    <!-- Eureka Client -->
    <dependency>
        <groupId>org.springframework.cloud</groupId>
        <artifactId>spring-cloud-starter-netflix-eureka-client</artifactId>
    </dependency>
    
    <!-- Actuator -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-actuator</artifactId>
    </dependency>

    <!-- OAuth2 Resource Server for Token Relay -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-oauth2-resource-server</artifactId>
    </dependency>

    <!-- Spring Security -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-security</artifactId>
    </dependency>

    <!-- OAuth2 Client for Token Relay -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-oauth2-client</artifactId>
    </dependency>
</dependencies>

<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework.cloud</groupId>
            <artifactId>spring-cloud-dependencies</artifactId>
            <version>${spring-cloud.version}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

### 5.3 Enable Eureka Client
Create `src/main/java/com/joao/api_gateway/ApiGatewayApplication.java`:
```java
package com.joao.api_gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;

@SpringBootApplication
@EnableEurekaClient
public class ApiGatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
```

### 5.4 Configure API Gateway
Create `src/main/resources/application.yaml`:
```yaml
spring:
  application:
    name: gateway-service
  config:
    import: optional:configserver:http://localhost:8888
```

### 5.5 Start API Gateway
```bash
mvn spring-boot:run
```

---

## 🚀 **Step 7: Start All Services**

### 7.1 Startup Order (CRITICAL!)
```bash
# 1. Start Infrastructure
docker-compose up -d

# 2. Start Config Server (MUST be first)
cd config-server && mvn spring-boot:run &

# 3. Start Eureka Server (MUST be second)
cd ../eureka-server && mvn spring-boot:run &

# 4. Start Keycloak (if not using Docker)
# Make sure Keycloak is running on port 8180

# 5. Start Microservices (can be parallel)
cd ../user-service && mvn spring-boot:run &
cd ../order-service && mvn spring-boot:run &
cd ../api-gateway && mvn spring-boot:run &
```

### 7.2 Verify Services
- **Eureka Dashboard**: http://localhost:8761 (should show all services)
- **Config Server**: http://localhost:8888/user-service/default
- **Keycloak**: http://localhost:8180 (admin console)
- **API Gateway Health**: http://localhost:8080/actuator/health

---

## 🧪 **Step 8: Test the Complete System with Authentication**

### 8.1 Get JWT Token from Keycloak
```bash
# Get access token (replace with your client credentials)
curl -X POST http://localhost:8180/realms/keyclock-test/protocol/openid-connect/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "client_id=api-gateway" \
  -d "grant_type=password" \
  -d "username=joao" \
  -d "password=YOUR_PASSWORD"
```

### 8.2 Test User Service through Gateway
```bash
# Use the token from previous step
TOKEN="YOUR_JWT_TOKEN"

# Create a user (requires admin role)
curl -X POST http://localhost:8080/users \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"name": "João", "email": "joao@example.com"}'

# Get user with orders (microservice communication test)
curl -X GET http://localhost:8080/users/{user-id} \
  -H "Authorization: Bearer $TOKEN"
```

### 8.3 Test Order Service through Gateway
```bash
# Create an order
curl -X POST http://localhost:8080/orders \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"product": "Laptop", "amount": 999.99, "userId": "user-id"}'

# Get all orders
curl http://localhost:8080/orders \
  -H "Authorization: Bearer $TOKEN"
```

---

## 📚 **Understanding the Architecture**

### **How It Works:**

1. **Config Server** stores all configurations centrally including Keycloak settings
2. **Eureka Server** maintains a registry of all running services
3. **Keycloak** handles authentication and authorization, issues JWT tokens
4. **Microservices** register with Eureka, get config from Config Server, validate JWT tokens
5. **API Gateway** routes requests and relays JWT tokens to downstream services

### **Key Concepts:**

- **Service Discovery**: Eureka automatically finds where services are running
- **Token Relay**: Gateway forwards JWT tokens to microservices
- **Centralized Configuration**: All configs including security in one place
- **Role-Based Access Control**: Keycloak roles mapped to Spring Security authorities
- **Load Balancing**: Gateway distributes requests across service instances

### **Security Flow:**
```
🔹 User Authentication:
Client → Gateway → Keycloak (authenticate) → JWT Token → Gateway → Microservice (validate JWT)

🔹 Microservice Communication:
User Service → OAuth2 Client Credentials → Keycloak → Service Token → Order Service
```

### **Advanced Security Concepts:**

- **Dual Token Strategy**: User tokens for external access, Service tokens for internal communication
- **Role Separation**: Realm roles (users) vs Client roles (services)
- **Service Account Authentication**: Microservices authenticate as themselves, not as users
- **Zero Trust Architecture**: Every service validates every request independently
- **Token Propagation**: Gateway forwards user tokens, services generate their own for internal calls

### **Why This Architecture:**

- **Security**: Centralized authentication with Keycloak
- **Scalability**: Each service can scale independently
- **Resilience**: Failure of one service doesn't bring down others
- **Maintainability**: Smaller, focused codebases
- **Flexibility**: Can use different technologies for different services
- **Zero Trust**: Every service validates tokens independently

---

## 🔧 **Troubleshooting Common Issues**

### **🚨 Critical Startup Issues**

#### **Services Not Registering with Eureka**
- **Check**: Eureka server is running on http://localhost:8761
- **Verify**: `defaultZone` URL in configuration files
- **Check**: Config Server is running BEFORE other services
- **Network**: Ensure services can reach Eureka

#### **Config Server Not Working**
- **Verify**: Config files are in `src/main/resources/config/`
- **Check**: File naming: `{service-name}.yml`
- **Ensure**: Config Server is running BEFORE other services
- **Test**: http://localhost:8888/user-service/default

#### **Keycloak Authentication Issues**
- **Check**: Keycloak is running on http://localhost:8180
- **Verify**: Realm `keyclock-test` exists
- **Check**: Client `keyclock-test` exists with correct settings
- **Validate**: JWT issuer URI matches configuration

#### **Gateway Not Routing**
- **Check**: Services are registered in Eureka dashboard
- **Verify**: Route predicates and URIs in gateway config
- **Check**: Token Relay filter is applied
- **Logs**: Gateway logs for routing errors

#### **MongoDB Connection Issues**
- **Ensure**: MongoDB is running (`docker-compose ps`)
- **Check**: Connection strings in config files
- **Verify**: Authentication credentials
- **Ports**: User DB on 27017, Order DB on 27016

### **🔍 Debug Commands**
```bash
# Check service registration
curl http://localhost:8761/eureka/apps

# Check config server
curl http://localhost:8888/user-service/default

# Test Keycloak token endpoint
curl -X POST http://localhost:8180/realms/keyclock-test/protocol/openid-connect/token \
  -d "grant_type=client_credentials" \
  -d "client_id=keyclock-test" \
  -d "client_secret=YOUR_SECRET"

# Check gateway routes
curl http://localhost:8080/actuator/gateway/routes
```

---

## 🎯 **Next Steps & Enhancements**

### **Security Enhancements**
1. **CORS Configuration**: Configure proper CORS policies
2. **Rate Limiting**: Implement rate limiting in Gateway
3. **Audit Logging**: Add security audit logs
4. **Token Refresh**: Implement token refresh mechanism

### **Monitoring & Observability**
1. **Distributed Tracing**: Add Spring Cloud Sleuth/Zipkin
2. **Metrics**: Add Micrometer + Prometheus
3. **Health Checks**: Enhanced health checks
4. **Logging**: Structured logging with correlation IDs

### **Resilience & Performance**
1. **Circuit Breakers**: Add Resilience4j
2. **Caching**: Implement Redis caching
3. **Async Processing**: Add message queues (RabbitMQ/Kafka)
4. **Load Testing**: Performance testing with JMeter

### **DevOps & Deployment**
1. **Containerization**: Dockerize all services
2. **Orchestration**: Kubernetes deployment
3. **CI/CD**: GitHub Actions/Jenkins pipeline
4. **Infrastructure as Code**: Terraform/Terraform

---

## 📖 **Additional Resources**

### **Documentation**
- [Spring Cloud Documentation](https://spring.io/projects/spring-cloud)
- [Eureka Documentation](https://cloud.spring.io/spring-cloud-netflix/reference/html/)
- [Spring Cloud Gateway Documentation](https://spring.io/projects/spring-cloud-gateway)
- [Spring Cloud Config Documentation](https://spring.io/projects/spring-cloud-config)
- [Keycloak Documentation](https://www.keycloak.org/documentation)

### **Tutorials & Guides**
- [Spring Security with OAuth2](https://spring.io/guides/tutorials/spring-boot-oauth2/)
- [Microservices with Spring Boot](https://spring.io/guides/gs/microservices/)
- [API Gateway Patterns](https://microservices.io/patterns/apigateway.html)

### **Tools & Utilities**
- **Postman**: Collection for API testing
- **Docker Desktop**: Local container management
- **Keycloak Admin Console**: User/role management
- **Spring Boot Admin**: Service monitoring dashboard

---

## 🎉 **Congratulations!**

You've successfully built a complete, secure microservices architecture with:
- ✅ **Service Discovery** with Eureka
- ✅ **Centralized Configuration** with Config Server  
- ✅ **API Gateway** with Token Relay
- ✅ **Authentication & Authorization** with Keycloak
- ✅ **Secure Microservices** with JWT validation
- ✅ **Data Persistence** with MongoDB
- ✅ **Role-Based Access Control** across all services

This architecture provides a solid foundation for building scalable, secure enterprise applications!

---

**🔗 Quick Reference:**
- **Gateway**: http://localhost:8080
- **Eureka**: http://localhost:8761  
- **Config Server**: http://localhost:8888
- **Keycloak**: http://localhost:8180
- **User MongoDB**: localhost:27017
- **Order MongoDB**: localhost:27016
