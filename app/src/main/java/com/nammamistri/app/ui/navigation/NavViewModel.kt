package com.nammamistri.app.ui.navigation

import androidx.lifecycle.ViewModel
import com.nammamistri.app.core.datastore.TokenDataStore
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class NavViewModel @Inject constructor(
    val tokenDataStore: TokenDataStore
) : ViewModel()