/**
 * The MIT License (MIT)
 * <p>
 * Copyright (c) 2022-2025 Bernardo Martínez Garrido
 * <p>
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 * <p>
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 * <p>
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package com.bernardomg.association.transaction.usecase.service;

import java.io.ByteArrayOutputStream;
import java.time.ZoneId;
import java.util.Objects;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.bernardomg.association.transaction.domain.model.Transaction;
import com.bernardomg.association.transaction.domain.repository.TransactionRepository;
import com.bernardomg.excel.ExcelParsing;
import com.bernardomg.pagination.domain.Sorting;

import jakarta.transaction.Transactional;

@Transactional
public final class ExcelPoiTransactionReportService implements TransactionReportService {

    /**
     * Logger for the class.
     */
    private static final Logger         log = LoggerFactory.getLogger(ExcelPoiTransactionReportService.class);

    private final TransactionRepository transactionRepository;

    private final ZoneId                zone;

    public ExcelPoiTransactionReportService(final TransactionRepository transactionRepo, final ZoneId reportZone) {
        super();

        transactionRepository = Objects.requireNonNull(transactionRepo);
        zone = Objects.requireNonNull(reportZone);
    }

    @Override
    public final ByteArrayOutputStream getReport() {
        final Iterable<Transaction> transactions;
        final Workbook              workbook;
        final Sorting               sort;

        log.debug("Creating excel");

        workbook = generateWorkbook();

        sort = Sorting.asc("date", "index", "description");
        transactions = transactionRepository.findAll(sort);
        loadWorkbook(workbook, transactions);

        return ExcelParsing.toStream(workbook);
    }

    private final Workbook generateWorkbook() {
        final XSSFWorkbook workbook;
        final Sheet        sheet;
        final Row          header;
        final CellStyle    headerStyle;
        final XSSFFont     font;
        Cell               headerCell;

        workbook = new XSSFWorkbook();

        sheet = workbook.createSheet("Transacciones");
        sheet.setColumnWidth(0, 3000);
        sheet.setColumnWidth(1, 3000);
        sheet.setColumnWidth(2, 4000);
        sheet.setColumnWidth(3, 15000);

        header = sheet.createRow(0);

        headerStyle = workbook.createCellStyle();

        font = workbook.createFont();
        font.setFontName("Arial");
        font.setFontHeightInPoints((short) 16);
        font.setBold(true);
        headerStyle.setFont(font);

        headerCell = header.createCell(0);
        headerCell.setCellValue("Índice");
        headerCell.setCellStyle(headerStyle);

        headerCell = header.createCell(1);
        headerCell.setCellValue("Fecha");
        headerCell.setCellStyle(headerStyle);

        headerCell = header.createCell(2);
        headerCell.setCellValue("Importe");
        headerCell.setCellStyle(headerStyle);

        headerCell = header.createCell(3);
        headerCell.setCellValue("Descripción");
        headerCell.setCellStyle(headerStyle);

        return workbook;
    }

    private final void loadWorkbook(final Workbook workbook, final Iterable<Transaction> transactions) {
        final CellStyle  style;
        final CellStyle  dateStyle;
        final CellStyle  decimalStyle;
        final Sheet      sheet;
        final DataFormat df;
        int              index;
        Row              row;
        Cell             cell;

        df = workbook.createDataFormat();

        style = workbook.createCellStyle();
        style.setWrapText(true);

        dateStyle = workbook.createCellStyle();
        dateStyle.setWrapText(true);
        dateStyle.setDataFormat(df.getFormat("dd/MM/yyyy"));

        decimalStyle = workbook.createCellStyle();
        decimalStyle.setWrapText(true);
        decimalStyle.setDataFormat(workbook.createDataFormat()
            .getFormat("0.00"));

        sheet = workbook.getSheetAt(0);
        index = 1;
        for (final Transaction transaction : transactions) {
            row = sheet.createRow(index);

            cell = row.createCell(0);
            cell.setCellValue(transaction.index());
            cell.setCellStyle(style);

            cell = row.createCell(1);
            cell.setCellValue(transaction.date()
                .atZone(zone)
                .toLocalDate());
            cell.setCellStyle(dateStyle);

            cell = row.createCell(2);
            cell.setCellValue(transaction.amount());
            cell.setCellStyle(decimalStyle);

            cell = row.createCell(3);
            cell.setCellValue(transaction.description());
            cell.setCellStyle(style);

            index++;
        }

    }

}
