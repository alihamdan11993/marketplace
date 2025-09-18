package webkul.opencart.mobikul.model.addressBookModel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class CountryDatum {

    @SerializedName("country_id")
    @Expose
    var countryId: String? = null
    @SerializedName("name")
    @Expose
    var name: String? = null
    @SerializedName("zone")
    @Expose
    var zone: List<Zone>? = null

    /**
     * No args constructor for use in serialization
     *
     */
    constructor() {}

    /**
     *
     * @param countryId
     * @param name
     * @param zone
     */
    constructor(countryId: String, name: String, zone: List<Zone>) : super() {
        this.countryId = countryId
        this.name = name
        this.zone = zone
    }

}
