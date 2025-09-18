package webkul.opencart.mobikul.helper

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import com.google.android.material.snackbar.Snackbar
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import android.util.Log
import android.widget.*
import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.model.basemodel.BaseModel

/**
 * Webkul Software. *
 * @author Webkul
 * @Mobikul
 * @OpenCartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */


fun androidx.recyclerview.widget.RecyclerView.setGridLayoutManager(mContext: Context, count: Int) {
    this.isNestedScrollingEnabled = false
    this.layoutManager = androidx.recyclerview.widget.GridLayoutManager(mContext, count)
}

fun androidx.recyclerview.widget.RecyclerView.setLinearLayoutManager(mContext: Context, origination: Int) {
    this.isNestedScrollingEnabled = false
    this.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(mContext, origination, false)
}

fun Activity.showToast(msg: String?) {
    Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
}

fun androidx.fragment.app.FragmentManager.transaction(action: androidx.fragment.app.FragmentTransaction.() -> Unit) {
    beginTransaction().apply {
        action()
    }.commit()
}


fun Activity.putData(name: String, action: SharedPreferences.Editor.() -> Unit) {
    getSharedPreferences(name, Context.MODE_PRIVATE).edit().apply(action).apply()
}

fun Activity.showSnackBar(msg: String, length: Int, action: Snackbar.() -> Unit = {}) {
    Snackbar.make(findViewById(android.R.id.content), msg, length)
            .apply(action)
            .show()
}

fun <T : AppCompatActivity> T.setToolbar(toolbar: Toolbar?, title: String?, homeAsUpEnable: Boolean) {
    setSupportActionBar(toolbar)
    toolbar?.findViewById<TextView>(R.id.title)?.text = title
    supportActionBar?.setDisplayHomeAsUpEnabled(homeAsUpEnable)
}

fun <K : AppCompatActivity> K.launchActivity(cls: Class<*>, action: Intent.() -> Unit = {}, code: Int? = null) {
    val intent = Intent(this, cls).apply(action)
    if (code == null)
        startActivity(intent)
    else
        startActivityForResult(intent, code)
    overridePendingTransition(R.anim.fadein, R.anim.fadeout)
}

fun AppCompatActivity.addFragment(containerId: Int, fragment: androidx.fragment.app.Fragment, tag: String? = null) {
    supportFragmentManager.beginTransaction()
            .add(containerId, fragment, tag)
            .addToBackStack(tag)
            .commit()
}

fun <M : BaseModel> M?.isFault(m: M?): Boolean? {
    return m?.fault == 1
}

fun <C : Activity> C.log(msg: Any?) {
    Log.d(this::class.java.simpleName, "========>" + msg)
}

fun <M : BaseModel> M?.isError(m: M?): Boolean? {
    return m?.error == 1
}


