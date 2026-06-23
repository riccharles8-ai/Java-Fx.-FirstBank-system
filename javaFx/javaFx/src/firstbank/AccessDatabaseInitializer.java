package firstbank;

import com.healthmarketscience.jackcess.DatabaseBuilder;
import com.healthmarketscience.jackcess.Database.FileFormat;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class AccessDatabaseInitializer {
    public static void main(String[] args) {
        Path dbPath = Paths.get("FirstBankUganda.accdb");
        try {
            if (Files.exists(dbPath) && Files.size(dbPath) == 0) {
                Files.delete(dbPath);
            }
            File dbFile = dbPath.toFile();
            DatabaseBuilder.create(FileFormat.V2010, dbFile);
            System.out.println("Created Access database: " + dbFile.getAbsolutePath());
            System.out.println("File size: " + Files.size(dbPath) + " bytes");
        } catch (IOException e) {
            System.err.println("Failed to create Access database: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
