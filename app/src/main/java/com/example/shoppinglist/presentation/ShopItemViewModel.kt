package com.example.shoppinglist.presentation

import androidx.lifecycle.ViewModel
import com.example.shoppinglist.data.ShopListRepositoryImpl
import com.example.shoppinglist.domain.AddShopItemUseCase
import com.example.shoppinglist.domain.EditShopItemUseCase
import com.example.shoppinglist.domain.GetShopItemUseCase
import com.example.shoppinglist.domain.ShopItem
import java.util.IllegalFormatConversionException
import java.util.IllegalFormatException

class ShopItemViewModel: ViewModel() {
    private val repo = ShopListRepositoryImpl

    private val getShopItemUseCase = GetShopItemUseCase(repo)

    private val editShopItemUseCase = EditShopItemUseCase(repo)

    private val addShopItemUseCase = AddShopItemUseCase(repo)

    fun getShopItem(id: Int){
        val item = getShopItemUseCase.getShopItem(id)
    }

    fun editShopItem(inputName: String?, inputCount: String?){
        val name = parseName(inputName)
        val count = parseCount(inputCount)
        val fieldsIsValid = validateInput(name, count)
        if (fieldsIsValid) {
            val shopItem = ShopItem(name, count, true)
            editShopItemUseCase.editShopItem(shopItem)
        }
    }

    fun addShopItem(inputName: String?, inputCount: String?){
        val name = parseName(inputName)
        val count = parseCount(inputCount)
        val fieldsIsValid = validateInput(name, count)
        if (fieldsIsValid) {
            val shopItem = ShopItem(name, count, true)
            addShopItemUseCase.addShopItem(shopItem)
        }
    }

    private fun parseName(name: String?): String{
        return name?.trim() ?:""
    }

    private fun parseCount(count: String?): Double {
        return count?.let {
            try {
                count.trim().toDouble()
            }
            catch (e: Exception){
                throw IllegalArgumentException("invalid number")
            }
        }?:0.0
    }

    private fun validateInput(name: String, count: Double): Boolean{
        var res = true
        if (name.isEmpty()){
            res = false
        }
        if (count<=0){
            res = false
        }
        return res
    }
}