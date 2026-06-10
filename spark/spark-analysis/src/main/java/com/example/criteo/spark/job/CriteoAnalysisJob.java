package com.example.criteo.spark.job;

import com.example.criteo.spark.common.CriteoSchema;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.apache.spark.sql.functions;

public class CriteoAnalysisJob {

    public static void main(String[] args) {
        String inputPath = args.length > 0 ? args[0] : "D:\\Downloads\\train.txt";

        SparkSession spark = SparkSession.builder()
                .appName("Criteo Ad Click Analysis")
                .master(System.getProperty("spark.master", "local[*]"))
                .getOrCreate();

        try {
            Dataset<Row> criteo = spark.read()
                    .option("sep", "\t")
                    .option("header", "false")
                    .schema(CriteoSchema.schema())
                    .csv(inputPath);

            criteo.cache();

            long total = criteo.count();
            long clicks = criteo.filter(functions.col("label").equalTo(1)).count();
            long nonClicks = total - clicks;
            double ctr = total == 0 ? 0.0 : clicks * 1.0 / total;

            System.out.printf("Input: %s%n", inputPath);
            System.out.printf("Total samples: %d%n", total);
            System.out.printf("Clicks: %d%n", clicks);
            System.out.printf("Non-clicks: %d%n", nonClicks);
            System.out.printf("CTR: %.6f%n", ctr);
        } finally {
            spark.stop();
        }
    }
}
