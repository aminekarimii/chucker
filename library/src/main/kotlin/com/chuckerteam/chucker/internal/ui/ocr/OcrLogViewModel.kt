package com.chuckerteam.chucker.internal.ui.ocr

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.distinctUntilChanged
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.chuckerteam.chucker.internal.data.entity.OcrScanSession
import com.chuckerteam.chucker.internal.data.entity.OcrScanSessionTuple
import com.chuckerteam.chucker.internal.data.repository.RepositoryProvider
import kotlinx.coroutines.launch

/**
 * ViewModel for the OCR scan session list screen.
 * Manages the list of OCR scan sessions, filtering, and selection.
 */
internal class OcrLogViewModel : ViewModel() {
    private val currentFilter = MutableLiveData("")
    private val mutableSelectedItemIds = MutableLiveData<List<String>>(emptyList())
    private val mutableIsItemSelected = MutableLiveData(false)

    internal val ocrSessions: LiveData<List<OcrScanSessionTuple>> =
        currentFilter.switchMap { searchQuery ->
            with(RepositoryProvider.ocrScanSession()) {
                when {
                    searchQuery.isNullOrBlank() -> getSortedSessionTuples()
                    else -> getFilteredSessionTuples("", searchQuery)
                }
            }
        }

    internal val isItemSelected: LiveData<Boolean> = mutableIsItemSelected.distinctUntilChanged()

    suspend fun getOcrSessions(): List<OcrScanSession> {
        val ids = mutableSelectedItemIds.value.orEmpty()
        return if (mutableIsItemSelected.value == true && ids.isNotEmpty()) {
            RepositoryProvider.ocrScanSession().getSelectedSessions(ids)
        } else {
            RepositoryProvider.ocrScanSession().getAllSessions()
        }
    }

    internal fun updateItemsFilter(searchQuery: String) {
        currentFilter.value = searchQuery
    }

    internal fun startSelection(itemId: String) {
        if (mutableIsItemSelected.value == false) {
            mutableIsItemSelected.value = true
            mutableSelectedItemIds.value = listOf(itemId)
        }
    }

    internal fun toggleSelection(itemId: String) {
        val currentIds = mutableSelectedItemIds.value.orEmpty().toMutableList()
        if (currentIds.contains(itemId)) {
            currentIds.remove(itemId)
        } else {
            currentIds.add(itemId)
        }
        mutableSelectedItemIds.value = currentIds

        if (currentIds.isEmpty()) {
            mutableIsItemSelected.value = false
        }
    }

    internal fun getSelectedIds(): List<String> = mutableSelectedItemIds.value.orEmpty()

    internal fun restoreSelection(selectedIds: List<String>) {
        if (selectedIds.isNotEmpty()) {
            mutableSelectedItemIds.value = selectedIds
            mutableIsItemSelected.value = true
        }
    }

    internal fun clearOcrLogs() =
        viewModelScope.launch {
            val ids = mutableSelectedItemIds.value.orEmpty()
            if (mutableIsItemSelected.value == true && ids.isNotEmpty()) {
                RepositoryProvider.ocrScanSession().deleteSelectedSessions(ids)
            } else {
                RepositoryProvider.ocrScanSession().deleteAllSessions()
            }
            mutableSelectedItemIds.value = emptyList()
            mutableIsItemSelected.value = false
        }
}

