/*
 * Licensed to ObjectStyle LLC under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ObjectStyle LLC licenses
 * this file to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */

package io.bootique.jdbc.junit.sql;

import io.bootique.jdbc.junit.metadata.DbColumnMetadata;
import io.bootique.jdbc.junit.metadata.DbTableMetadata;

public class UpdateSetBuilder {

    protected ExecStatementBuilder builder;
    protected DbTableMetadata metadata;
    protected int setCount;

    /**
     * @deprecated in favor of {@link #UpdateSetBuilder(ExecStatementBuilder, DbTableMetadata)}, as without table
     * metadata, setting a column to null may fail on some databases (e.g., MySQL).
     */
    @Deprecated(since = "4.0", forRemoval = true)
    public UpdateSetBuilder(ExecStatementBuilder builder) {
        this(builder, null);
    }

    /**
     * @param metadata optional metadata of the table being updated. If present, it is used to determine the SQL
     *                 types of the "set" columns when the type is not specified explicitly.
     * @since 4.0
     */
    public UpdateSetBuilder(ExecStatementBuilder builder, DbTableMetadata metadata) {
        this.builder = builder;
        this.metadata = metadata;
    }

    /**
     * @return the number of updated records.
     */
    public int exec() {
        return builder.exec();
    }


    public UpdateSetBuilder set(String column, Object value) {
        int valueType = metadata != null ? metadata.getColumn(column).getType() : DbColumnMetadata.NO_TYPE;
        return set(column, value, valueType);
    }

    public UpdateSetBuilder set(String column, Object value, int valueType) {
        if (setCount++ > 0) {
            builder.append(", ");
        }

        builder.appendIdentifier(column)
                .append(" = ")
                .appendBinding(column, valueType, value);
        return this;
    }

    public ExecWhereBuilder where() {
        return new ExecWhereBuilder(builder);
    }

    public ExecWhereBuilder where(String column, Object value) {
        return where(column, DbColumnMetadata.NO_TYPE, value);
    }

    public ExecWhereBuilder where(String column, int valueType, Object value) {
        return where().andEq(column, valueType, value);
    }
}
