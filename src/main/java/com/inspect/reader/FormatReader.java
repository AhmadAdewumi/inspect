package com.inspect.reader;

import com.inspect.storage.ColumnarStore;

import java.io.FileNotFoundException;
import java.nio.file.Path;
import java.util.List;

public interface FormatReader {
    ColumnarStore read(Path filePath, List<String> columnsToRead);
}
