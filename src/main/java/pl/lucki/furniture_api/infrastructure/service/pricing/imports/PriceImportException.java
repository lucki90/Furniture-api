package pl.lucki.furniture_api.infrastructure.service.pricing.imports;

import pl.lucki.furniture_api.infrastructure.exception.BaseValidationException;

/**
 * Wyjątek rzucany podczas błędów importu cen.
 */
public class PriceImportException extends BaseValidationException {

    public PriceImportException(String message) {
        super(message);
    }

    public static PriceImportException unsupportedFileType(String filename) {
        return new PriceImportException("Unsupported file type: " + filename + ". Supported: .csv, .xlsx, .xls");
    }

    public static PriceImportException emptyFile() {
        return new PriceImportException("File is empty or contains no data rows");
    }

    public static PriceImportException parseError(String message) {
        return new PriceImportException("Failed to parse file: " + message);
    }
}
