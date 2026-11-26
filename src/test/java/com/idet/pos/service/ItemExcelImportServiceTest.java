package com.idet.pos.service;

import com.idet.pos.dto.ItemDTO;
import com.idet.pos.exception.InvalidRequestException;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ItemExcelImportServiceTest {

    @Mock
    private ItemService itemService;

    @InjectMocks
    private ItemExcelImportService itemExcelImportService;

    @Test
    void importFromXlsx_withValidFile_mapsRowsAndPersistsItems() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "items.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                buildWorkbookBytes()
        );

        when(itemService.saveItem(any(ItemDTO.class))).thenAnswer(invocation -> invocation.getArgument(0));

        List<ItemDTO> imported = itemExcelImportService.importFromXlsx(file);

        assertEquals(2, imported.size());
        assertEquals("I001", imported.get(0).getCode());
        assertEquals("Rice 1kg", imported.get(0).getDescription());
        assertEquals(250.00, imported.get(0).getUnitPrice());
        assertEquals("I002", imported.get(1).getCode());

        verify(itemService, times(2)).saveItem(any(ItemDTO.class));
    }

    @Test
    void importFromXlsx_withWrongExtension_throwsInvalidRequestException() {
        MockMultipartFile file = new MockMultipartFile("file", "items.csv", "text/csv", "code,description,unitPrice".getBytes());

        assertThrows(InvalidRequestException.class, () -> itemExcelImportService.importFromXlsx(file));

        verify(itemService, never()).saveItem(any(ItemDTO.class));
    }

    private byte[] buildWorkbookBytes() throws IOException {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            XSSFSheet sheet = workbook.createSheet("Items");
            sheet.createRow(0).createCell(0).setCellValue("code");
            sheet.getRow(0).createCell(1).setCellValue("description");
            sheet.getRow(0).createCell(2).setCellValue("unitPrice");

            sheet.createRow(1).createCell(0).setCellValue("I001");
            sheet.getRow(1).createCell(1).setCellValue("Rice 1kg");
            sheet.getRow(1).createCell(2).setCellValue(250.00);

            sheet.createRow(2).createCell(0).setCellValue("I002");
            sheet.getRow(2).createCell(1).setCellValue("Sugar 1kg");
            sheet.getRow(2).createCell(2).setCellValue(180.50);

            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }
}


