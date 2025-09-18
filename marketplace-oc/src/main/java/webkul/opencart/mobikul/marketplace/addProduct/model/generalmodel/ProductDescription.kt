package webkul.opencart.mobikul.marketplace.addProduct.model.generalmodel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

/**
Webkul Software. *
@Mobikul
@OpenCartMobikul
@author Webkul
@copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
@license https://store.webkul.com/license.html
 */
class ProductDescription {

    @SerializedName("language_id")
    @Expose
    var languageId: Int? = null
    @SerializedName("code")
    @Expose
    var code: String? = null
    @SerializedName("language_name")
    @Expose
    var languageName: String? = null
    @SerializedName("name")
    @Expose
    var name: String? = null
    @SerializedName("description")
    @Expose
    var description: String? = null
    @SerializedName("meta_keyword")
    @Expose
    var metaKeyword: String? = null
    @SerializedName("meta_title")
    @Expose
    var metaTitle: String? = null
    @SerializedName("meta_description")
    @Expose
    var metaDescription: String? = null
    @SerializedName("tag")
    @Expose
    var tag: String? = null

}