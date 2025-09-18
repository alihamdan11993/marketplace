package webkul.opencart.mobikul.marketplace.handlers

import android.content.Context
import android.view.View
import android.widget.AdapterView
import android.widget.DatePicker
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import webkul.opencart.mobikul.marketplace.fragment.ReviewFilterFragment
import webkul.opencart.mobikul.marketplace.networkManager.ApiCallback
import com.google.gson.Gson
import com.google.gson.internal.LinkedTreeMap
import webkul.opencart.mobikul.BaseActivity
import webkul.opencart.mobikul.marketplace.fragment.Review
import webkul.opencart.mobikul.marketplace.model.sellerReview.SellerListReq
import java.lang.Exception
import java.util.*
import kotlin.collections.ArrayList


class ReviewFilterFragmentHandler(var context: Context, var reviewFilterFragment: ReviewFilterFragment) {

    /**
     * Method is called when we start typing on customer edit text in review filter layout.
     * Method is used to call autocomplete api. After getting response, response is converted in ArrayList<LinkedTreeMap<>>.
     * Then prepare arraylist of string type, which we will be shown in autocomplete view suggestion list.
     * @param s input string
     * @param start starting pos
     * @param before ending pos
     * @param count character count
     * @author Mobikul Team
     * @see ApiCallback
     */
    fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
        var autocompleteApiCall = object : Callback<ResponseBody> {
            override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
            }
            override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                try {
                    val gson = Gson()
                    val listFilter = gson.fromJson(response.body()!!.string(), ArrayList::class.java)
                    listFilter as ArrayList<LinkedTreeMap<String, String>>
                    var list = ArrayList<String>()
                    listFilter.let {
                        it.forEach {
                            it.forEach({
                                if (it.key.equals("name"))
                                    list.add(it.value)
                            })
                        }
                    }
                    println("**************  "+list)
                    reviewFilterFragment.updateAutoCompleteList(list)
                } catch (ex:Exception) {
                    ex.printStackTrace()
                }
            }
        }
        ApiCallback.sellerAutocomplete(context, s.toString(), autocompleteApiCall)
    }

    /**
     * Method is
     */
    fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
        println(" **************  "+position)
        reviewFilterFragment.sellerListReq.filter_status = position.toString()
    }

    /**
     * Method is called when we click on date selection option.
     * Method is used to set either previous selected date or current date on date picker.
     * Method is used to visible datepicker.
     * @author Mobikul Team
     */
    fun onClickDateSelection() {
        reviewFilterFragment.fragmentFilterReviewBinding!!.llDatePickerFilterReview.visibility = View.VISIBLE
        if (!reviewFilterFragment.fragmentFilterReviewBinding!!.data!!.filter_createdate.equals("")) {
            var yearMonthDat = reviewFilterFragment.fragmentFilterReviewBinding!!.data!!.filter_createdate.split("/")
            reviewFilterFragment.fragmentFilterReviewBinding!!.datePickerFilterReview.updateDate(yearMonthDat[2].toInt(), yearMonthDat[1].toInt()-1, yearMonthDat[0].toInt())
        } else {
            val instance = Calendar.getInstance()
            reviewFilterFragment.fragmentFilterReviewBinding!!.datePickerFilterReview.updateDate(instance.get(Calendar.YEAR), instance.get(Calendar.MONTH), instance.get(Calendar.DATE))
        }
    }

    /**
     * Method is called when we click on submit button after selecting filter date.
     * Method is used to set value in date variable and set datepicker visibility off.
     * @author Mobikul Team
     */
    fun onClickDatPicketSubmit() {
        var month = (reviewFilterFragment.fragmentFilterReviewBinding!!.datePickerFilterReview.month+1).toString()
        if (month.length == 1)
            month = "0"+month
        var date = (reviewFilterFragment.fragmentFilterReviewBinding!!.datePickerFilterReview.dayOfMonth).toString()
        if (date.length == 1)
            date = "0"+date
        reviewFilterFragment.fragmentFilterReviewBinding!!.llDatePickerFilterReview.visibility = View.GONE
        reviewFilterFragment.fragmentFilterReviewBinding!!.data!!.filter_createdate =
                date+"/"+month+"/"+reviewFilterFragment.fragmentFilterReviewBinding!!.datePickerFilterReview.year.toString()
    }

    /**
     * Method is called when we change date on date picker.
     * Default date is device date.
     * It gives us view, year, month & day.
     * Month count is started from 0 to 11.
     * @param view
     * @param year
     * @param monthOfYear
     * @param dayOfMonth
     */
    fun onDateChanged(view: DatePicker?, year: Int, monthOfYear: Int, dayOfMonth: Int) {
        println(" --------  "+year+" --------  "+monthOfYear+" ------------ "+dayOfMonth)
    }

    /**
     * Method is used to reset all the filters value and call Review fragment method to save filter value in his request object.
     * Pop filter fragment from stack.
     * @author Mobikul Team
     * @see Review
     * @see BaseActivity
     */
    fun onClickResetButton() {
        var fragmentByTag = (context as BaseActivity).supportFragmentManager.findFragmentByTag(Review::class.java.simpleName)
        if (fragmentByTag != null) {
            fragmentByTag as Review
            reviewFilterFragment.sellerListReq = SellerListReq()
            fragmentByTag.filterData(reviewFilterFragment.sellerListReq)
            (context as BaseActivity).supportFragmentManager.popBackStackImmediate()
        }
    }

    /**
     * Method is used to call Review fragment method to save filter value in his request object and pop filter fragment from stack.
     * @author Mobikul Team
     * @see Review
     * @see BaseActivity
     */
    fun onClickApplyButton() {
        var fragmentByTag = (context as BaseActivity).supportFragmentManager.findFragmentByTag(Review::class.java.simpleName)
        if (fragmentByTag != null) {
            fragmentByTag as Review
            fragmentByTag.filterData(reviewFilterFragment.sellerListReq)
            (context as BaseActivity).supportFragmentManager.popBackStackImmediate()
        }
    }
}