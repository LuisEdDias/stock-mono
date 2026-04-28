package lat.luisdias.stock_app_main_service.stock.services.backup;

import lat.luisdias.stock_app_main_service.stock.dto.backup.BackupResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BackupService {

    private static final DateTimeFormatter TS =
            DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss").withZone(ZoneOffset.UTC);

    @Value("${app.storage.backup-local-dir}")
    private String backupDir;

    @Value("${spring.datasource.host}")
    private String dbHost;

    @Value("${spring.datasource.port}")
    private String dbPort;

    @Value("${spring.datasource.username}")
    private String dbUsername;

    @Value("${spring.datasource.password}")
    private String dbPassword;

    @Value("${spring.datasource.db-name}")
    private String dbName;

    public BackupResult createBackup() {
        try {
            Files.createDirectories(Path.of(backupDir));
        } catch (IOException e) {
            throw new IllegalStateException("Create backup directory failed.", e);
        }

        Instant now = Instant.now();
        String timestamp = TS.format(now);
        String fileName = "stock_app_" + timestamp + ".dump";
        Path outputPath = Path.of(backupDir, fileName);

        executePgDump(outputPath);

        return new BackupResult(
                fileName,
                outputPath.toAbsolutePath().toString(),
                now
        );
    }

    private void executePgDump(Path outputPath) {
        List<String> command = List.of(
                "pg_dump",
                "-h", dbHost,
                "-p", dbPort,
                "-U", dbUsername,
                "-d", dbName,
                "-Fc",
                "-f", outputPath.toString()
        );

        ProcessBuilder pb = new ProcessBuilder(command);
        pb.environment().put("PGPASSWORD", dbPassword);
        pb.redirectErrorStream(true);

        try {
            Process process = pb.start();

            String output;
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {
                output = reader.lines().collect(Collectors.joining(System.lineSeparator()));
            }

            int exitCode = process.waitFor();
            if (exitCode != 0) {
                throw new IllegalStateException("pg_dump failed: " + output);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Error trying execute pg_dump.", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Backup aborted", e);
        }
    }
}
