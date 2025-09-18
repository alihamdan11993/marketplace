package webkul.opencart.mobikul

import com.bignerdranch.expandablerecyclerview.Model.ParentListItem

class SubcategoryParentListItem(private var mTitle: String?) : ParentListItem {
    var imgUrl: String? = null

    var mChildItemList: List<SubcategoryChildListItem>? = null

    override fun getChildItemList(): List<SubcategoryChildListItem>? {
        return mChildItemList
    }

    fun setChildItemList(list: List<SubcategoryChildListItem>) {
        mChildItemList = list
    }

    override fun isInitiallyExpanded(): Boolean {
        return false
    }

    fun getmTitle(): String? {
        return mTitle
    }

    fun setmTitle(mTitle: String) {
        this.mTitle = mTitle
    }

}
