package webkul.opencart.mobikul.model.sellerprofilemodel

import android.os.Parcel
import android.os.Parcelable

class SellerReviewList(var review_id:String, var description:String, var customer_name: String, var status: String, var date: String) : Parcelable{

    var isSelected : Boolean = false

    constructor(parcel: Parcel) : this(
            parcel.readString().toString(),
            parcel.readString().toString(),
            parcel.readString().toString(),
            parcel.readString().toString(),
            parcel.readString().toString()) {
        isSelected = parcel.readByte() != 0.toByte()
    }

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(review_id)
        parcel.writeString(description)
        parcel.writeString(customer_name)
        parcel.writeString(status)
        parcel.writeString(date)
        parcel.writeByte(if (isSelected) 1 else 0)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<SellerReviewList> {
        override fun createFromParcel(parcel: Parcel): SellerReviewList {
            return SellerReviewList(parcel)
        }

        override fun newArray(size: Int): Array<SellerReviewList?> {
            return arrayOfNulls(size)
        }
    }
}