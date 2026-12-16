package com.marketplace.app.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.marketplace.app.data.FirebaseRepository
import com.marketplace.app.databinding.FragmentCreateListingBinding
import com.marketplace.app.util.ImageCodec
import com.marketplace.app.util.show
import com.marketplace.app.util.textValue

class CreateListingFragment : Fragment() {
    private var _binding: FragmentCreateListingBinding? = null
    private val binding get() = _binding!!
    private val repository = FirebaseRepository()
    private var selectedPhoto: Uri? = null
    private val photoPicker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { persistReadPermission(it); selectedPhoto = it; binding.photoPreview.setImageURI(it); binding.photoHint.text = "Photo selected" }
    }
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCreateListingBinding.inflate(inflater, container, false); return binding.root
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.choosePhotoButton.setOnClickListener { photoPicker.launch(arrayOf("image/*")) }
        binding.publishButton.setOnClickListener { publish() }
    }
    private fun publish() {
        val name = binding.listingNameInput.textValue(); val category = binding.listingCategoryInput.textValue()
        val price = binding.priceInput.textValue().toLongOrNull(); val location = binding.locationInput.textValue(); val description = binding.descriptionInput.textValue()
        listOf(binding.listingNameInput, binding.listingCategoryInput, binding.priceInput, binding.locationInput, binding.descriptionInput).forEach { it.error = null }
        when {
            name.length !in 2..70 -> binding.listingNameInput.error = "Use 2–70 characters."
            category.length !in 2..30 -> binding.listingCategoryInput.error = "Use 2–30 characters."
            price == null || price !in 1..5_000_000 -> binding.priceInput.error = "Use a price from 1 to 5,000,000 BDT."
            location.length !in 2..60 -> binding.locationInput.error = "Use 2–60 characters."
            description.length !in 10..1024 -> binding.descriptionInput.error = "Use 10–1024 characters."
            selectedPhoto == null -> { binding.message.text = "Choose one product photo first."; binding.message.show(true) }
            else -> {
                setLoading(true)
                ImageCodec.toSmallDataUri(requireContext(), selectedPhoto!!).onSuccess { photo ->
                    repository.addListing(name, category, price, location, description, photo) { result ->
                        if (!isAdded) return@addListing
                        setLoading(false)
                        result.onSuccess { clearForm(); findNavController().popBackStack() }
                            .onFailure { binding.message.text = it.localizedMessage ?: "Could not publish this listing."; binding.message.show(true) }
                    }
                }.onFailure { setLoading(false); binding.message.text = it.localizedMessage ?: "Could not prepare this photo."; binding.message.show(true) }
            }
        }
    }
    private fun clearForm() = with(binding) {
        listingNameInput.editText?.text?.clear(); listingCategoryInput.editText?.text?.clear(); priceInput.editText?.text?.clear(); locationInput.editText?.text?.clear(); descriptionInput.editText?.text?.clear()
        selectedPhoto = null; photoPreview.setImageResource(android.R.drawable.ic_menu_gallery); photoHint.text = "One product photo is required"
    }
    private fun setLoading(loading: Boolean) {
        binding.publishButton.isEnabled = !loading
        binding.choosePhotoButton.isEnabled = !loading
        binding.progress.show(loading)
        if (loading) binding.message.show(false)
    }
    private fun persistReadPermission(uri: Uri) { try { requireContext().contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: SecurityException) { } }
    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
