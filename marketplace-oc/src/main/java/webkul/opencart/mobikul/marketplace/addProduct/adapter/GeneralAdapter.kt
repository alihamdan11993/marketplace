package webkul.opencart.mobikul.marketplace.addProduct.adapter

class GeneralAdapter(val fm: androidx.fragment.app.FragmentManager, val list: ArrayList<androidx.fragment.app.Fragment>, val titleList: ArrayList<String>) : androidx.fragment.app.FragmentStatePagerAdapter(fm) {

    override fun getItem(position: Int): androidx.fragment.app.Fragment {
        return list.get(position)
    }

    override fun getCount(): Int {
        return list.size
    }

    override fun getPageTitle(position: Int): CharSequence? {
        return titleList.get(position)
    }

}
