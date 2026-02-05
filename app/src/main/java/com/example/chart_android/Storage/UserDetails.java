package com.example.chart_android.Storage;

public class UserDetails {
    public static final String USER_TABLE_NAME = "chart_user";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_USERNAME = "username";
    public static final String COLUMN_PASSWORD = "password";
    public static final String COLUMN_ACCESSCODE = "accesscode";

    private long id;
    private String username;
    private String password;
    private String accesscode;

    public static final String CREATE_USER_TABLE = "CREATE TABLE " + USER_TABLE_NAME + "("
            + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_USERNAME + " TEXT,"
            + COLUMN_PASSWORD + " TEXT,"
            + COLUMN_ACCESSCODE + " TEXT "
            + ")";

    public UserDetails(String username, String password, String accesscode) {
        this.username = username;
        this.password = password;
        this.accesscode = accesscode;
    }

    public UserDetails() {
        //Empty constructor
    }

    public static String getUserTableName() {
        return USER_TABLE_NAME;
    }

    public static String getColumnId() {
        return COLUMN_ID;
    }

    public static String getColumnUsername() {
        return COLUMN_USERNAME;
    }

    public static String getColumnPassword() {
        return COLUMN_PASSWORD;
    }

    public static String getColumnAccesscode() {
        return COLUMN_ACCESSCODE;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getAccesscode() {
        return accesscode;
    }

    public void setAccesscode(String accesscode) {
        this.accesscode = accesscode;
    }

    public static String getCreateUserTable() {
        return CREATE_USER_TABLE;
    }

}
