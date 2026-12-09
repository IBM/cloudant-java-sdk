/*
 * (C) Copyright IBM Corp. 2026.
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except in compliance with
 * the License. You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the License is distributed on
 * an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the License for the
 * specific language governing permissions and limitations under the License.
 */

package com.ibm.cloud.cloudant.v1.model;

import java.util.ArrayList;
import java.util.List;

import com.ibm.cloud.sdk.core.service.model.GenericModel;

/**
 * The postIndexInfo options.
 */
public class PostIndexInfoOptions extends GenericModel {

  public interface Type {
    /** search. */
    String SEARCH = "search";
    /** view. */
    String VIEW = "view";
  }

  protected String db;
  protected Boolean descending;
  protected String endKey;
  protected Boolean inclusiveEnd;
  protected String key;
  protected List<String> keys;
  protected Long limit;
  protected Long skip;
  protected String startKey;
  protected List<String> type;

  /**
   * Builder.
   */
  public static class Builder {
    private String db;
    private Boolean descending;
    private String endKey;
    private Boolean inclusiveEnd;
    private String key;
    private List<String> keys;
    private Long limit;
    private Long skip;
    private String startKey;
    private List<String> type;

    /**
     * Instantiates a new Builder from an existing PostIndexInfoOptions instance.
     *
     * @param postIndexInfoOptions the instance to initialize the Builder with
     */
    private Builder(PostIndexInfoOptions postIndexInfoOptions) {
      this.db = postIndexInfoOptions.db;
      this.descending = postIndexInfoOptions.descending;
      this.endKey = postIndexInfoOptions.endKey;
      this.inclusiveEnd = postIndexInfoOptions.inclusiveEnd;
      this.key = postIndexInfoOptions.key;
      this.keys = postIndexInfoOptions.keys;
      this.limit = postIndexInfoOptions.limit;
      this.skip = postIndexInfoOptions.skip;
      this.startKey = postIndexInfoOptions.startKey;
      this.type = postIndexInfoOptions.type;
    }

    /**
     * Instantiates a new builder.
     */
    public Builder() {
    }

    /**
     * Instantiates a new builder with required properties.
     *
     * @param db the db
     */
    public Builder(String db) {
      this.db = db;
    }

    /**
     * Builds a PostIndexInfoOptions.
     *
     * @return the new PostIndexInfoOptions instance
     */
    public PostIndexInfoOptions build() {
      return new PostIndexInfoOptions(this);
    }

    /**
     * Adds a new element to keys.
     *
     * @param keys the new element to be added
     * @return the PostIndexInfoOptions builder
     */
    public Builder addKeys(String keys) {
      com.ibm.cloud.sdk.core.util.Validator.notNull(keys,
        "keys cannot be null");
      if (this.keys == null) {
        this.keys = new ArrayList<String>();
      }
      this.keys.add(keys);
      return this;
    }

    /**
     * Adds a new element to type.
     *
     * @param type the new element to be added
     * @return the PostIndexInfoOptions builder
     */
    public Builder addType(String type) {
      com.ibm.cloud.sdk.core.util.Validator.notNull(type,
        "type cannot be null");
      if (this.type == null) {
        this.type = new ArrayList<String>();
      }
      this.type.add(type);
      return this;
    }

    /**
     * Set the db.
     *
     * @param db the db
     * @return the PostIndexInfoOptions builder
     */
    public Builder db(String db) {
      this.db = db;
      return this;
    }

    /**
     * Set the descending.
     *
     * @param descending the descending
     * @return the PostIndexInfoOptions builder
     */
    public Builder descending(Boolean descending) {
      this.descending = descending;
      return this;
    }

    /**
     * Set the endKey.
     *
     * @param endKey the endKey
     * @return the PostIndexInfoOptions builder
     */
    public Builder endKey(String endKey) {
      this.endKey = endKey;
      return this;
    }

    /**
     * Set the inclusiveEnd.
     *
     * @param inclusiveEnd the inclusiveEnd
     * @return the PostIndexInfoOptions builder
     */
    public Builder inclusiveEnd(Boolean inclusiveEnd) {
      this.inclusiveEnd = inclusiveEnd;
      return this;
    }

    /**
     * Set the key.
     *
     * @param key the key
     * @return the PostIndexInfoOptions builder
     */
    public Builder key(String key) {
      this.key = key;
      return this;
    }

    /**
     * Set the keys.
     * Existing keys will be replaced.
     *
     * @param keys the keys
     * @return the PostIndexInfoOptions builder
     */
    public Builder keys(List<String> keys) {
      this.keys = keys;
      return this;
    }

    /**
     * Set the limit.
     *
     * @param limit the limit
     * @return the PostIndexInfoOptions builder
     */
    public Builder limit(long limit) {
      this.limit = limit;
      return this;
    }

    /**
     * Set the skip.
     *
     * @param skip the skip
     * @return the PostIndexInfoOptions builder
     */
    public Builder skip(long skip) {
      this.skip = skip;
      return this;
    }

    /**
     * Set the startKey.
     *
     * @param startKey the startKey
     * @return the PostIndexInfoOptions builder
     */
    public Builder startKey(String startKey) {
      this.startKey = startKey;
      return this;
    }

    /**
     * Set the type.
     * Existing type will be replaced.
     *
     * @param type the type
     * @return the PostIndexInfoOptions builder
     */
    public Builder type(List<String> type) {
      this.type = type;
      return this;
    }
  }

  protected PostIndexInfoOptions() { }

  protected PostIndexInfoOptions(Builder builder) {
    com.ibm.cloud.sdk.core.util.Validator.notEmpty(builder.db,
      "db cannot be empty");
    db = builder.db;
    descending = builder.descending;
    endKey = builder.endKey;
    inclusiveEnd = builder.inclusiveEnd;
    key = builder.key;
    keys = builder.keys;
    limit = builder.limit;
    skip = builder.skip;
    startKey = builder.startKey;
    type = builder.type;
  }

  /**
   * New builder.
   *
   * @return a PostIndexInfoOptions builder
   */
  public Builder newBuilder() {
    return new Builder(this);
  }

  /**
   * Gets the db.
   *
   * Path parameter to specify the database name.
   *
   * @return the db
   */
  public String db() {
    return db;
  }

  /**
   * Gets the descending.
   *
   * Parameter to specify whether to return the documents in descending by key order.
   *
   * @return the descending
   */
  public Boolean descending() {
    return descending;
  }

  /**
   * Gets the endKey.
   *
   * Schema for a document ID.
   *
   * @return the endKey
   */
  public String endKey() {
    return endKey;
  }

  /**
   * Gets the inclusiveEnd.
   *
   * Parameter to specify whether to include the specified end key in the result.
   *
   * @return the inclusiveEnd
   */
  public Boolean inclusiveEnd() {
    return inclusiveEnd;
  }

  /**
   * Gets the key.
   *
   * Schema for a document ID.
   *
   * @return the key
   */
  public String key() {
    return key;
  }

  /**
   * Gets the keys.
   *
   * Schema for a list of document IDs.
   *
   * @return the keys
   */
  public List<String> keys() {
    return keys;
  }

  /**
   * Gets the limit.
   *
   * Parameter to specify the number of returned documents to limit the result to.
   *
   * @return the limit
   */
  public Long limit() {
    return limit;
  }

  /**
   * Gets the skip.
   *
   * Parameter to specify the number of records before starting to return the results.
   *
   * @return the skip
   */
  public Long skip() {
    return skip;
  }

  /**
   * Gets the startKey.
   *
   * Schema for a document ID.
   *
   * @return the startKey
   */
  public String startKey() {
    return startKey;
  }

  /**
   * Gets the type.
   *
   * Index types to filter results by. If omitted, the response includes all index types.
   *
   * @return the type
   */
  public List<String> type() {
    return type;
  }
}

