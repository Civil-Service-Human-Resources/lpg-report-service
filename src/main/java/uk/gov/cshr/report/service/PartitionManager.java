package uk.gov.cshr.report.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import uk.gov.cshr.report.config.partitionManager.PartitionManagerProperties;
import uk.gov.cshr.report.repository.databaseManager.DatabaseManager;

import java.time.Clock;
import java.time.LocalDate;
import java.time.Period;

@RequiredArgsConstructor
@Service
@Slf4j
public class PartitionManager {

    private final Clock clock;
    private final DatabaseManager databaseManager;

    public void createPartitions(PartitionManagerProperties properties) {
        Integer partitionLookaheadInDays = properties.getPartitionLookaheadInDays();
        String tableName = properties.getTableName();
        log.info("Creating partitions for today and the next {} days, if they don't already exist", partitionLookaheadInDays);
        LocalDate current = LocalDate.now(clock);
        Period period = Period.of(0, 0, 1);
        for (int i = 0; i <= partitionLookaheadInDays; i++) {
            log.info("Trying to create partition for table '{}' for the date '{}'", tableName, current);
            String partitionName = String.format("%s_%s_%s_%s", tableName, current.getYear(), current.getMonthValue(), current.getDayOfMonth());
            log.info("Partition name: {}", partitionName);
            databaseManager.createTimePartition(partitionName, tableName, current, period,
                    properties.getIndexColumns());
            current = current.plus(period);
        }
    }

}
