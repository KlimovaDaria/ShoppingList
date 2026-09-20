package com.example.shoppinglist.data

import android.app.Application
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.map
import com.example.shoppinglist.domain.ShopItem
import com.example.shoppinglist.domain.ShopListRepository

class ShopListRepositoryImpl(application: Application) : ShopListRepository {
    private val shopListDAO = AppDataBase.getInstance(application).shopListDAO()
    private val mapper = ShopListMapper()

    override fun getShopList(): LiveData<List<ShopItem>> = shopListDAO.getShopList().map {
        mapper.mapListDBModelToListEntity(it)
    }

    override suspend fun addShopItem(shopItem: ShopItem) {
        shopListDAO.addShopItem(mapper.mapEntityToDBModel(shopItem))
    }

    override suspend fun deleteShopItem(shopItem: ShopItem) {
        shopListDAO.deleteShopItem(shopItem.id)
    }

    override suspend fun editShopItem(shopItem: ShopItem) {
        shopListDAO.addShopItem(mapper.mapEntityToDBModel(shopItem))
    }

    override suspend fun getShopItem(id: Int): ShopItem {
        val shopItem = shopListDAO.getShopItem(id)
        return mapper.mapDBModelToEntity(shopItem)
    }

}