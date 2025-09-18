package webkul.opencart.mobikul

class SubcategoryChildListItem(var title: String?, var parentPosition: Int, var childPosition: Int) {

    fun getmParentPosition(): Int {
        return parentPosition
    }

    fun setmParentPosition(mParentPosition: Int) {
        this.parentPosition = mParentPosition
    }

    fun getmTitle(): String? {
        return title
    }

    fun setmTitle(mTitle: String) {
        this.title = mTitle
    }
}