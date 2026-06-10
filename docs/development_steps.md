# 开发步骤

## Step 1: 项目骨架与冒烟测试

目标：

- 建立 `spark`、`backend`、`frontend` 三个模块。
- 后端提供 `/api/health` 和 `/api/analyses`。
- Spark 能读取 `D:\Downloads\train.txt` 并打印总样本量、点击样本量。
- 前端能启动 Vue 页面并展示模块清单。

测试：

```powershell
cd backend\criteo-backend
mvn spring-boot:run
curl http://localhost:8080/api/health
curl http://localhost:8080/api/analyses
```

```powershell
cd spark\spark-analysis
mvn -DskipTests package
spark-submit --class com.example.criteo.spark.job.CriteoAnalysisJob target\spark-analysis-0.1.0.jar D:\Downloads\train.txt
```

```powershell
cd frontend\criteo-frontend
npm install
npm run dev
```

Windows PowerShell 如果禁止执行 `npm.ps1`，可改用：

```powershell
npm.cmd install
npm.cmd run dev
```

## Step 2: 数据质量画像

Spark 计算：

- 总样本数。
- 点击数、未点击数、点击率。
- 每个字段缺失数、缺失率。
- 数值字段 min/max/avg。

MongoDB 集合：

- `profile_summary`

后端接口：

- `GET /api/profile/summary`

前端页面：

- 总览指标卡。
- 点击/未点击饼图。
- 字段缺失率柱状图。

## Step 3: 数值特征区间 CTR

Spark 计算：

- 对 `I1-I13` 分箱。
- 每个区间统计曝光数、点击数、CTR。

MongoDB 集合：

- `numeric_feature_bins`

后端接口：

- `GET /api/numeric-features/{feature}/bins`

前端页面：

- 特征选择器。
- 区间 CTR 折线图。

## Step 4: 类别特征高频值 CTR

Spark 计算：

- 对 `C1-C26` 统计高频值。
- 计算曝光、点击、CTR。
- 用样本数和 CTR 标记高价值、低价值、冷门值。

MongoDB 集合：

- `categorical_feature_top_values`

后端接口：

- `GET /api/categorical-features/{feature}/top-values`

前端页面：

- 特征选择器。
- 高频值 CTR 排名图。

## Step 5: 组合与异常模式

Spark 计算：

- 组合特征：如 `C1+C2`、`C14+C17`、`I1_bin+C1`。
- 异常模式：高点击率但样本过小、极端数值、点击率显著偏离总体 CTR 的模式。

MongoDB 集合：

- `feature_combination_ctr`
- `anomaly_click_patterns`

后端接口：

- `GET /api/feature-combinations`
- `GET /api/anomaly-patterns`

前端页面：

- 组合 CTR 表格和热力图。
- 异常模式表格。

## Step 6: MLlib 点击预测

Spark 计算：

- 数值特征缺失填充。
- 类别特征编码。
- 训练二分类模型。
- 输出 AUC、Accuracy、Precision、Recall。

MongoDB 集合：

- `model_metrics`
- `model_predictions`

后端接口：

- `GET /api/model/metrics`
- `GET /api/model/predictions`

前端页面：

- 模型评估指标卡。
- 预测样例表格。
