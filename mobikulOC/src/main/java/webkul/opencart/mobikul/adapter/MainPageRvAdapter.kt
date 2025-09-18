package webkul.opencart.mobikul.adapter

import android.content.Context
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver.OnGlobalLayoutListener
import android.widget.ImageView
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import webkul.opencart.mobikul.MainActivity
import webkul.opencart.mobikul.R
import webkul.opencart.mobikul.adapterModel.CarousalAdapterModel
import webkul.opencart.mobikul.adapterModel.HomePageAdapteModel
import webkul.opencart.mobikul.databinding.*
import webkul.opencart.mobikul.handlers.MainActivityHandler
import webkul.opencart.mobikul.helper.Constant
import webkul.opencart.mobikul.helper.Type
import webkul.opencart.mobikul.helper.setLinearLayoutManager
import webkul.opencart.mobikul.model.gethomepage.HomeDataModel
import webkul.opencart.mobikul.roomdatabase.AppDataBaseController
import webkul.opencart.mobikul.roomdatabase.RecentViewedTable


class MainPageRvAdapter(var mContext: Context, var sHomeDataModel: HomeDataModel, val handlers: MainActivityHandler, var actualList: List<String>, var isProdExist: Boolean)
    : RecyclerView.Adapter<MainPageRvAdapter.MyHolder>() {


    val INT_MAIN_PAGE_BANNER = 1
    val INT_MAIN_PAGE_CATEGORY = 2
    val INT_MAIN_PAGE_POPULAR = 3
    val INT_MAIN_PAGE_BEST = 4
    val INT_MAIN_PAGE_FEATURED = 5
    val INT_MAIN_PAGE_LATEST = 6
    val INT_MAIN_PAGE_CAROUSEL = 7
    val INT_MAIN_PAGE_RECENTLY = 8
    val INT_MAIN_PAGE_CUSTOM_BANNER = 9
    val INT_MAIN_PAGE_CUSTOM_PRODUCT = 10
    val INT_MAIN_PAGE_PARTNERS = 11

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyHolder {
        val inflater = LayoutInflater.from(mContext)
        when (viewType) {
            INT_MAIN_PAGE_BANNER -> {
                val view = DataBindingUtil.inflate<ItemMainPageBannerBinding>(inflater, R.layout.item_main_page_banner, parent, false)
                return MyHolder(view)
            }
            INT_MAIN_PAGE_CATEGORY -> {
                val view = DataBindingUtil.inflate<ItemMainPageCategoriesBinding>(inflater, R.layout.item_main_page_categories, parent, false)
                return MyHolder(view)
            }
            INT_MAIN_PAGE_POPULAR -> {
                val view = DataBindingUtil.inflate<ItemMainPagePopularProductBinding>(inflater, R.layout.item_main_page_popular_product, parent, false)
                return MyHolder(view)
            }
            INT_MAIN_PAGE_BEST -> {
                val view = DataBindingUtil.inflate<ItemMainPageBestProductBinding>(inflater, R.layout.item_main_page_best_product, parent, false)
                return MyHolder(view)
            }
            INT_MAIN_PAGE_FEATURED -> {
                val view = DataBindingUtil.inflate<ItemMainPageFeaturedProductsBinding>(inflater, R.layout.item_main_page_featured_products, parent, false)
                return MyHolder(view)
            }
            INT_MAIN_PAGE_LATEST -> {
                val view = DataBindingUtil.inflate<ItemMainPageLatestProductsBinding>(inflater, R.layout.item_main_page_latest_products, parent, false)
                return MyHolder(view)
            }
            INT_MAIN_PAGE_CAROUSEL -> {
                val view = DataBindingUtil.inflate<ItemMainPageCarouselBinding>(inflater, R.layout.item_main_page_carousel, parent, false)
                return MyHolder(view)
            }
            INT_MAIN_PAGE_RECENTLY -> {
                val view = DataBindingUtil.inflate<ItemMainPageRecentProductBinding>(inflater, R.layout.item_main_page_recent_product, parent, false)
                return MyHolder(view)
            }
            INT_MAIN_PAGE_PARTNERS -> {
                val view = DataBindingUtil.inflate<ItemMainPagePartnersBinding>(inflater, R.layout.item_main_page_partners, parent, false)
                return MyHolder(view)
            }
            /*INT_MAIN_PAGE_CUSTOM_BANNER -> {
                val view = DataBindingUtil.inflate<ItemMainPageBannerSectionBinding>(inflater, R.layout.item_main_page_banner_section, parent, false)
                return MyHolder(view)
            }*/
            /* INT_MAIN_PAGE_CUSTOM_PRODUCT -> {
                 val view = DataBindingUtil.inflate<ItemMainPageProductBinding>(inflater, R.layout.item_main_page_product, parent, false)
                 return MyHolder(view)
             }*/
        }
        return MyHolder()
    }


    override fun getItemViewType(position: Int): Int {
        when (actualList[position]) {
            Constant.MAIN_PAGE_BANNER ->
                return INT_MAIN_PAGE_BANNER
            Constant.MAIN_PAGE_CATEGORY ->
                return INT_MAIN_PAGE_CATEGORY
            Constant.MAIN_PAGE_POPULAR ->
                return INT_MAIN_PAGE_POPULAR
            Constant.MAIN_PAGE_BEST ->
                return INT_MAIN_PAGE_BEST
            Constant.MAIN_PAGE_FEATURED ->
                return INT_MAIN_PAGE_FEATURED
            Constant.MAIN_PAGE_LATEST ->
                return INT_MAIN_PAGE_LATEST
            Constant.MAIN_PAGE_CAROUSEL ->
                return INT_MAIN_PAGE_CAROUSEL
            Constant.MAIN_PAGE_RECENTLY ->
                return INT_MAIN_PAGE_RECENTLY
            Constant.MAIN_PAGE_PARTNERS ->
                return INT_MAIN_PAGE_PARTNERS
        }
        if (actualList[position].contains(Constant.MAIN_PAGE_CUSTOM_BANNER))
            return INT_MAIN_PAGE_CUSTOM_BANNER
        if (actualList[position].contains(Constant.MAIN_PAGE_CUSTOM_PRODUCT))
            return INT_MAIN_PAGE_CUSTOM_PRODUCT
        return -1//super.getItemViewType(position)
    }

    override fun getItemCount(): Int {
        return actualList.size
    }


    override fun onBindViewHolder(holder: MyHolder, position: Int) {

        sHomeDataModel?.let {

            //for (item in it.home_sequence) {
            var item = actualList.get(position)
            println(position.toString() + " ********************* " + item)
            when (item) {
                Constant.MAIN_PAGE_BANNER -> {
                    val tBinding = holder.itemMainPageBannerBinding!!//ItemMainPageBannerBinding.inflate(LayoutInflater.from(mContext))
                    tBinding.mainPageModel = it
                    it.banners?.let { bannerlist ->
                        if (bannerlist.size > 0) {
                            val imageUrls: Array<String?> = arrayOfNulls(bannerlist.size)
                            for (i in 0 until bannerlist.size) {
                                imageUrls[i] = bannerlist[i].image
                            }
                            val dotList: Array<ImageView?> = arrayOfNulls(imageUrls.size)
                            val group = tBinding.dotGroup
                            var pager = tBinding.bannerPager
                            (mContext as MainActivity).pageSwitcher(5, imageUrls.size, pager)
                            tBinding.bannerDotsTabLayout.setupWithViewPager(tBinding.bannerPager, true);
                            /*for (i in imageUrls.indices) {
                                val dotImage = ImageView(mContext)
                                dotList[i] = dotImage
                                if (i == 0) {
                                    dotList[i]?.setBackgroundResource(R.drawable.selected_dot_icon)
                                } else {
                                    dotList[i]?.setBackgroundResource(R.drawable.unselected_dot_icon)
                                }
                                val params = LinearLayout.LayoutParams(webkul.opencart.mobikul.helper.Utils.deviceScreenWidth / 45, webkul.opencart.mobikul.helper.Utils.deviceScreenWidth / 45)
                                params.setMargins(10, 0, 10, 0)
                                group?.addView(dotImage, params)
                            }
                            tBinding.bannerPager?.apply { addOnPageChangeListener(DetailOnPageChangeListener(imageUrls, dotList)) }*/
                        }

                    }
                    tBinding!!.bannerPager.getViewTreeObserver().addOnGlobalLayoutListener(object : OnGlobalLayoutListener {
                        override fun onGlobalLayout() {
                            tBinding!!.pagerLayout.visibility = View.VISIBLE
                            tBinding!!.bannerPager.getViewTreeObserver().removeOnGlobalLayoutListener(this)
                        }
                    })
                }
                Constant.MAIN_PAGE_CATEGORY -> {
                    it.categories?.let { category ->
                        if (category.size > 0) {
                            val tBinding = holder.itemMainPageCategoriesBinding!!
                            tBinding.mainPageData = it
                            tBinding!!.subCategoryRecyclerView.getViewTreeObserver().addOnGlobalLayoutListener(object : OnGlobalLayoutListener {
                                override fun onGlobalLayout() {
                                    tBinding!!.llMain.visibility = View.VISIBLE
                                    tBinding!!.subCategoryRecyclerView.getViewTreeObserver().removeOnGlobalLayoutListener(this)
                                }
                            })
                        }
                    }
                }
                Constant.MAIN_PAGE_POPULAR -> {
                    it.popular_product?.let { popularProd ->
                        if (popularProd.size > 0) {
                            val tBinding = holder.itemMainPagePopularProductBinding!!
                            tBinding.data = it
                            tBinding.viewAll.setOnClickListener({
                                handlers.onClickViewAll(Constant.MAIN_PAGE_POPULAR_PRODUCT_ID, mContext.resources.getString(R.string.popular_products))
                            })

                            tBinding!!.productList.getViewTreeObserver().addOnGlobalLayoutListener(object : OnGlobalLayoutListener {
                                override fun onGlobalLayout() {
                                    tBinding!!.llMain.visibility = View.VISIBLE
                                    tBinding!!.productList.getViewTreeObserver().removeOnGlobalLayoutListener(this)
                                }
                            })

                        }
                    }

                }
                Constant.MAIN_PAGE_BEST -> {
                    it.best_product?.let { bestProd ->
                        if (bestProd.size > 0) {
                            val tBinding = holder.itemMainPageBestProductBinding!!
                            tBinding.data = it
                            tBinding.viewAll.setOnClickListener({
                                handlers.onClickViewAll(Constant.MAIN_PAGE_BEST_PRODUCT_ID, mContext.resources.getString(R.string.best_products))
                            })
                            tBinding!!.productList.getViewTreeObserver().addOnGlobalLayoutListener(object : OnGlobalLayoutListener {
                                override fun onGlobalLayout() {
                                    tBinding!!.llMain.visibility = View.VISIBLE
                                    tBinding!!.productList.getViewTreeObserver().removeOnGlobalLayoutListener(this)
                                }
                            })
                        }
                    }
                }
                Constant.MAIN_PAGE_FEATURED -> {
                    it.featured_product?.let { featuredProd ->
                        if (featuredProd.size > 0) {
                            val tBinding = holder.itemMainPageFeaturedProductsBinding!!
                            tBinding.data = it
                            tBinding.viewAll.setOnClickListener({
                                handlers.onClickViewAll(Constant.MAIN_PAGE_FEATURED_PRODUCT_ID, mContext.resources.getString(R.string.featured_products))
                            })
                            tBinding!!.productList.getViewTreeObserver().addOnGlobalLayoutListener(object : OnGlobalLayoutListener {
                                override fun onGlobalLayout() {
                                    tBinding!!.llMain.visibility = View.VISIBLE
                                    tBinding!!.productList.getViewTreeObserver().removeOnGlobalLayoutListener(this)
                                }
                            })
                        }
                    }
                }
                Constant.MAIN_PAGE_LATEST -> {
                    it.latest_product?.let { latestProduct ->
                        if (latestProduct.size > 0) {
                            val tBinding = holder.itemMainPageLatestProductsBinding!!
                            tBinding.data = it
                            tBinding.viewAll.setOnClickListener({
                                handlers.onClickViewAll(Constant.MAIN_PAGE_LATEST_PRODUCT_ID, mContext.resources.getString(R.string.latest_products))
                            })
                            tBinding!!.productList.getViewTreeObserver().addOnGlobalLayoutListener(object : OnGlobalLayoutListener {
                                override fun onGlobalLayout() {
                                    tBinding!!.llMain.visibility = View.VISIBLE
                                    tBinding!!.productList.getViewTreeObserver().removeOnGlobalLayoutListener(this)
                                }
                            })
                        }
                    }

                }
                Constant.MAIN_PAGE_CAROUSEL -> {
                    it.carousel?.let { carousel ->
                        if (carousel.size > 0) {
                            val tBinding = holder.itemMainPageCarouselBinding!!
                            tBinding.mainPagelModel = it
                            tBinding.handlers = handlers

                            val tempCarousalList = ArrayList<CarousalAdapterModel>()
                            carousel.map {
                                tempCarousalList.add(CarousalAdapterModel(
                                        it.title!!,
                                        it.image!!,
                                        it.link!!,
                                        it.dominantColor))
                            }
                            tBinding!!.carouselScroller.getViewTreeObserver().addOnGlobalLayoutListener(object : OnGlobalLayoutListener {
                                override fun onGlobalLayout() {
                                    tBinding!!.browseByBrandsLayout.visibility = View.VISIBLE
                                    tBinding!!.carouselScroller.getViewTreeObserver().removeOnGlobalLayoutListener(this)
                                }
                            })
                            handlers?.getBrands(tempCarousalList)
                        }
                    }
                }
                Constant.MAIN_PAGE_RECENTLY -> {
                    val list: List<RecentViewedTable>? = AppDataBaseController.getRecentViewedProducts(mContext)
                    list?.let { listRecent ->
                        if (listRecent.size > 0) {
                            val tBinding = holder.itemMainPageRecentProductBinding!!
                            val homePageAdapteModels = ArrayList<HomePageAdapteModel>()
                            for (i in listRecent.indices) {
                                homePageAdapteModels.add(HomePageAdapteModel(
                                        list.get(i).productImage,
                                        list.get(i).productPrice,
                                        list.get(i).prouductName,
                                        list.get(i).productId,
                                        list.get(i).productSpecialPrice,
                                        list.get(i).formattedSpecial,
                                        list.get(i).productHasOption,
                                        list.get(i).wishlist_status!!,
                                        list.get(i).dominantColor,
                                        false))
                            }
                            tBinding!!.recentViewed.getViewTreeObserver().addOnGlobalLayoutListener(object : OnGlobalLayoutListener {
                                override fun onGlobalLayout() {
                                    tBinding!!.recentViewedContainer.visibility = View.VISIBLE
                                    tBinding!!.recentViewed.getViewTreeObserver().removeOnGlobalLayoutListener(this)
                                }
                            })
                            tBinding.recentViewed.adapter = MainAcitivityAdapter(mContext, homePageAdapteModels, Type.RECENT)
                            tBinding.recentViewed.setLinearLayoutManager(mContext, androidx.recyclerview.widget.LinearLayoutManager.HORIZONTAL)
                        }
                    }

                }
                Constant.MAIN_PAGE_PARTNERS -> {
                 holder.itemMainPagePartnersBinding!!.llPartners.removeAllViews()
                    (mContext as MainActivity).showPartners(holder.itemMainPagePartnersBinding!!.llPartners, isProdExist)

                }
                else -> {
                }
            }
/*
                if (item.contains("banner-")) {
                    it.banner_sections?.let {bannerSection->
                        for (bitem in bannerSection) {
                            if (bitem.type.equals(item)) {
                                println(" *********************  banner name "+bitem?.type)
//                                println(" >>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>> "+item)
                                val tBinding = holder.itemMainPageBannerSectionBinding!!//ItemMainPageBannerSectionBinding.inflate(LayoutInflater.from(mContext))
//                                tBinding.text.setText(position.toString())
                                tBinding.banner = bitem
                            }
                        }
                    }
                }*/
            /*         if (item.contains("product-")) {
                         it.product_sections?.let {productSection->
                             for (pIitem in productSection) {
                                 if (pIitem.type.equals(item)) {
                                     println(" *********************  product block name "+pIitem?.title)
                                     val tBinding = holder.itemMainPageProductBinding!!//ItemMainPageProductBinding.inflate(LayoutInflater.from(mContext))
     //                                tBinding.text.setText(position.toString())
                                     tBinding.productSection = pIitem
     //                                tBinding!!.viewAll.visibility = View.VISIBLE
                                     tBinding!!.viewAll.setOnClickListener({view ->
                                         handlers.onClickViewAll(item, pIitem.title)
                                     })
                                     tBinding!!.productList.getViewTreeObserver().addOnGlobalLayoutListener(object : OnGlobalLayoutListener {
                                         override fun onGlobalLayout() {
                                             var runnable = object : Thread() {
                                                 override fun run() {

     //                                                super.run()
                                                 }
                                             }
                                             var handler = Handler().postDelayed(runnable, 1)
                                             tBinding!!.viewAll.visibility = View.VISIBLE
                                             tBinding!!.productList.getViewTreeObserver().removeOnGlobalLayoutListener(this)
                                         }
                                     })
                                 }
                             }
                         }
                     }*/

            //}
        }
    }

    inner class MyHolder : RecyclerView.ViewHolder {

        var itemMainPageBannerBinding: ItemMainPageBannerBinding? = null
        var itemMainPageCategoriesBinding: ItemMainPageCategoriesBinding? = null
        var itemMainPagePopularProductBinding: ItemMainPagePopularProductBinding? = null
        var itemMainPageBestProductBinding: ItemMainPageBestProductBinding? = null
        var itemMainPageFeaturedProductsBinding: ItemMainPageFeaturedProductsBinding? = null
        var itemMainPageLatestProductsBinding: ItemMainPageLatestProductsBinding? = null
        var itemMainPageCarouselBinding: ItemMainPageCarouselBinding? = null
        var itemMainPageRecentProductBinding: ItemMainPageRecentProductBinding? = null
        var itemMainPagePartnersBinding: ItemMainPagePartnersBinding? = null
        //  var itemMainPageBannerSectionBinding : ItemMainPageBannerSectionBinding ?= null
        //  var itemMainPageProductBinding : ItemMainPageProductBinding ?= null

        constructor(binding: ItemMainPageBannerBinding) : super(binding.getRoot()) {
            this.itemMainPageBannerBinding = binding
        }

        constructor(binding: ItemMainPageCategoriesBinding) : super(binding.getRoot()) {
            this.itemMainPageCategoriesBinding = binding
        }

        constructor(binding: ItemMainPagePopularProductBinding) : super(binding.getRoot()) {
            this.itemMainPagePopularProductBinding = binding
        }

        constructor(binding: ItemMainPageBestProductBinding) : super(binding.getRoot()) {
            this.itemMainPageBestProductBinding = binding
        }

        constructor(binding: ItemMainPageFeaturedProductsBinding) : super(binding.getRoot()) {
            this.itemMainPageFeaturedProductsBinding = binding
        }

        constructor(binding: ItemMainPageLatestProductsBinding) : super(binding.getRoot()) {
            this.itemMainPageLatestProductsBinding = binding
        }

        constructor(binding: ItemMainPageCarouselBinding) : super(binding.getRoot()) {
            this.itemMainPageCarouselBinding = binding
        }

        constructor(binding: ItemMainPageRecentProductBinding) : super(binding.getRoot()) {
            this.itemMainPageRecentProductBinding = binding
        }

        constructor(binding: ItemMainPagePartnersBinding) : super(binding.getRoot()) {
            this.itemMainPagePartnersBinding = binding
        }

        /* constructor(binding: ItemMainPageBannerSectionBinding) : super(binding.getRoot()) {
             this.itemMainPageBannerSectionBinding = binding
         }
 */
        /*  constructor(binding: ItemMainPageProductBinding) : super(binding.getRoot()) {
              this.itemMainPageProductBinding = binding
          }*/

        constructor() : super(View(mContext)) {
        }
    }

    fun updateData(sHomeDataModel: HomeDataModel, actualList: List<String>) {
        this.sHomeDataModel = sHomeDataModel
        this.actualList = actualList
        notifyDataSetChanged()
    }


}