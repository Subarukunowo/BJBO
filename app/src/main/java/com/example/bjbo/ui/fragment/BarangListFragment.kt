package com.example.bjbo.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.bjbo.data.local.BarangDBHelper
import com.example.bjbo.databinding.FragmentBarangListBinding
import com.example.bjbo.model.Barang
import com.example.bjbo.ui.adapter.BarangAdapter

class BarangListFragment : Fragment() {

    private var _binding: FragmentBarangListBinding? = null
    private val binding get() = _binding!!
    private lateinit var dbHelper: BarangDBHelper
    private lateinit var barangAdapter: BarangAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBarangListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dbHelper = BarangDBHelper(requireContext())
        setupRecyclerView()
        loadBarangData()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun setupRecyclerView() {
        barangAdapter = BarangAdapter(emptyList()) { barang ->
            Toast.makeText(requireContext(), "Klik: ${barang.nama_barang}", Toast.LENGTH_SHORT).show()
        }

        binding.recyclerViewBarang.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = barangAdapter
        }
    }

    private fun loadBarangData() {
        val barangList: List<Barang> = dbHelper.getAllBarang()
        if (barangList.isNotEmpty()) {
            barangAdapter.updateData(barangList)
        } else {
            Toast.makeText(requireContext(), "Tidak ada barang ditemukan", Toast.LENGTH_SHORT).show()
        }
    }
}
