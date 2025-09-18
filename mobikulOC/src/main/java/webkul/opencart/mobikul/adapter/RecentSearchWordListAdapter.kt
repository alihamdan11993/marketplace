package webkul.opencart.mobikul.adapter

import android.content.Context
import androidx.constraintlayout.widget.ConstraintLayout
import android.view.LayoutInflater
import android.view.ViewGroup
import webkul.opencart.mobikul.handlers.RecentSearchHandler
import webkul.opencart.mobikul.helper.Utils
import webkul.opencart.mobikul.roomdatabase.RecentSearchTable
import webkul.opencart.mobikul.databinding.RecentSearchItemLayoutBinding

class RecentSearchWordListAdapter(val mContext: Context, private val list: List<RecentSearchTable>) :
        androidx.recyclerview.widget.RecyclerView.Adapter<RecentSearchWordListAdapter.MyViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {

        val layoutBinding = RecentSearchItemLayoutBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return MyViewHolder(layoutBinding)
    }

    override fun getItemCount(): Int {
        return list.size
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        holder.binding.data = list[position]
        holder.binding.handler = RecentSearchHandler(mContext)
    }

    class MyViewHolder(val binding: RecentSearchItemLayoutBinding) : androidx.recyclerview.widget.RecyclerView.ViewHolder(binding.root){
        init {
            binding.mainLayout.layoutParams= ConstraintLayout.LayoutParams(Utils.deviceScreenWidth /4,Utils.deviceScreenWidth /4)
        }
    }
}