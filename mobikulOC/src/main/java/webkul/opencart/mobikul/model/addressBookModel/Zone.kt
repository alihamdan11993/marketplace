package webkul.opencart.mobikul.model.addressBookModel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class Zone {

    @SerializedName("zone_id")
    @Expose
    var zoneId: String? = null
    @SerializedName("name")
    @Expose
    var name: String? = null

    /**
     * No args constructor for use in serialization
     *
     */
    constructor() {}

    /**
     *
     * @param name
     * @param zoneId
     */
    constructor(zoneId: String, name: String) : super() {
        this.zoneId = zoneId
        this.name = name
    }

}
