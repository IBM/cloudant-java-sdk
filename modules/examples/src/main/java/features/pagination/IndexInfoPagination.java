/**
 * © Copyright IBM Corporation 2026. All Rights Reserved.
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
package features.pagination;

import java.util.List;
import com.ibm.cloud.cloudant.v1.Cloudant;
import com.ibm.cloud.cloudant.v1.model.IndexInfoResult;
import com.ibm.cloud.cloudant.v1.model.PostIndexInfoOptions;
import com.ibm.cloud.cloudant.v1.model.SearchIndexInformation;
import com.ibm.cloud.cloudant.v1.model.ViewIndexInformation;
import com.ibm.cloud.cloudant.features.pagination.Pager;
import com.ibm.cloud.cloudant.features.pagination.Pagination;

public class IndexInfoPagination {

  public static void main(String[] args) {

    // Initialize service
    Cloudant service = Cloudant.newInstance();

    // Setup options
    PostIndexInfoOptions options = new PostIndexInfoOptions.Builder()
      .db("products") // Database name
      .limit(5) // limit option sets the page size as a number of design documents
      .build();

    // Create pagination
    Pagination<PostIndexInfoOptions, IndexInfoResult> pagination = Pagination.newPagination(service, options);
    // pagination can be reused without side-effects as a factory for iterables, streams or pagers
    // options are fixed at pagination creation time

    // Note: each page contains a single IndexInfoResult row.
    // The IndexInfoResult has the view and search index information for
    // up to 50 design documents (the limit option) in that page.

    // Option: iterate pages
    // Ideal for using an enhanced for loop with each page.
    // The Iterable returned from pages() is reusable in that
    // calling iterator() returns a new iterator each time.
    // The returned iterators, however, are single use.
    for (List<IndexInfoResult> page : pagination.pages()) {
      // Do something with page
    }

    // Option: stream pages
    // Ideal for lazy functional processing of pages and total page limits
    pagination.pageStream() // a new stream of the pages
      .limit(20) // use Java stream limit to get only the first 20 pages (different from 5 limit used for page size)
      .forEach(page -> {  // stream operations e.g. terminal forEach
        // Do something with page
      });

    // Option: iterate rows
    // Ideal for using an enhanced for loop with each row.
    // The Iterable returned from rows() is reusable in that
    // calling iterator() returns a new iterator each time.
    // The returned iterators, however, are single use.
    for (IndexInfoResult row : pagination.rows()) {
      // Do something with row
      // Get information about all search indexes
      List<SearchIndexInformation> searchIndexes = row.getSearchIndexes();
      // Get information about all view indexes
      List<ViewIndexInformation> viewIndexes = row.getViewIndexes();
    }

    // Option: stream rows
    // Ideal for lazy functional processing of rows and total row limits
    pagination.rowStream() // a new stream of the rows
      .limit(20) // use Java stream limit to cap at 20 rows (20 page requests of 50 design documents each in this example)
      .forEach(row -> {  // stream operations e.g. terminal forEach
        // Do something with row
      });

    // Option: use pager next page
    // For retrieving one page at a time with a method call.
    Pager<IndexInfoResult> pagePager = pagination.pager();
    if (pagePager.hasNext()) {
      List<IndexInfoResult> page = pagePager.getNext();
      // Do something with page
    }

    // Option: use pager all results
    // For retrieving all result rows in a single list
    // Note: all result rows may be very large!
    // Preferably use streams/iterables instead of getAll for memory efficiency with large result sets.
    Pager<IndexInfoResult> allPager = pagination.pager();
    List<IndexInfoResult> allRows = allPager.getAll();
    for (IndexInfoResult row : allRows) {
      // Do something with row
    }

  }

}
