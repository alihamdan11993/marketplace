package webkul.opencart.mobikul.model.searchproductmodel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import webkul.opencart.mobikul.model.basemodel.BaseModel


class SearchProduct:BaseModel() {
    @SerializedName("search_data")
    @Expose
    var searchData: List<SearchDatum>? = null
}