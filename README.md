# gulimall-scala

尚硅谷课程《谷粒商城》学习项目

## 项目介绍

这是一个基于Spring Boot和Spring Cloud的微服务电商系统学习项目，使用Scala语言开发。项目采用现代化的微服务架构，集成了多种主流技术栈，包括Spring Boot 3.2.5、Spring Cloud 2023.0.1、MyBatis-Flex、Nacos、Dubbo等。

## 项目结构

```
gulimall-scala
├── gulimall-common              # 公共模块
│   ├── gulimall-common-core     # 核心工具类
│   ├── gulimall-common-mybatis  # MyBatis相关配置
│   └── gulimall-common-web      # Web相关配置
├── gulimall-model               # 数据模型模块
│   ├── gulimall-admin-model     # 后台管理模型
│   ├── gulimall-product-model   # 商品模型
│   └── gulimall-search-model    # 搜索模型
├── gulimall-modules             # 核心业务模块
│   ├── gulimall-gateway         # 网关服务
│   ├── gulimall-admin           # 后台管理服务
│   ├── gulimall-product         # 商品服务
│   ├── gulimall-search          # 搜索服务
│   ├── gulimall-coupon          # 优惠券服务
│   ├── gulimall-member          # 会员服务
│   ├── gulimall-order           # 订单服务
│   └── gulimall-ware            # 仓库服务
├── gulimall-test                # 测试模块
│   ├── flex-codegen             # 代码生成器相关
│   └── java-learn               # Java学习相关
└── gulimall-ui                  # 前端UI项目
```

## 技术栈

- **后端框架**: Spring Boot 3.2.5, Spring Cloud 2023.0.1
- **编程语言**: Scala 2.13.11, Java 21
- **数据库**: MySQL 8.x
- **缓存**: Redis 6.x
- **微服务治理**: Alibaba Nacos, Spring Cloud Gateway, Apache Dubbo
- **数据访问层**: MyBatis-Flex
- **其他组件**: Sa-Token(权限认证), MinIO(对象存储), Elasticsearch等

## 学习进度与分步步骤

### 第一阶段：环境搭建与基础配置 (已完成)
1. 搭建项目基础结构
2. 配置Maven多模块项目
3. 集成Spring Boot、Spring Cloud依赖
4. 配置Scala编译环境
5. 集成MyBatis-Flex框架

### 第二阶段：微服务架构搭建 (进行中)
1. 搭建Nacos注册中心配置
2. 配置Spring Cloud Gateway网关服务
3. 创建各业务微服务模块（admin, product, search等）
4. 集成Dubbo RPC调用
5. 实现服务间通信

### 第三阶段：核心功能开发 (待开始)
1. 后台管理系统功能开发
2. 商品管理模块开发
3. 搜索模块开发
4. 优惠券模块开发
5. 会员系统开发
6. 订单系统开发
7. 仓储系统开发

### 第四阶段：高级特性与优化 (待开始)
1. 集成Sentinel进行限流熔断
2. 配置Seata分布式事务
3. 完善权限认证系统
4. 性能优化和监控
5. 系统部署和运维

## 快速开始

### 前提条件
- JDK 21
- Scala 2.13.11
- Maven 3.8+
- MySQL 8.x
- Redis 6.x
- Nacos 2.x

### 运行步骤
1. 启动Nacos服务
2. 启动MySQL数据库
3. 启动Redis服务
4. 执行Maven构建命令: `mvn clean install`
5. 启动各微服务模块

## 开发规范

- 使用Scala语言进行后端开发
- 采用Spring Boot和Spring Cloud微服务架构
- 遵循模块化设计原则
- 统一的代码风格和命名规范
- 完善的单元测试和集成测试

## 贡献指南

欢迎提交Issue和Pull Request来改进项目。
