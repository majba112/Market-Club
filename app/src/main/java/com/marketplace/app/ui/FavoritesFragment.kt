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
import com.marketplace.app.databinding.FragmentFavoritesBinding
import com.marketplace.app.util.show

class FavoritesFragment : Fragment() {
    private var _binding: FragmentFavoritesBinding? = null
    private val binding get() = _binding!!
    private val repository = FirebaseRepository()
    private val adapter = ListingAdapter(onFavoriteClick = ::toggleFavorite)
    private var listingsListener: ListenerRegistration? = null
    private var favoritesListener: ListenerRegistration? = null
    private var allListings: List<Listing> = emptyList()
    private var favoriteIds: Set<String> = emptySet()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentFavoritesBinding.inflate(inflater, container, false); return binding.root
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.listingsList.layoutManager = LinearLayoutManager(requireContext()); binding.listingsList.adapter = adapter
        binding.searchInput.editText?.addTextChangedListener { render(it?.toString().orEmpty()) }
        binding.swipeRefresh.setOnRefreshListener { restartListeners() }
    }
    override fun onStart() { super.onStart(); restartListeners() }
    private fun restartListeners() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        listingsListener?.remove(); favoritesListener?.remove(); binding.progress.show(true); binding.errorMessage.show(false)
        listingsListener = repository.listenToFeed({ listings ->
            if (!isAdded) return@listenToFeed
            allListings = listings; binding.progress.show(false); binding.swipeRefresh.isRefreshing = false
            render(binding.searchInput.editText?.text?.toString().orEmpty())
        }, { error -> showError(error.localizedMessage ?: "Could not load the bazaar.") })
        favoritesListener = repository.listenToFavoriteIds(uid, { ids ->
            if (!isAdded) return@listenToFavoriteIds
            favoriteIds = ids; adapter.setFavoriteIds(ids); render(binding.searchInput.editText?.text?.toString().orEmpty())
        }, { error -> showError(error.localizedMessage ?: "Could not load saved finds.") })
    }
    private fun render(query: String) {
        val needle = query.trim().lowercase()
        val visible = allListings.filter { it.id in favoriteIds && (needle.isBlank() || it.nameLowercase.contains(needle) || it.categoryLowercase.contains(needle) || it.locationLowercase.contains(needle)) }
        adapter.submitList(visible)
        binding.emptyMessage.text = if (favoriteIds.isEmpty()) "No saved finds yet. Browse the bazaar and tap Save on a listing." else "No saved finds match that search."
        binding.emptyMessage.show(visible.isEmpty())
    }
    private fun toggleFavorite(listing: Listing, currentlyFavorite: Boolean) { repository.toggleFavorite(listing.id, currentlyFavorite) { result -> result.onFailure { if (isAdded) showError(it.localizedMessage ?: "Could not update this saved find.") } } }
    private fun showError(message: String) { binding.progress.show(false); binding.swipeRefresh.isRefreshing = false; binding.errorMessage.text = message; binding.errorMessage.show(true) }
    override fun onStop() { listingsListener?.remove(); favoritesListener?.remove(); listingsListener = null; favoritesListener = null; super.onStop() }
    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
