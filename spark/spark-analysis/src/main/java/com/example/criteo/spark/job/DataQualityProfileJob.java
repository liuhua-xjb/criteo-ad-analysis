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

public class DataQualityProfileJob {

    private static final String DEFAULT_INPUT = "D:\\Downloads\\train.txt";
    private static final String DEFAULT_OUTPUT = "spark-output/profile";
    private static final String DEFAULT_MONGO_URI = "mongodb://localhost:27017";
    private static final String DEFAULT_MONGO_DATABASE = "criteo_ad_analysis";

    public static void main(String[] args) {
        JobConfig config = JobConfig.fromArgs(args);

        SparkSession spark = SparkSession.builder()
                .appName("Criteo Data Quality Profile")
                .master(System.getProperty("spark.master", "local[*]"))
                .config("spark.mongodb.write.connection.uri", config.mongoUri)
                .getOrCreate();

        try {
            Dataset<Row> raw = readCriteo(spark, config.inputPath);
            Dataset<Row> valid = raw.filter(functions.col("label").isin(0, 1)).cache();

            long total = valid.count();
            long clicks = valid.filter(functions.col("label").equalTo(1)).count();
            long nonClicks = total - clicks;
            double ctr = ratio(clicks, total);
            double positiveRatio = ratio(clicks, total);
            double negativeRatio = ratio(nonClicks, total);
            double negativePositiveRatio = clicks == 0 ? 0.0 : nonClicks * 1.0 / clicks;
            String generatedAt = Instant.now().toString();

            Dataset<Row> profileSummary = buildProfileSummary(
                    spark,
                    total,
                    clicks,
                    nonClicks,
                    ctr,
                    positiveRatio,
                    negativeRatio,
                    negativePositiveRatio,
                    config.inputPath,
                    generatedAt
            );
            Dataset<Row> missingStats = buildMissingStats(spark, valid, total, generatedAt);
            Dataset<Row> categoryCardinality = buildCategoryCardinality(spark, valid, total, generatedAt);

            writeJson(profileSummary, config.outputPath + "/profile_summary");
            writeJson(missingStats, config.outputPath + "/missing_stats");
            writeJson(categoryCardinality, config.outputPath + "/category_cardinality");

            writeMongo(profileSummary, config.mongoDatabase, "profile_summary");
            writeMongo(missingStats, config.mongoDatabase, "missing_stats");
            writeMongo(categoryCardinality, config.mongoDatabase, "category_cardinality");

            System.out.println("Data quality profile completed.");
            System.out.println("JSON output: " + config.outputPath);
            System.out.println("MongoDB database: " + config.mongoDatabase);
        } finally {
            spark.stop();
        }
    }

    private static Dataset<Row> readCriteo(SparkSession spark, String inputPath) {
        return spark.read()
                .option("sep", "\t")
                .option("header", "false")
                .option("mode", "PERMISSIVE")
                .schema(CriteoSchema.schema())
                .csv(inputPath);
    }

    private static Dataset<Row> buildProfileSummary(
            SparkSession spark,
            long total,
            long clicks,
            long nonClicks,
            double ctr,
            double positiveRatio,
            double negativeRatio,
            double negativePositiveRatio,
            String inputPath,
            String generatedAt
    ) {
        List<Row> rows = new ArrayList<Row>();
        rows.add(RowFactory.create(
                "profile_summary",
                total,
                clicks,
                nonClicks,
                ctr,
                positiveRatio,
                negativeRatio,
                negativePositiveRatio,
                inputPath,
                generatedAt
        ));

        StructType schema = new StructType(new StructField[]{
                new StructField("_id", DataTypes.StringType, false, Metadata.empty()),
                new StructField("totalSamples", DataTypes.LongType, false, Metadata.empty()),
                new StructField("clickSamples", DataTypes.LongType, false, Metadata.empty()),
                new StructField("nonClickSamples", DataTypes.LongType, false, Metadata.empty()),
                new StructField("overallCtr", DataTypes.DoubleType, false, Metadata.empty()),
                new StructField("positiveRatio", DataTypes.DoubleType, false, Metadata.empty()),
                new StructField("negativeRatio", DataTypes.DoubleType, false, Metadata.empty()),
                new StructField("negativePositiveRatio", DataTypes.DoubleType, false, Metadata.empty()),
                new StructField("sourcePath", DataTypes.StringType, false, Metadata.empty()),
                new StructField("generatedAt", DataTypes.StringType, false, Metadata.empty())
        });
        return spark.createDataFrame(rows, schema);
    }

    private static Dataset<Row> buildMissingStats(SparkSession spark, Dataset<Row> valid, long total, String generatedAt) {
        List<Row> rows = new ArrayList<Row>();
        for (String fieldName : CriteoSchema.allFields()) {
            Column missingCondition = functions.col(fieldName).isNull();
            if (fieldName.startsWith("C")) {
                missingCondition = missingCondition.or(functions.trim(functions.col(fieldName)).equalTo(""));
            }
            long missingCount = valid.filter(missingCondition).count();
            rows.add(RowFactory.create(
                    fieldName,
                    CriteoSchema.fieldType(fieldName),
                    missingCount,
                    ratio(missingCount, total),
                    total,
                    generatedAt
            ));
        }

        StructType schema = new StructType(new StructField[]{
                new StructField("fieldName", DataTypes.StringType, false, Metadata.empty()),
                new StructField("fieldType", DataTypes.StringType, false, Metadata.empty()),
                new StructField("missingCount", DataTypes.LongType, false, Metadata.empty()),
                new StructField("missingRate", DataTypes.DoubleType, false, Metadata.empty()),
                new StructField("totalSamples", DataTypes.LongType, false, Metadata.empty()),
                new StructField("generatedAt", DataTypes.StringType, false, Metadata.empty())
        });
        return spark.createDataFrame(rows, schema);
    }

    private static Dataset<Row> buildCategoryCardinality(SparkSession spark, Dataset<Row> valid, long total, String generatedAt) {
        List<Row> rows = new ArrayList<Row>();
        for (String fieldName : CriteoSchema.categoryFields()) {
            long distinctCount = valid
                    .filter(functions.col(fieldName).isNotNull()
                            .and(functions.trim(functions.col(fieldName)).notEqual("")))
                    .agg(functions.countDistinct(fieldName).alias("distinctCount"))
                    .first()
                    .getLong(0);
            rows.add(RowFactory.create(fieldName, distinctCount, total, generatedAt));
        }

        StructType schema = new StructType(new StructField[]{
                new StructField("fieldName", DataTypes.StringType, false, Metadata.empty()),
                new StructField("distinctCount", DataTypes.LongType, false, Metadata.empty()),
                new StructField("totalSamples", DataTypes.LongType, false, Metadata.empty()),
                new StructField("generatedAt", DataTypes.StringType, false, Metadata.empty())
        });
        return spark.createDataFrame(rows, schema);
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

    private static double ratio(long numerator, long denominator) {
        return denominator == 0 ? 0.0 : numerator * 1.0 / denominator;
    }

    private static final class JobConfig {
        private String inputPath;
        private String outputPath;
        private String mongoUri;
        private String mongoDatabase;

        private static JobConfig fromArgs(String[] args) {
            JobConfig config = new JobConfig();
            config.inputPath = args.length > 0 ? args[0] : DEFAULT_INPUT;
            config.outputPath = args.length > 1 ? args[1] : DEFAULT_OUTPUT;
            config.mongoUri = args.length > 2 ? args[2] : DEFAULT_MONGO_URI;
            config.mongoDatabase = args.length > 3 ? args[3] : DEFAULT_MONGO_DATABASE;
            return config;
        }
    }
}
