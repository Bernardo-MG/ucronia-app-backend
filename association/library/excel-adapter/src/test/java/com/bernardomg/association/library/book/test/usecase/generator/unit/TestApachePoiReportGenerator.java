
package com.bernardomg.association.library.book.test.usecase.generator.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bernardomg.association.library.book.domain.model.FictionBook;
import com.bernardomg.association.library.book.domain.model.GameBook;
import com.bernardomg.association.library.book.test.configuration.factory.FictionBooks;
import com.bernardomg.association.library.book.test.configuration.factory.GameBooks;
import com.bernardomg.association.library.book.usecase.generator.ApachePoiReportGenerator;
import com.bernardomg.association.library.book.usecase.generator.ApachePoiWorkbookGenerator;
import com.bernardomg.association.library.book.usecase.generator.LibraryApachePoiWorkbookLoader;

@ExtendWith(MockitoExtension.class)
@DisplayName("ApachePoiReportGenerator - getReport")
class TestApachePoiReportGenerator {

    @Mock
    private ApachePoiWorkbookGenerator     excelGenerator;

    @InjectMocks
    private ApachePoiReportGenerator       generator;

    @Mock
    private LibraryApachePoiWorkbookLoader workbookLoader;

    @Test
    @DisplayName("When a workbook is generated, then it is loaded and returned as an Excel stream")
    void testGetReport() throws IOException {
        final List<GameBook>        gameBooks;
        final List<FictionBook>     fictionBooks;
        final Workbook              workbook;
        final ByteArrayOutputStream result;

        // GIVEN
        gameBooks = List.of(GameBooks.full());
        fictionBooks = List.of(FictionBooks.full());
        workbook = new XSSFWorkbook();

        given(excelGenerator.generateWorkbook()).willReturn(workbook);

        // WHEN
        result = generator.getReport(gameBooks, fictionBooks);

        // THEN
        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(result)
                .as("When a workbook is generated, then it is loaded and returned as an Excel stream")
                .isNotNull();
            softly.assertThat(result.size())
                .as("When a workbook is generated, then it is loaded and returned as an Excel stream")
                .isPositive();
        });
    }

}
