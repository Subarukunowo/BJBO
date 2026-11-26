package com.example.bjbo.ui.fragment

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.bjbo.data.remote.ApiClient
import com.example.bjbo.databinding.FragmentPostinganListBinding
import com.example.bjbo.model.Postingan
import com.example.bjbo.model.UiState
import com.example.bjbo.ui.adapter.PostinganAdapter
import com.example.bjbo.viewmodel.HomeViewModel

class PostinganListFragment : Fragment() {

    private var _binding: FragmentPostinganListBinding? = null
    private val binding get() = _binding!!
    private lateinit var postinganAdapter: PostinganAdapter
    private val postinganList = mutableListOf<Postingan>()
    private var hasPresetData = false
    private val viewModel: HomeViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPostinganListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        postinganAdapter = PostinganAdapter(requireContext(), postinganList)
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = postinganAdapter
        }

        if (!hasPresetData) {
            observeViewModel()
            viewModel.loadApprovedPostingan(limit = 5)
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun observeViewModel() {
        viewModel.postinganState.observe(viewLifecycleOwner) { state ->
            if (_binding == null) return@observe
            when (state) {
                is UiState.Success -> {
                    postinganList.clear()
                    postinganList.addAll(state.data)
                    postinganAdapter.notifyDataSetChanged()
                }
                is UiState.Error -> {
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_SHORT).show()
                }
                else -> Unit
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(postinganList: MutableList<Postingan>? = null): PostinganListFragment {
            val fragment = PostinganListFragment()
            if (!postinganList.isNullOrEmpty()) {
                fragment.hasPresetData = true
                fragment.postinganList.clear()
                fragment.postinganList.addAll(postinganList.onEach {
                    it.image = ApiClient.getFullImageUrl(it.image)
                })
            }
            return fragment
        }
    }
}
