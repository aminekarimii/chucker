package com.chuckerteam.chucker.internal.ui

import android.content.Context
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.chuckerteam.chucker.R
import com.chuckerteam.chucker.internal.ui.ocr.OcrLogListFragment
import com.chuckerteam.chucker.internal.ui.transaction.HttpTransactionListFragment

/**
 * ViewPager2 adapter for the main Chucker screen.
 * Provides tabs for HTTP transactions and OCR logs.
 */
internal class MainPagerAdapter(
    fragmentActivity: FragmentActivity,
    private val context: Context,
) : FragmentStateAdapter(fragmentActivity) {
    override fun getItemCount(): Int = 2

    override fun createFragment(position: Int): Fragment =
        when (position) {
            0 -> HttpTransactionListFragment.newInstance()
            1 -> OcrLogListFragment.newInstance()
            else -> throw IllegalArgumentException("Invalid position: $position")
        }

    fun getPageTitle(position: Int): String =
        when (position) {
            0 -> context.getString(R.string.chucker_http_transactions)
            1 -> context.getString(R.string.chucker_ocr_logs)
            else -> throw IllegalArgumentException("Invalid position: $position")
        }
}

