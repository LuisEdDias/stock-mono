package lat.luisdias.stock_app_main_service.stock.services.backup;

import lat.luisdias.stock_app_main_service.stock.dto.backup.BackupResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class StartupBackupRunner {

    private final BackupService backupService;
    private final Logger logger = LoggerFactory.getLogger(StartupBackupRunner.class);

    public StartupBackupRunner(BackupService backupService) {
        this.backupService = backupService;
    }

    @EventListener(ApplicationReadyEvent.class)
    private void runBackupOnStartup() {
        try {
            BackupResult result = backupService.createBackup();
            logger.info("Backup created: {}", result.localPath());
        } catch (Exception e) {
            logger.error("Backup creation failed", e);
        }
    }
}
