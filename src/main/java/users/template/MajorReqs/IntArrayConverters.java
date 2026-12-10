package users.template.MajorReqs;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.Arrays;

/*
    Notes:
        Databases have no column type for a Java int[] or int[][], so these converters store them as text.
        int[]   {1,0,1}         <-> "1,0,1"
        int[][] {{1,0},{0,0,1}} <-> "1,0;0,0,1"   (rows can be different lengths)
        Stopgap until completion is stored as rows of course ids.
 */
public final class IntArrayConverters {
    private IntArrayConverters() {}

    static String join(int[] row) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < row.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(row[i]);
        }
        return sb.toString();
    }

    static int[] split(String text) {
        if (text == null || text.isEmpty()) return new int[0];
        return Arrays.stream(text.split(",")).mapToInt(Integer::parseInt).toArray();
    }

    @Converter
    public static class Array implements AttributeConverter<int[], String> {
        @Override public String convertToDatabaseColumn(int[] value) { return value == null ? null : join(value); }
        @Override public int[] convertToEntityAttribute(String text) { return text == null ? null : split(text); }
    }

    @Converter
    public static class Matrix implements AttributeConverter<int[][], String> {
        @Override
        public String convertToDatabaseColumn(int[][] value) {
            if (value == null) return null;
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < value.length; i++) {
                if (i > 0) sb.append(';');
                sb.append(join(value[i]));
            }
            return sb.toString();
        }

        @Override
        public int[][] convertToEntityAttribute(String text) {
            if (text == null) return null;
            //-1 keeps empty trailing rows
            String[] rows = text.split(";", -1);
            int[][] result = new int[rows.length][];
            for (int i = 0; i < rows.length; i++) result[i] = split(rows[i]);
            return result;
        }
    }
}
