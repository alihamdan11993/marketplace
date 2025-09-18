package webkul.opencart.mobikul.Model.CountryData

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import webkul.opencart.mobikul.model.basemodel.BaseModel

class CountryDataModel : BaseModel() {

    @SerializedName("country_data")
    @Expose
    var countryData: ArrayList<CountryDatum>? = null

}
