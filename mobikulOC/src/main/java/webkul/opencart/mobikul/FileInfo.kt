package webkul.opencart.mobikul

import android.annotation.SuppressLint
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date

class FileInfo(var path: String) {
    var name: String
    var isDir: Boolean = false
    var size: String
    var lastModified: String
    var scrollY: Int = 0
    var isChecked: Boolean = false
    var position: Int = 0

    @SuppressLint("SimpleDateFormat")
    private val sSimpleDateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss")

    init {
        val f = File(path)
        this.name = f.name
        this.isDir = f.isDirectory
        this.size = formatSize(f.length().toFloat())
        this.lastModified = sSimpleDateFormat
                .format(Date(f.lastModified()))
    }

    override fun equals(o: Any?): Boolean {
        return if (o == null) {
            false
        } else (o as FileInfo).path == this.path
    }

    companion object {

        fun formatSize(size: Float): String {
            val kb: Long = 1024
            val mb = kb * 1024
            val gb = mb * 1024
            return if (size < kb) {
                String.format("%d B", size.toInt())
            } else if (size < mb) {
                String.format("%.2f KB", size / kb) // 保留两位小数
            } else if (size < gb) {
                String.format("%.2f MB", size / mb)
            } else {
                String.format("%.2f GB", size / gb)
            }
        }
    }
}
