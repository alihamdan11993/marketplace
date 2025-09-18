package webkul.opencart.mobikul.marketplace.addProduct.model.linksmodel

import android.os.Parcel
import android.os.Parcelable
import androidx.versionedparcelable.ParcelField
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class FilterData() : Parcelable {
    @SerializedName("filter_id")
    @Expose
    var filterId: String? = null
    @SerializedName("name")
    @Expose
    var name: String? = null

    constructor(parcel: Parcel) : this() {
        filterId = parcel.readString()
        name = parcel.readString()
    }

    companion object CREATOR : Parcelable.Creator<FilterData> {
        override fun createFromParcel(parcel: Parcel): FilterData {
            return FilterData(parcel)
        }

        override fun newArray(size: Int): Array<FilterData?> {
            return arrayOfNulls(size)
        }
    }
    override fun writeToParcel(dest: Parcel?, flags: Int) {
        dest!!.writeString(filterId)
        dest!!.writeString(name)
    }

    override fun describeContents(): Int {
        return 0
    }


}