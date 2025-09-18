package webkul.opencart.mobikul.marketplace.addProduct.model.linksmodel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

/**
 * Webkul Software. *
 *
 * @author Webkul
 * @Mobikul
 * @OpenCartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */
class Links_ {

    @SerializedName("manufacturer")
    @Expose
    var manufacturer: String? = null
    @SerializedName("manufacturer_id")
    @Expose
    var manufacturerId: Int? = 0
    @SerializedName("product_categories")
    @Expose
    var productCategories: List<ProductCategories>? = null
    @SerializedName("product_filters")
    @Expose
    var productFilters: List<FilterData>? = null
    @SerializedName("product_downloads")
    @Expose
    var productDownloads: List<DownLoadData>? = null
    @SerializedName("product_relateds")
    @Expose
    var productRelateds: List<ProductRelated>? = null
    @SerializedName("categories")
    @Expose
    var categories: List<Category>? = null

    var is_category = false

}

