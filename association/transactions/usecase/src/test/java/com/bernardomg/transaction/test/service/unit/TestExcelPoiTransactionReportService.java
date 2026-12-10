
package com.bernardomg.transaction.test.service.unit;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import java.io.ByteArrayInputStream;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.TimeZone;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.util.LocaleUtil;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bernardomg.association.transaction.domain.model.Transaction;
import com.bernardomg.association.transaction.domain.repository.TransactionRepository;
import com.bernardomg.association.transaction.usecase.service.ExcelPoiTransactionReportService;

@ExtendWith(MockitoExtension.class)
@DisplayName("ExcelPoiTransactionReportService - getReport")
class TestExcelPoiTransactionReportService {

    @Mock
    private TransactionRepository transactionRepository;

    @ParameterizedTest
    @CsvSource({ "Europe/Madrid, 2026-01-14T23:00:00Z, 2026-01-15",
            "Europe/Madrid, 2026-07-14T22:00:00Z, 2026-07-15",
            "Europe/Madrid, 2026-11-30T23:00:00Z, 2026-12-01",
            "Europe/Madrid, 2026-07-15T10:00:00Z, 2026-07-15",
            "UTC, 2026-07-14T22:00:00Z, 2026-07-14" })
    @DisplayName("The transaction date is exported in the report time zone")
    void testGetReport_Date(final String zone, final String timestamp, final String expectedDate) throws Exception {
        final ExcelPoiTransactionReportService service;
        final TimeZone                         previousZone;
        final Cell                             cell;

        // GIVEN
        service = new ExcelPoiTransactionReportService(transactionRepository, ZoneId.of(zone));
        given(transactionRepository.findAll(any()))
            .willReturn(List.of(new Transaction(1L, Instant.parse(timestamp), 10F, "Transaction")));

        previousZone = LocaleUtil.getUserTimeZone();
        LocaleUtil.setUserTimeZone(TimeZone.getTimeZone("UTC"));
        try (final XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(service.getReport()
            .toByteArray()))) {
            // WHEN
            cell = workbook.getSheetAt(0)
                .getRow(1)
                .getCell(1);

            // THEN
            Assertions.assertThat(DateUtil.isCellDateFormatted(cell))
                .isTrue();
            Assertions.assertThat(cell.getLocalDateTimeCellValue())
                .isEqualTo(LocalDate.parse(expectedDate)
                    .atStartOfDay());
            Assertions.assertThat(cell.getCellStyle()
                .getDataFormatString())
                .isEqualTo("dd/MM/yyyy");
        } finally {
            LocaleUtil.setUserTimeZone(previousZone);
        }
    }

}
