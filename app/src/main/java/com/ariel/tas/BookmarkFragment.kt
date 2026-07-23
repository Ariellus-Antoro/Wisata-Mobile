package com.ariel.tas

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener


class BookmarkFragment : Fragment() {
    private lateinit var rvBookmarks: RecyclerView
    private lateinit var tvEmptyState: TextView
    private val bookmarkList = mutableListOf<BookmarkSpot>()
    private lateinit var adapter: BookmarkAdapter
    private val databaseRef = FirebaseDatabase.getInstance("https://wisata-salatiga-default-rtdb.asia-southeast1.firebasedatabase.app/").getReference("bookmarks")


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_bookmark, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvBookmarks = view.findViewById(R.id.rv_bookmarks)
        tvEmptyState = view.findViewById(R.id.tv_empty_state)

        rvBookmarks.layoutManager = LinearLayoutManager(requireContext())

        adapter = BookmarkAdapter(bookmarkList) { spot ->
            deleteBookmark(spot)
        }
        rvBookmarks.adapter = adapter

        fetchBookmarks()
    }

    private fun fetchBookmarks() {
        databaseRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                bookmarkList.clear()

                for (dataSnapshot in snapshot.children) {
                    val spot = dataSnapshot.getValue(BookmarkSpot::class.java)
                    if (spot != null) {
                        // Simpan key Firebase ke dalam model agar bisa digunakan saat dihapus
                        spot.keyId = dataSnapshot.key ?: ""
                        bookmarkList.add(spot)
                    }
                }

                adapter.notifyDataSetChanged()

                if (bookmarkList.isEmpty()) {
                    tvEmptyState.visibility = View.VISIBLE
                    rvBookmarks.visibility = View.GONE
                } else {
                    tvEmptyState.visibility = View.GONE
                    rvBookmarks.visibility = View.VISIBLE
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(requireContext(), "Gagal memuat data: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun deleteBookmark(spot: BookmarkSpot) {
        if (spot.keyId.isNotEmpty()) {
            databaseRef.child(spot.keyId).removeValue()
                .addOnSuccessListener {
                    Toast.makeText(requireContext(), "Dihapus dari favorit", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener {
                    Toast.makeText(requireContext(), "Gagal menghapus data", Toast.LENGTH_SHORT).show()
                }
        }
    }

}