package webkul.opencart.mobikul.model.manufactureInfomodel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

import webkul.opencart.mobikul.model.basemodel.BaseModel

class Manufacture : BaseModel {

    @SerializedName("manufacturers")
    @Expose
    var manufacturers: Manufacturers? = null


    /**
     * No args constructor for use in serialization
     *
     */
    constructor() {}

    /**
     *
     * @param manufacturers
     */
    constructor(manufacturers: Manufacturers) : super() {
        this.manufacturers = manufacturers
    }

}
