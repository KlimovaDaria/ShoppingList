package com.example.shoppinglist.presentation

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.shoppinglist.data.ShopListRepositoryImpl
import com.example.shoppinglist.domain.AddShopItemUseCase
import com.example.shoppinglist.domain.EditShopItemUseCase
import com.example.shoppinglist.domain.GetShopItemUseCase
import com.example.shoppinglist.domain.ShopItem

class ShopItemViewModel : ViewModel() {
    private val repo = ShopListRepositoryImpl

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
        val item = getShopItemUseCase.getShopItem(id)
        _shopItemLD.value = item
    }

    fun editShopItem(inputName: String?, inputCount: String?) {
        val name = parseName(inputName)
        val count = parseCount(inputCount)
        val fieldsIsValid = validateInput(name, count)
        if (fieldsIsValid) {
            _shopItemLD.value?.let {
                val item = it.copy(name = name, count = count)
                editShopItemUseCase.editShopItem(item)
                finishWork()
            }
        }
    }

    fun addShopItem(inputName: String?, inputCount: String?) {
        val name = parseName(inputName)
        val count = parseCount(inputCount)
        val fieldsIsValid = validateInput(name, count)
        if (fieldsIsValid) {
            val shopItem = ShopItem(name, count, true)
            addShopItemUseCase.addShopItem(shopItem)
            finishWork()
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
                throw IllegalArgumentException("invalid number")
            }
        } ?: 0.0
    }

    private fun validateInput(name: String, count: Double): Boolean {
        var res = true
        if (name.isEmpty()) {
            res = false
            _errInputName.value = true
        }
        if (count <= 0) {
            res = false
            _errInputCount.value = true
        }
        return res
    }

    private fun resetErrorInputName() {
        _errInputName.value = false
    }

    private fun resetErrorInputCount() {
        _errInputCount.value = false
    }


}