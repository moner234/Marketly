package com.example.myapp.dashboard.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapp.adapters.ProductAdapter
import com.example.myapp.databinding.FragmentHomeBinding
import com.example.myapp.model.Product

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var productAdapter: ProductAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        loadSampleProducts()
    }

    private fun setupRecyclerView() {
        productAdapter = ProductAdapter(emptyList())
        binding.rvProducts.apply {
            layoutManager = LinearLayoutManager(requireContext()) // Changed to LinearLayout
            adapter = productAdapter
        }
    }

    private fun loadSampleProducts() {
        val sampleProducts = listOf(
            Product(
                name = "Wireless Headphones",
                price = 99.99,
                originalPrice = 129.99,
                discount = 23,
                rating = 4.5f,
                sold = 1200,
                category = "Electronics"
            ),
            Product(
                name = "Smart Watch",
                price = 199.99,
                originalPrice = 249.99,
                discount = 20,
                rating = 4.3f,
                sold = 856,
                category = "Electronics"
            ),
            Product(
                name = "Laptop Backpack",
                price = 49.99,
                originalPrice = 79.99,
                discount = 38,
                rating = 4.7f,
                sold = 2100,
                category = "Fashion"
            ),
            Product(
                name = "Phone Case",
                price = 19.99,
                originalPrice = 29.99,
                discount = 33,
                rating = 4.2f,
                sold = 5400,
                category = "Electronics"
            ),
            Product(
                name = "Running Shoes",
                price = 79.99,
                originalPrice = 99.99,
                discount = 20,
                rating = 4.6f,
                sold = 3200,
                category = "Sports"
            ),
            Product(
                name = "Coffee Maker",
                price = 89.99,
                originalPrice = 119.99,
                discount = 25,
                rating = 4.4f,
                sold = 1500,
                category = "Home"
            )
        )
        productAdapter.updateProducts(sampleProducts)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}