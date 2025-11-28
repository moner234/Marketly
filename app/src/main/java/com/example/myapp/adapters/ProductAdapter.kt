package com.example.myapp.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapp.R
import com.example.myapp.model.Product
import com.example.myapp.utils.ProductImages

class ProductAdapter(private var products: List<Product>) :
    RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    private val favoriteStates = mutableMapOf<Int, Boolean>()

    inner class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivProduct: ImageView = itemView.findViewById(R.id.ivProduct)
        private val ivFavorite: ImageView = itemView.findViewById(R.id.ivFavorite)
        private val tvProductName: TextView = itemView.findViewById(R.id.tvProductName)
        private val tvPrice: TextView = itemView.findViewById(R.id.tvPrice)
        private val tvOriginalPrice: TextView = itemView.findViewById(R.id.tvOriginalPrice)
        private val tvDiscount: TextView = itemView.findViewById(R.id.tvDiscount)
        private val tvRating: TextView = itemView.findViewById(R.id.tvRating)
        private val tvSold: TextView = itemView.findViewById(R.id.tvSold)
        private val btnAddToCart: TextView = itemView.findViewById(R.id.btnAddToCart)

        fun bind(product: Product) {
            // Set product image using ProductImages utility
            val productImage = ProductImages.getRandomProductImage()
            ivProduct.setImageResource(productImage)

            tvProductName.text = product.name
            tvPrice.text = "$${product.price}"
            tvOriginalPrice.text = "$${product.originalPrice}"
            tvDiscount.text = "${product.discount}% OFF"
            tvRating.text = product.rating.toString()
            tvSold.text = "• ${product.sold} sold"

            // Set favorite state
            val isFavorite = favoriteStates[adapterPosition] ?: false
            updateFavoriteIcon(isFavorite)

            // Favorite button click listener
            ivFavorite.setOnClickListener {
                val currentState = favoriteStates[adapterPosition] ?: false
                favoriteStates[adapterPosition] = !currentState
                updateFavoriteIcon(!currentState)
            }

            // Add to cart button click listener
            btnAddToCart.setOnClickListener {
                // TODO: Implement add to cart functionality
            }
        }

        private fun updateFavoriteIcon(isFavorite: Boolean) {
            if (isFavorite) {
                ivFavorite.setImageResource(R.drawable.ic_favorite_filled)
            } else {
                ivFavorite.setImageResource(R.drawable.ic_favorite_border)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(products[position])
    }

    override fun getItemCount(): Int = products.size

    fun updateProducts(newProducts: List<Product>) {
        products = newProducts
        favoriteStates.clear()
        notifyDataSetChanged()
    }
}