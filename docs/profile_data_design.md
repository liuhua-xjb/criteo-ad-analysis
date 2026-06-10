# 功能 1 MongoDB 数据结构

## `profile_summary`

保存数据集整体规模、点击率和样本不平衡信息。每次 Spark 作业覆盖写入一条汇总记录。

```json
{
  "_id": "profile_summary",
  "totalSamples": 45840617,
  "clickSamples": 11745438,
  "nonClickSamples": 34095179,
  "overallCtr": 0.256226,
  "positiveRatio": 0.256226,
  "negativeRatio": 0.743774,
  "negativePositiveRatio": 2.902833,
  "sourcePath": "D:\\Downloads\\train.txt",
  "generatedAt": "2026-06-09T10:30:00Z"
}
```

字段说明：

- `overallCtr`: 点击样本数 / 总样本数。
- `positiveRatio`: 正样本比例，即点击样本比例。
- `negativeRatio`: 负样本比例，即未点击样本比例。
- `negativePositiveRatio`: 负样本数 / 正样本数，用于说明样本不平衡程度。

## `missing_stats`

保存 40 个字段的缺失画像。每个字段一条文档。

```json
{
  "_id": "665f1f0a0000000000000001",
  "fieldName": "I1",
  "fieldType": "numeric",
  "missingCount": 20793556,
  "missingRate": 0.4536,
  "totalSamples": 45840617,
  "generatedAt": "2026-06-09T10:30:00Z"
}
```

`fieldType` 取值：

- `label`
- `numeric`
- `categorical`

## `category_cardinality`

保存 C1-C26 每个类别特征的 distinct 取值数量。每个类别特征一条文档。

```json
{
  "_id": "665f1f0a0000000000000002",
  "fieldName": "C14",
  "distinctCount": 2626431,
  "totalSamples": 45840617,
  "generatedAt": "2026-06-09T10:30:00Z"
}
```
