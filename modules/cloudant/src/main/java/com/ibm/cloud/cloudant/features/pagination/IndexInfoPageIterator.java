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

package com.ibm.cloud.cloudant.features.pagination;

import java.util.Collections;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import com.ibm.cloud.cloudant.v1.Cloudant;
import com.ibm.cloud.cloudant.v1.model.IndexInfoResult;
import com.ibm.cloud.cloudant.v1.model.PostIndexInfoOptions;
import com.ibm.cloud.cloudant.v1.model.PostIndexInfoOptions.Builder;
import com.ibm.cloud.sdk.core.http.ServiceCall;

final class IndexInfoPageIterator extends BookmarkPageIterator<Builder, PostIndexInfoOptions,
      IndexInfoResult, IndexInfoResult> {

  IndexInfoPageIterator(Cloudant client, PostIndexInfoOptions options) {
    super(client, options, OptionsHandler.POST_INDEX_INFO);
  }

  @Override
  protected boolean getHasNextFrom(IndexInfoResult result, List<IndexInfoResult> items, long pageSize) {
    String bookmark = result.getBookmark();
    return bookmark != null && !bookmark.isEmpty();
  }

  @Override
  Function<IndexInfoResult, String> bookmarkGetter() {
    return IndexInfoResult::getBookmark;
  }

  @Override
  BiFunction<Builder, String, Builder> bookmarkSetter() {
    return Builder::startKey;
  }

  @Override
  Function<IndexInfoResult, List<IndexInfoResult>> itemsGetter() {
    return Collections::singletonList;
  }

  @Override
  BiFunction<Cloudant, PostIndexInfoOptions, ServiceCall<IndexInfoResult>> nextRequestFunction() {
    return Cloudant::postIndexInfo;
  }

}
