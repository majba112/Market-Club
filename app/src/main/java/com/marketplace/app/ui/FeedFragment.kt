package com.marketplace.app.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ListenerRegistration
import com.marketplace.app.data.FirebaseRepository
import com.marketplace.app.data.Listing
import com.marketplace.app.databinding.FragmentFeedBinding
import com.marketplace.app.util.show

class FeedFragment : Fragment() {
    private var _binding: FragmentFeedBinding? = null
    private val binding get() = _binding!!
    private val repository = FirebaseRepository()
    private val adapter = ListingAdapter(onFavoriteClick = ::toggleFavorite)
    private var listingsListener: ListenerRegistration? = null
    private var favoritesListener: ListenerRegistration? = null
    private var allListings: List<Listing> = emptyList()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentFeedBinding.inflate(inflater, container, false); return binding.root
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.listingsList.layoutManager = LinearLayoutManager(requireContext()); binding.listingsList.adapter = adapter
        binding.searchInput.editText?.addTextChangedListener { filter(it?.toString().orEmpty()) }
        binding.swipeRefresh.setOnRefreshListener { restartListeners() }
    }
    override fun onStart() { super.onStart(); restartListeners() }
    private fun restartListeners() { startListings(); startFavorites() }
    private fun startListings() {
        listingsListener?.remove(); binding.progress.show(true); binding.errorMessage.show(false)
        listingsListener = repository.listenToFeed({ listings ->
            if (!isAdded) return@listenToFeed
            binding.progress.show(false); binding.swipeRefresh.isRefreshing = false; allListings = listings
            filter(binding.searchInput.editText?.text?.toString().orEmpty())
        }, { error -> showError(error.localizedMessage ?: "Could not load listings. Check your connection.") })
    }
    private fun startFavorites() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        favoritesListener?.remove()
        favoritesListener = repository.listenToFavoriteIds(uid, { ids -> if (isAdded) adapter.setFavoriteIds(ids) }, { error -> if (isAdded) showError(error.localizedMessage ?: "Could not load saved finds.") })
    }
    private fun filter(query: String) {
        val needle = query.trim().lowercase()
        val visible = if (needle.isBlank()) allListings else allListings.filter {
            it.nameLowercase.contains(needle) || it.categoryLowercase.contains(needle) || it.locationLowercase.contains(needle)
        }
        adapter.submitList(visible)
        binding.emptyMessage.text = if (needle.isBlank()) "The lanterns are lit, but no listings have arrived yet." else "No goods, categories, or places match that search."
        binding.emptyMessage.show(visible.isEmpty())
    }
    private fun toggleFavorite(listing: Listing, currentlyFavorite: Boolean) {
        repository.toggleFavorite(listing.id, currentlyFavorite) { result ->
            result.onFailure { if (isAdded) showError(it.localizedMessage ?: "Could not update this saved find.") }
        }
    }
    private fun showError(message: String) { binding.progress.show(false); binding.swipeRefresh.isRefreshing = false; binding.errorMessage.text = message; binding.errorMessage.show(true) }
    override fun onStop() { listingsListener?.remove(); favoritesListener?.remove(); listingsListener = null; favoritesListener = null; super.onStop() }
    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
