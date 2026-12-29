package com.example.foodline

object CartManager {

    val items = mutableListOf<CartItem>()

    fun addItem(name: String, price: Int) {
        val existingItem = items.find { it.name == name }

        if (existingItem != null) {
            existingItem.quantity++
        } else {
            items.add(CartItem(name, price))
        }
    }

    fun increaseQuantity(item: CartItem) {
        item.quantity++
    }

    fun decreaseQuantity(item: CartItem) {
        if (item.quantity > 1) {
            item.quantity--
        } else {
            items.remove(item)
        }
    }

    fun removeItem(item: CartItem) {
        items.remove(item)
    }

    fun getTotal(): Int {
        return items.sumOf {
            it.price * it.quantity
        }
    }
}
