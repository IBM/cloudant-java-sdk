// section: code imports
import com.ibm.cloud.cloudant.v1.Cloudant;
import com.ibm.cloud.cloudant.v1.model.IndexInfoResult;
import com.ibm.cloud.cloudant.v1.model.PostIndexInfoOptions;
// section: code
Cloudant service = Cloudant.newInstance();

PostIndexInfoOptions indexInfoOptions =
    new PostIndexInfoOptions.Builder()
        .db("products")
        .build();

IndexInfoResult response =
    service.postIndexInfo(indexInfoOptions).execute()
        .getResult();

System.out.println(response);
// section: markdown
// This example requires the `appliances` design document to exist with a Cloudant Search index. To create the design document, see [Create or modify a design document.](#putdesigndocument)
