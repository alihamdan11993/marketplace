package webkul.opencart.mobikul.marketplace.callback

import webkul.opencart.mobikul.marketplace.SellerDashboard


/**
 * Webkul Software. *
 * @author Webkul
 * @Mobikul
 * @OpencartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */
interface GetSellerDashBoardAdapter {
    fun getPagerAdapter(pagerAdapter: SellerDashboard.ViewPagerAdapter)
}
