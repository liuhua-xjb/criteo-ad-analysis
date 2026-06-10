package com.example.criteo.spark.job;

import com.example.criteo.spark.common.CriteoSchema;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.apache.spark.ml.Pipeline;
import org.apache.spark.ml.PipelineModel;
import org.apache.spark.ml.PipelineStage;
import org.apache.spark.ml.classification.LogisticRegression;
import org.apache.spark.ml.evaluation.BinaryClassificationEvaluator;
import org.apache.spark.ml.feature.StringIndexer;
import org.apache.spark.ml.feature.VectorAssembler;
import org.apache.spark.ml.linalg.Vector;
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

public class ClickPredictionModelJob {

    private static final String DEFAULT_INPUT = "D:\\Downloads\\train.txt";
    private static final String DEFAULT_OUTPUT = "spark-output/model";
    private static final String DEFAULT_MONGO_URI = "mongodb://localhost:27017";
    private static final String DEFAULT_MONGO_DATABASE = "criteo_ad_analysis";
    private static final int DEFAULT_PREDICTION_LIMIT = 50;
    private static final long DEFAULT_MAX_ROWS = 200000L;

    public static void main(String[] args) {
        JobConfig config = JobConfig.fromArgs(args);

        SparkSession spark = SparkSession.builder()
                .appName("Criteo Click Prediction Model")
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

            Dataset<Row> clean = clean(raw);
            if (config.maxRows > 0) {
                clean = clean.limit((int) config.maxRows);
            }
            clean = clean.cache();

            Dataset<Row>[] splits = clean.randomSplit(new double[]{0.8, 0.2}, 20260609L);
            Dataset<Row> train = splits[0].cache();
            Dataset<Row> test = splits[1].cache();

            Pipeline pipeline = buildPipeline();
            PipelineModel model = pipeline.fit(train);
            Dataset<Row> predictions = model.transform(test).cache();

            String generatedAt = Instant.now().toString();
            Dataset<Row> metrics = buildMetrics(spark, predictions, train.count(), test.count(), config.maxRows, generatedAt);
            Dataset<Row> predictionSamples = buildPredictionSamples(spark, predictions, config.predictionLimit, generatedAt);

            writeJson(metrics, config.outputPath + "/model_metrics");
            writeJson(predictionSamples, config.outputPath + "/model_predictions");

            writeMongo(metrics, config.mongoDatabase, "model_metrics");
            writeMongo(predictionSamples, config.mongoDatabase, "model_predictions");

            System.out.println("Click prediction model completed.");
            System.out.println("JSON output: " + config.outputPath);
            System.out.println("Max rows: " + config.maxRows + ", prediction samples: " + config.predictionLimit);
        } finally {
            spark.stop();
        }
    }

    private static Dataset<Row> clean(Dataset<Row> raw) {
        Dataset<Row> clean = raw.filter(functions.col("label").isin(0, 1))
                .withColumn("label", functions.col("label").cast("double"));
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
        return clean.selectExpr(selectedColumns());
    }

    private static String[] selectedColumns() {
        String[] columns = new String[19];
        columns[0] = "label";
        for (int i = 1; i <= 13; i++) {
            columns[i] = "I" + i;
        }
        for (int i = 1; i <= 5; i++) {
            columns[13 + i] = "C" + i;
        }
        return columns;
    }

    private static Pipeline buildPipeline() {
        List<PipelineStage> stages = new ArrayList<PipelineStage>();
        for (int i = 1; i <= 5; i++) {
            String feature = "C" + i;
            stages.add(new StringIndexer()
                    .setInputCol(feature)
                    .setOutputCol(feature + "_idx")
                    .setHandleInvalid("keep"));
        }

        String[] assemblerInputs = new String[18];
        for (int i = 1; i <= 13; i++) {
            assemblerInputs[i - 1] = "I" + i;
        }
        for (int i = 1; i <= 5; i++) {
            assemblerInputs[12 + i] = "C" + i + "_idx";
        }

        stages.add(new VectorAssembler()
                .setInputCols(assemblerInputs)
                .setOutputCol("features")
                .setHandleInvalid("keep"));
        stages.add(new LogisticRegression()
                .setFeaturesCol("features")
                .setLabelCol("label")
                .setMaxIter(20)
                .setRegParam(0.01)
                .setElasticNetParam(0.0));

        return new Pipeline().setStages(stages.toArray(new PipelineStage[stages.size()]));
    }

    private static Dataset<Row> buildMetrics(
            SparkSession spark,
            Dataset<Row> predictions,
            long trainCount,
            long testCount,
            long maxRows,
            String generatedAt
    ) {
        long tp = predictions.filter(functions.col("label").equalTo(1.0).and(functions.col("prediction").equalTo(1.0))).count();
        long tn = predictions.filter(functions.col("label").equalTo(0.0).and(functions.col("prediction").equalTo(0.0))).count();
        long fp = predictions.filter(functions.col("label").equalTo(0.0).and(functions.col("prediction").equalTo(1.0))).count();
        long fn = predictions.filter(functions.col("label").equalTo(1.0).and(functions.col("prediction").equalTo(0.0))).count();

        double accuracy = ratio(tp + tn, testCount);
        double precision = ratio(tp, tp + fp);
        double recall = ratio(tp, tp + fn);
        double f1 = precision + recall == 0.0 ? 0.0 : 2.0 * precision * recall / (precision + recall);
        double auc = 0.0;
        if (testCount > 0) {
            try {
                auc = new BinaryClassificationEvaluator()
                        .setLabelCol("label")
                        .setRawPredictionCol("rawPrediction")
                        .setMetricName("areaUnderROC")
                        .evaluate(predictions);
            } catch (Exception ignored) {
                auc = 0.0;
            }
        }

        List<Row> rows = new ArrayList<Row>();
        rows.add(RowFactory.create(
                "logistic_regression",
                "Logistic Regression",
                accuracy,
                auc,
                precision,
                recall,
                f1,
                trainCount,
                testCount,
                maxRows,
                "I1-I13,C1-C5",
                generatedAt
        ));

        StructType schema = new StructType(new StructField[]{
                new StructField("_id", DataTypes.StringType, false, Metadata.empty()),
                new StructField("algorithm", DataTypes.StringType, false, Metadata.empty()),
                new StructField("accuracy", DataTypes.DoubleType, false, Metadata.empty()),
                new StructField("auc", DataTypes.DoubleType, false, Metadata.empty()),
                new StructField("precision", DataTypes.DoubleType, false, Metadata.empty()),
                new StructField("recall", DataTypes.DoubleType, false, Metadata.empty()),
                new StructField("f1", DataTypes.DoubleType, false, Metadata.empty()),
                new StructField("trainCount", DataTypes.LongType, false, Metadata.empty()),
                new StructField("testCount", DataTypes.LongType, false, Metadata.empty()),
                new StructField("maxRows", DataTypes.LongType, false, Metadata.empty()),
                new StructField("featureColumns", DataTypes.StringType, false, Metadata.empty()),
                new StructField("generatedAt", DataTypes.StringType, false, Metadata.empty())
        });
        return spark.createDataFrame(rows, schema);
    }

    private static Dataset<Row> buildPredictionSamples(
            SparkSession spark,
            Dataset<Row> predictions,
            int predictionLimit,
            String generatedAt
    ) {
        List<Row> sourceRows = predictions
                .select("label", "prediction", "probability")
                .limit(predictionLimit)
                .collectAsList();

        List<Row> rows = new ArrayList<Row>();
        int index = 1;
        for (Row source : sourceRows) {
            double label = ((Number) source.get(0)).doubleValue();
            double prediction = ((Number) source.get(1)).doubleValue();
            Vector probabilityVector = source.getAs(2);
            double probability = probabilityVector.size() > 1 ? probabilityVector.apply(1) : probabilityVector.apply(0);
            rows.add(RowFactory.create(index, label, prediction, probability, generatedAt));
            index++;
        }

        StructType schema = new StructType(new StructField[]{
                new StructField("sampleId", DataTypes.IntegerType, false, Metadata.empty()),
                new StructField("label", DataTypes.DoubleType, false, Metadata.empty()),
                new StructField("prediction", DataTypes.DoubleType, false, Metadata.empty()),
                new StructField("probability", DataTypes.DoubleType, false, Metadata.empty()),
                new StructField("generatedAt", DataTypes.StringType, false, Metadata.empty())
        });
        return spark.createDataFrame(rows, schema);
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
        private int predictionLimit;
        private long maxRows;

        private static JobConfig fromArgs(String[] args) {
            JobConfig config = new JobConfig();
            config.inputPath = args.length > 0 ? args[0] : DEFAULT_INPUT;
            config.outputPath = args.length > 1 ? args[1] : DEFAULT_OUTPUT;
            config.mongoUri = args.length > 2 ? args[2] : DEFAULT_MONGO_URI;
            config.mongoDatabase = args.length > 3 ? args[3] : DEFAULT_MONGO_DATABASE;
            config.predictionLimit = args.length > 4 ? Integer.parseInt(args[4]) : DEFAULT_PREDICTION_LIMIT;
            config.maxRows = args.length > 5 ? Long.parseLong(args[5]) : DEFAULT_MAX_ROWS;
            return config;
        }
    }
}
