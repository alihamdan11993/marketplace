package webkul.opencart.mobikul.model.sellerprofilemodel

import android.os.Parcel
import android.os.Parcelable

class SellerProfileReview() : Parcelable {

    var author: String = ""
    var date_added: String = ""
    var name: String = ""
    var rating: String = ""
    var text: String = ""

    constructor(parcel: Parcel) : this() {
        author = parcel.readString().toString()
        date_added = parcel.readString().toString()
        name = parcel.readString().toString()
        rating = parcel.readString().toString()
        text = parcel.readString().toString()
    }

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(author)
        parcel.writeString(date_added)
        parcel.writeString(name)
        parcel.writeString(rating)
        parcel.writeString(text)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<SellerProfileReview> {
        override fun createFromParcel(parcel: Parcel): SellerProfileReview {
            return SellerProfileReview(parcel)
        }

        override fun newArray(size: Int): Array<SellerProfileReview?> {
            return arrayOfNulls(size)
        }
    }

    fun getSellerReview() : Int{
        return rating.toInt()
    }

}