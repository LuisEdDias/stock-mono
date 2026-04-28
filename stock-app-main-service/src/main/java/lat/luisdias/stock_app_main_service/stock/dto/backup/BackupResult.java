package lat.luisdias.stock_app_main_service.stock.dto.backup;

import java.time.Instant;

public record BackupResult(
        String fileName,
        String localPath,
        Instant createdAt
) {
}
