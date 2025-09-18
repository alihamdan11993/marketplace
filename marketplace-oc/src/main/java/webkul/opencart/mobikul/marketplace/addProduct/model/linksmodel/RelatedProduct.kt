package webkul.opencart.mobikul.marketplace.addProduct.model.linksmodel

import android.os.Parcel
import android.os.Parcelable
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class RelatedProduct() : Parcelable{

    @SerializedName("product_id")
    @Expose
    var productId: String? = null

    @SerializedName("name")
    @Expose
    var name: String? = null
    @SerializedName("model")
    @Expose
    var model: String? = null
    @SerializedName("option")
    @Expose
    var option: List<OptionData>? = null
    @SerializedName("price")
    @Expose
    var price: String? = null

    constructor(parcel: Parcel) : this() {
        productId = parcel.readString()
        name = parcel.readString()
        model = parcel.readString()
        price = parcel.readString()
    }

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(productId)
        parcel.writeString(name)
        parcel.writeString(model)
        parcel.writeString(price)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<RelatedProduct> {
        override fun createFromParcel(parcel: Parcel): RelatedProduct {
            return RelatedProduct(parcel)
        }

        override fun newArray(size: Int): Array<RelatedProduct?> {
            return arrayOfNulls(size)
        }
    }


}