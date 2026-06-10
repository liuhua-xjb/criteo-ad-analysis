package com.example.criteo.spark.job;

import com.example.criteo.spark.common.CriteoSchema;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.apache.spark.sql.Column;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.RowFactory;
import org.apache.spark.sql.SaveMode;
import org.apache.spark.sql.SparkSession;
import org.apache.spark.sql.functions;
import org.apache.spark.sql.types.DataTypes;
import org.apache.spark.sql.types.Metadata;
import org.apache.spark.sql.types.StructField;
import org.apache.spark.sql.types.StructType;

public class FeatureCtrAnalysisJob {

    private static final String DEFAULT_INPUT = "D:\\Downloads\\train.txt";
    private static final String DEFAULT_OUTPUT = "spark-output/feature-ctr";
    private static final String DEFAULT_MONGO_URI = "mongodb://localhost:27017";
    private static final String DEFAULT_MONGO_DATABASE = "criteo_ad_analysis";
    private static final int DEFAULT_TOP_N = 20;

    public static void main(String[] args) {
        JobConfig config = JobConfig.fromArgs(args);

        SparkSession spark = SparkSession.builder()
                .appName("Criteo Feature CTR Analysis")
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

            Dataset<Row> valid = raw.filter(functions.col("label").isin(0, 1)).cache();
            long total = valid.count();
            long clicks = valid.filter(functions.col("label").equalTo(1)).count();
            double overallCtr = ratio(clicks, total);
            String generatedAt = Instant.now().toString();

            Dataset<Row> numericBins = buildNumericBins(valid, generatedAt);
            Dataset<Row> categoryTopValues = buildCategoryTopValues(spark, valid, config.topN, overallCtr, generatedAt);

            writeJson(numericBins, config.outputPath + "/numeric_feature_bins");
            writeJson(categoryTopValues, config.outputPath + "/categorical_feature_top_values");

            writeMongo(numericBins, config.mongoDatabase, "numeric_feature_bins");
            writeMongo(categoryTopValues, config.mongoDatabase, "categorical_feature_top_values");

            System.out.println("Feature CTR analysis completed.");
            System.out.println("JSON output: " + config.outputPath);
            System.out.println("TopN per categorical feature: " + config.topN);
        } finally {
            spark.stop();
        }
    }

    private static Dataset<Row> buildNumericBins(Dataset<Row> valid, String generatedAt) {
        Dataset<Row> result = null;
        for (String feature : CriteoSchema.numericFields()) {
            Column value = functions.col(feature);
            Column binLabel = functions.when(value.isNull(), "missing")
                    .when(value.equalTo(0), "0")
                    .when(value.between(1, 5), "1-5")
                    .when(value.between(6, 20), "6-20")
                    .when(value.between(21, 100), "21-100")
                    .otherwise("100+");
            Column binOrder = functions.when(value.isNull(), 0)
                    .when(value.equalTo(0), 1)
                    .when(value.between(1, 5), 2)
                    .when(value.between(6, 20), 3)
                    .when(value.between(21, 100), 4)
                    .otherwise(5);

            Dataset<Row> grouped = valid
                    .withColumn("feature", functions.lit(feature))
                    .withColumn("binLabel", binLabel)
                    .withColumn("binOrder", binOrder)
                    .groupBy("feature", "binLabel", "binOrder")
                    .agg(
                            functions.count(functions.lit(1)).alias("impressions"),
                            functions.sum(functions.col("label")).alias("clicks")
                    )
                    .withColumn("ctr", functions.col("clicks").divide(functions.col("impressions")))
                    .withColumn("generatedAt", functions.lit(generatedAt))
                    .select("feature", "binLabel", "binOrder", "impressions", "clicks", "ctr", "generatedAt");

            result = result == null ? grouped : result.unionByName(grouped);
        }
        return result.orderBy("feature", "binOrder");
    }

    private static Dataset<Row> buildCategoryTopValues(
            SparkSession spark,
            Dataset<Row> valid,
            int topN,
            double overallCtr,
            String generatedAt
    ) {
        List<Row> outputRows = new ArrayList<Row>();

        for (String feature : CriteoSchema.categoryFields()) {
            Dataset<Row> topValues = valid
                    .filter(functions.col(feature).isNotNull()
                            .and(functions.trim(functions.col(feature)).notEqual("")))
                    .groupBy(functions.col(feature).alias("featureValue"))
                    .agg(
                            functions.count(functions.lit(1)).alias("impressions"),
                            functions.sum(functions.col("label")).alias("clicks")
                    )
                    .orderBy(functions.desc("impressions"))
                    .limit(topN);

            List<Row> rows = topValues.collectAsList();
            double exposureThreshold = averageImpressions(rows);

            for (Row row : rows) {
                String featureValue = row.getString(0);
                long impressions = numberAsLong(row.get(1));
                long clicks = numberAsLong(row.get(2));
                double ctr = ratio(clicks, impressions);
                String type = classifyType(impressions, ctr, exposureThreshold, overallCtr);

                outputRows.add(RowFactory.create(
                        feature,
                        featureValue,
                        impressions,
                        clicks,
                        ctr,
                        type,
                        exposureThreshold,
                        overallCtr,
                        generatedAt
                ));
            }
        }

        StructType schema = new StructType(new StructField[]{
                new StructField("feature", DataTypes.StringType, false, Metadata.empty()),
                new StructField("featureValue", DataTypes.StringType, false, Metadata.empty()),
                new StructField("impressions", DataTypes.LongType, false, Metadata.empty()),
                new StructField("clicks", DataTypes.LongType, false, Metadata.empty()),
                new StructField("ctr", DataTypes.DoubleType, false, Metadata.empty()),
                new StructField("type", DataTypes.StringType, false, Metadata.empty()),
                new StructField("exposureThreshold", DataTypes.DoubleType, false, Metadata.empty()),
                new StructField("ctrThreshold", DataTypes.DoubleType, false, Metadata.empty()),
                new StructField("generatedAt", DataTypes.StringType, false, Metadata.empty())
        });

        return spark.createDataFrame(outputRows, schema).orderBy(functions.col("feature"), functions.desc("impressions"));
    }

    private static String classifyType(long impressions, double ctr, double exposureThreshold, double ctrThreshold) {
        boolean highExposure = impressions >= exposureThreshold;
        boolean highCtr = ctr >= ctrThreshold;
        if (highExposure && highCtr) {
            return "热门优质型";
        }
        if (highExposure) {
            return "曝光浪费型";
        }
        if (highCtr) {
            return "潜力增长型";
        }
        return "冷门低效型";
    }

    private static double averageImpressions(List<Row> rows) {
        if (rows == null || rows.isEmpty()) {
            return 0.0;
        }
        long sum = 0L;
        for (Row row : rows) {
            sum += numberAsLong(row.get(1));
        }
        return sum * 1.0 / rows.size();
    }

    private static long numberAsLong(Object value) {
        if (value == null) {
            return 0L;
        }
        return ((Number) value).longValue();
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
