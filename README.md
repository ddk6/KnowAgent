项目概览
KnowAgent 是一个智能工作流引擎系统，集成了大语言模型（LLM）和语音合成能力，允许用户通过可视化界面创建和执行包含多种节点类型的工作流。

技术架构
后端架构
技术栈：

Java 17+
Spring Boot 3.x
H2 嵌入式数据库
JPA/Hibernate ORM
核心组件：

工作流引擎 (WorkflowEngine)：负责工作流的拓扑排序和执行
节点执行器：
LLMNodeExecutor：执行大语言模型相关节点
AudioNodeExecutor：执行语音合成相关节点
InputNodeExecutor：处理输入节点
EndNodeExecutor：处理结束节点
提供者：
LLM 提供者：支持 OpenAI、DeepSeek、Qwen
音频提供者：支持 MiniMax、Qwen TTS
控制器：
WorkflowController：工作流管理
ExecutionController：工作流执行
AudioController：音频处理
前端架构
技术栈：

React
TypeScript
Vite 构建工具
Ant Design 组件库
核心功能
1. 工作流定义与执行
工作流建模：支持节点和边的定义，形成有向无环图 (DAG)
拓扑排序：使用 Kahn 算法对节点进行拓扑排序，确保执行顺序正确
上下文管理：通过 ExecutionContext 管理工作流执行过程中的变量和状态
流式输出：支持 LLM 响应的流式输出，提升用户体验
2. LLM 集成
多模型支持：集成 OpenAI、DeepSeek、Qwen 等主流 LLM 提供商
参数配置：支持自定义温度、最大 tokens、topP 等参数
流式调用：支持 LLM 响应的实时流式传输
系统提示：允许为每个 LLM 节点设置系统提示
3. 语音合成
多提供商：支持 MiniMax 和 Qwen TTS
语音选择：可配置不同的语音类型
音频存储：生成的音频文件存储在本地文件系统
4. 数据持久化
H2 数据库：使用嵌入式 H2 数据库存储工作流定义
自动迁移：通过 JPA 自动创建和更新数据库表结构
项目特点
模块化设计：清晰的职责分离，便于扩展和维护
多提供商集成：支持多种 LLM 和音频提供商，避免单一依赖
流式处理：支持实时流式输出，提升用户体验
可视化工作流：前端提供可视化界面，便于用户创建和管理工作流
可扩展性：易于添加新的节点类型和提供商
工作流程
工作流定义：用户通过前端界面创建工作流，定义节点和边
工作流执行：
后端接收执行请求
工作流引擎进行拓扑排序
按顺序执行各个节点
实时流式返回执行结果
结果处理：
LLM 节点：返回文本响应
音频节点：生成并返回音频文件
应用场景
智能助手：通过工作流组合不同的 LLM 任务
内容生成：自动化生成文本和语音内容
客服系统：构建智能客服工作流
教育应用：创建交互式学习流程
自动化工具：通过工作流自动化处理任务
配置与部署
环境变量
项目需要配置以下环境变量：

OPENAI_API_KEY：OpenAI API 密钥
DEEPSEEK_API_KEY：DeepSeek API 密钥
QWEN_API_KEY：Qwen API 密钥
MINIMAX_API_KEY：MiniMax API 密钥
QWEN_TTS_API_KEY：Qwen TTS API 密钥
部署步骤
后端部署：

构建：mvn clean package
运行：java -jar target/knowagent.jar
前端部署：

构建：npm run build
部署 dist 目录到静态文件服务器
代码质量与维护
代码结构：遵循 Spring Boot 最佳实践，模块化设计
异常处理：全局异常处理器，统一错误响应
日志记录：使用 SLF4J 进行日志管理
依赖管理：通过 Maven 管理后端依赖，npm 管理前端依赖
总结
KnowAgent 是一个功能强大的智能工作流引擎，通过集成多种 LLM 和语音合成能力，为用户提供了一个灵活、可扩展的平台，用于构建和执行复杂的 AI 工作流。其模块化设计和多提供商支持使其成为一个理想的基础架构，可用于构建各种智能应用。

该项目展示了如何将现代 AI 能力与工作流引擎相结合，为开发者提供了一个有价值的参考实现。
