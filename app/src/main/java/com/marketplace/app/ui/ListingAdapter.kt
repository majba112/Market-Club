package com.marketplace.app.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.marketplace.app.R
import com.marketplace.app.data.Listing
import com.marketplace.app.databinding.ItemListingBinding
import com.marketplace.app.util.ImageCodec
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ListingAdapter(
    private val onFavoriteClick: ((Listing, Boolean) -> Unit)? = null,
    private val onEditClick: ((Listing) -> Unit)? = null
) : RecyclerView.Adapter<ListingAdapter.ListingViewHolder>() {
    private val items = mutableListOf<Listing>()
    private var favoriteIds: Set<String> = emptySet()

    fun submitList(newItems: List<Listing>) { items.clear(); items.addAll(newItems); notifyDataSetChanged() }
    fun setFavoriteIds(ids: Set<String>) { favoriteIds = ids; notifyDataSetChanged() }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ListingViewHolder =
        ListingViewHolder(ItemListingBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    override fun onBindViewHolder(holder: ListingViewHolder, position: Int) = holder.bind(items[position])
    override fun getItemCount(): Int = items.size

    inner class ListingViewHolder(private val binding: ItemListingBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(listing: Listing) = with(binding) {
            listingName.text = listing.name
            listingCategory.text = listing.category
            price.text = root.context.getString(R.string.price_format, listing.price)
            location.text = "Pickup · ${listing.location}"
            sellerAndDate.text = root.context.getString(R.string.by_seller_on_date, listing.username, listing.createdAt?.toDate()?.let(::formatDate) ?: root.context.getString(R.string.just_now))
            description.text = listing.description
            if (listing.photoBase64.isNotBlank()) ImageCodec.loadDataUri(photo, listing.photoBase64) else photo.setImageResource(android.R.drawable.ic_menu_gallery)
            val isFavorite = listing.id in favoriteIds
            favoriteButton.isVisible = onFavoriteClick != null
            favoriteButton.text = if (isFavorite) "Saved ★" else "Save ☆"
            favoriteButton.setOnClickListener { onFavoriteClick?.invoke(listing, isFavorite) }
            editButton.isVisible = onEditClick != null
            editButton.setOnClickListener { onEditClick?.invoke(listing) }
        }
    }
    private fun formatDate(date: Date): String = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(date)
}
