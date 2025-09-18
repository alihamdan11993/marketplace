package webkul.opencart.mobikul


import android.app.Application
import android.content.Context
import androidx.test.InstrumentationRegistry
import androidx.test.runner.AndroidJUnit4
import android.view.LayoutInflater
import android.widget.FrameLayout
import androidx.benchmark.BenchmarkRule

import org.hamcrest.MatcherAssert
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock

@RunWith(AndroidJUnit4::class)
class MainActivityInstrumentTesting {
    @get:Rule
    val benchmarkRule = BenchmarkRule()

    @Mock
    var mContext = Application()

    @Test
    fun runText() {
        val context = mContext.getApplicationContext()
        val inflater = LayoutInflater.from(context)
        val root = FrameLayout(context)
        benchmarkRule.apply{
            inflater.inflate(R.layout.activity_main, root, false)
        }
    }
}
