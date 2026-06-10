# Criteo Ad Analysis

基于 Hadoop + Spark 的 Criteo 广告点击率大数据分析与预测系统。

当前已实现：

- 功能 1：Criteo 广告点击数据质量画像与样本不平衡分析。
- 功能 2：数值特征区间点击率分析。
- 功能 3：类别特征高频值 CTR 与冷热价值识别。
- 功能 4：特征组合点击率分析。
- 功能 5：异常点击特征模式识别。
- 功能 6：基于 Spark MLlib 的广告点击预测模型。

## 项目结构

- `spark/spark-analysis`: Spark SQL 离线分析任务。
- `backend/criteo-backend`: Spring Boot REST API，读取 MongoDB 分析结果。
- `frontend/criteo-frontend`: Vue 3 + ECharts 可视化页面。
- `docs`: 课程设计上下文、接口规划、数据结构和报告材料。

## 1. 运行 Spark 功能 1

默认读取本地数据：`D:\Downloads\train.txt`。

```powershell
cd D:\criteo-ad-analysis\spark\spark-analysis
mvn -DskipTests package
spark-submit --packages org.mongodb.spark:mongo-spark-connector_2.12:10.3.0 --class com.example.criteo.spark.job.DataQualityProfileJob target\spark-analysis-0.1.0.jar
```

指定本地输入、JSON 输出目录、MongoDB 地址和数据库：

```powershell
spark-submit --packages org.mongodb.spark:mongo-spark-connector_2.12:10.3.0 --class com.example.criteo.spark.job.DataQualityProfileJob target\spark-analysis-0.1.0.jar D:\Downloads\train.txt spark-output/profile mongodb://localhost:27017 criteo_ad_analysis
```

读取 HDFS 路径：

```powershell
spark-submit --packages org.mongodb.spark:mongo-spark-connector_2.12:10.3.0 --class com.example.criteo.spark.job.DataQualityProfileJob target\spark-analysis-0.1.0.jar /data/criteo/train.txt spark-output/profile mongodb://localhost:27017 criteo_ad_analysis
```

输出内容：

- JSON：`spark-output/profile/profile_summary`
- JSON：`spark-output/profile/missing_stats`
- JSON：`spark-output/profile/category_cardinality`
- MongoDB：`profile_summary`
- MongoDB：`missing_stats`
- MongoDB：`category_cardinality`

如果 MongoDB 暂时不可用，Spark 作业会跳过 MongoDB 写入，但仍保留本地 JSON 输出。

## 2. 运行 Spark 功能 2 和功能 3

`FeatureCtrAnalysisJob` 会生成：

- `numeric_feature_bins`
- `categorical_feature_top_values`

默认读取 `D:\Downloads\train.txt`，默认输出到 `spark-output/feature-ctr`，默认每个类别特征取 Top20 高频值。

```powershell
cd D:\criteo-ad-analysis\spark\spark-analysis
mvn -DskipTests package
spark-submit --packages org.mongodb.spark:mongo-spark-connector_2.12:10.3.0 --class com.example.criteo.spark.job.FeatureCtrAnalysisJob target\spark-analysis-0.1.0.jar
```

指定输入、输出、MongoDB 和 TopN：

```powershell
spark-submit --packages org.mongodb.spark:mongo-spark-connector_2.12:10.3.0 --class com.example.criteo.spark.job.FeatureCtrAnalysisJob target\spark-analysis-0.1.0.jar D:\Downloads\train.txt spark-output/feature-ctr mongodb://localhost:27017 criteo_ad_analysis 20
```

读取 HDFS 路径：

```powershell
spark-submit --packages org.mongodb.spark:mongo-spark-connector_2.12:10.3.0 --class com.example.criteo.spark.job.FeatureCtrAnalysisJob target\spark-analysis-0.1.0.jar /data/criteo/train.txt spark-output/feature-ctr mongodb://localhost:27017 criteo_ad_analysis 20
```

如果 MongoDB 暂时不可用，Spark 作业会跳过 MongoDB 写入，但仍保留本地 JSON 输出：

- `spark-output/feature-ctr/numeric_feature_bins`
- `spark-output/feature-ctr/categorical_feature_top_values`

## 3. 运行 Spark 功能 4 和功能 5

`PatternAnalysisJob` 会生成：

- `feature_combination_ctr`
- `anomaly_click_patterns`

默认读取 `D:\Downloads\train.txt`，默认输出到 `spark-output/pattern`，默认每类结果取 Top10。

```powershell
cd D:\criteo-ad-analysis\spark\spark-analysis
mvn -DskipTests package
spark-submit --packages org.mongodb.spark:mongo-spark-connector_2.12:10.3.0 --class com.example.criteo.spark.job.PatternAnalysisJob target\spark-analysis-0.1.0.jar
```

指定输入、输出、MongoDB 和 TopN：

```powershell
spark-submit --packages org.mongodb.spark:mongo-spark-connector_2.12:10.3.0 --class com.example.criteo.spark.job.PatternAnalysisJob target\spark-analysis-0.1.0.jar D:\Downloads\train.txt spark-output/pattern mongodb://localhost:27017 criteo_ad_analysis 10
```

读取 HDFS 路径：

```powershell
spark-submit --packages org.mongodb.spark:mongo-spark-connector_2.12:10.3.0 --class com.example.criteo.spark.job.PatternAnalysisJob target\spark-analysis-0.1.0.jar /data/criteo/train.txt spark-output/pattern mongodb://localhost:27017 criteo_ad_analysis 10
```

如果 MongoDB 暂时不可用，Spark 作业会跳过 MongoDB 写入，但仍保留本地 JSON 输出：

- `spark-output/pattern/feature_combination_ctr`
- `spark-output/pattern/anomaly_click_patterns`

## 4. 运行 Spark 功能 6

`ClickPredictionModelJob` 会生成：

- `model_metrics`
- `model_predictions`

默认读取 `D:\Downloads\train.txt`，默认输出到 `spark-output/model`，默认输出 50 条预测样例，默认最多使用 200000 行样本训练以降低课程设计运行压力。

```powershell
cd D:\criteo-ad-analysis\spark\spark-analysis
mvn -DskipTests package
spark-submit --packages org.mongodb.spark:mongo-spark-connector_2.12:10.3.0 --class com.example.criteo.spark.job.ClickPredictionModelJob target\spark-analysis-0.1.0.jar
```

指定输入、输出、MongoDB、预测样例数和训练行数上限：

```powershell
spark-submit --packages org.mongodb.spark:mongo-spark-connector_2.12:10.3.0 --class com.example.criteo.spark.job.ClickPredictionModelJob target\spark-analysis-0.1.0.jar D:\Downloads\train.txt spark-output/model mongodb://localhost:27017 criteo_ad_analysis 50 200000
```

读取 HDFS 路径：

```powershell
spark-submit --packages org.mongodb.spark:mongo-spark-connector_2.12:10.3.0 --class com.example.criteo.spark.job.ClickPredictionModelJob target\spark-analysis-0.1.0.jar /data/criteo/train.txt spark-output/model mongodb://localhost:27017 criteo_ad_analysis 50 200000
```

如果要使用全量数据训练，把最后一个参数设为 `0`：

```powershell
spark-submit --packages org.mongodb.spark:mongo-spark-connector_2.12:10.3.0 --class com.example.criteo.spark.job.ClickPredictionModelJob target\spark-analysis-0.1.0.jar D:\Downloads\train.txt spark-output/model mongodb://localhost:27017 criteo_ad_analysis 50 0
```

如果 MongoDB 暂时不可用，Spark 作业会跳过 MongoDB 写入，但仍保留本地 JSON 输出：

- `spark-output/model/model_metrics`
- `spark-output/model/model_predictions`

## 5. 启动 MongoDB

本机已安装 MongoDB 时：

```powershell
mongod --dbpath D:\mongodb\data
```

如果使用 Docker：

```powershell
docker run -d --name criteo-mongo -p 27017:27017 mongo:7
```

默认数据库名：`criteo_ad_analysis`。

## 6. 将 JSON 导入 MongoDB

Spark 输出目录中会生成 `part-*.json` 文件。MongoDB 写入失败或你想手动导入时，可以使用 `mongoimport`。

导入功能 1：

```powershell
$profile = Get-ChildItem D:\criteo-ad-analysis\spark\spark-analysis\spark-output\profile\profile_summary -Filter part-*.json | Select-Object -First 1
$missing = Get-ChildItem D:\criteo-ad-analysis\spark\spark-analysis\spark-output\profile\missing_stats -Filter part-*.json | Select-Object -First 1
$cardinality = Get-ChildItem D:\criteo-ad-analysis\spark\spark-analysis\spark-output\profile\category_cardinality -Filter part-*.json | Select-Object -First 1

mongoimport --db criteo_ad_analysis --collection profile_summary --drop --file $profile.FullName
mongoimport --db criteo_ad_analysis --collection missing_stats --drop --file $missing.FullName
mongoimport --db criteo_ad_analysis --collection category_cardinality --drop --file $cardinality.FullName
```

导入功能 2 和功能 3：

```powershell
$numeric = Get-ChildItem D:\criteo-ad-analysis\spark\spark-analysis\spark-output\feature-ctr\numeric_feature_bins -Filter part-*.json | Select-Object -First 1
$category = Get-ChildItem D:\criteo-ad-analysis\spark\spark-analysis\spark-output\feature-ctr\categorical_feature_top_values -Filter part-*.json | Select-Object -First 1

mongoimport --db criteo_ad_analysis --collection numeric_feature_bins --drop --file $numeric.FullName
mongoimport --db criteo_ad_analysis --collection categorical_feature_top_values --drop --file $category.FullName
```

导入功能 4 和功能 5：

```powershell
$combinations = Get-ChildItem D:\criteo-ad-analysis\spark\spark-analysis\spark-output\pattern\feature_combination_ctr -Filter part-*.json | Select-Object -First 1
$anomalies = Get-ChildItem D:\criteo-ad-analysis\spark\spark-analysis\spark-output\pattern\anomaly_click_patterns -Filter part-*.json | Select-Object -First 1

mongoimport --db criteo_ad_analysis --collection feature_combination_ctr --drop --file $combinations.FullName
mongoimport --db criteo_ad_analysis --collection anomaly_click_patterns --drop --file $anomalies.FullName
```

导入功能 6：

```powershell
$metrics = Get-ChildItem D:\criteo-ad-analysis\spark\spark-analysis\spark-output\model\model_metrics -Filter part-*.json | Select-Object -First 1
$predictions = Get-ChildItem D:\criteo-ad-analysis\spark\spark-analysis\spark-output\model\model_predictions -Filter part-*.json | Select-Object -First 1

mongoimport --db criteo_ad_analysis --collection model_metrics --drop --file $metrics.FullName
mongoimport --db criteo_ad_analysis --collection model_predictions --drop --file $predictions.FullName
```

## 7. 启动 Spring Boot

当前本机检测到 Java 1.8，因此后端使用 Spring Boot `2.7.18` 和 Java 8 兼容写法。

```powershell
cd D:\criteo-ad-analysis\backend\criteo-backend
mvn spring-boot:run
```

自定义 MongoDB 地址：

```powershell
$env:MONGODB_URI="mongodb://localhost:27017/criteo_ad_analysis"
mvn spring-boot:run
```

## 8. 启动 Vue 前端

PowerShell 如果禁止执行 `npm.ps1`，使用 `npm.cmd`。前端使用 hash 路由，无需额外路由依赖。

```powershell
cd D:\criteo-ad-analysis\frontend\criteo-frontend
npm.cmd install
npm.cmd run dev
```

默认前端地址：`http://localhost:5173`。

页面路径：

- `http://localhost:5173/#/`
- `http://localhost:5173/#/numeric-ctr`
- `http://localhost:5173/#/category-ctr`
- `http://localhost:5173/#/feature-combinations`
- `http://localhost:5173/#/anomaly-patterns`
- `http://localhost:5173/#/model`

## 9. 测试后端接口

```powershell
curl http://localhost:8080/api/health
curl http://localhost:8080/api/profile/summary
curl http://localhost:8080/api/profile/missing
curl http://localhost:8080/api/profile/cardinality
curl http://localhost:8080/api/numeric-features/I1/bins
curl http://localhost:8080/api/categorical-features/C1/top-values
curl http://localhost:8080/api/feature-combinations
curl http://localhost:8080/api/anomaly-patterns
curl http://localhost:8080/api/model/metrics
curl http://localhost:8080/api/model/predictions
```

MongoDB 没有数据或暂时不可用时，已实现接口会返回 mock 数据，保证前端页面可以展示。

## 功能 1 数据结构

三类 MongoDB 集合示例见：[docs/profile_data_design.md](D:\criteo-ad-analysis\docs\profile_data_design.md)。
