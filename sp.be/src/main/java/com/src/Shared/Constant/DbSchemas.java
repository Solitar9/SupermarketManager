package com.src.Shared.Constant;

// Tên schema PostgreSQL: mỗi module một schema để tách bảng theo nghiệp vụ
public final class DbSchemas {

    public static final String DEFAULT = "public";
    public static final String AUTH = "auth";
    public static final String CATALOG = "catalog";
    public static final String INVENTORY = "inventory";
    public static final String SALES = "sales";

    private DbSchemas() {
    }
}
