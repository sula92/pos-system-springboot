package com.idet.pos.service;

import com.idet.pos.dto.ItemDTO;
import com.idet.pos.dto.ItemExcelRowDTO;
import com.idet.pos.exception.InvalidRequestException;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

@Service
public class ItemExcelImportService {

    private static final Logger logger = Logger.getLogger(ItemExcelImportService.class.getName());

    @Autowired
    private ItemService itemService;

    public List<ItemDTO> importFromXlsx(MultipartFile file) {
        validateFile(file);

        List<ItemDTO> importedItems = new ArrayList<>();
        DataFormatter formatter = new DataFormatter();

        try (InputStream inputStream = file.getInputStream();
             Workbook workbook = WorkbookFactory.create(inputStream)) {

            Sheet sheet = workbook.getSheetAt(0);
            if (sheet == null) {
                throw new InvalidRequestException("Workbook does not contain any sheet");
            }

            for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row == null || isRowEmpty(row, formatter)) {
                    continue;
                }

                ItemExcelRowDTO rowDTO = mapRow(row, formatter);
                ItemDTO saved = itemService.saveItem(new ItemDTO(rowDTO.getCode(), rowDTO.getDescription(), rowDTO.getUnitPrice()));
                importedItems.add(saved);
            }

            if (importedItems.isEmpty()) {
                throw new InvalidRequestException("No item data rows found in the uploaded file");
            }

            logger.info("Imported items from xlsx file. count=" + importedItems.size());
            return importedItems;
        } catch (IOException ex) {
            throw new InvalidRequestException("Unable to read uploaded XLSX file");
        }
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidRequestException("XLSX file is required");
        }

        String fileName = file.getOriginalFilename();
        if (fileName == null || !fileName.toLowerCase().endsWith(".xlsx")) {
            throw new InvalidRequestException("Only .xlsx files are supported");
        }
    }

    private ItemExcelRowDTO mapRow(Row row, DataFormatter formatter) {
        int excelRowNumber = row.getRowNum() + 1;

        String code = readRequiredString(row.getCell(0), formatter, "code", excelRowNumber);
        String description = readRequiredString(row.getCell(1), formatter, "description", excelRowNumber);
        double unitPrice = readRequiredDouble(row.getCell(2), formatter, "unitPrice", excelRowNumber);

        return new ItemExcelRowDTO(code, description, unitPrice);
    }

    private String readRequiredString(Cell cell, DataFormatter formatter, String columnName, int rowNumber) {
        String value = cell == null ? "" : formatter.formatCellValue(cell).trim();
        if (value.isEmpty()) {
            throw new InvalidRequestException("Row " + rowNumber + ": " + columnName + " is required");
        }
        return value;
    }

    private double readRequiredDouble(Cell cell, DataFormatter formatter, String columnName, int rowNumber) {
        if (cell == null) {
            throw new InvalidRequestException("Row " + rowNumber + ": " + columnName + " is required");
        }

        double value;
        if (cell.getCellType() == CellType.NUMERIC) {
            value = cell.getNumericCellValue();
        } else {
            String cellText = formatter.formatCellValue(cell).trim();
            if (cellText.isEmpty()) {
                throw new InvalidRequestException("Row " + rowNumber + ": " + columnName + " is required");
            }
            try {
                value = Double.parseDouble(cellText.replace(",", ""));
            } catch (NumberFormatException ex) {
                throw new InvalidRequestException("Row " + rowNumber + ": " + columnName + " must be a valid number");
            }
        }

        if (value < 0) {
            throw new InvalidRequestException("Row " + rowNumber + ": unitPrice must be zero or positive");
        }

        return value;
    }

    private boolean isRowEmpty(Row row, DataFormatter formatter) {
        for (int columnIndex = 0; columnIndex <= 2; columnIndex++) {
            Cell cell = row.getCell(columnIndex);
            if (cell != null && !formatter.formatCellValue(cell).trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }
}


