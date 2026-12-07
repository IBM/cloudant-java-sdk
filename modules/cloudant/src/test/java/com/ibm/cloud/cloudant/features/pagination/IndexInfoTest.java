/**
 * © Copyright IBM Corporation 2026. All Rights Reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except
 * in compliance with the License. You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the License
 * is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express
 * or implied. See the License for the specific language governing permissions and limitations under
 * the License.
 */

package com.ibm.cloud.cloudant.features.pagination;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.testng.Assert;
import org.testng.annotations.Test;
import com.ibm.cloud.cloudant.features.MockCloudant.MockError;
import com.ibm.cloud.cloudant.features.MockCloudant.MockInstruction;
import com.ibm.cloud.cloudant.features.MockCloudant.QueuedSupplier;
import com.ibm.cloud.cloudant.features.pagination.PaginationTestHelpers.MockPagerCloudant;
import com.ibm.cloud.cloudant.features.pagination.PaginationTestHelpers.TestIndexInfoResult;
import com.ibm.cloud.cloudant.v1.model.IndexInfoResult;
import com.ibm.cloud.cloudant.v1.model.PostIndexInfoOptions;

public class IndexInfoTest {

  private static PostIndexInfoOptions.Builder requiredOptionsBuilder() {
    return new PostIndexInfoOptions.Builder("example-database");
  }

  private static PostIndexInfoOptions options(long limit) {
    return requiredOptionsBuilder().limit(limit).build();
  }

  /**
   * Make a client that returns a result with each of the given bookmarks in turn.
   */
  private static MockPagerCloudant<IndexInfoResult> mockClient(String... bookmarks) {
    List<MockInstruction<IndexInfoResult>> instructions = new ArrayList<>();
    for (String bookmark : bookmarks) {
      instructions.add(new MockInstruction<IndexInfoResult>(new TestIndexInfoResult(bookmark)));
    }
    return new MockPagerCloudant<IndexInfoResult>(new QueuedSupplier<>(instructions));
  }

  private static List<String> bookmarksOf(List<IndexInfoResult> results) {
    List<String> bookmarks = new ArrayList<>();
    for (IndexInfoResult result : results) {
      bookmarks.add(result.getBookmark());
    }
    return bookmarks;
  }

  // Check validation is wired
  @Test
  public void testValidationEnabled() {
    PostIndexInfoOptions tooLow = options(OptionsHandler.MIN_LIMIT - 1);
    PostIndexInfoOptions tooHigh = options(OptionsHandler.MAX_LIMIT + 1);
    Assert.assertThrows(IllegalArgumentException.class,
        () -> Pagination.newPagination(mockClient(), tooLow));
    Assert.assertThrows(IllegalArgumentException.class,
        () -> Pagination.newPagination(mockClient(), tooHigh));
  }

  // The keys option is invalid for pagination
  @Test
  void testKeysInvalid() {
    PostIndexInfoOptions opts =
        requiredOptionsBuilder().limit(5).keys(Arrays.asList("_design/a", "_design/b")).build();
    IllegalArgumentException e = Assert.expectThrows(IllegalArgumentException.class,
        () -> Pagination.newPagination(mockClient(), opts));
    Assert.assertTrue(e.getMessage().contains("'keys'"),
        "The exception message should name the invalid option.");
  }

  // The key option is invalid for pagination
  @Test
  void testKeyInvalid() {
    PostIndexInfoOptions opts = requiredOptionsBuilder().limit(5).key("_design/a").build();
    IllegalArgumentException e = Assert.expectThrows(IllegalArgumentException.class,
        () -> Pagination.newPagination(mockClient(), opts));
    Assert.assertTrue(e.getMessage().contains("'key'"),
        "The exception message should name the invalid option.");
  }

  // Test page size default
  @Test
  void testDefaultPageSize() {
    IndexInfoPageIterator iterator =
        new IndexInfoPageIterator(mockClient(), requiredOptionsBuilder().build());
    Assert.assertEquals(iterator.pageSize, 200, "The page size should be the default limit.");
  }

  // Test page size limit
  @Test
  void testLimitPageSize() {
    IndexInfoPageIterator iterator = new IndexInfoPageIterator(mockClient(), options(42));
    Assert.assertEquals(iterator.pageSize, 42, "The page size should be the supplied limit.");
  }

  // A null bookmark means there are no more pages
  @Test
  void testSinglePageNullBookmark() {
    IndexInfoPageIterator iterator = new IndexInfoPageIterator(mockClient((String) null), options(5));
    Assert.assertTrue(iterator.hasNext(), "hasNext() should be true before the first page.");
    List<IndexInfoResult> page = iterator.next();
    Assert.assertEquals(page.size(), 1, "A page should contain a single IndexInfoResult.");
    Assert.assertFalse(iterator.hasNext(), "hasNext() should be false for a null bookmark.");
  }

  // An empty bookmark means there are no more pages
  @Test
  void testSinglePageEmptyBookmark() {
    IndexInfoPageIterator iterator = new IndexInfoPageIterator(mockClient(""), options(5));
    List<IndexInfoResult> page = iterator.next();
    Assert.assertEquals(page.size(), 1, "A page should contain a single IndexInfoResult.");
    Assert.assertFalse(iterator.hasNext(), "hasNext() should be false for an empty bookmark.");
  }

  // A non-empty bookmark means there is another page, even though the page has only one item
  @Test
  void testNextPageWithBookmark() {
    IndexInfoPageIterator iterator =
        new IndexInfoPageIterator(mockClient("bookmark1", null), options(5));
    List<IndexInfoResult> firstPage = iterator.next();
    Assert.assertEquals(firstPage.size(), 1, "A page should contain a single IndexInfoResult.");
    Assert.assertEquals(firstPage.get(0).getBookmark(), "bookmark1");
    Assert.assertTrue(iterator.hasNext(), "hasNext() should be true for a non-empty bookmark.");
    Assert.assertEquals(iterator.nextPageOptionsRef.get().startKey(), "bookmark1",
        "The bookmark should be used as the startKey for the next page.");
    List<IndexInfoResult> secondPage = iterator.next();
    Assert.assertEquals(secondPage.size(), 1, "A page should contain a single IndexInfoResult.");
    Assert.assertNull(secondPage.get(0).getBookmark());
    Assert.assertFalse(iterator.hasNext(), "hasNext() should be false after the last page.");
  }

  // Skip is only applicable to the first request
  @Test
  void testSkipRemovedForSubsequentPages() {
    long expectedSkip = 17;
    PostIndexInfoOptions opts = requiredOptionsBuilder().limit(5).skip(expectedSkip).build();
    IndexInfoPageIterator iterator = new IndexInfoPageIterator(mockClient("bookmark1", null), opts);
    Assert.assertEquals(iterator.nextPageOptionsRef.get().skip(), expectedSkip,
        "The skip should equal the user provided skip.");
    iterator.next();
    Assert.assertNull(iterator.nextPageOptionsRef.get().skip(),
        "Skip should not be set for the next page.");
    iterator.next();
  }

  // Check all the Pagination accessors for multiple pages
  @Test
  void testPager() {
    Pager<IndexInfoResult> pager =
        Pagination.newPagination(mockClient("a", "b", null), options(5)).pager();
    List<IndexInfoResult> all = pager.getAll();
    Assert.assertEquals(bookmarksOf(all), Arrays.asList("a", "b", null),
        "There should be one result per page.");
  }

  @Test
  void testPages() {
    int pageCount = 0;
    for (List<IndexInfoResult> page : Pagination
        .newPagination(mockClient("a", "b", null), options(5)).pages()) {
      Assert.assertEquals(page.size(), 1, "A page should contain a single IndexInfoResult.");
      pageCount++;
    }
    Assert.assertEquals(pageCount, 3, "There should be the expected number of pages.");
  }

  @Test
  void testPageStream() {
    long pageCount = Pagination.newPagination(mockClient("a", "b", null), options(5)).pageStream()
        .peek(page -> Assert.assertEquals(page.size(), 1)).count();
    Assert.assertEquals(pageCount, 3, "There should be the expected number of pages.");
  }

  @Test
  void testRows() {
    List<String> bookmarks = new ArrayList<>();
    for (IndexInfoResult row : Pagination.newPagination(mockClient("a", "b", ""), options(5))
        .rows()) {
      bookmarks.add(row.getBookmark());
    }
    Assert.assertEquals(bookmarks, Arrays.asList("a", "b", ""),
        "There should be one row per page.");
  }

  @Test
  void testRowStream() {
    List<IndexInfoResult> rows = new ArrayList<>();
    Pagination.newPagination(mockClient("a", "b", null), options(5)).rowStream()
        .forEach(rows::add);
    Assert.assertEquals(bookmarksOf(rows), Arrays.asList("a", "b", null),
        "There should be one row per page.");
  }

  // An error on a subsequent page is propagated
  @Test
  void testErrorOnSecondPage() {
    List<MockInstruction<IndexInfoResult>> instructions = new ArrayList<>();
    instructions.add(new MockInstruction<IndexInfoResult>(new TestIndexInfoResult("a")));
    instructions.add(new MockInstruction<IndexInfoResult>(MockError.TERMINAL_404));
    Pagination<PostIndexInfoOptions, IndexInfoResult> pagination = Pagination.newPagination(
        new MockPagerCloudant<IndexInfoResult>(new QueuedSupplier<>(instructions)), options(5));
    Pager<IndexInfoResult> pager = pagination.pager();
    Assert.assertEquals(pager.getNext().size(), 1);
    Assert.assertThrows(MockError.TERMINAL_404.getExceptionClass(), pager::getNext);
  }

}
