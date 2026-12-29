package com.example.foodline

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class AdminDashboardActivity : AppCompatActivity() {

    private lateinit var adminSellersContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_dashboard)

        adminSellersContainer = findViewById(R.id.adminSellersContainer)

        val btnAdminLogout = findViewById<Button>(R.id.btnAdminLogout)
        btnAdminLogout.setOnClickListener {
            finish()
        }

        displaySellerRequests()
    }

    private fun displaySellerRequests() {
        adminSellersContainer.removeAllViews()

        val requests = SellerManager.requests

        if (requests.isEmpty()) {
            val emptyText = TextView(this)
            emptyText.text = "No seller requests found."
            emptyText.textSize = 16f
            emptyText.setTextColor(0xFF667085.toInt())
            emptyText.setPadding(0, 40, 0, 40)
            adminSellersContainer.addView(emptyText)
            return
        }

        val inflater = LayoutInflater.from(this)
        for (request in requests) {
            val itemView = inflater.inflate(R.layout.item_seller_request, adminSellersContainer, false)

            val tvBusiness = itemView.findViewById<TextView>(R.id.tvAdminBusinessName)
            val tvOwner = itemView.findViewById<TextView>(R.id.tvAdminOwnerName)
            val tvStatus = itemView.findViewById<TextView>(R.id.tvAdminSellerStatus)
            val tvContact = itemView.findViewById<TextView>(R.id.tvAdminContact)

            val btnApprove = itemView.findViewById<Button>(R.id.btnApproveSeller)
            val btnBlock = itemView.findViewById<Button>(R.id.btnBlockSeller)

            tvBusiness.text = request.businessName
            tvOwner.text = "Owner: ${request.sellerName}"
            tvStatus.text = request.status
            tvContact.text = "Email: ${request.email} | Phone: ${request.phone}"

            btnApprove.setOnClickListener {
                SellerManager.approveSeller(request.id)
                Toast.makeText(this, "${request.businessName} Approved", Toast.LENGTH_SHORT).show()
                displaySellerRequests()
            }

            btnBlock.setOnClickListener {
                SellerManager.blockSeller(request.id)
                Toast.makeText(this, "${request.businessName} Blocked", Toast.LENGTH_SHORT).show()
                displaySellerRequests()
            }

            adminSellersContainer.addView(itemView)
        }
    }
}
