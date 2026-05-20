package com.example.allinoneqr.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.allinoneqr.data.AppDb
import com.example.allinoneqr.data.ScanRecord
import com.example.allinoneqr.databinding.FragmentHistoryBinding
import com.example.allinoneqr.databinding.ItemHistoryBinding
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date

class HistoryFragment : Fragment() {
    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!

    private val vm by viewModels<HistoryVm> {
        val dao = AppDb.get(requireContext()).scanDao()
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T = HistoryVm(dao) as T
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val adapter = HistoryAdapter()
        binding.historyList.layoutManager = LinearLayoutManager(requireContext())
        binding.historyList.adapter = adapter
        viewLifecycleOwner.lifecycleScope.launch {
            vm.records.collect { adapter.submit(it) }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

class HistoryVm(dao: com.example.allinoneqr.data.ScanDao) : ViewModel() {
    val records = dao.getAll().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
}

class HistoryAdapter : RecyclerView.Adapter<HistoryAdapter.Vh>() {
    private var items: List<ScanRecord> = emptyList()
    fun submit(newItems: List<ScanRecord>) { items = newItems; notifyDataSetChanged() }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh = Vh(ItemHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    override fun getItemCount() = items.size
    override fun onBindViewHolder(holder: Vh, position: Int) = holder.bind(items[position])

    class Vh(private val binding: ItemHistoryBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ScanRecord) {
            binding.title.text = "${if (item.isGenerated) "Generated" else "Scanned"}: ${item.format}"
            binding.subtitle.text = "${item.content.take(80)}\n${DateFormat.getDateTimeInstance().format(Date(item.createdAt))}"
        }
    }
}
