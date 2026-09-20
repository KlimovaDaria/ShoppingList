package com.example.shoppinglist.presentation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shoppinglist.data.ShopListRepositoryImpl
import com.example.shoppinglist.domain.AddShopItemUseCase
import com.example.shoppinglist.domain.EditShopItemUseCase
import com.example.shoppinglist.domain.GetShopItemUseCase
import com.example.shoppinglist.domain.ShopItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class ShopItemViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = ShopListRepositoryImpl(application)

    private val getShopItemUseCase = GetShopItemUseCase(repo)

    private val editShopItemUseCase = EditShopItemUseCase(repo)

    private val addShopItemUseCase = AddShopItemUseCase(repo)

    private val _errInputName = MutableLiveData<Boolean>()
    val errInputName: LiveData<Boolean>
        get() = _errInputName

    private val _errInputCount = MutableLiveData<Boolean>()
    val errInputCount: LiveData<Boolean>
        get() = _errInputCount

    private val _shopItemLD = MutableLiveData<ShopItem>()
    val shopItemLD: LiveData<ShopItem>
        get() = _shopItemLD

    private val _closeScreen = MutableLiveData<Unit>()
    val closeScreen: LiveData<Unit>
        get() = _closeScreen

    fun getShopItem(id: Int) {
        viewModelScope.launch {
            val item = getShopItemUseCase.getShopItem(id)
            _shopItemLD.value = item
        }

    }

    fun editShopItem(inputName: String?, inputCount: String?) {
        val name = parseName(inputName)
        val count = parseCount(inputCount)
        val fieldsIsValid = validateInput(name, count)
        if (fieldsIsValid) {
            _shopItemLD.value?.let {
                viewModelScope.launch {
                    val item = it.copy(name = name, count = count)
                    editShopItemUseCase.editShopItem(item)
                    finishWork()
                }

            }
        }
    }

    fun addShopItem(inputName: String?, inputCount: String?) {
        val name = parseName(inputName)
        val count = parseCount(inputCount)
        val fieldsIsValid = validateInput(name, count)
        if (fieldsIsValid) {
            viewModelScope.launch {
                val shopItem = ShopItem(name, count, true)
                addShopItemUseCase.addShopItem(shopItem)
                finishWork()
            }

        }
    }

    private fun finishWork() {
        _closeScreen.value = Unit
    }

    private fun parseName(name: String?): String {
        return name?.trim() ?: ""
    }

    private fun parseCount(count: String?): Double {
        return count?.let {
            try {
                count.trim().toDouble()
            } catch (e: Exception) {
                0.0
            }
        } ?: 0.0
    }

    private fun validateInput(name: String, count: Double): Boolean {
        var res = true
        if (name.isBlank()) {
            res = false
            _errInputName.value = true
        }
        if (count <= 0) {
            res = false
            _errInputCount.value = true
        }
        return res
    }

    fun resetErrorInputName() {
        _errInputName.value = false
    }

    fun resetErrorInputCount() {
        _errInputCount.value = false
    }

}