package com.example.acbademadminpanel.ui.main

import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.example.acbademadminpanel.R
import com.example.acbademadminpanel.databinding.ActivityMainBinding
import com.example.acbademadminpanel.ui.account.AccountFragment
import com.example.acbademadminpanel.ui.base.BaseActivity
import com.example.acbademadminpanel.ui.dashboard.DashboardFragment
import com.example.acbademadminpanel.ui.pharmacies.PharmaciesFragment

class MainActivity : BaseActivity<ActivityMainBinding>(ActivityMainBinding::inflate) {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setupViewPager()
        setupBottomNavigation()
    }

    private fun setupViewPager() {
        val pagerAdapter = MainPagerAdapter(this)
        binding.viewPager.adapter = pagerAdapter

        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                val menuItemId = when (position) {
                    0 -> R.id.dashboardFragment
                    1 -> R.id.pharmaciesFragment
                    2 -> R.id.accountFragment
                    else -> R.id.dashboardFragment
                }
                binding.bottomNav.menu.findItem(menuItemId).isChecked = true
            }
        })
    }

    private fun setupBottomNavigation() {
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.dashboardFragment -> binding.viewPager.setCurrentItem(0, true)
                R.id.pharmaciesFragment -> binding.viewPager.setCurrentItem(1, true)
                R.id.accountFragment -> binding.viewPager.setCurrentItem(2, true)
                else -> return@setOnItemSelectedListener false
            }
            true
        }
    }

    fun navigateTo(itemId: Int) {
        binding.bottomNav.selectedItemId = itemId
    }

    private inner class MainPagerAdapter(fa: FragmentActivity) : FragmentStateAdapter(fa) {
        override fun getItemCount(): Int = 3

        override fun createFragment(position: Int): Fragment {
            return when (position) {
                0 -> DashboardFragment()
                1 -> PharmaciesFragment()
                2 -> AccountFragment()
                else -> throw IllegalStateException("Invalid position: $position")
            }
        }
    }
}