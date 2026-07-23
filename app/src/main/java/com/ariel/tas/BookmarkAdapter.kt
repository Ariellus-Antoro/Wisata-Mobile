package com.ariel.tas
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class BookmarkAdapter (
    private val bookmarkList: List<BookmarkSpot>,
    private val onDeleteClick: (BookmarkSpot) -> Unit
) : RecyclerView.Adapter<BookmarkAdapter.BookmarkViewHolder>() {
    class BookmarkViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tv_item_name)
        val tvCategorySource: TextView = view.findViewById(R.id.tv_item_category_source)
        val tvDesc: TextView = view.findViewById(R.id.tv_item_description)
        val btnRemove: Button = view.findViewById(R.id.btn_remove_bookmark)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookmarkViewHolder {
        val view =
            LayoutInflater.from(parent.context).inflate(R.layout.item_bookmark, parent, false)
        return BookmarkViewHolder(view)
    }

    override fun onBindViewHolder(holder: BookmarkViewHolder, position: Int) {
        val spot = bookmarkList[position]

        holder.tvName.text = spot.namaSpot
        val sourceText = if (spot.sumberData == "API_RESMI") "Dari API Resmi" else "Spot Warga"
        holder.tvCategorySource.text = "Kategori: ${spot.kategori} ($sourceText)"
        holder.tvDesc.text = spot.deskripsi

        holder.btnRemove.setOnClickListener {
            onDeleteClick(spot)
        }
    }

    override fun getItemCount(): Int = bookmarkList.size
}

