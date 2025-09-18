package webkul.opencart.mobikul.pageradapter

import android.content.Context
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter

import java.util.ArrayList



class HomeProductPager(fm: androidx.fragment.app.FragmentManager, val fragmentArrayList: ArrayList<androidx.fragment.app.Fragment>, val title: ArrayList<String>, val mContext: Context) : androidx.fragment.app.FragmentPagerAdapter(fm) {
    private var mCurrentPosition = -1
    override fun getItem(position: Int): androidx.fragment.app.Fragment {
        return fragmentArrayList[position]
    }

    override fun getCount(): Int {
        return fragmentArrayList.size
    }

    override fun getPageTitle(position: Int): CharSequence? {
        return title[position]
    }

}
