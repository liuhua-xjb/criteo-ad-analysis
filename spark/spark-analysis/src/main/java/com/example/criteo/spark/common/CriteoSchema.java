package com.example.criteo.spark.common;

import java.util.ArrayList;
import java.util.List;
import org.apache.spark.sql.types.DataTypes;
import org.apache.spark.sql.types.StructType;

public final class CriteoSchema {

    private CriteoSchema() {
    }

    public static StructType schema() {
        StructType schema = new StructType().add("label", DataTypes.IntegerType, true);
        for (int i = 1; i <= 13; i++) {
            schema = schema.add("I" + i, DataTypes.DoubleType, true);
        }
        for (int i = 1; i <= 26; i++) {
            schema = schema.add("C" + i, DataTypes.StringType, true);
        }
        return schema;
    }

    public static List<String> allFields() {
        List<String> fields = new ArrayList<String>();
        fields.add("label");
        fields.addAll(numericFields());
        fields.addAll(categoryFields());
        return fields;
    }

    public static List<String> numericFields() {
        List<String> fields = new ArrayList<String>();
        for (int i = 1; i <= 13; i++) {
            fields.add("I" + i);
        }
        return fields;
    }

    public static List<String> categoryFields() {
        List<String> fields = new ArrayList<String>();
        for (int i = 1; i <= 26; i++) {
            fields.add("C" + i);
        }
        return fields;
    }

    public static String fieldType(String fieldName) {
        if ("label".equals(fieldName)) {
            return "label";
        }
        if (fieldName.startsWith("I")) {
            return "numeric";
        }
        return "categorical";
    }
}
