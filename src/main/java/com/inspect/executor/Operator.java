package com.inspect.executor;

import com.inspect.storage.ColumnBatch;

/**
 * So we can plug in and chain the query ops in any order we want
 */
public interface Operator {
    ColumnBatch next();
}
