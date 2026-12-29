package com.example.foodline

object SellerManager {

    val requests = mutableListOf<SellerRequest>()

    init {
        requests.add(
            SellerRequest(
                id = "SEL-101",
                sellerName = "Kamran Akmal",
                businessName = "Pizza House",
                email = "kamran@pizzahouse.com",
                phone = "03009876543",
                status = "Approved"
            )
        )
        requests.add(
            SellerRequest(
                id = "SEL-102",
                sellerName = "Usman Tariq",
                businessName = "Burger Point",
                email = "usman@burgerpoint.com",
                phone = "03211234567",
                status = "Pending"
            )
        )
        requests.add(
            SellerRequest(
                id = "SEL-103",
                sellerName = "Bilal Ahmed",
                businessName = "Food Corner",
                email = "bilal@foodcorner.com",
                phone = "03335557788",
                status = "Pending"
            )
        )
    }

    fun approveSeller(id: String) {
        requests.find { it.id == id }?.status = "Approved"
    }

    fun blockSeller(id: String) {
        requests.find { it.id == id }?.status = "Blocked"
    }
}
