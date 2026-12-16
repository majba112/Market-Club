package com.marketplace.app.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ListenerRegistration
import com.marketplace.app.data.FirebaseRepository
import com.marketplace.app.data.Listing
import com.marketplace.app.databinding.FragmentMyListingsBinding
import com.marketplace.app.util.ImageCodec
import com.marketplace.app.util.show
import com.marketplace.app.util.textValue

class MyListingsFragment : Fragment() {
    private var _binding: FragmentMyListingsBinding? = null
    private val binding get() = _binding!!
    private val repository = FirebaseRepository()
    private val adapter = ListingAdapter(onEditClick = ::openEditor)
    private var listener: ListenerRegistration? = null
    private var editingListing: Listing? = null
    private var replacementPhoto: Uri? = null
    private val imagePicker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { persistReadPermission(it); replacementPhoto = it; binding.editPhotoPreview.setImageURI(it); binding.editPhotoHint.text = "New photo selected" }
    }
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMyListingsBinding.inflate(inflater, container, false); return binding.root
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.listingsList.layoutManager = LinearLayoutManager(requireContext()); binding.listingsList.adapter = adapter
        binding.changePhotoButton.setOnClickListener { imagePicker.launch(arrayOf("image/*")) }
        binding.saveButton.setOnClickListener { saveChanges() }; binding.deleteButton.setOnClickListener { confirmDelete() }; binding.cancelEditButton.setOnClickListener { closeEditor() }
    }
    override fun onStart() { super.onStart(); startListening() }
    private fun startListening() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        listener?.remove(); binding.progress.show(true)
        listener = repository.listenToMyListings(uid, { listings ->
            if (!isAdded) return@listenToMyListings
            binding.progress.show(false); adapter.submitList(listings); binding.emptyMessage.show(listings.isEmpty())
        }, { error -> if (isAdded) { binding.progress.show(false); binding.errorMessage.text = error.localizedMessage ?: "Could not load your listings."; binding.errorMessage.show(true) } })
    }
    private fun openEditor(listing: Listing) = with(binding) {
        editingListing = listing; replacementPhoto = null; editPanel.show(true)
        editNameInput.editText?.setText(listing.name); editCategoryInput.editText?.setText(listing.category); editPriceInput.editText?.setText(listing.price.toString()); editLocationInput.editText?.setText(listing.location); editDescriptionInput.editText?.setText(listing.description)
        ImageCodec.loadDataUri(editPhotoPreview, listing.photoBase64); editPhotoHint.text = "Keep current photo or choose a replacement"; editorScroll.smoothScrollTo(0, 0)
    }
    private fun saveChanges() {
        val listing = editingListing ?: return
        val name = binding.editNameInput.textValue(); val category = binding.editCategoryInput.textValue(); val price = binding.editPriceInput.textValue().toLongOrNull(); val location = binding.editLocationInput.textValue(); val description = binding.editDescriptionInput.textValue()
        listOf(binding.editNameInput, binding.editCategoryInput, binding.editPriceInput, binding.editLocationInput, binding.editDescriptionInput).forEach { it.error = null }
        when {
            name.length !in 2..70 -> binding.editNameInput.error = "Use 2–70 characters."
            category.length !in 2..30 -> binding.editCategoryInput.error = "Use 2–30 characters."
            price == null || price !in 1..5_000_000 -> binding.editPriceInput.error = "Use a price from 1 to 5,000,000 BDT."
            location.length !in 2..60 -> binding.editLocationInput.error = "Use 2–60 characters."
            description.length !in 10..1024 -> binding.editDescriptionInput.error = "Use 10–1024 characters."
            else -> {
                setLoading(true)
                val image = replacementPhoto?.let { ImageCodec.toSmallDataUri(requireContext(), it) } ?: Result.success(listing.photoBase64)
                image.onSuccess { photo -> repository.updateListing(listing, name, category, price, location, description, photo) { result ->
                    if (!isAdded) return@updateListing
                    setLoading(false); result.onSuccess { closeEditor() }.onFailure { showEditError(it.localizedMessage ?: "Could not save changes.") }
                } }.onFailure { setLoading(false); showEditError(it.localizedMessage ?: "Could not prepare this photo.") }
            }
        }
    }
    private fun confirmDelete() {
        val listing = editingListing ?: return
        MaterialAlertDialogBuilder(requireContext()).setTitle("Remove listing?").setMessage("This permanently removes the listing and its photo from the bazaar.")
            .setNegativeButton(android.R.string.cancel, null).setPositiveButton("Remove") { _, _ ->
                setLoading(true); repository.deleteListing(listing.id) { result -> if (!isAdded) return@deleteListing; setLoading(false); result.onSuccess { closeEditor() }.onFailure { showEditError(it.localizedMessage ?: "Could not remove this listing.") } }
            }.show()
    }
    private fun showEditError(message: String) { binding.editMessage.text = message; binding.editMessage.show(true) }
    private fun closeEditor() = with(binding) { editingListing = null; replacementPhoto = null; editPanel.show(false); editMessage.show(false) }
    private fun setLoading(loading: Boolean) {
        binding.saveButton.isEnabled = !loading
        binding.deleteButton.isEnabled = !loading
        binding.changePhotoButton.isEnabled = !loading
        binding.progress.show(loading)
        if (loading) binding.editMessage.show(false)
    }
    override fun onStop() { listener?.remove(); listener = null; super.onStop() }
    private fun persistReadPermission(uri: Uri) { try { requireContext().contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: SecurityException) { } }
    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
