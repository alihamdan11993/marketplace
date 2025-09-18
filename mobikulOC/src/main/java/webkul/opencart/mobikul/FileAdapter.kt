package webkul.opencart.mobikul

import java.io.File
import java.util.ArrayList
import java.util.Collections
import java.util.Comparator
import java.util.Stack


import android.content.Context
import android.util.Log
import android.util.SparseBooleanArray
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.CheckBox
import android.widget.CompoundButton
import android.widget.CompoundButton.OnCheckedChangeListener
import android.widget.ImageView
import android.widget.TextView


/**
 * Webkul Software. *
 * @author Webkul
 * @Mobikul
 * @OpencartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */
class FileAdapter(protected var mContext: Context) : BaseAdapter() {

    protected var mFileInfos = ArrayList<FileInfo>()

    protected var mPathStack = Stack<FileInfo>()

    val checkedItemPositions = SparseBooleanArray()
    protected var mLayoutInflater: LayoutInflater

    protected var mItemCheckListener: ItemCheckListener? = null

    protected val isCheckBoxVisibile: Boolean
        get() = true

    internal var mOnCheckedChangeListener: OnCheckedChangeListener = OnCheckedChangeListener { buttonView, isChecked ->
        val fileInfo = buttonView.tag as FileInfo
        fileInfo.isChecked = isChecked
        val p = fileInfo.position
        if (isChecked) {
            checkedItemPositions.put(p, true)
        } else {
            checkedItemPositions.delete(p)
        }

        if (mItemCheckListener != null) {
            mItemCheckListener!!.onItemCheckListener(p, isChecked)
        }
    }

    interface ItemCheckListener {
        fun onItemCheckListener(position: Int, isChecked: Boolean)
    }

    init {
        mLayoutInflater = LayoutInflater.from(mContext)
    }

    fun setItemCheckListener(l: ItemCheckListener) {
        mItemCheckListener = l
    }

    override fun getCount(): Int {
        return mFileInfos.size
    }

    override fun getItem(position: Int): FileInfo {
        return mFileInfos[position]
    }

    override fun getItemId(position: Int): Long {
        return 0
    }

    override fun getView(position: Int, convertView: View, parent: ViewGroup): View {
        var v: View? = convertView
        if (v == null) {
            v = mLayoutInflater.inflate(R.layout.item_explorer, null)
        }

        val fileInfo = getItem(position)
        fileInfo.position = position

        val filename = v!!.findViewById<View>(R.id.filename) as TextView
        filename.text = fileInfo.name

        val filemodifydate = v
                .findViewById<View>(R.id.filemodifydate) as TextView
        filemodifydate.text = fileInfo.lastModified

        val filesize = v.findViewById<View>(R.id.filesize) as TextView
        filesize.text = fileInfo.size

        val icon = v.findViewById<View>(R.id.filetype) as ImageView
        icon.setImageResource(if (fileInfo.isDir)
            R.drawable.folder
        else
            R.drawable.file_icon_default)

        val checkbox = v.findViewById<View>(R.id.checkbox) as CheckBox
        if (!isCheckBoxVisibile) {
            checkbox.visibility = View.GONE
        } else {
            checkbox.setOnCheckedChangeListener(null)
            checkbox.tag = fileInfo
            checkbox.isChecked = getItem(position).isChecked
            checkbox.setOnCheckedChangeListener(mOnCheckedChangeListener)
        }

        return v
    }

    internal inner class SortByIsDir : Comparator<FileInfo> {
        override fun compare(file1: FileInfo, file2: FileInfo): Int {
            return if (file1.isDir) {
                if (file2.isDir) {
                    0
                } else {
                    -1
                }
            } else {
                if (file2.isDir) {
                    1
                } else {
                    0
                }
            }
        }
    }

    fun setPath(path: String, inStack: Boolean) {
        mFileInfos.clear()

        val file = File(path)
        Log.d(TAG, "size: " + file.listFiles())
        for (item in file.listFiles()) {
            if (!item.canRead() && item.isDirectory) {
                continue
            }
            mFileInfos.add(FileInfo(item.path))
        }

        Collections.sort(mFileInfos, SortByIsDir())
        notifyDataSetChanged()

        if (inStack) {
            mPathStack.push(FileInfo(path))
        }
    }

    fun back(): FileInfo? {
        if (mPathStack.size == 1) {
            return null
        }
        mPathStack.pop()
        val fileInfo = mPathStack.peek()
        setPath(fileInfo.path, false)
        return fileInfo
    }

    companion object {

        val TAG = FileAdapter::class.java.simpleName
    }
}
