package com.example.foodline

object FoodManager {

    val items = mutableListOf<FoodItem>()

    init {
        items.add(FoodItem("1", "Chicken Pizza", "Delicious cheesy chicken pizza with fresh toppings", 850, "Pizza", "Pizza House"))
        items.add(FoodItem("2", "Zinger Burger", "Crispy zinger burger with spicy mayo and lettuce", 450, "Burgers", "Burger Point"))
        items.add(FoodItem("3", "Chicken Broast", "Crispy fried chicken broast with fries and garlic sauce", 600, "Fast Food", "Food Corner"))
    }

    fun addFood(name: String, description: String, price: Int, category: String, sellerName: String = "Pizza House") {
        val id = (items.size + 1).toString()
        items.add(FoodItem(id, name, description, price, category, sellerName))
    }

    fun updateFood(id: String, name: String, description: String, price: Int, category: String) {
        val item = items.find { it.id == id }
        item?.let {
            it.name = name
            it.description = description
            it.price = price
            it.category = category
        }
    }

    fun deleteFood(id: String) {
        items.removeAll { it.id == id }
    }
}
