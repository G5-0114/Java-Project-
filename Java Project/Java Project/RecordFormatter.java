import java.sql.Timestamp;

public class RecordFormatter {
    private static final String LINE = "------------------------------------------------------------";
    private static final int WIDTH = 80;

    public static String format(String[] labels, String[] values) {
        int labelWidth = 0;
        for (String label : labels) labelWidth = Math.max(labelWidth, label.length());
        String indent = String.format("%" + (labelWidth + 3) + "s", "");
        int valueWidth = WIDTH - labelWidth - 3;

        StringBuilder text = new StringBuilder(LINE);
        for (int index = 0; index < labels.length; index++) {
            String value = values[index] == null ? "-" : values[index];
            text.append('\n').append(String.format("%-" + labelWidth + "s : ", labels[index]));
            text.append(wrap(value, valueWidth, indent));
        }
        return text.toString();
    }

    public static String label(String columnName) {
        StringBuilder label = new StringBuilder();
        for (String word : columnName.toLowerCase().split("_")) {
            if (label.length() > 0) label.append(' ');
            if (word.equals("id")) label.append("ID");
            else if (label.length() == 0) label.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
            else label.append(word);
        }
        return label.toString();
    }

    public static String time(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toString().replaceAll("\\.0+$", "");
    }

    private static String wrap(String value, int width, String indent) {
        StringBuilder wrapped = new StringBuilder();
        int lineLength = 0;
        for (String word : value.split(" ")) {
            if (lineLength > 0 && lineLength + 1 + word.length() > width) {
                wrapped.append('\n').append(indent);
                lineLength = 0;
            } else if (lineLength > 0) {
                wrapped.append(' ');
                lineLength++;
            }
            wrapped.append(word);
            lineLength += word.length();
        }
        return wrapped.toString();
    }
}
