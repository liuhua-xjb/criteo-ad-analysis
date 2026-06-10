package com.example.criteo.spark.job;

import com.example.criteo.spark.common.CriteoSchema;
import java.time.Instant;
import org.apache.spark.sql.Column;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SaveMode;
import org.apache.spark.sql.SparkSession;
import org.apache.spark.sql.functions;

public class PatternAnalysisJob {

    private static final String DEFAULT_INPUT = "D:\\Downloads\\train.txt";
    private static final String DEFAULT_OUTPUT = "spark-output/pattern";
    private static final String DEFAULT_MONGO_URI = "mongodb://localhost:27017";
    private static final String DEFAULT_MONGO_DATABASE = "criteo_ad_analysis";
    private static final int DEFAULT_TOP_N = 10;

    public static void main(String[] args) {
        JobConfig config = JobConfig.fromArgs(args);

        SparkSession spark = SparkSession.builder()
                .appName("Criteo Pattern Analysis")
                .master(System.getProperty("spark.master", "local[*]"))
                .config("spark.mongodb.write.connection.uri", config.mongoUri)
                .getOrCreate();

        try {
            Dataset<Row> raw = spark.read()
                    .option("sep", "\t")
                    .option("header", "false")
                    .option("mode", "PERMISSIVE")
                    .schema(CriteoSchema.schema())
                    .csv(config.inputPath);

            Dataset<Row> clean = clean(raw).cache();
            long total = clean.count();
            long clicks = clean.filter(functions.col("label").equalTo(1)).count();
            double globalCtr = ratio(clicks, total);
            String generatedAt = Instant.now().toString();

            Dataset<Row> featureCombinations = buildFeatureCombinations(clean, globalCtr, generatedAt, config.topN);
            Dataset<Row> anomalyPatterns = buildAnomalyPatterns(clean, globalCtr, generatedAt, config.topN);

            writeJson(featureCombinations, config.outputPath + "/feature_combination_ctr");
            writeJson(anomalyPatterns, config.outputPath + "/anomaly_click_patterns");

            writeMongo(featureCombinations, config.mongoDatabase, "feature_combination_ctr");
            writeMongo(anomalyPatterns, config.mongoDatabase, "anomaly_click_patterns");

            System.out.println("Pattern analysis completed.");
            System.out.println("JSON output: " + config.outputPath);
            System.out.println("TopN per group: " + config.topN);
        } finally {
            spark.stop();
        }
    }

    private static Dataset<Row> clean(Dataset<Row> raw) {
        Dataset<Row> clean = raw.filter(functions.col("label").isin(0, 1));
        for (String field : CriteoSchema.numericFields()) {
            clean = clean.withColumn(field, functions.coalesce(functions.col(field), functions.lit(0.0)));
        }
        for (String field : CriteoSchema.categoryFields()) {
            clean = clean.withColumn(
                    field,
                    functions.when(functions.col(field).isNull()
                                    .or(functions.trim(functions.col(field)).equalTo("")),
                            "missing")
                            .otherwise(functions.col(field))
            );
        }
        return clean;
    }

    private static Dataset<Row> buildFeatureCombinations(
            Dataset<Row> clean,
            double globalCtr,
            String generatedAt,
            int topN
    ) {
        Dataset<Row> combined = null;
        combined = union(combined, aggregateCombination(clean, "C1+C2", functions.concat_ws("|", functions.col("C1"), functions.col("C2"))));
        combined = union(combined, aggregateCombination(clean, "C1+C3", functions.concat_ws("|", functions.col("C1"), functions.col("C3"))));
        combined = union(combined, aggregateCombination(clean, "C2+C5", functions.concat_ws("|", functions.col("C2"), functions.col("C5"))));
        combined = union(combined, aggregateCombination(clean, "I1区间+C1", functions.concat_ws("|", numericBin("I1"), functions.col("C1"))));
        combined = union(combined, aggregateCombination(clean, "I2区间+C2", functions.concat_ws("|", numericBin("I2"), functions.col("C2"))));

        double exposureThreshold = averageImpressions(combined);

        Dataset<Row> base = combined
                .withColumn("globalCtr", functions.lit(globalCtr))
                .withColumn("exposureThreshold", functions.lit(exposureThreshold))
                .withColumn("generatedAt", functions.lit(generatedAt))
                .select("combinationName", "combinationValue", "impressions", "clicks", "ctr", "globalCtr", "exposureThreshold", "generatedAt");

        Dataset<Row> highCtr = base
                .orderBy(functions.desc("ctr"), functions.desc("impressions"))
                .limit(topN)
                .withColumn("rankType", functions.lit("高CTR组合"));
        Dataset<Row> highExposureLowCtr = base.filter(functions.col("impressions").geq(exposureThreshold)
                        .and(functions.col("ctr").lt(globalCtr * 0.8)))
                .orderBy(functions.desc("impressions"))
                .limit(topN)
                .withColumn("rankType", functions.lit("高曝光低CTR组合"));
        Dataset<Row> lowExposureHighCtr = base.filter(functions.col("impressions").lt(exposureThreshold)
                        .and(functions.col("ctr").geq(globalCtr * 1.2)))
                .orderBy(functions.desc("ctr"))
                .limit(topN)
                .withColumn("rankType", functions.lit("低曝光高CTR组合"));

        return highCtr.unionByName(highExposureLowCtr).unionByName(lowExposureHighCtr)
                .select("combinationName", "combinationValue", "impressions", "clicks", "ctr", "rankType", "globalCtr", "exposureThreshold", "generatedAt");
    }

    private static Dataset<Row> aggregateCombination(Dataset<Row> clean, String name, Column valueColumn) {
        return clean.withColumn("combinationName", functions.lit(name))
                .withColumn("combinationValue", valueColumn)
                .groupBy("combinationName", "combinationValue")
                .agg(
                        functions.count(functions.lit(1)).alias("impressions"),
                        functions.sum(functions.col("label")).alias("clicks")
                )
                .withColumn("ctr", functions.col("clicks").divide(functions.col("impressions")))
                .filter(functions.col("impressions").gt(1));
    }

    private static Dataset<Row> buildAnomalyPatterns(
            Dataset<Row> clean,
            double globalCtr,
            String generatedAt,
            int topN
    ) {
        Dataset<Row> candidates = null;
        candidates = union(candidates, aggregateFeature(clean, "C1", functions.col("C1")));
        candidates = union(candidates, aggregateFeature(clean, "C2", functions.col("C2")));
        candidates = union(candidates, aggregateFeature(clean, "C3", functions.col("C3")));
        candidates = union(candidates, aggregateFeature(clean, "C5", functions.col("C5")));
        candidates = union(candidates, aggregateFeature(clean, "I1区间", numericBin("I1")));
        candidates = union(candidates, aggregateFeature(clean, "I2区间", numericBin("I2")));

        double exposureThreshold = averageImpressions(candidates);
        double highExposureThreshold = Math.max(20.0, exposureThreshold);
        double sparseThreshold = Math.max(3.0, exposureThreshold * 0.2);

        Dataset<Row> highExposureLowClick = candidates
                .filter(functions.col("impressions").geq(highExposureThreshold)
                        .and(functions.col("ctr").lt(globalCtr * 0.5)))
                .withColumn("abnormalType", functions.lit("高曝光低点击异常"))
                .withColumn("reason", functions.lit("曝光量高于阈值，但 CTR 低于全局 CTR 的 50%"))
                .orderBy(functions.desc("impressions"))
                .limit(topN);

        Dataset<Row> abnormalHighClick = candidates
                .filter(functions.col("impressions").geq(highExposureThreshold)
                        .and(functions.col("ctr").gt(globalCtr * 1.8)))
                .withColumn("abnormalType", functions.lit("异常高点击模式"))
                .withColumn("reason", functions.lit("曝光量达到阈值，CTR 高于全局 CTR 的 1.8 倍"))
                .orderBy(functions.desc("ctr"))
                .limit(topN);

        Dataset<Row> sparseHighClick = candidates
                .filter(functions.col("impressions").lt(sparseThreshold)
                        .and(functions.col("clicks").gt(0))
                        .and(functions.col("ctr").geq(0.9)))
                .withColumn("abnormalType", functions.lit("极端稀疏高点击模式"))
                .withColumn("reason", functions.lit("曝光量较低，但 CTR 接近 100%"))
                .orderBy(functions.desc("ctr"))
                .limit(topN);

        return highExposureLowClick
                .unionByName(abnormalHighClick)
                .unionByName(sparseHighClick)
                .withColumn("globalCtr", functions.lit(globalCtr))
                .withColumn("generatedAt", functions.lit(generatedAt))
                .select("featureName", "featureValue", "impressions", "clicks", "ctr", "globalCtr", "abnormalType", "reason", "generatedAt");
    }

    private static Dataset<Row> aggregateFeature(Dataset<Row> clean, String featureName, Column valueColumn) {
        return clean.withColumn("featureName", functions.lit(featureName))
                .withColumn("featureValue", valueColumn.cast("string"))
                .groupBy("featureName", "featureValue")
                .agg(
                        functions.count(functions.lit(1)).alias("impressions"),
                        functions.sum(functions.col("label")).alias("clicks")
                )
                .withColumn("ctr", functions.col("clicks").divide(functions.col("impressions")))
                .filter(functions.col("impressions").gt(0));
    }

    private static Column numericBin(String field) {
        Column value = functions.col(field);
        return functions.when(value.isNull(), "missing")
                .when(value.equalTo(0), "0")
                .when(value.between(1, 5), "1-5")
                .when(value.between(6, 20), "6-20")
                .when(value.between(21, 100), "21-100")
                .otherwise("100+");
    }

    private static Dataset<Row> union(Dataset<Row> left, Dataset<Row> right) {
        return left == null ? right : left.unionByName(right);
    }

    private static double averageImpressions(Dataset<Row> dataset) {
        Row row = dataset.agg(functions.avg(functions.col("impressions")).alias("avgImpressions")).first();
        if (row == null || row.isNullAt(0)) {
            return 0.0;
        }
        return row.getDouble(0);
    }

    private static double ratio(long numerator, long denominator) {
        return denominator == 0 ? 0.0 : numerator * 1.0 / denominator;
    }

    private static void writeJson(Dataset<Row> dataset, String outputPath) {
        dataset.coalesce(1).write().mode(SaveMode.Overwrite).json(outputPath);
    }

    private static void writeMongo(Dataset<Row> dataset, String database, String collection) {
        try {
            dataset.write()
                    .format("mongodb")
                    .mode(SaveMode.Overwrite)
                    .option("database", database)
                    .option("collection", collection)
                    .save();
            System.out.println("Wrote MongoDB collection: " + collection);
        } catch (Exception ex) {
            System.out.println("MongoDB write skipped for collection " + collection + ": " + ex.getMessage());
        }
    }

    private static final class JobConfig {
        private String inputPath;
        private String outputPath;
        private String mongoUri;
        private String mongoDatabase;
        private int topN;

        private static JobConfig fromArgs(String[] args) {
            JobConfig config = new JobConfig();
            config.inputPath = args.length > 0 ? args[0] : DEFAULT_INPUT;
            config.outputPath = args.length > 1 ? args[1] : DEFAULT_OUTPUT;
            config.mongoUri = args.length > 2 ? args[2] : DEFAULT_MONGO_URI;
            config.mongoDatabase = args.length > 3 ? args[3] : DEFAULT_MONGO_DATABASE;
            config.topN = args.length > 4 ? Integer.parseInt(args[4]) : DEFAULT_TOP_N;
            return config;
        }
    }
}
