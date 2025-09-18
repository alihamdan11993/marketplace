package webkul.opencart.mobikul.model.confirmmodel

/**
 * Created by manish.choudhary on 11/9/17.
 */


import android.os.Parcel
import android.os.Parcelable
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class Download() : Parcelable {

    @SerializedName("download_id")
    @Expose
    var downloadId: String? = null
    @SerializedName("name")
    @Expose
    var name: String? = null
    @SerializedName("filename")
    @Expose
    var filename: String? = null
    @SerializedName("mask")
    @Expose
    var mask: String? = null

    constructor(parcel: Parcel) : this() {
        downloadId = parcel.readString()
        name = parcel.readString()
        filename = parcel.readString()
        mask = parcel.readString()
    }

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(downloadId)
        parcel.writeString(name)
        parcel.writeString(filename)
        parcel.writeString(mask)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<Download> {
        override fun createFromParcel(parcel: Parcel): Download {
            return Download(parcel)
        }

        override fun newArray(size: Int): Array<Download?> {
            return arrayOfNulls(size)
        }
    }

}
