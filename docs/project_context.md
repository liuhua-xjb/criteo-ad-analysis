# 项目上下文

## 课程设计题目

基于 Hadoop + Spark 的 Criteo 广告点击率大数据分析与预测系统。

## 技术选型

- 原始数据存储：Hadoop HDFS。
- 离线计算：Spark SQL。
- 模型训练：Spark MLlib。
- 结果存储：MongoDB。
- 后端服务：Java + Spring Boot。
- 前端可视化：Vue 3 + ECharts。

## 数据集

- 本地原始文件：`D:\Downloads\train.txt`
- 生产/课程演示建议 HDFS 路径：`/data/criteo/train.txt`
- 分隔符：制表符 TSV。
- 字段：`label, I1-I13, C1-C26`
- 含义：
  - `label`: 是否点击，`1` 表示点击，`0` 表示未点击。
  - `I1-I13`: 13 个匿名数值型特征。
  - `C1-C26`: 26 个匿名类别型哈希特征。

## 六个功能子任务

1. Criteo 广告点击数据质量画像与样本不平衡分析。
2. 数值特征区间点击率分析。
3. 类别特征高频值 CTR 与冷热价值识别。
4. 特征组合点击率分析。
5. 异常点击特征模式识别。
6. 基于 Spark MLlib 的广告点击预测模型。

## 总体数据流

1. 将 `train.txt` 上传到 HDFS。
2. Spark 读取 TSV 原始数据，套用固定 schema。
3. Spark SQL 完成清洗、统计和分析。
4. Spark MLlib 完成特征工程、训练、评估和模型输出。
5. 分析结果写入 MongoDB。
6. Spring Boot 提供 REST API。
7. Vue + ECharts 调用 API 并展示图表。

## 分阶段目标

- 第 1 阶段：完成项目结构、接口规划、数据 schema 与本地读取冒烟测试。
- 第 2 阶段：完成任务 1 数据质量画像，并打通 MongoDB、后端、前端。
- 第 3 阶段：完成任务 2 和任务 3 的特征 CTR 分析。
- 第 4 阶段：完成任务 4 和任务 5 的组合模式、异常模式分析。
- 第 5 阶段：完成任务 6 模型训练、评估、预测结果展示。
- 第 6 阶段：整理课程设计报告和答辩展示。
