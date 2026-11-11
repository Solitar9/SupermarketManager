package com.src.Shared.Config;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.logging.Formatter;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import java.util.logging.StreamHandler;

// Mặc định Java ghi log ra System.err nên IntelliJ tô đỏ toàn bộ.
// Lớp này chuyển log sang System.out và tô màu theo mức: INFO xanh lá, WARNING vàng, SEVERE đỏ
public final class LoggerConfig {

    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String RED = "\u001B[31m";
    private static final String RESET = "\u001B[0m";

    private LoggerConfig() {
    }

    // Gọi ở dòng đầu tiên của Main, trước khi có log nào được ghi
    public static void configure() {
        Formatter formatter = new Formatter() {
            @Override
            public String format(LogRecord record) {
                int level = record.getLevel().intValue();
                String color = level >= Level.SEVERE.intValue() ? RED
                        : level >= Level.WARNING.intValue() ? YELLOW
                        : GREEN;
                String loggerName = record.getLoggerName() == null ? "" : record.getLoggerName();
                String shortName = loggerName.substring(loggerName.lastIndexOf('.') + 1);
                // Định dạng: 2026-11-11 10:30:00 INFO    [AuthServiceImpl] nội dung log
                String line = String.format("%1$tF %1$tT %2$-7s [%3$s] %4$s%n",
                        record.getMillis(), record.getLevel().getName(), shortName, formatMessage(record));
                if (record.getThrown() != null) {
                    StringWriter stackTrace = new StringWriter();
                    record.getThrown().printStackTrace(new PrintWriter(stackTrace));
                    line += stackTrace;
                }
                return color + line + RESET;
            }
        };

        // Ghi ra System.out và đẩy ra màn hình ngay sau mỗi dòng log
        StreamHandler handler = new StreamHandler(System.out, formatter) {
            @Override
            public synchronized void publish(LogRecord record) {
                super.publish(record);
                flush();
            }
        };
        // Ghi chữ tiếng Việt bằng UTF-8, khớp với bảng mã của cửa sổ Run trong IntelliJ
        try {
            handler.setEncoding(StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException e) {
            throw new IllegalStateException(e);
        }

        Logger root = Logger.getLogger("");
        for (Handler oldHandler : root.getHandlers()) {
            root.removeHandler(oldHandler);
        }
        root.addHandler(handler);
    }
}
