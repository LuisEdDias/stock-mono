package lat.luisdias.stock_app_main_service.stock.controllers.backup;

import lat.luisdias.stock_app_main_service.stock.dto.backup.BackupResult;
import lat.luisdias.stock_app_main_service.stock.services.backup.BackupService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/backups")
public class BackupController {

    private final BackupService backupService;

    public BackupController(BackupService backupService) {
        this.backupService = backupService;
    }

    @PostMapping("/manual")
    public ResponseEntity<BackupResult> manualBackup(
    ) {
        BackupResult result = backupService.createBackup();
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }
}
