package com.example.data.util

import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import com.example.data.model.CustomizationOption
import com.example.data.db.CartItemEntity

object JsonUtil {
    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()
    
    fun customizationListToString(list: List<CustomizationOption>): String {
        val type = Types.newParameterizedType(List::class.java, CustomizationOption::class.java)
        val adapter = moshi.adapter<List<CustomizationOption>>(type)
        return adapter.toJson(list)
    }
    
    fun stringToCustomizationList(json: String?): List<CustomizationOption> {
        if (json.isNullOrEmpty()) return emptyList()
        return try {
            val type = Types.newParameterizedType(List::class.java, CustomizationOption::class.java)
            val adapter = moshi.adapter<List<CustomizationOption>>(type)
            adapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    fun cartItemListToString(list: List<CartItemEntity>): String {
        val type = Types.newParameterizedType(List::class.java, CartItemEntity::class.java)
        val adapter = moshi.adapter<List<CartItemEntity>>(type)
        return adapter.toJson(list)
    }
    
    fun stringToCartItemList(json: String?): List<CartItemEntity> {
        if (json.isNullOrEmpty()) return emptyList()
        return try {
            val type = Types.newParameterizedType(List::class.java, CartItemEntity::class.java)
            val adapter = moshi.adapter<List<CartItemEntity>>(type)
            adapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
}
