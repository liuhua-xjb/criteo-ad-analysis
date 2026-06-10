# API 规划

后端统一前缀：`/api`

## 通用接口

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/health` | 后端健康检查 |
| GET | `/api/analyses` | 查询 6 个分析模块的接口与 MongoDB 集合映射 |

## 功能 1：数据质量画像与样本不平衡分析

| 方法 | 路径 | MongoDB 集合 | 说明 |
| --- | --- | --- | --- |
| GET | `/api/profile/summary` | `profile_summary` | 总样本数、点击样本数、未点击样本数、整体 CTR、正负样本比例 |
| GET | `/api/profile/missing` | `missing_stats` | label、I1-I13、C1-C26 的缺失数量、缺失率、字段类型 |
| GET | `/api/profile/cardinality` | `category_cardinality` | C1-C26 的 distinct 取值数量 |

## 功能 2：数值特征区间点击率分析

| 方法 | 路径 | MongoDB 集合 | 说明 |
| --- | --- | --- | --- |
| GET | `/api/numeric-features/{feature}/bins` | `numeric_feature_bins` | 查询 `I1-I13` 指定数值特征在不同区间下的曝光量、点击量和 CTR |

示例返回：

```json
{
  "code": 0,
  "message": "success",
  "data": [
    {
      "feature": "I1",
      "binLabel": "1-5",
      "binOrder": 2,
      "impressions": 26000,
      "clicks": 7020,
      "ctr": 0.27,
      "generatedAt": "2026-06-09T10:30:00Z",
      "mock": false
    }
  ]
}
```

## 功能 3：类别特征高频值 CTR 与冷热价值识别

| 方法 | 路径 | MongoDB 集合 | 说明 |
| --- | --- | --- | --- |
| GET | `/api/categorical-features/{feature}/top-values` | `categorical_feature_top_values` | 查询 `C1-C26` 指定类别特征 TopN 高频哈希值的曝光量、点击量、CTR 和价值类型 |

示例返回：

```json
{
  "code": 0,
  "message": "success",
  "data": [
    {
      "feature": "C1",
      "featureValue": "05db9164",
      "impressions": 42000,
      "clicks": 12600,
      "ctr": 0.3,
      "type": "热门优质型",
      "exposureThreshold": 33000.0,
      "ctrThreshold": 0.256,
      "generatedAt": "2026-06-09T10:30:00Z",
      "mock": false
    }
  ]
}
```

`type` 字段分类：

- `热门优质型`: 高曝光 + 高 CTR。
- `曝光浪费型`: 高曝光 + 低 CTR。
- `潜力增长型`: 低曝光 + 高 CTR。
- `冷门低效型`: 低曝光 + 低 CTR。

Spark 当前实现中，高曝光阈值为该特征 TopN 高频值的平均曝光量，高 CTR 阈值为全局 CTR。

## 功能 4：特征组合点击率分析

| 方法 | 路径 | MongoDB 集合 | 说明 |
| --- | --- | --- | --- |
| GET | `/api/feature-combinations` | `feature_combination_ctr` | 查询高 CTR 特征组合、高曝光低 CTR 组合、低曝光高 CTR 组合 |

示例返回：

```json
{
  "code": 0,
  "message": "success",
  "data": [
    {
      "combinationName": "C1+C2",
      "combinationValue": "a1|b2",
      "impressions": 48000,
      "clicks": 16800,
      "ctr": 0.35,
      "rankType": "高CTR组合",
      "globalCtr": 0.256,
      "exposureThreshold": 22000.0,
      "generatedAt": "2026-06-09T10:30:00Z",
      "mock": false
    }
  ]
}
```

`rankType` 取值：

- `高CTR组合`
- `高曝光低CTR组合`
- `低曝光高CTR组合`

## 功能 5：异常点击特征模式识别

| 方法 | 路径 | MongoDB 集合 | 说明 |
| --- | --- | --- | --- |
| GET | `/api/anomaly-patterns` | `anomaly_click_patterns` | 查询异常点击特征列表、异常类型和 CTR 偏离原因 |

示例返回：

```json
{
  "code": 0,
  "message": "success",
  "data": [
    {
      "featureName": "C1",
      "featureValue": "05db9164",
      "impressions": 68000,
      "clicks": 5440,
      "ctr": 0.08,
      "globalCtr": 0.256,
      "abnormalType": "高曝光低点击异常",
      "reason": "曝光量高于阈值，但 CTR 低于全局 CTR 的 50%",
      "generatedAt": "2026-06-09T10:30:00Z",
      "mock": false
    }
  ]
}
```

`abnormalType` 取值：

- `高曝光低点击异常`
- `异常高点击模式`
- `极端稀疏高点击模式`

## 功能 6：基于 Spark MLlib 的广告点击预测模型

| 方法 | 路径 | MongoDB 集合 | 说明 |
| --- | --- | --- | --- |
| GET | `/api/model/metrics` | `model_metrics` | 查询 Logistic Regression 模型评估指标 |
| GET | `/api/model/predictions` | `model_predictions` | 查询模型预测样例 |

`/api/model/metrics` 示例返回：

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "algorithm": "Logistic Regression",
    "accuracy": 0.742,
    "auc": 0.781,
    "precision": 0.654,
    "recall": 0.516,
    "f1": 0.577,
    "trainCount": 160000,
    "testCount": 40000,
    "maxRows": 200000,
    "featureColumns": "I1-I13,C1-C5",
    "generatedAt": "2026-06-09T10:30:00Z",
    "mock": false
  }
}
```

`/api/model/predictions` 示例返回：

```json
{
  "code": 0,
  "message": "success",
  "data": [
    {
      "sampleId": 1,
      "label": 1.0,
      "prediction": 1.0,
      "probability": 0.83,
      "generatedAt": "2026-06-09T10:30:00Z",
      "mock": false
    }
  ]
}
```

当前模型训练使用 `I1-I13` 数值特征和 `C1-C5` 类别特征；类别特征使用 `StringIndexer`，再通过 `VectorAssembler` 与数值特征合并，最后使用 `Logistic Regression` 训练二分类模型。

## 返回格式

```json
{
  "code": 0,
  "message": "success",
  "data": {}
}
```

## 查询参数约定

- `limit`: 返回记录数，默认 20。
- `feature`: 特征名，如 `I1`、`C14`。
- `minCount`: CTR 分析中的最小样本过滤阈值，默认 100。

## 第一版开发策略

Spark 负责计算并写入 MongoDB；Spring Boot 只读取 MongoDB 聚合结果，不在接口层做大规模统计。功能 1 已提供 mock 数据兜底，MongoDB 没有数据或暂时不可用时，前端仍可展示页面。
