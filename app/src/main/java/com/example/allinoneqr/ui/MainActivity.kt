package com.example.allinoneqr.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.allinoneqr.data.AppDb
import com.example.allinoneqr.databinding.ActivityMainBinding
import com.google.android.material.tabs.TabLayoutMediator
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity(), CodeEventSink {
    private lateinit var binding: ActivityMainBinding
    private val dao by lazy { AppDb.get(this).scanDao() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val fragments = listOf(ScannerFragment(), GeneratorFragment(), HistoryFragment())
        val titles = listOf("Scan", "Generate", "History")
        binding.pager.adapter = object : FragmentStateAdapter(this) {
            override fun getItemCount() = fragments.size
            override fun createFragment(position: Int): Fragment = fragments[position]
        }
        TabLayoutMediator(binding.tabs, binding.pager) { tab, pos -> tab.text = titles[pos] }.attach()
    }

    override fun onCodeEvent(content: String, format: String, generated: Boolean) {
        lifecycleScope.launch { dao.insert(com.example.allinoneqr.data.ScanRecord(content = content, format = format, isGenerated = generated)) }
    }
}

interface CodeEventSink { fun onCodeEvent(content: String, format: String, generated: Boolean) }
