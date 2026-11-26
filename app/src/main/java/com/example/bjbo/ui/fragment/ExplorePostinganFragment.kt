package com.example.bjbo.ui.fragment

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import com.example.bjbo.databinding.FragmentExploreBinding
import com.example.bjbo.model.Postingan
import com.example.bjbo.model.UiState
import com.example.bjbo.ui.adapter.ExplorePostinganAdapter
import com.example.bjbo.viewmodel.HomeViewModel

class ExplorePostinganFragment : Fragment() {

    private var _binding: FragmentExploreBinding? = null
    private val binding get() = _binding!!
    private lateinit var explorePostinganAdapter: ExplorePostinganAdapter
    private val postinganList = mutableListOf<Postingan>()
    private val viewModel: HomeViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentExploreBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        explorePostinganAdapter = ExplorePostinganAdapter(requireContext(), postinganList)
        binding.recyclerViewExplore.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = explorePostinganAdapter
        }

        observeViewModel()
        viewModel.loadApprovedPostingan(limit = null)
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun observeViewModel() {
        viewModel.postinganState.observe(viewLifecycleOwner) { state ->
            if (_binding == null) return@observe
            when (state) {
                is UiState.Success -> {
                    postinganList.clear()
                    postinganList.addAll(state.data)
                    explorePostinganAdapter.notifyDataSetChanged()
                }
                is UiState.Error -> {
                    if (isAdded) {
                        Toast.makeText(requireContext(), state.message, Toast.LENGTH_SHORT).show()
                    }
                }
                else -> Unit
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
