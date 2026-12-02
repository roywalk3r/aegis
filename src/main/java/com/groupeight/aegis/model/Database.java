package com.groupeight.aegis.model;

import io.github.cdimascio.dotenv.Dotenv;

import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Connection;

public class Database {
    private static final Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();

    public static void main(String[] args) throws SQLException, ClassNotFoundException {

    }
    private static String databaseUrl() {
        String url = System.getenv("DATABASE_URL");
        return url != null && !url.isBlank() ? url : dotenv.get("DATABASE_URL");
    }

    public static  Connection connect() throws SQLException{
        String url = databaseUrl();
        if (url == null || url.isBlank()){
            throw new IllegalStateException("DATABASE_URL is missing");
        }
        return   DriverManager.getConnection(url);
    }
}
